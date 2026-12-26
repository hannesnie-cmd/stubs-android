package com.hannes.stubs.phone

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.hannes.stubs.phone.core.AlwaysWords
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.BriefLineups
import com.hannes.stubs.phone.core.BriefTeam
import com.hannes.stubs.phone.core.Briefing
import com.hannes.stubs.phone.core.BriefingAct
import com.hannes.stubs.phone.core.Channel
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.MyTeams
import com.hannes.stubs.phone.core.OnInterest
import com.hannes.stubs.phone.core.PlayerLists
import com.hannes.stubs.phone.core.Squad
import com.hannes.stubs.phone.core.SquadPlayer
import com.hannes.stubs.phone.core.StubsClient
import com.hannes.stubs.phone.core.StubsStore
import com.hannes.stubs.phone.core.XiChanges
import com.hannes.stubs.phone.core.parseLineUp
import com.hannes.stubs.phone.debug.DemoHooks
import com.hannes.stubs.phone.state.AppTab
import com.hannes.stubs.phone.state.PlaybackPhase
import com.hannes.stubs.phone.state.PlayerUiState
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.state.StubsUiState
import com.hannes.stubs.phone.ui.briefing.BriefingScreen
import com.hannes.stubs.phone.ui.player.PlayerScreenContent
import com.hannes.stubs.phone.ui.root.RootScreen
import com.hannes.stubs.phone.ui.settings.SettingsHostScreen
import com.hannes.stubs.phone.ui.settings.SettingsRoute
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

