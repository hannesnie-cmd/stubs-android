package com.hannes.stubs.phone.ui.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.hannes.stubs.phone.ui.theme.slant
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.AlwaysWords
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.DeviceApi
import com.hannes.stubs.phone.core.MyTeams
import com.hannes.stubs.phone.core.NoticeKind
import com.hannes.stubs.phone.core.OnInterest
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.ReminderChoices
import com.hannes.stubs.phone.debug.DemoHooks
import com.hannes.stubs.phone.state.DeviceSheet
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.state.StubsUiState
import com.hannes.stubs.phone.ui.theme.Atmosphere
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.DirectionalSwapContent
import com.hannes.stubs.phone.ui.theme.GlassCircleButton
import com.hannes.stubs.phone.ui.theme.GlassPill
import com.hannes.stubs.phone.ui.theme.PaperPill
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import com.hannes.stubs.phone.ui.theme.stubsPressScale
import kotlinx.coroutines.launch

enum class SettingsRoute { HOME, NOTICES, INTERESTS, STORIES }

/**
 * Full-screen Smoked Obsidian multi-page Settings suite (port of iOS `SettingsView.swift`,
 * `SettingsNotices.swift`, `SettingsInterests.swift`, and `SettingsStoriesView`).
 */
@Composable
fun SettingsHostScreen(
    state: StubsUiState,
    viewModel: StubsAppViewModel,
    initialRoute: SettingsRoute = SettingsRoute.HOME,
    onClose: () -> Unit,
) {
    var route by remember { mutableStateOf(initialRoute) }
    var lastOrdinal by remember { mutableStateOf(initialRoute.ordinal) }

    BackHandler {
        if (route != SettingsRoute.HOME) {
            lastOrdinal = route.ordinal
            route = SettingsRoute.HOME
        } else {
            onClose()
        }
    }

    fun go(next: SettingsRoute) {
        lastOrdinal = route.ordinal
        route = next
    }

    DirectionalSwapContent(
        targetState = route,
        direction = if (route.ordinal >= lastOrdinal) 1 else -1,
        label = "settings_route",
        modifier = Modifier.fillMaxSize().background(StubsColors.Bg),
    ) { current ->
        when (current) {
            SettingsRoute.HOME -> SettingsHomePage(
                state = state,
                viewModel = viewModel,
                onNavigate = ::go,
                onClose = onClose,
            )
            SettingsRoute.NOTICES -> SettingsNoticesPage(
                state = state,
                onUpdateChoices = viewModel::updateReminderChoices,
                onBack = { go(SettingsRoute.HOME) },
            )
            SettingsRoute.INTERESTS -> SettingsInterestsPage(
                state = state,
                onRefresh = viewModel::refreshInterests,
                onSetInterest = viewModel::setInterest,
                onBack = { go(SettingsRoute.HOME) },
            )
            SettingsRoute.STORIES -> SettingsStoriesPage(
                state = state,
                viewModel = viewModel,
                onBack = { go(SettingsRoute.HOME) },
            )
        }
    }
}

