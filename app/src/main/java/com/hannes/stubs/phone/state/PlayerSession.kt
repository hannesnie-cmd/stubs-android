package com.hannes.stubs.phone.state

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.session.MediaSession
import com.hannes.stubs.phone.core.AddonLink
import com.hannes.stubs.phone.core.AddonReader
import com.hannes.stubs.phone.core.Channel
import com.hannes.stubs.phone.core.Cushion
import com.hannes.stubs.phone.core.FreeHandoff
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.PlaybackStats
import com.hannes.stubs.phone.core.Reconnect
import com.hannes.stubs.phone.core.StubsClient
import com.hannes.stubs.phone.core.WatchEngine
import com.hannes.stubs.phone.core.isAllDay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.time.Instant

enum class PlaybackPhase {
    IDLE,
    CONNECTING,
    PLAYING,
    RECONNECTING,
    PRE_KICKOFF,
    PUBLIC_PROMPT,
    HANDOFF,
    FAILED,
}

data class TrackOption(
    val id: String,
    val label: String,
    val selected: Boolean,
    val groupIndex: Int,
    val trackIndex: Int,
    val trackType: Int,
)

data class PlayerUiState(
    val game: Game? = null,
    val gameTitle: String = "",
    val competition: String = "",
    val options: List<Channel> = emptyList(),
    val currentIndex: Int = 0,
    val phase: PlaybackPhase = PlaybackPhase.IDLE,
    val isPlaying: Boolean = false,
    val isMuted: Boolean = false,
    val hasPicture: Boolean = false,
    val showControls: Boolean = true,
    val showStreamSheet: Boolean = false,
    val showStats: Boolean = false,
    val fillScreen: Boolean = false,
    val errorText: String? = null,
    val fallbackBanner: String? = null,
    val noticeText: String? = null,
    val pendingHandoff: FreeHandoff? = null,
    val pendingPublicChannel: Channel? = null,
    val audioTracks: List<TrackOption> = emptyList(),
    val subtitleTracks: List<TrackOption> = emptyList(),
    val stats: PlaybackStats = PlaybackStats(),
    val reconnectCount: Int = 0,
    val addonsLoading: Boolean = false,
) {
    val currentChannel: Channel? get() = options.getOrNull(currentIndex)
    val isAllDayChannel: Boolean get() = game?.let(::isAllDay) == true
}

/**
 * Rulebook 7k Media3 ExoPlayer controller:
 *   - 30 s cushion with smart reconnect & auto-advance fallback
 *   - In-place `switchTo(game)` so video surface/PlayerActivity never restarts
 *   - MediaSession lock-screen & headphone play/pause controls
 *   - Audio & subtitle track discovery/switching
 *   - Live 1s stats sampling & async Stremio/Nuvio addon stream merging
 *   - All 6 trouble states + wrong-stream reporting
 */