/**
 * Full visual screenshot suite for every Android parity screen.
 * Disables Compose auto-advance so infinite Ken Burns transitions render cleanly without timing out.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
class ParityScreenshotsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun saveScreenshot(name: String) {
        composeRule.mainClock.advanceTimeBy(350)
        composeRule.waitForIdle()
        val dir = File("build/outputs/beta-screenshots").apply { mkdirs() }
        var bitmap: Bitmap? = null
        composeRule.runOnUiThread {
            val view = composeRule.activity.window.decorView.rootView
            val bmp = Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bmp))
            bitmap = bmp
        }
        FileOutputStream(File(dir, "$name.png")).use { out ->
            requireNotNull(bitmap).compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    private fun makeDemoVm(): Pair<StubsAppViewModel, StubsUiState> {
        val ctx = composeRule.activity
        val vm = StubsAppViewModel(ctx, StubsStore(ctx), StubsClient(OkHttpClient()))
        vm.loadDemoMode()
        return vm to vm.state.value
    }

    @Test
    fun renderHomeComingUpAndOnNow() {
        composeRule.mainClock.autoAdvance = false
        val (vm, _) = makeDemoVm()
        composeRule.setContent {
            StubsTheme {
                RootScreen(viewModel = vm)
            }
        }
        saveScreenshot("10_home_coming_up")

        runCatching {
            composeRule.onNodeWithText("ON NOW").performClick()
            saveScreenshot("11_home_on_now")
        }
    }

    @Test
    fun renderHomeHeroAjaxBrandt() {
        composeRule.mainClock.autoAdvance = false
        val (vm, _) = makeDemoVm()
        composeRule.setContent {
            StubsTheme {
                RootScreen(viewModel = vm, initialHeroPage = 1)
            }
        }
        saveScreenshot("10b_home_hero_ajax_brandt")
    }

    @Test
    fun renderHomeHeroPatriotsMaye() {
        composeRule.mainClock.autoAdvance = false
        val (vm, _) = makeDemoVm()
        composeRule.setContent {
            StubsTheme {
                RootScreen(viewModel = vm, initialHeroPage = 2)
            }
        }
        saveScreenshot("10c_home_hero_nfl_maye")
    }

    @Test
    fun renderHomeHeroBayernOlise() {
        composeRule.mainClock.autoAdvance = false
        val (vm, _) = makeDemoVm()
        composeRule.setContent {
            StubsTheme {
                RootScreen(viewModel = vm, initialHeroPage = 0, initialCutoutVariant = 1)
            }
        }
        saveScreenshot("10d_home_hero_bayern_olise")
    }

    @Test
    fun renderSchedule() {
        composeRule.mainClock.autoAdvance = false
        val (vm, _) = makeDemoVm()
        vm.selectTab(AppTab.SCHEDULE)
        composeRule.setContent {
            StubsTheme {
                RootScreen(viewModel = vm)
            }
        }
        saveScreenshot("12_schedule")
    }

    @Test
    fun renderLeaguesFixturesTableAndBreak() {
        composeRule.mainClock.autoAdvance = false
        val (vm, _) = makeDemoVm()
        vm.selectTab(AppTab.LEAGUES)
        composeRule.setContent {
            StubsTheme {
                RootScreen(viewModel = vm)
            }
        }
        saveScreenshot("13_leagues_fixtures")

        composeRule.onNodeWithText("Table").performClick()
        saveScreenshot("14_leagues_table")

        composeRule.onNodeWithText("Fixtures").performClick()
        composeRule.onNodeWithText("Serie A").performClick()
        saveScreenshot("15_leagues_break")
    }

    @Test
    fun renderBriefingWhyAndLineups() {
        composeRule.mainClock.autoAdvance = false
        val (_, st) = makeDemoVm()
        val game = st.games.first()
        val baseBriefing = st.briefingsByGameId[game.tvgId]
        val homeXi = Squad(
            team = "132",
            formation = "4-2-3-1",
            starters = listOf(
                SquadPlayer(1, "Manuel Neuer", "GK", 1, true),
                SquadPlayer(27, "Konrad Laimer", "RB", 2, false),
                SquadPlayer(2, "Dayot Upamecano", "CB", 5, false),
                SquadPlayer(3, "Kim Min-jae", "CB", 6, false),
                SquadPlayer(19, "Alphonso Davies", "LB", 3, false),
                SquadPlayer(6, "Joshua Kimmich", "CDM", 4, false),
                SquadPlayer(45, "Aleksandar Pavlovic", "CDM", 8, false),
                SquadPlayer(17, "Michael Olise", "RW", 7, false),
                SquadPlayer(42, "Jamal Musiala", "CAM", 10, false),
                SquadPlayer(7, "Serge Gnabry", "LW", 11, false),
                SquadPlayer(9, "Harry Kane", "ST", 9, false),
            ),
            bench = listOf(SquadPlayer(25, "Thomas Müller", "FW", null, false), SquadPlayer(10, "Leroy Sané", "FW", null, false)),
        )
        val briefing = baseBriefing?.copy(
            home = BriefTeam("132", "Bayern Munich", "FCB", 0xFFDC052D),
            away = BriefTeam("124", "Borussia Dortmund", "BVB", 0xFFFDE100),
            lineups = BriefLineups(
                home = homeXi,
                away = null,
                homeChanges = XiChanges(ins = listOf("Michael Olise"), outs = listOf("Leroy Sané")),
            ),
        )
        composeRule.setContent {
            StubsTheme {
                BriefingScreen(
                    game = game,
                    briefing = briefing,
                    isLoading = false,
                    brand = st.brand,
                    heroArt = st.heroArt,
                    isReminded = false,
                    onToggleKeep = {},
                    onBack = {},
                    onWatch = {},
                    onToggleReminder = {},
                )
            }
        }
        saveScreenshot("16_briefing_why")

        composeRule.onNodeWithText(BriefingAct.WHO.title).performClick()
        saveScreenshot("17_briefing_lineups")
    }

    @Test
    fun renderPlayerUpright() {
        composeRule.mainClock.autoAdvance = false
        val (_, st) = makeDemoVm()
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
                    isLandscape = false,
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
        saveScreenshot("18_player_upright")
    }

    @Test
    fun renderSettingsSuite() {
        composeRule.mainClock.autoAdvance = false
        val (vm, st) = makeDemoVm()
        composeRule.setContent {
            StubsTheme {
                SettingsHostScreen(state = st, viewModel = vm, initialRoute = SettingsRoute.HOME, onClose = {})
            }
        }
        saveScreenshot("20_settings_home")

        composeRule.onNodeWithText("Notifications").performClick()
        saveScreenshot("21_settings_notices")
    }

    @Test
    fun renderSettingsInterests() {
        composeRule.mainClock.autoAdvance = false
        val (vm, st) = makeDemoVm()
        composeRule.setContent {
            StubsTheme {
                SettingsHostScreen(state = st, viewModel = vm, initialRoute = SettingsRoute.INTERESTS, onClose = {})
            }
        }
        saveScreenshot("22_settings_interests")
    }
}
