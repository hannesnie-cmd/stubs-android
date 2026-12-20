package com.hannes.stubs.phone.state

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.hannes.stubs.phone.core.Channel
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.WatchEngine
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

enum class PlaybackPhase {
    IDLE,
    CONNECTING,
    PLAYING,
    RECONNECTING,
    FAILED,
}

data class PlayerUiState(
    val gameTitle: String = "",
    val competition: String = "",
    val options: List<Channel> = emptyList(),
    val currentIndex: Int = 0,
    val phase: PlaybackPhase = PlaybackPhase.IDLE,
    val isPlaying: Boolean = false,
    val isMuted: Boolean = false,
    val showControls: Boolean = true,
    val showStreamSheet: Boolean = false,
    val errorText: String? = null,
    val fallbackBanner: String? = null,
) {
    val currentChannel: Channel? get() = options.getOrNull(currentIndex)
}

/**
 * Media3 ExoPlayer session controller with Jellyfin FFmpeg software audio decoding (AC3/E-AC3/DTS),
 * native raw MPEG-TS + HLS playback (no LiveTSBridge proxy required on Android), and automatic 8s fallback.
 */
@OptIn(UnstableApi::class)
class PlayerSession(
    context: Context,
    private val httpClient: OkHttpClient,
    game: Game,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val options: List<Channel> = WatchEngine.watchOptions(game)

    private val _state = MutableStateFlow(
        PlayerUiState(
            gameTitle = game.title,
            competition = game.competitionShort ?: game.competition.orEmpty(),
            options = options,
            currentIndex = 0,
            phase = if (options.isEmpty()) PlaybackPhase.FAILED else PlaybackPhase.CONNECTING,
            errorText = if (options.isEmpty()) "Not playable right now" else null,
        )
    )
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private var watchdogJob: Job? = null
    private var hasRenderedFirstFrame = false

    val exoPlayer: ExoPlayer

    init {
        val renderersFactory = DefaultRenderersFactory(context)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 15_000,
                /* maxBufferMs = */ 50_000,
                /* bufferForPlaybackMs = */ 1_500,
                /* bufferForPlaybackAfterRebufferMs = */ 3_000,
            )
            .build()

        val dataSourceFactory = OkHttpDataSource.Factory(httpClient)
            .setUserAgent("StubsAndroid/1")

        exoPlayer = ExoPlayer.Builder(context, renderersFactory)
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

        exoPlayer.addListener(object : Player.Listener {
            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
                watchdogJob?.cancel()
                _state.update {
                    it.copy(
                        phase = PlaybackPhase.PLAYING,
                        isPlaying = true,
                        errorText = null,
                        fallbackBanner = null,
                    )
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        if (hasRenderedFirstFrame) {
                            _state.update { it.copy(phase = PlaybackPhase.RECONNECTING) }
                            startWatchdog(WatchEngine.FALLBACK_STALL_MS)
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

        if (options.isNotEmpty()) {
            playIndex(0)
        }
    }

    fun playIndex(index: Int, banner: String? = null) {
        val ch = options.getOrNull(index) ?: return
        watchdogJob?.cancel()
        hasRenderedFirstFrame = false

        _state.update {
            it.copy(
                currentIndex = index,
                phase = PlaybackPhase.CONNECTING,
                errorText = null,
                fallbackBanner = banner,
                showStreamSheet = false,
            )
        }

        val item = MediaItem.Builder()
            .setUri(ch.url)
            .build()
        exoPlayer.setMediaItem(item)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        startWatchdog(WatchEngine.FALLBACK_FIRST_FRAME_MS)
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            exoPlayer.play()
        }
    }

    fun toggleMute() {
        val muted = !_state.value.isMuted
        exoPlayer.volume = if (muted) 0f else 1f
        _state.update { it.copy(isMuted = muted) }
    }

    fun nextStream() {
        if (options.size <= 1) return
        playIndex(WatchEngine.nextIndex(_state.value.currentIndex, options.size))
    }

    fun previousStream() {
        if (options.size <= 1) return
        playIndex(WatchEngine.previousIndex(_state.value.currentIndex, options.size))
    }

    fun retryCurrent() {
        playIndex(_state.value.currentIndex)
    }

    fun toggleControls() {
        _state.update { it.copy(showControls = !it.showControls) }
    }

    fun openStreamSheet() {
        _state.update { it.copy(showStreamSheet = true) }
    }

    fun closeStreamSheet() {
        _state.update { it.copy(showStreamSheet = false) }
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
        val next = WatchEngine.fallbackTarget(options, _state.value.currentIndex)
        if (next != null) {
            val nextName = options[next].name
            playIndex(next, banner = "Trying the next source · $nextName")
        } else {
            val curName = _state.value.currentChannel?.name ?: "stream"
            _state.update {
                it.copy(
                    phase = PlaybackPhase.FAILED,
                    isPlaying = false,
                    errorText = "Couldn't play $curName ($reason)",
                )
            }
        }
    }

    fun release() {
        watchdogJob?.cancel()
        scope.cancel()
        exoPlayer.release()
    }
}