@Composable
private fun SettingsPageScaffold(
    title: String,
    isRoot: Boolean,
    onBackOrClose: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().background(StubsColors.Bg)) {
        Image(
            painter = painterResource(id = R.drawable.onb_hero_floodlights),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(300.dp).alpha(0.50f),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(
                    Brush.verticalGradient(
                        0f to StubsColors.Bg.copy(alpha = 0.28f),
                        0.62f to StubsColors.Bg.copy(alpha = 0.80f),
                        1f to StubsColors.Bg,
                    )
                )
        )
        Atmosphere(opacity = 0.16f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                GlassCircleButton(
                    icon = if (isRoot) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (isRoot) "Close" else "Back",
                    onClick = onBackOrClose,
                )
                Slashes(count = 3, height = 12.dp)
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = title.uppercase(),
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Black,
                fontSize = 50.sp,
                lineHeight = 46.sp,
                color = StubsColors.Paper,
                modifier = Modifier.padding(start = 6.dp).slant(),
            )

            Spacer(Modifier.height(16.dp))
            content()
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SettingsHomePage(
    state: StubsUiState,
    viewModel: StubsAppViewModel,
    onNavigate: (SettingsRoute) -> Unit,
    onClose: () -> Unit,
) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var urlInput by remember(state.playlistUrl) { mutableStateOf(state.playlistUrl) }
    val brand = state.brand

    SettingsPageScaffold(title = brand.phoneWord("settings"), isRoot = true, onBackOrClose = onClose) {
        val statusLabel = when {
            state.isDemoMode -> "Running with bundled Demo Data"
            state.isFriendSession -> "Signed in with your Stubs link"
            state.playlistUrl.isNotBlank() -> "Connected to personal playlist"
            else -> null
        }
        statusLabel?.let {
            Text(
                text = it,
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = if (state.isDemoMode) StubsColors.Red else StubsColors.GreenWin,
            )
            Spacer(Modifier.height(14.dp))
        }

        // Update available banner
        state.updateUrl?.let { apkUrl ->
            SettingsGroup {
                SettingsRowItem(
                    icon = Icons.Rounded.Refresh,
                    title = "Update available",
                    subtitle = "Version ${state.updateName.orEmpty()} · Tap to download",
                    iconTint = StubsColors.Red,
                    onClick = { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl))) } },
                )
            }
            Spacer(Modifier.height(14.dp))
        }

        // iOS Signature Hero Card 1: Teams and leagues (overlapping club crests)
        val crestBadges = remember(state.games) {
            buildList {
                state.games.forEach { g ->
                    g.homeCrest?.let { add(it to (g.homeAbbr ?: g.home?.name?.take(3).orEmpty())) }
                    g.awayCrest?.let { add(it to (g.awayAbbr ?: g.away?.name?.take(3).orEmpty())) }
                }
            }.distinctBy { it.first }
        }
        val leagueCount = state.leagues?.rows?.size ?: 0
        val teamCount = crestBadges.size.coerceAtLeast(state.games.size)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .smokedSurface(shape = RoundedCornerShape(24.dp), elevation = 10.dp)
                .clickable {
                    if (state.isFriendSession && !state.isDemoMode) {
                        viewModel.openDeviceSheet(DeviceSheet.TEAMS)
                    }
                }
                .padding(18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val shown = crestBadges.take(5)
                    shown.forEachIndexed { idx, (url, abbr) ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset(x = (-8 * idx).dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1A1A1E))
                                .border(1.5.dp, Color(0xFF0A0A0C), CircleShape)
                                .padding(4.dp),
                        ) {
                            Crest(url = url, abbr = abbr, size = 26.dp)
                        }
                    }
                    if (crestBadges.size > 5) {
                        Text(
                            text = "+${crestBadges.size - 5}",
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = StubsColors.Muted,
                            modifier = Modifier.offset(x = (-8 * shown.size + 12).dp),
                        )
                    }
                }
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = StubsColors.Muted,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = brand.phoneWord("set_teams").ifBlank { "Teams and leagues" },
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = StubsColors.Paper,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "$teamCount teams · $leagueCount leagues",
                fontFamily = StubsFonts.Barlow,
                fontSize = 13.sp,
                color = StubsColors.Muted,
            )
        }

        Spacer(Modifier.height(12.dp))

        // iOS Signature Hero Card 2: Notifications (dual red squircle badges)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .smokedSurface(shape = RoundedCornerShape(24.dp), elevation = 10.dp)
                .clickable { onNavigate(SettingsRoute.NOTICES) }
                .padding(18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StubsColors.Red),
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StubsColors.Red),
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = StubsColors.Muted,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = brand.phoneWord("set_notices").ifBlank { "Notifications" },
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = StubsColors.Paper,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${state.reminderChoices.leadMinutes} min before kick-off",
                fontFamily = StubsFonts.Barlow,
                fontSize = 13.sp,
                color = StubsColors.Muted,
            )
        }

        Spacer(Modifier.height(16.dp))

        // Your Stubs group
        SettingsSectionHeader("YOUR STUBS")
        SettingsGroup {
            SettingsSwitchRow(
                icon = Icons.Rounded.VisibilityOff,
                title = brand.phoneWord("spoilers_hide"),
                subtitle = brand.phoneWord("spoilers_hint"),
                checked = state.hideSpoilers,
                onCheckedChange = viewModel::toggleSpoilers,
            )
            if (state.isFriendSession && !state.isDemoMode) {
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.AutoAwesome,
                    title = brand.phoneWord("stories_title"),
                    subtitle = "Pre-match lines with your own Gemini key",
                    onClick = { onNavigate(SettingsRoute.STORIES) },
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // On now group
        SettingsSectionHeader(brand.alwaysWord("heading").uppercase().ifBlank { "ON NOW" })
        SettingsGroup {
            SettingsSwitchRow(
                icon = Icons.Rounded.LiveTv,
                title = brand.alwaysWord("heading").ifBlank { "On now" },
                subtitle = brand.alwaysWord("set_help"),
                checked = state.alwaysOnEnabled,
                onCheckedChange = viewModel::toggleAlwaysOn,
            )
            if (state.alwaysOnEnabled) {
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.Tune,
                    title = brand.alwaysWord("interests"),
                    subtitle = "Pick what shows up first",
                    onClick = { onNavigate(SettingsRoute.INTERESTS) },
                )
            }
        }

        if (state.isFriendSession && !state.isDemoMode) {
            Spacer(Modifier.height(16.dp))
            SettingsSectionHeader(brand.phoneWord("set_devices").uppercase())
            SettingsGroup {
                SettingsRowItem(
                    icon = Icons.Rounded.Tv,
                    title = brand.phoneWord("connect_tv"),
                    subtitle = brand.phoneWord("connect_tv_help"),
                    onClick = { viewModel.openDeviceSheet(DeviceSheet.CONNECT_TV) },
                )
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.QrCode,
                    title = brand.phoneWord("sign_in_device"),
                    subtitle = "One-time code, valid for 10 minutes",
                    onClick = { viewModel.openDeviceSheet(DeviceSheet.PASS) },
                )
                state.settingsLink?.let { link ->
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                        title = "Add a watch source",
                        subtitle = "Opens your private Stubs settings page",
                        onClick = { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) } },
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Link / sign-in card
        SettingsSectionHeader("CONNECTION")
        SettingsGroup {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text(brand.phoneWord("sign_in_hint"), fontFamily = StubsFonts.Barlow) },
                    singleLine = true,
                    enabled = !state.isSigningIn,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ContentPaste,
                            contentDescription = "Paste",
                            tint = StubsColors.Paper,
                            modifier = Modifier.size(18.dp).clickable(enabled = !state.isSigningIn) {
                                clipboard.getText()?.text?.trim()?.takeIf { it.isNotEmpty() }?.let { urlInput = it }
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
                state.signInError?.let { err ->
                    Text(err, fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Red)
                }
                if (state.isSigningIn) {
                    CircularProgressIndicator(color = StubsColors.Red, modifier = Modifier.size(22.dp).align(Alignment.CenterHorizontally))
                } else {
                    PaperPill(
                        text = brand.phoneWord("connect"),
                        height = 40.dp,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { if (urlInput.isNotBlank()) viewModel.signInWithLink(urlInput) },
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // App actions
        SettingsGroup {
            SettingsRowItem(
                icon = Icons.Rounded.Refresh,
                title = "Refresh schedule & tables",
                onClick = {
                    onClose()
                    viewModel.refreshAll()
                },
            )
            SettingsDivider()
            SettingsRowItem(
                icon = Icons.Rounded.Replay,
                title = "Replay launch splash",
                onClick = viewModel::replaySplash,
            )
            if (DemoHooks.isAvailable && !state.isDemoMode) {
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.LiveTv,
                    title = "Load demo mode",
                    onClick = { viewModel.loadDemoMode() },
                )
            }
            if (!state.isFriendSession) {
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.Tune,
                    title = "Setup wizard",
                    onClick = viewModel::openOnboarding,
                )
            }
            SettingsDivider()
            SettingsRowItem(
                icon = Icons.AutoMirrored.Rounded.Logout,
                title = brand.phoneWord("sign_out"),
                iconTint = StubsColors.Red,
                titleColor = StubsColors.Red,
                showChevron = false,
                onClick = viewModel::signOut,
            )
        }
    }
}

