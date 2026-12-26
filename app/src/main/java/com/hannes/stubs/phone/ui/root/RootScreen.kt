package com.hannes.stubs.phone.ui.root

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.debug.DemoHooks
import com.hannes.stubs.phone.state.AppTab
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.ui.briefing.BriefingScreen
import com.hannes.stubs.phone.ui.devices.DeviceSheets
import com.hannes.stubs.phone.ui.home.HomeScreen
import com.hannes.stubs.phone.ui.leagues.LeaguesScreen
import com.hannes.stubs.phone.ui.onboarding.OnboardingScreen
import com.hannes.stubs.phone.ui.player.AlwaysOnPlayerActivity
import com.hannes.stubs.phone.ui.player.PlayerActivity
import com.hannes.stubs.phone.ui.schedule.ScheduleScreen
import com.hannes.stubs.phone.ui.settings.SettingsHostScreen
import com.hannes.stubs.phone.ui.theme.GameMenuSheet
import com.hannes.stubs.phone.ui.theme.SlidingLightsaber
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import com.hannes.stubs.phone.ui.theme.stubsPressScale

@Composable
fun RootScreen(
    viewModel: StubsAppViewModel,
    initialHeroPage: Int = 0,
    initialCutoutVariant: Int = 0,
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.activePlayerGame) {
        val game = state.activePlayerGame ?: return@LaunchedEffect
        PlayerActivity.pendingGame = game
        context.startActivity(Intent(context, PlayerActivity::class.java))
        viewModel.clearActivePlayer()
    }

    LaunchedEffect(state.activeAlwaysOnCard) {
        val card = state.activeAlwaysOnCard ?: return@LaunchedEffect
        AlwaysOnPlayerActivity.pendingCard = card
        context.startActivity(Intent(context, AlwaysOnPlayerActivity::class.java))
        viewModel.clearActiveAlwaysOn()
    }

    BackHandler(enabled = state.showSettingsSheet || state.activeBriefingGame != null || state.activeTab != AppTab.HOME) {
        when {
            state.showSettingsSheet -> viewModel.closeSettings()
            state.activeBriefingGame != null -> viewModel.closeBriefing()
            state.activeTab != AppTab.HOME -> viewModel.selectTab(AppTab.HOME)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StubsColors.Bg),
    ) {
        when {
            state.showOnboarding -> {
                OnboardingScreen(
                    isSigningIn = state.isSigningIn,
                    signInError = state.signInError,
                    onSignInWithLink = { link -> viewModel.signInWithLink(link) },
                    onClearSignInError = viewModel::clearSignInError,
                    onFinish = { draft -> viewModel.completeOnboarding(draft) },
                    joinGateway = viewModel.joinGateway,
                    onJoined = viewModel::onJoined,
                    initialInvite = state.pendingInvite,
                    onDemoBypass = if (DemoHooks.isAvailable) ({ viewModel.loadDemoMode() }) else null,
                )
            }
            else -> {
                Crossfade(
                    targetState = state.activeTab,
                    label = "root_tabs",
                    modifier = Modifier.fillMaxSize(),
                ) { tab ->
                    when (tab) {
                        AppTab.HOME -> HomeScreen(
                            state = state,
                            viewModel = viewModel,
                            initialHeroPage = initialHeroPage,
                            initialCutoutVariant = initialCutoutVariant,
                        )
                        AppTab.SCHEDULE -> ScheduleScreen(state = state, viewModel = viewModel)
                        AppTab.LEAGUES -> LeaguesScreen(state = state, viewModel = viewModel)
                    }
                }

                // Bottom fade so scrolled cards glide gracefully under the floating dock (matches iOS RootView)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height((PhoneTokens.DOCK_HEIGHT + PhoneTokens.DOCK_BOTTOM + 60).dp)
                        .background(
                            Brush.verticalGradient(
                                0f to StubsColors.Bg.copy(alpha = 0f),
                                0.62f to StubsColors.Bg.copy(alpha = 0.92f),
                                1f to StubsColors.Bg,
                            )
                        )
                )

                // Floating Smoked Obsidian Bottom Dock with sliding red Lightsaber
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(
                            horizontal = PhoneTokens.DOCK_INSET.dp,
                            vertical = PhoneTokens.DOCK_BOTTOM.dp,
                        ),
                ) {
                    FloatingSmokedDock(
                        activeTab = state.activeTab,
                        brand = state.brand,
                        onSelect = viewModel::selectTab,
                    )
                }
            }
        }

        // Fullscreen Matchday Briefing overlay
        AnimatedVisibility(
            visible = state.activeBriefingGame != null,
            enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut(),
        ) {
            val game = state.activeBriefingGame
            if (game != null) {
                val tableSlug = game.competitionKey?.let { key ->
                    when (key) {
                        "bl1" -> "ger.1"
                        "epl" -> "eng.1"
                        "ere" -> "ned.1"
                        "laliga" -> "esp.1"
                        "sa" -> "ita.1"
                        "nfl" -> "nfl"
                        else -> key
                    }
                }
                BriefingScreen(
                    game = game,
                    briefing = state.briefingsByGameId[game.tvgId],
                    isLoading = state.loadingBriefingId == game.tvgId,
                    brand = state.brand,
                    heroArt = state.heroArt,
                    isReminded = game.tvgId in state.remindedIds,
                    fullTable = tableSlug?.let { state.tablesBySlug[it] },
                    onRequestFullTable = { tableSlug?.let(viewModel::ensureTableLoaded) },
                    onToggleKeep = { viewModel.toggleKeepGame(game.tvgId) },
                    onLongPressKeep = { viewModel.openGameMenu(game) },
                    onBack = viewModel::closeBriefing,
                    onWatch = { viewModel.launchPlayer(game) },
                    onToggleReminder = { viewModel.toggleReminder(game) },
                )
            }
        }

        // Fullscreen Multi-Page Smoked Obsidian Settings Suite
        AnimatedVisibility(
            visible = state.showSettingsSheet,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
        ) {
            SettingsHostScreen(
                state = state,
                viewModel = viewModel,
                onClose = viewModel::closeSettings,
            )
        }

        // Long-press GameMenu sheet
        state.gameMenuTarget?.let { target ->
            GameMenuSheet(
                game = target,
                brand = state.brand,
                isReminded = target.tvgId in state.remindedIds,
                isLineupPinged = target.tvgId in state.reminderChoices.lineupGames,
                isLiveCountdownActive = state.liveCountdownGameId == target.tvgId,
                onDismiss = viewModel::closeGameMenu,
                onToggleKeep = { viewModel.toggleKeepGame(target.tvgId) },
                onToggleReminder = { viewModel.toggleReminder(target) },
                onToggleLineupPing = { viewModel.toggleLineupPing(target) },
                onToggleLiveCountdown = { viewModel.toggleLiveCountdown(target) },
                onOpenBriefing = { viewModel.openBriefing(target) },
                onWatch = { viewModel.launchPlayer(target) },
            )
        }

        // Toast notification pill above the dock
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { 24 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { 24 }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = (PhoneTokens.DOCK_HEIGHT + 24).dp),
        ) {
            state.toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .smokedSurface(shape = CircleShape, elevation = 14.dp)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = msg,
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = StubsColors.Paper,
                    )
                }
            }
        }

        DeviceSheets(state = state, viewModel = viewModel)

        // Launch Splash overlay
        SplashOverlay(
            visible = state.showSplash,
            tagline = state.brand.splashTagline,
            onFinished = viewModel::dismissSplash,
        )
    }
}

