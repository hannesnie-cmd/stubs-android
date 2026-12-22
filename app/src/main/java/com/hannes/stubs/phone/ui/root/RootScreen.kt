package com.hannes.stubs.phone.ui.root

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.debug.DemoHooks
import com.hannes.stubs.phone.state.AppTab
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.hannes.stubs.phone.state.DeviceSheet
import com.hannes.stubs.phone.ui.devices.DeviceSheets
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material.icons.rounded.Tv
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.ui.briefing.BriefingScreen
import com.hannes.stubs.phone.ui.home.HomeScreen
import com.hannes.stubs.phone.ui.leagues.LeaguesScreen
import com.hannes.stubs.phone.ui.onboarding.OnboardingScreen
import com.hannes.stubs.phone.ui.player.PlayerActivity
import com.hannes.stubs.phone.ui.schedule.ScheduleScreen
import com.hannes.stubs.phone.ui.theme.Lightsaber
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RootScreen(viewModel: StubsAppViewModel) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.activePlayerGame) {
        val game = state.activePlayerGame ?: return@LaunchedEffect
        PlayerActivity.pendingGame = game
        context.startActivity(Intent(context, PlayerActivity::class.java))
        viewModel.clearActivePlayer()
    }

    BackHandler(enabled = state.activeBriefingGame != null || state.activeTab != AppTab.HOME) {
        when {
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
                        AppTab.HOME -> HomeScreen(state = state, viewModel = viewModel)
                        AppTab.SCHEDULE -> ScheduleScreen(state = state, viewModel = viewModel)
                        AppTab.LEAGUES -> LeaguesScreen(state = state, viewModel = viewModel)
                    }
                }

                // Floating Smoked Obsidian Bottom Dock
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
                BriefingScreen(
                    game = game,
                    briefing = state.briefingsByGameId[game.tvgId],
                    isLoading = state.loadingBriefingId == game.tvgId,
                    brand = state.brand,
                    heroArt = state.heroArt,
                    isReminded = game.tvgId in state.remindedIds,
                    onBack = viewModel::closeBriefing,
                    onWatch = { viewModel.launchPlayer(game) },
                    onToggleReminder = { viewModel.toggleReminder(game) },
                )
            }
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

        // Native Material3 #111111 Settings ModalBottomSheet
        if (state.showSettingsSheet) {
            SettingsBottomSheet(
                playlistUrl = state.playlistUrl,
                isFriendSession = state.isFriendSession,
                isDemoMode = state.isDemoMode,
                isSigningIn = state.isSigningIn,
                signInError = state.signInError,
                hideSpoilers = state.hideSpoilers,
                onDismiss = viewModel::closeSettings,
                onConnect = { link -> viewModel.signInWithLink(link) },
                onRefresh = {
                    viewModel.closeSettings()
                    viewModel.refreshAll()
                },
                onToggleSpoilers = viewModel::toggleSpoilers,
                onRelaunchOnboarding = viewModel::openOnboarding,
                settingsLink = state.settingsLink,
                updateUrl = state.updateUrl,
                updateName = state.updateName,
                onLoadDemo = if (DemoHooks.isAvailable) ({ viewModel.loadDemoMode() }) else null,
                onSignOut = viewModel::signOut,
                onDevice = if (state.isFriendSession && !state.isDemoMode) viewModel::openDeviceSheet else null,
            )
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
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, sub: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = StubsColors.Paper)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = StubsColors.Paper)
            Text(sub, fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
        }
    }
}

