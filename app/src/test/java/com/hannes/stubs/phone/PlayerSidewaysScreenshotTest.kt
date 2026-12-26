package com.hannes.stubs.phone

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.hannes.stubs.phone.core.PlayerLists
import com.hannes.stubs.phone.core.StubsClient
import com.hannes.stubs.phone.core.StubsStore
import com.hannes.stubs.phone.state.PlaybackPhase
import com.hannes.stubs.phone.state.PlayerUiState
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.ui.player.PlayerScreenContent
import com.hannes.stubs.phone.ui.theme.StubsTheme
import okhttp3.OkHttpClient
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w844dp-h390dp-land-xxhdpi")
class PlayerSidewaysScreenshotTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun renderPlayerSidewaysBesideStreams() {
        composeRule.mainClock.autoAdvance = false
        val ctx = composeRule.activity
        val vm = StubsAppViewModel(ctx, StubsStore(ctx), StubsClient(OkHttpClient()))
        vm.loadDemoMode()
        val st = vm.state.value
        val game = st.games.first()
        val pState = PlayerUiState(
            game = game,
            gameTitle = game.title,
            competition = game.competitionShort.orEmpty(),
            options = game.copies,
            currentIndex = 0,
            phase = PlaybackPhase.PLAYING,
            isPlaying = true,
            hasPicture = true,
            showControls = true,
        )
        val lists = PlayerLists.build(
            games = st.games,
            current = game.tvgId,
            windowIds = emptySet(),
            channels = emptyList(),
            now = Instant.now(),
        )
        composeRule.setContent {
            StubsTheme {
                PlayerScreenContent(
                    state = pState,
                    lists = lists,
                    brand = st.brand,
                    heroArt = st.heroArt,
                    isLandscape = true,
                    isInPip = false,
                    kickOffPrompt = null,
                    onClose = {},
                    onToggleControls = {},
                    onTogglePlayPause = {},
                    onToggleMute = {},
                    onToggleFullscreen = {},
                    onEnterPip = {},
                    onOpenBriefing = {},
                    onOpenStreamsSheet = {},
                    onCloseStreamsSheet = {},
                    onPickStream = {},
                    onRetry = {},
                    onNextStream = {},
                    onConfirmPublic = {},
                    onOpenHandoff = {},
                    onTryAnyway = {},
                    onToggleFill = {},
                    onPickTrack = {},
                    onDisableSubtitles = {},
                    onToggleStats = {},
                    onReportWrong = {},
                    onSelectGame = {},
                    onToggleKeep = {},
                    onSelectChannel = {},
                    onDismissKickOff = {},
                    videoSlot = { mod -> Box(mod.background(Color(0xFF141820))) },
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(350)
        composeRule.waitForIdle()
        runCatching {
            composeRule.onNodeWithContentDescription("Streams").performClick()
            composeRule.mainClock.advanceTimeBy(350)
            composeRule.waitForIdle()
        }
        val dir = File("build/outputs/beta-screenshots").apply { mkdirs() }
        var bitmap: Bitmap? = null
        composeRule.runOnUiThread {
            val view = composeRule.activity.window.decorView.rootView
            val bmp = Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bmp))
            bitmap = bmp
        }
        FileOutputStream(File(dir, "19_player_sideways.png")).use { out ->
            requireNotNull(bitmap).compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }
}