@Composable
private fun FloatingSmokedDock(
    activeTab: AppTab,
    brand: com.hannes.stubs.phone.core.BrandConfig,
    onSelect: (AppTab) -> Unit,
) {
    val items = listOf(
        Triple(AppTab.HOME, brand.phoneWord("home"), Icons.Rounded.Home to Icons.Outlined.Home),
        Triple(AppTab.SCHEDULE, brand.phoneWord("schedule"), Icons.Rounded.CalendarMonth to Icons.Rounded.CalendarMonth),
        Triple(AppTab.LEAGUES, brand.phoneWord("leagues"), Icons.Rounded.EmojiEvents to Icons.Outlined.EmojiEvents),
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(PhoneTokens.DOCK_HEIGHT.dp),
    ) {
        val innerW = maxWidth - 16.dp
        val slotW = innerW / items.size
        val beamW = PhoneTokens.DOCK_BEAM_WIDTH.dp
        val activeIndex = items.indexOfFirst { it.first == activeTab }.coerceAtLeast(0)
        val centerX = 8.dp + slotW * (activeIndex + 0.5f)
        val beamX = centerX - beamW / 2

        // Rich volumetric red under-glass mist bent by the smoked glass capsule
        Box(
            modifier = Modifier
                .width(beamW * 2.8f)
                .height(48.dp)
                .offset(x = centerX - beamW * 1.4f)
                .align(Alignment.BottomStart)
                .background(
                    Brush.radialGradient(
                        0.0f to StubsColors.Red.copy(alpha = 0.46f),
                        0.45f to StubsColors.Red.copy(alpha = 0.18f),
                        1.0f to Color.Transparent,
                    )
                )
        )

        // Smoked Obsidian floating glass capsule (1:1 iOS DarkGlass)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .smokedSurface(
                    shape = CircleShape,
                    fill = Color(0xBD0B0B0D),
                    elevation = 20.dp,
                )
                .padding(horizontal = 8.dp),
        ) {
            // Inner rising red reflection clipped cleanly inside the glass lens
            Box(
                modifier = Modifier
                    .width(beamW * 2.4f)
                    .height(42.dp)
                    .offset(x = centerX - 8.dp - beamW * 1.2f)
                    .align(Alignment.BottomStart)
                    .background(
                        Brush.radialGradient(
                            0.0f to StubsColors.Red.copy(alpha = 0.30f),
                            0.55f to StubsColors.Red.copy(alpha = 0.08f),
                            1.0f to Color.Transparent,
                        )
                    )
            )
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize(),
            ) {
                items.forEach { (tab, label, icons) ->
                    val on = tab == activeTab
                    DockItem(
                        label = label,
                        icon = if (on) icons.first else icons.second,
                        selected = on,
                        onClick = { onSelect(tab) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Gliding luminous red lightsaber beam on the bottom rim
        SlidingLightsaber(
            offsetX = beamX,
            width = beamW,
            height = PhoneTokens.DOCK_BEAM_HEIGHT.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 4.dp),
        )
    }
}

@Composable
private fun DockItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint by animateColorAsState(
        targetValue = if (selected) StubsColors.Paper else StubsColors.NavInactive,
        label = "dock_tint",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(PhoneTokens.DOCK_HEIGHT.dp)
            .clip(CircleShape)
            .stubsPressScale(pressedScale = 0.92f, onClick = onClick)
            .padding(bottom = 4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(PhoneTokens.DOCK_ICON.dp),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            fontFamily = StubsFonts.Barlow,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = PhoneTokens.DOCK_LABEL.sp,
            color = tint,
            maxLines = 1,
        )
    }
}