@Composable
private fun FloatingSmokedDock(
    activeTab: AppTab,
    brand: com.hannes.stubs.phone.core.BrandConfig,
    onSelect: (AppTab) -> Unit,
) {
    val items = listOf(
        Triple(AppTab.HOME, brand.phoneWord("home"), Icons.Rounded.Home),
        Triple(AppTab.SCHEDULE, brand.phoneWord("schedule"), Icons.Rounded.CalendarMonth),
        Triple(AppTab.LEAGUES, brand.phoneWord("leagues"), Icons.Rounded.EmojiEvents),
    )

    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(PhoneTokens.DOCK_HEIGHT.dp)
            .smokedSurface(shape = CircleShape, elevation = 16.dp)
            .padding(horizontal = 8.dp),
    ) {
        items.forEach { (tab, label, icon) ->
            DockItem(
                label = label,
                icon = icon,
                selected = tab == activeTab,
                onClick = { onSelect(tab) },
                modifier = Modifier.weight(1f),
            )
        }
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
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(PhoneTokens.DOCK_HEIGHT.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) StubsColors.Paper else StubsColors.NavInactive,
            modifier = Modifier.size(PhoneTokens.DOCK_ICON.dp),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontFamily = StubsFonts.Barlow,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = PhoneTokens.DOCK_LABEL.sp,
            color = if (selected) StubsColors.Paper else StubsColors.NavInactive,
            maxLines = 1,
        )
        Spacer(Modifier.height(4.dp))
        if (selected) {
            Lightsaber(
                width = 44.dp,
                height = PhoneTokens.DOCK_BEAM_HEIGHT.dp,
            )
        } else {
            Spacer(Modifier.height(PhoneTokens.DOCK_BEAM_HEIGHT.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsBottomSheet(
    playlistUrl: String,
    isFriendSession: Boolean,
    isDemoMode: Boolean,
    isSigningIn: Boolean,
    signInError: String?,
    hideSpoilers: Boolean,
    onDismiss: () -> Unit,
    onConnect: (String) -> Unit,
    onRefresh: () -> Unit,
    onToggleSpoilers: (Boolean) -> Unit,
    onRelaunchOnboarding: () -> Unit,
    settingsLink: String? = null,
    updateUrl: String? = null,
    updateName: String? = null,
    onLoadDemo: (() -> Unit)?,
    onSignOut: () -> Unit,
    onDevice: ((DeviceSheet) -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current
    var urlInput by remember(playlistUrl) { mutableStateOf(playlistUrl) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StubsColors.Panel,
        contentColor = StubsColors.Paper,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(StubsColors.Hairline),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text(
                text = "SETTINGS",
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Bold,
                fontSize = PhoneTokens.SHEET_TITLE.sp,
                letterSpacing = 1.sp,
                color = StubsColors.Paper,
            )
            val statusLabel = when {
                isDemoMode -> "Running with bundled Demo Data"
                isFriendSession -> "Signed in with your Stubs app link"
                playlistUrl.isNotBlank() -> "Connected to personal playlist"
                else -> null
            }
            statusLabel?.let { lbl ->
                Text(
                    text = lbl,
                    fontFamily = StubsFonts.Barlow,
                    fontSize = 13.sp,
                    color = if (isDemoMode) StubsColors.Red else StubsColors.GreenWin,
                )
            }
            Spacer(Modifier.height(16.dp))

            // Friend app link or playlist URL input
            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                label = { Text("Stubs link or 8-character code", fontFamily = StubsFonts.Barlow) },
                placeholder = { Text("https://…/app/#t=… or mygames.m3u", fontFamily = StubsFonts.Barlow) },
                singleLine = true,
                enabled = !isSigningIn,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.ContentPaste,
                        contentDescription = "Paste link",
                        tint = StubsColors.Paper,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(enabled = !isSigningIn) {
                                clipboard.getText()?.text?.trim()?.let { pasted ->
                                    if (pasted.isNotEmpty()) urlInput = pasted
                                }
                            },
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StubsColors.Paper,
                    unfocusedBorderColor = StubsColors.Hairline,
                    focusedTextColor = StubsColors.Paper,
                    unfocusedTextColor = StubsColors.Paper,
                    focusedLabelColor = StubsColors.Paper,
                    unfocusedLabelColor = StubsColors.Muted,
                    cursorColor = StubsColors.Red,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            if (!signInError.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = signInError,
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = StubsColors.Red,
                )
            }

            Spacer(Modifier.height(10.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(CircleShape)
                    .background(if (urlInput.isNotBlank() && !isSigningIn) StubsColors.Red else Color(0xFF2B2B2B))
                    .clickable(enabled = urlInput.isNotBlank() && !isSigningIn) { onConnect(urlInput) },
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(
                        color = StubsColors.Paper,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Text(
                        text = "Sign in with link",
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = StubsColors.Paper,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = StubsColors.Divider)
            Spacer(Modifier.height(12.dp))

            // Spoiler toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            ) {
                Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = StubsColors.Muted)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hide scores & results", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = StubsColors.Paper)
                    Text("No spoilers while catching up", fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
                }
                Switch(
                    checked = hideSpoilers,
                    onCheckedChange = onToggleSpoilers,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = StubsColors.Paper,
                        checkedTrackColor = StubsColors.Red,
                    ),
                )
            }

            // Refresh row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onRefresh)
                    .padding(vertical = 12.dp),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = StubsColors.Paper)
                Spacer(Modifier.width(12.dp))
                Text("Refresh schedule & tables", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = StubsColors.Paper)
            }

            if (updateUrl != null) {
                val ctx = LocalContext.current
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF221214))
                        .clickable { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(updateUrl))) } }
                        .padding(14.dp),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = StubsColors.Red)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Update available", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StubsColors.Paper)
                        Text("Version ${updateName.orEmpty()}. Tap to download, then open the file to install.", fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
                    }
                }
            }

            if (onDevice != null) {
                SettingsRow(Icons.Rounded.Groups, "Change teams", "Your sports and teams, the same as when you joined") { onDevice(DeviceSheet.TEAMS) }
                SettingsRow(Icons.Rounded.Tv, "Connect a TV", "Type the six-character code your TV shows") { onDevice(DeviceSheet.CONNECT_TV) }
                SettingsRow(Icons.Rounded.QrCode, "Sign in another device", "A one-time code, for 10 minutes") { onDevice(DeviceSheet.PASS) }
            }

            if (settingsLink != null) {
                val ctx = LocalContext.current
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(settingsLink))) }
                        }
                        .padding(vertical = 12.dp),
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = StubsColors.Paper)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Add a watch source", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = StubsColors.Paper)
                        Text("Opens your private Stubs settings page", fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
            ) {
                // A signed-in friend has an account already; the wizard would make a second one.
                if (!isFriendSession) Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .smokedSurface(shape = CircleShape, elevation = 4.dp)
                        .clickable(onClick = onRelaunchOnboarding),
                ) {
                    Text("Setup wizard", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = StubsColors.Paper)
                }
                if (onLoadDemo != null && !isDemoMode) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .smokedSurface(shape = CircleShape, elevation = 4.dp)
                            .clickable(onClick = onLoadDemo),
                    ) {
                        Text("Load Demo", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = StubsColors.Paper)
                    }
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF221214))
                            .clickable(onClick = onSignOut),
                    ) {
                        Text("Sign out", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = StubsColors.Red)
                    }
                }
            }
        }
    }
}