@OptIn(UnstableApi::class)
class PlayerSession(
    context: Context,
    private val httpClient: OkHttpClient,
    private val stubsClient: StubsClient,
    private val playlistUrl: String,
    private val addonLinks: List<AddonLink>,
    initialGame: Game,
    showStatsInitially: Boolean = false,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val addonReader = AddonReader(httpClient)
    private val trackSelector = DefaultTrackSelector(context)

    private var options: List<Channel> = WatchEngine.watchOptions(initialGame)
    private var currentGame: Game = initialGame
    private var watchdogJob: Job? = null
    private var hideControlsJob: Job? = null
    private var addonJob: Job? = null
    private var statsJob: Job? = null
    private var hasRenderedFirstFrame = false
    private var sameRetries = 0
    private var videoWidth = 0
    private var videoHeight = 0
    private var videoFps: Double? = null
    private var videoCodec = "—"

    val exoPlayer: ExoPlayer
    private val mediaSession: MediaSession

    private val _state = MutableStateFlow(
        PlayerUiState(
            game = initialGame,
            gameTitle = initialGame.title,
            competition = initialGame.competitionShort ?: initialGame.competition.orEmpty(),
            options = options,
            currentIndex = 0,
            showStats = showStatsInitially,
            phase = initialPhaseFor(initialGame, options),
            errorText = if (options.isEmpty()) "Not playable right now" else null,
        )
    )
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    init {
        val renderersFactory = DefaultRenderersFactory(context)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                Cushion.MIN_BUFFER_MS,
                Cushion.MAX_BUFFER_MS,
                Cushion.PLAYBACK_MS,
                Cushion.REBUFFER_MS,
            )
            .build()

        val dataSourceFactory = OkHttpDataSource.Factory(httpClient)
            .setUserAgent("StubsAndroid/1")

        exoPlayer = ExoPlayer.Builder(context, renderersFactory)
            .setTrackSelector(trackSelector)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .build()

        mediaSession = MediaSession.Builder(context, exoPlayer).build()

        exoPlayer.addListener(object : Player.Listener {
            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
                sameRetries = 0
                watchdogJob?.cancel()
                _state.update {
                    it.copy(
                        phase = PlaybackPhase.PLAYING,
                        isPlaying = true,
                        hasPicture = true,
                        errorText = null,
                        fallbackBanner = null,
                    )
                }
                scheduleAutoHideControls()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                videoWidth = videoSize.width
                videoHeight = videoSize.height
            }

            override fun onTracksChanged(tracks: Tracks) {
                refreshTracks(tracks)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        if (hasRenderedFirstFrame) {
                            _state.update { it.copy(phase = PlaybackPhase.RECONNECTING) }
                            startWatchdog(Reconnect.STALL_TIMEOUT_MS)
                        }
                    }
                    Player.STATE_READY -> {
                        if (hasRenderedFirstFrame) {
                            watchdogJob?.cancel()
                            _state.update { it.copy(phase = PlaybackPhase.PLAYING, errorText = null) }
                        }
                    }
                    else -> Unit
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                handleFailure(error.localizedMessage ?: "Stream error")
            }
        })

        startStatsLoop()
        startGame(initialGame)
    }

    private fun initialPhaseFor(game: Game, opts: List<Channel>): PlaybackPhase {
        val now = Instant.now()
        return when {
            game.kickoff != null && game.kickoff.isAfter(now.plusSeconds(30 * 60)) && opts.isEmpty() -> PlaybackPhase.PRE_KICKOFF
            opts.isEmpty() -> PlaybackPhase.FAILED
            else -> PlaybackPhase.CONNECTING
        }
    }

    fun switchTo(game: Game) {
        if (game.tvgId == currentGame.tvgId && _state.value.phase == PlaybackPhase.PLAYING) return
        currentGame = game
        startGame(game)
    }

    private fun startGame(game: Game) {
        watchdogJob?.cancel()
        addonJob?.cancel()
        hasRenderedFirstFrame = false
        sameRetries = 0
        options = WatchEngine.watchOptions(game)

        val now = Instant.now()
        val preKickoff = game.kickoff != null && game.kickoff.isAfter(now.plusSeconds(30 * 60)) && options.isEmpty()
        _state.update {
            it.copy(
                game = game,
                gameTitle = game.title,
                competition = game.competitionShort ?: game.competition.orEmpty(),
                options = options,
                currentIndex = 0,
                hasPicture = false,
                phase = if (preKickoff) PlaybackPhase.PRE_KICKOFF else if (options.isEmpty()) PlaybackPhase.FAILED else PlaybackPhase.CONNECTING,
                errorText = if (options.isEmpty() && !preKickoff) "Not playable right now" else null,
                fallbackBanner = null,
                pendingHandoff = null,
                pendingPublicChannel = null,
                audioTracks = emptyList(),
                subtitleTracks = emptyList(),
                reconnectCount = 0,
                showControls = true,
            )
        }

        if (options.isNotEmpty()) {
            playIndex(0)
        }

        // Load Stremio/Nuvio addon streams asynchronously for regular games
        if (!isAllDay(game) && addonLinks.isNotEmpty()) {
            addonJob = scope.launch {
                _state.update { it.copy(addonsLoading = true) }
                val extra = addonReader.streamsFor(game, addonLinks)
                if (extra.isNotEmpty()) {
                    options = WatchEngine.watchOptions(game, extra)
                    _state.update { st ->
                        val wasEmpty = st.options.isEmpty()
                        st.copy(options = options, addonsLoading = false).also {
                            if (wasEmpty) playIndex(0)
                        }
                    }
                } else {
                    _state.update { it.copy(addonsLoading = false) }
                }
            }
        }
    }

    fun playIndex(index: Int, banner: String? = null, bypassPublicPrompt: Boolean = false) {
        val ch = options.getOrNull(index) ?: return
        watchdogJob?.cancel()
        hasRenderedFirstFrame = false

        if (ch.handoff != null) {
            exoPlayer.stop()
            _state.update {
                it.copy(
                    currentIndex = index,
                    phase = PlaybackPhase.HANDOFF,
                    pendingHandoff = ch.handoff,
                    pendingPublicChannel = null,
                    isPlaying = false,
                    showStreamSheet = false,
                )
            }
            return
        }

        if (ch.isPublic && !bypassPublicPrompt) {
            exoPlayer.stop()
            _state.update {
                it.copy(
                    currentIndex = index,
                    phase = PlaybackPhase.PUBLIC_PROMPT,
                    pendingPublicChannel = ch,
                    pendingHandoff = null,
                    isPlaying = false,
                    showStreamSheet = false,
                )
            }
            return
        }

        _state.update {
            it.copy(
                currentIndex = index,
                phase = PlaybackPhase.CONNECTING,
                errorText = null,
                fallbackBanner = banner,
                pendingHandoff = null,
                pendingPublicChannel = null,
                showStreamSheet = false,
            )
        }

        val item = MediaItem.Builder()
            .setUri(ch.url)
            .build()
        exoPlayer.setMediaItem(item)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        startWatchdog(Reconnect.FIRST_FRAME_TIMEOUT_MS)
    }

    fun confirmPublicSource() {
        val ch = _state.value.pendingPublicChannel ?: return
        val idx = options.indexOf(ch).takeIf { it >= 0 } ?: _state.value.currentIndex
        playIndex(idx, bypassPublicPrompt = true)
    }

    fun tryAnyway() {
        if (options.isNotEmpty()) playIndex(0)
        else _state.update { it.copy(phase = PlaybackPhase.FAILED, errorText = "Not playable right now") }
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
        scheduleAutoHideControls()
    }

    fun toggleMute() {
        val muted = !_state.value.isMuted
        exoPlayer.volume = if (muted) 0f else 1f
        _state.update { it.copy(isMuted = muted) }
    }

    fun toggleFillScreen() {
        _state.update { it.copy(fillScreen = !it.fillScreen) }
    }

    fun toggleStats() {
        _state.update { it.copy(showStats = !it.showStats) }
    }

    fun nextStream() {
        if (options.size <= 1) return
        playIndex(WatchEngine.nextIndex(_state.value.currentIndex, options.size))
    }

    fun retryCurrent() {
        sameRetries = 0
        playIndex(_state.value.currentIndex)
    }

    fun toggleControls() {
        val next = !_state.value.showControls
        _state.update { it.copy(showControls = next) }
        if (next) scheduleAutoHideControls() else hideControlsJob?.cancel()
    }

    fun showControlsTemporarily() {
        _state.update { it.copy(showControls = true) }
        scheduleAutoHideControls()
    }

    fun openStreamSheet() {
        hideControlsJob?.cancel()
        _state.update { it.copy(showStreamSheet = true) }
    }

    fun closeStreamSheet() {
        _state.update { it.copy(showStreamSheet = false) }
        scheduleAutoHideControls()
    }

    fun selectTrack(option: TrackOption) {
        val group = exoPlayer.currentTracks.groups.getOrNull(option.groupIndex) ?: return
        val override = TrackSelectionOverride(group.mediaTrackGroup, option.trackIndex)
        val params = trackSelector.buildUponParameters()
            .clearOverridesOfType(option.trackType)
            .addOverride(override)
            .setTrackTypeDisabled(option.trackType, false)
            .build()
        trackSelector.parameters = params
        showNotice("Selected ${option.label}")
    }

    fun disableSubtitles() {
        val params = trackSelector.buildUponParameters()
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .build()
        trackSelector.parameters = params
        showNotice("Subtitles off")
    }

    fun reportWrongStream() {
        val game = _state.value.game ?: return
        if (isAllDay(game) || playlistUrl.isBlank()) {
            showNotice("Reported locally. Try another stream.")
            return
        }
        val idx = _state.value.currentIndex
        scope.launch {
            val ok = stubsClient.postWrongGame(playlistUrl, game.tvgId, idx)
            showNotice(if (ok) "Noted. We won't pick that channel for this game again." else "Couldn't send report. Try again.")
        }
    }

    private fun showNotice(text: String) {
        _state.update { it.copy(noticeText = text) }
        scope.launch {
            delay(2_600)
            _state.update { if (it.noticeText == text) it.copy(noticeText = null) else it }
        }
    }

    private fun scheduleAutoHideControls() {
        hideControlsJob?.cancel()
        hideControlsJob = scope.launch {
            delay(3_500)
            if (_state.value.phase == PlaybackPhase.PLAYING && !_state.value.showStreamSheet) {
                _state.update { it.copy(showControls = false) }
            }
        }
    }

    private fun refreshTracks(tracks: Tracks) {
        val audio = mutableListOf<TrackOption>()
        val subs = mutableListOf<TrackOption>()
        tracks.groups.forEachIndexed { gIdx, group ->
            val type = group.type
            if (type != C.TRACK_TYPE_AUDIO && type != C.TRACK_TYPE_TEXT) return@forEachIndexed
            for (tIdx in 0 until group.length) {
                if (!group.isTrackSupported(tIdx)) continue
                val fmt = group.getTrackFormat(tIdx)
                val label = listOfNotNull(
                    fmt.label?.takeIf { it.isNotBlank() },
                    fmt.language?.uppercase()?.takeIf { it.isNotBlank() },
                ).joinToString(" · ").ifBlank {
                    if (type == C.TRACK_TYPE_AUDIO) "Track ${audio.size + 1}" else "Subtitle ${subs.size + 1}"
                }
                val opt = TrackOption(
                    id = "$type-$gIdx-$tIdx",
                    label = label,
                    selected = group.isTrackSelected(tIdx),
                    groupIndex = gIdx,
                    trackIndex = tIdx,
                    trackType = type,
                )
                if (type == C.TRACK_TYPE_AUDIO) audio.add(opt) else subs.add(opt)
            }
            if (type == C.TRACK_TYPE_VIDEO && group.isSelected) {
                val fmt = group.getTrackFormat(0)
                if (fmt.frameRate > 0f) videoFps = fmt.frameRate.toDouble()
                fmt.sampleMimeType?.substringAfter("/")?.uppercase()?.let { videoCodec = it }
            }
        }
        _state.update { it.copy(audioTracks = audio, subtitleTracks = subs) }
    }

    private fun startStatsLoop() {
        statsJob?.cancel()
        statsJob = scope.launch {
            while (true) {
                delay(1_000)
                val bufferedAhead = ((exoPlayer.bufferedPosition - exoPlayer.currentPosition).coerceAtLeast(0L)) / 1000.0
                val dropped = exoPlayer.videoDecoderCounters?.droppedBufferCount ?: 0
                val chUrl = _state.value.currentChannel?.url.orEmpty()
                val form = if (chUrl.contains(".m3u8", ignoreCase = true)) "hls" else "ts"
                val stats = PlaybackStats(
                    width = videoWidth,
                    height = videoHeight,
                    fps = videoFps,
                    codec = videoCodec,
                    cushionSeconds = bufferedAhead,
                    capSeconds = Cushion.TARGET_SECONDS,
                    rate = exoPlayer.playbackParameters.speed,
                    droppedFrames = dropped,
                    form = form,
                    reconnects = _state.value.reconnectCount,
                )
                _state.update { it.copy(stats = stats) }
            }
        }
    }

    private fun startWatchdog(timeoutMs: Long) {
        watchdogJob?.cancel()
        watchdogJob = scope.launch {
            delay(timeoutMs)
            if (!hasRenderedFirstFrame || exoPlayer.playbackState == Player.STATE_BUFFERING) {
                handleFailure("Stream timed out")
            }
        }
    }

    private fun handleFailure(reason: String) {
        watchdogJob?.cancel()
        val hasNext = WatchEngine.fallbackTarget(options, _state.value.currentIndex) != null
        if (Reconnect.retrySameDue(hasNext, hasRenderedFirstFrame, false, sameRetries)) {
            sameRetries++
            _state.update {
                it.copy(
                    phase = PlaybackPhase.RECONNECTING,
                    reconnectCount = it.reconnectCount + 1,
                    fallbackBanner = "Getting the picture back…",
                )
            }
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
            startWatchdog(Reconnect.FIRST_FRAME_TIMEOUT_MS)
            return
        }
        val next = WatchEngine.fallbackTarget(options, _state.value.currentIndex)
        if (next != null) {
            sameRetries = 0
            val nextName = options[next].name
            _state.update { it.copy(reconnectCount = it.reconnectCount + 1) }
            playIndex(next, banner = "Trying the next source · $nextName")
        } else {
            val curName = _state.value.currentChannel?.name ?: "stream"
            _state.update {
                it.copy(
                    phase = PlaybackPhase.FAILED,
                    isPlaying = false,
                    showControls = true,
                    errorText = "Couldn't play $curName ($reason)",
                )
            }
        }
    }

    fun release() {
        watchdogJob?.cancel()
        hideControlsJob?.cancel()
        addonJob?.cancel()
        statsJob?.cancel()
        scope.cancel()
        mediaSession.release()
        exoPlayer.release()
    }
}
