package com.hannes.stubs.phone.ui.player

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.OptIn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.hannes.stubs.phone.StubsApp
import com.hannes.stubs.phone.core.FreeHandoff
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.PlayerLists
import com.hannes.stubs.phone.core.isAllDay
import com.hannes.stubs.phone.core.onGameOf
import com.hannes.stubs.phone.core.onKickedOff
import com.hannes.stubs.phone.state.PlayerSession
import com.hannes.stubs.phone.ui.theme.StubsTheme
import kotlinx.coroutines.delay
import java.time.Instant

@OptIn(UnstableApi::class)
class PlayerActivity : ComponentActivity() {

    companion object {
        var pendingGame: Game? = null
    }

    private var session: PlayerSession? = null
    private var inPipState = mutableStateOf(false)
    private var startedAt: Instant = Instant.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        val game = pendingGame
        if (game == null) {
            finish()
            return
        }

        val app = application as StubsApp
        val vmState = app.appViewModel.state.value
        val playerSession = PlayerSession(
            context = this,
            httpClient = app.httpClient,
            stubsClient = app.client,
            playlistUrl = vmState.playlistUrl,
            addonLinks = vmState.addonLinks,
            initialGame = game,
            showStatsInitially = vmState.showPlayerStats,
        )
        session = playerSession
        startedAt = Instant.now()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setPictureInPictureParams(
                PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .setAutoEnterEnabled(true)
                    .build()
            )
        }

        setContent {
            StubsTheme {
                val pState by playerSession.state.collectAsState()
                val appState by app.appViewModel.state.collectAsState()
                val isInPip by inPipState
                val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
                var askedIds by remember { mutableStateOf(setOf<String>()) }
                var kickOffPrompt by remember { mutableStateOf<Game?>(null) }

                val channels = remember(appState.lineUp, appState.watchedTvChannels, appState.games) {
                    app.appViewModel.onTvChannels()
                }
                val lists = remember(appState.games, appState.windows, channels, pState.game?.tvgId) {
                    PlayerLists.build(
                        games = appState.games,
                        current = pState.game?.tvgId.orEmpty(),
                        windowIds = appState.windows.map { it.id }.toSet(),
                        channels = channels,
                    )
                }

                // On a 24/7 channel: ask once when a game kicks off
                LaunchedEffect(pState.game?.tvgId) {
                    if (pState.isAllDayChannel) {
                        while (true) {
                            delay(15_000)
                            val ko = onKickedOff(appState.games, startedAt, Instant.now(), askedIds)
                            if (ko != null && kickOffPrompt == null) {
                                kickOffPrompt = ko
                                askedIds = askedIds + ko.tvgId
                            }
                        }
                    }
                }

                PlayerScreenContent(
                    state = pState,
                    lists = lists,
                    brand = appState.brand,
                    heroArt = appState.heroArt,
                    isLandscape = isLandscape,
                    isInPip = isInPip,
                    kickOffPrompt = kickOffPrompt,
                    onClose = { finish() },
                    onToggleControls = playerSession::toggleControls,
                    onTogglePlayPause = playerSession::togglePlayPause,
                    onToggleMute = playerSession::toggleMute,
                    onToggleFullscreen = {
                        requestedOrientation = if (isLandscape) {
                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        } else {
                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        }
                    },
                    onEnterPip = { enterPip() },
                    onOpenBriefing = {
                        pState.game?.let { g ->
                            app.appViewModel.openBriefing(g)
                            finish()
                        }
                    },
                    onOpenStreamsSheet = playerSession::openStreamSheet,
                    onCloseStreamsSheet = playerSession::closeStreamSheet,
                    onPickStream = playerSession::playIndex,
                    onRetry = playerSession::retryCurrent,
                    onNextStream = playerSession::nextStream,
                    onConfirmPublic = playerSession::confirmPublicSource,
                    onOpenHandoff = ::openHandoff,
                    onTryAnyway = playerSession::tryAnyway,
                    onToggleFill = playerSession::toggleFillScreen,
                    onPickTrack = playerSession::selectTrack,
                    onDisableSubtitles = playerSession::disableSubtitles,
                    onToggleStats = {
                        val next = !pState.showStats
                        playerSession.toggleStats()
                        app.appViewModel.setPlayerShowStats(next)
                    },
                    onReportWrong = playerSession::reportWrongStream,
                    onSelectGame = { g ->
                        kickOffPrompt = null
                        playerSession.switchTo(g)
                    },
                    onToggleKeep = app.appViewModel::toggleKeepGame,
                    onSelectChannel = { card ->
                        app.appViewModel.recordWatchedTvChannel(card.channel, card.copies.firstOrNull()?.lang)
                        onGameOf(card)?.let { playerSession.switchTo(it) }
                    },
                    onDismissKickOff = { kickOffPrompt = null },
                    videoSlot = { mod ->
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    player = playerSession.exoPlayer
                                    useController = false
                                    keepScreenOn = true
                                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                    )
                                }
                            },
                            update = { pv ->
                                pv.resizeMode = if (pState.fillScreen) {
                                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                } else {
                                    AspectRatioFrameLayout.RESIZE_MODE_FIT
                                }
                            },
                            modifier = mod,
                        )
                    },
                )
            }
        }
    }

    private fun openHandoff(h: FreeHandoff) {
        val pkgIntent = h.pkg?.let { packageManager.getLaunchIntentForPackage(it) }
        val urlIntent = (h.deepLink ?: h.url)?.let { Intent(Intent.ACTION_VIEW, Uri.parse(it)) }
        runCatching { startActivity(pkgIntent ?: urlIntent ?: return) }
    }

    private fun enterPip() {
        runCatching {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            enterPictureInPictureMode(params)
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (session?.state?.value?.isPlaying == true) {
            enterPip()
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        inPipState.value = isInPictureInPictureMode
        if (!isInPictureInPictureMode) hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onDestroy() {
        session?.release()
        session = null
        super.onDestroy()
    }
}