@Composable
fun SettingsNoticesPage(
    state: StubsUiState,
    onUpdateChoices: (ReminderChoices) -> Unit,
    onBack: () -> Unit,
) {
    val brand = state.brand
    val c = state.reminderChoices
    val myTeams = remember(state.games) { MyTeams.derive(state.games) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
        }
    }

    SettingsPageScaffold(title = brand.phoneWord("set_notices"), isRoot = false, onBackOrClose = onBack) {
        SettingsSectionHeader(brand.phoneWord("set_lead").uppercase())
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .smokedSurface(shape = CircleShape, elevation = 6.dp)
                .padding(4.dp),
        ) {
            listOf(5, 15, 30, 60).forEach { mins ->
                val selected = c.leadMinutes == mins
                val bg by animateColorAsState(if (selected) StubsColors.Paper else Color.Transparent, label = "lead_bg")
                val fg by animateColorAsState(if (selected) StubsColors.Bg else StubsColors.Muted, label = "lead_fg")
                val label = if (mins == 60) brand.phoneWord("set_hour") else brand.fill(brand.phoneWord("set_minutes"), "n" to mins)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(bg)
                        .stubsPressScale(pressedScale = 0.95f) {
                            requestNotifPermissionIfNeeded()
                            onUpdateChoices(c.copy(leadMinutes = mins))
                        },
                ) {
                    Text(label, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = fg)
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        SettingsSectionHeader(brand.phoneWord("set_which_games").uppercase())
        SettingsGroup {
            NoticeToggleRow(
                title = brand.phoneWord("set_kept"),
                remindOn = c.keepRemind,
                lineupsOn = c.keepLineups,
                onToggleRemind = {
                    requestNotifPermissionIfNeeded()
                    onUpdateChoices(c.copy(keepRemind = !c.keepRemind))
                },
                onToggleLineups = {
                    requestNotifPermissionIfNeeded()
                    onUpdateChoices(c.copy(keepLineups = !c.keepLineups))
                },
            )
            SettingsDivider()
            NoticeToggleRow(
                title = brand.tiers["make_time"] ?: "Must watch",
                remindOn = c.mustRemind,
                lineupsOn = c.mustLineups,
                onToggleRemind = {
                    requestNotifPermissionIfNeeded()
                    onUpdateChoices(c.copy(mustRemind = !c.mustRemind))
                },
                onToggleLineups = {
                    requestNotifPermissionIfNeeded()
                    onUpdateChoices(c.copy(mustLineups = !c.mustLineups))
                },
            )
        }

        if (myTeams.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            SettingsSectionHeader(brand.phoneWord("set_my_teams").uppercase())
            SettingsGroup {
                myTeams.forEachIndexed { idx, team ->
                    val id = team.id ?: return@forEachIndexed
                    val sport = state.games.firstOrNull { it.home?.id == id || it.away?.id == id }?.sport ?: "soccer"
                    if (idx > 0) SettingsDivider()
                    NoticeToggleRow(
                        title = team.name,
                        remindOn = c.teamOn(NoticeKind.REMIND, sport, id),
                        lineupsOn = if (sport.equals("soccer", true)) c.teamOn(NoticeKind.LINEUPS, sport, id) else null,
                        onToggleRemind = {
                            requestNotifPermissionIfNeeded()
                            onUpdateChoices(c.withTeam(NoticeKind.REMIND, sport, id, !c.teamOn(NoticeKind.REMIND, sport, id)))
                        },
                        onToggleLineups = {
                            requestNotifPermissionIfNeeded()
                            onUpdateChoices(c.withTeam(NoticeKind.LINEUPS, sport, id, !c.teamOn(NoticeKind.LINEUPS, sport, id)))
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun NoticeToggleRow(
    title: String,
    remindOn: Boolean,
    lineupsOn: Boolean?,
    onToggleRemind: () -> Unit,
    onToggleLineups: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(title, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = StubsColors.Paper, modifier = Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NoticePillIcon(icon = if (remindOn) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone, on = remindOn, onClick = onToggleRemind)
            if (lineupsOn != null) {
                NoticePillIcon(icon = Icons.Rounded.Groups, on = lineupsOn, onClick = onToggleLineups)
            }
        }
    }
}

@Composable
private fun NoticePillIcon(icon: ImageVector, on: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (on) StubsColors.Red else StubsColors.Paper.copy(alpha = 0.08f))
            .stubsPressScale(pressedScale = 0.90f, onClick = onClick),
    ) {
        Icon(icon, contentDescription = null, tint = if (on) StubsColors.Paper else StubsColors.Muted, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun SettingsInterestsPage(
    state: StubsUiState,
    onRefresh: () -> Unit,
    onSetInterest: (String?, OnInterest.State?) -> Unit,
    onBack: () -> Unit,
) {
    val words = remember(state.brand) { AlwaysWords(state.brand.alwaysOn) }
    val shown = remember(state.interests, words) { state.interests.filter { words.has("in_${it.id}") } }

    LaunchedEffect(Unit) { onRefresh() }

    SettingsPageScaffold(title = state.brand.alwaysWord("interests"), isRoot = false, onBackOrClose = onBack) {
        Text(
            text = state.brand.alwaysWord(if (shown.isEmpty()) "interests_none" else "interests_intro"),
            fontFamily = StubsFonts.Barlow,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = StubsColors.EyebrowLeague,
        )
        if (state.interestsFailed) {
            Spacer(Modifier.height(8.dp))
            Text(state.brand.alwaysWord("interests_failed"), fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = StubsColors.Red)
        }
        Spacer(Modifier.height(16.dp))

        if (shown.isNotEmpty()) {
            SettingsGroup {
                shown.forEachIndexed { i, interest ->
                    if (i > 0) SettingsDivider()
                    val name = words.say("in_${interest.id}")
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    ) {
                        Text(
                            text = name,
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = if (interest.state == OnInterest.State.OFF) StubsColors.Muted else StubsColors.Paper,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 6.dp),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            OnInterest.State.entries.forEach { st ->
                                val on = interest.state == st
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .width(52.dp)
                                        .height(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                on && st == OnInterest.State.FAV -> StubsColors.Red
                                                on -> StubsColors.Paper.copy(alpha = 0.18f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .stubsPressScale(pressedScale = 0.92f) { onSetInterest(interest.id, st) },
                                ) {
                                    Text(
                                        text = words.say("in_${st.raw}"),
                                        fontFamily = StubsFonts.Barlow,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (on) StubsColors.Paper else StubsColors.Muted,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (shown.any { it.chosen }) {
                Spacer(Modifier.height(14.dp))
                SettingsGroup {
                    SettingsRowItem(
                        icon = Icons.Rounded.RestartAlt,
                        title = state.brand.alwaysWord("interests_auto"),
                        subtitle = state.brand.alwaysWord("interests_auto_help"),
                        showChevron = false,
                        onClick = { onSetInterest(null, null) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsStoriesPage(
    state: StubsUiState,
    viewModel: StubsAppViewModel,
    onBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val brand = state.brand
    var key by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }

    SettingsPageScaffold(title = brand.phoneWord("stories_title"), isRoot = false, onBackOrClose = onBack) {
        Text(brand.phoneWord("stories_help"), fontFamily = StubsFonts.Barlow, fontSize = 15.sp, lineHeight = 22.sp, color = StubsColors.EyebrowLeague)
        Spacer(Modifier.height(14.dp))
        SettingsGroup {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("stories_steps_1", "stories_steps_2", "stories_steps_3").forEachIndexed { idx, k ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${idx + 1}", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, color = StubsColors.Red)
                        Text(brand.phoneWord(k), fontFamily = StubsFonts.Barlow, fontSize = 14.sp, color = StubsColors.Paper)
                    }
                }
                Text(
                    text = brand.phoneWord("stories_link_text"),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = StubsColors.Red,
                    modifier = Modifier.clickable {
                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(brand.phoneWord("stories_link")))) }
                    }.padding(top = 4.dp),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = key,
            onValueChange = { key = it },
            label = { Text(brand.phoneWord("stories_field"), fontFamily = StubsFonts.Barlow) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = StubsColors.Paper,
                unfocusedBorderColor = StubsColors.Hairline,
                focusedTextColor = StubsColors.Paper,
                unfocusedTextColor = StubsColors.Paper,
                cursorColor = StubsColors.Red,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(6.dp))
        Text(brand.phoneWord("stories_note"), fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
        msg?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = StubsColors.Paper)
        }
        Spacer(Modifier.height(14.dp))
        PaperPill(
            text = if (busy) brand.phoneWord("set_saving") else brand.phoneWord("save_changes"),
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val (origin, token) = viewModel.signedIn() ?: return@PaperPill
                if (key.isBlank() || busy) return@PaperPill
                busy = true
                scope.launch {
                    runCatching { viewModel.devices.saveStoryKey(origin, token, key, remove = false) }
                        .onSuccess { key = ""; msg = brand.phoneWord("set_saved") }
                        .onFailure { msg = DeviceApi.message(it) }
                    busy = false
                }
            },
        )
        Spacer(Modifier.height(10.dp))
        GlassPill(
            text = brand.phoneWord("stories_remove"),
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val (origin, token) = viewModel.signedIn() ?: return@GlassPill
                if (busy) return@GlassPill
                busy = true
                scope.launch {
                    runCatching { viewModel.devices.saveStoryKey(origin, token, "", remove = true) }
                        .onSuccess { key = ""; msg = "Removed." }
                        .onFailure { msg = DeviceApi.message(it) }
                    busy = false
                }
            },
        )
    }
}

@Composable
private fun SettingsSectionHeader(text: String) {
    Text(
        text = text,
        fontFamily = StubsFonts.Barlow,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.2.sp,
        color = StubsColors.Muted,
        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
    )
}

@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .smokedSurface(shape = RoundedCornerShape(22.dp), elevation = 8.dp),
        content = content,
    )
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = StubsColors.Divider.copy(alpha = 0.45f), modifier = Modifier.padding(start = 52.dp))
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    iconTint: Color = StubsColors.Paper,
    titleColor: Color = StubsColors.Paper,
    showChevron: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = titleColor)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
            }
        }
        if (showChevron) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = StubsColors.Muted, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = StubsColors.Paper, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = StubsColors.Paper)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = StubsColors.Red,
                uncheckedThumbColor = StubsColors.Paper.copy(alpha = 0.85f),
                uncheckedTrackColor = StubsColors.Paper.copy(alpha = 0.16f),
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}
