package com.hannes.stubs.phone.ui.onboarding

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.BigGamesBar
import com.hannes.stubs.phone.core.JoinGateway
import com.hannes.stubs.phone.core.JoinSession
import com.hannes.stubs.phone.core.OnboardingCatalog
import com.hannes.stubs.phone.core.OnboardingDraft
import com.hannes.stubs.phone.core.OnboardingStep
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.SportOption
import com.hannes.stubs.phone.state.OnboardingViewModel
import com.hannes.stubs.phone.ui.theme.KenBurnsBackdrop
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.Wordmark
import com.hannes.stubs.phone.ui.theme.smokedSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    isSigningIn: Boolean = false,
    signInError: String? = null,
    onSignInWithLink: (String) -> Unit = {},
    onClearSignInError: () -> Unit = {},
    onFinish: (OnboardingDraft) -> Unit,
    onDemoBypass: (() -> Unit)? = null,
    joinGateway: JoinGateway? = null,
    onJoined: (JoinSession) -> Unit = {},
    initialInvite: String? = null,
) {
    val vm = remember { OnboardingViewModel(gateway = joinGateway, onJoined = onJoined, initialInvite = initialInvite) }
    DisposableEffect(vm) { onDispose { vm.close() } }
    val state by vm.state.collectAsState()
    var showLinkSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = state.step != OnboardingStep.WELCOME) {
        vm.back()
    }

    val heroRes = when (state.step) {
        OnboardingStep.WELCOME -> R.drawable.onb_hero_stadium
        OnboardingStep.INVITE -> R.drawable.onb_hero_stadium
        OnboardingStep.NAME -> R.drawable.onb_hero_floodlights
        OnboardingStep.SPORTS -> state.draft.selectedSports.firstOrNull()?.heroRes ?: R.drawable.onb_hero_soccer
        OnboardingStep.TEAMS -> R.drawable.onb_hero_soccer
        OnboardingStep.COVERAGE -> R.drawable.onb_hero_nfl
        OnboardingStep.TV_LANGUAGE -> R.drawable.onb_hero_f1
        OnboardingStep.SPOILERS -> R.drawable.onb_hero_floodlights
        OnboardingStep.BUILDING -> R.drawable.onb_hero_finish
    }

    Box(modifier = Modifier.fillMaxSize().background(StubsColors.Bg)) {
        KenBurnsBackdrop(drawableRes = heroRes, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
        ) {
            // Top bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            ) {
                if (state.step != OnboardingStep.WELCOME) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .smokedSurface(shape = CircleShape, elevation = 4.dp)
                            .clickable { vm.back() },
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = StubsColors.Paper, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Wordmark(fontSize = PhoneTokens.WORDMARK.sp, showSlashes = true, modifier = Modifier.padding(start = 6.dp))
                }

                if (onDemoBypass != null && state.step == OnboardingStep.WELCOME) {
                    Box(
                        modifier = Modifier
                            .smokedSurface(shape = CircleShape, elevation = 4.dp)
                            .clickable(onClick = onDemoBypass)
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                    ) {
                        Text("Try Demo", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StubsColors.Paper)
                    }
                }
            }

            // Step content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                when (state.step) {
                    OnboardingStep.WELCOME -> {
                        Spacer(Modifier.height(92.dp))
                        StepHeader("WELCOME", "YOUR SPORTS,\nIN ONE PLACE", "Tell me which sports are yours. You get a calendar and an app with the games worth your time, and nothing else.")
                        Spacer(Modifier.height(24.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .smokedSurface(shape = RoundedCornerShape(22.dp), fill = Color(0x88141012), elevation = 10.dp)
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                        ) {
                            listOf(
                                "01" to "Pick your sports.",
                                "02" to "Choose your clubs and how good big games must be.",
                                "03" to "Your games start building while you set up how you watch.",
                            ).forEach { (num, line) ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = num,
                                        fontFamily = StubsFonts.BarlowCondensed,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        color = StubsColors.Red,
                                    )
                                    Text(
                                        text = line,
                                        fontFamily = StubsFonts.Barlow,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        lineHeight = 20.sp,
                                        color = StubsColors.Paper,
                                    )
                                }
                            }
                        }
                    }

                    OnboardingStep.INVITE -> {
                        Spacer(Modifier.height(48.dp))
                        StepHeader("INVITE", "YOUR INVITE\nCODE", "It came with the link you were sent. Paste the code, or the whole link.")
                        Spacer(Modifier.height(24.dp))
                        val clipboard = LocalClipboardManager.current
                        OutlinedTextField(
                            value = state.inviteText,
                            onValueChange = vm::setInviteText,
                            label = { Text("Invite code", fontFamily = StubsFonts.Barlow) },
                            singleLine = true,
                            enabled = !state.checkingInvite,
                            isError = state.inviteError != null,
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ContentPaste,
                                    contentDescription = "Paste",
                                    tint = StubsColors.Paper,
                                    modifier = Modifier.size(20.dp).clickable {
                                        clipboard.getText()?.text?.trim()?.let { if (it.isNotEmpty()) vm.setInviteText(it) }
                                    },
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = StubsColors.Paper,
                                unfocusedBorderColor = StubsColors.Hairline,
                                focusedTextColor = StubsColors.Paper,
                                unfocusedTextColor = StubsColors.Paper,
                                cursorColor = StubsColors.Red,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (state.inviteError != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(state.inviteError!!, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = StubsColors.Red)
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "Already joined before? Go back and choose \"I already have a Stubs link\".",
                            fontFamily = StubsFonts.Barlow, fontSize = 13.sp, color = StubsColors.Muted,
                        )
                    }

                    OnboardingStep.NAME -> {
                        Spacer(Modifier.height(48.dp))
                        StepHeader("YOUR NAME", "WHAT SHOULD\nI CALL YOU?", "A first name is fine. It names your calendar.")
                        Spacer(Modifier.height(24.dp))
                        OutlinedTextField(
                            value = state.draft.name,
                            onValueChange = vm::setName,
                            label = { Text("First name", fontFamily = StubsFonts.Barlow) },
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
                    }

                    OnboardingStep.SPORTS -> {
                        Spacer(Modifier.height(12.dp))
                        StepHeader("SPORTS", "WHAT SPORTS\nARE YOU INTO?", "Pick every one you follow. The others never come up.")
                        Spacer(Modifier.height(18.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SportOption.entries.forEach { sp ->
                                val selected = sp in state.draft.selectedSports
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .smokedSurface(
                                            shape = RoundedCornerShape(16.dp),
                                            elevation = if (selected) 8.dp else 2.dp,
                                            highlightColor = if (selected) StubsColors.Red else null,
                                        )
                                        .clickable { vm.toggleSport(sp) }
                                        .padding(14.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sp.title, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StubsColors.Paper)
                                        Text(sp.subtitle, fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
                                    }
                                    if (selected) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(26.dp).clip(CircleShape).background(StubsColors.Red),
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = StubsColors.Paper, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OnboardingStep.TEAMS -> {
                        Spacer(Modifier.height(12.dp))
                        StepHeader("YOUR TEAMS", "PICK YOUR\nCLUBS & TEAMS", "Up to 4. Every game they play always goes in.")
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value = state.teamQuery,
                            onValueChange = vm::setTeamQuery,
                            placeholder = { Text("Search: Bayern, Union, Liverpool, Dolphins", fontFamily = StubsFonts.Barlow) },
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
                        Spacer(Modifier.height(12.dp))
                        val filtered = vm.visibleTeams()
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            filtered.forEach { team ->
                                val selected = state.draft.selectedTeams.any { it.id == team.id && it.sport == team.sport }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .smokedSurface(
                                            shape = RoundedCornerShape(14.dp),
                                            elevation = 4.dp,
                                            highlightColor = if (selected) StubsColors.Red else null,
                                        )
                                        .clickable { vm.toggleTeam(team) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(team.name, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StubsColors.Paper)
                                        Text(team.league, fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
                                    }
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = StubsColors.Red)
                                    }
                                }
                            }
                        }
                    }

                    OnboardingStep.COVERAGE -> {
                        Spacer(Modifier.height(24.dp))
                        StepHeader("HOW GOOD", "HOW GOOD MUST\nBIG GAMES BE?", "Every big game gets a verdict from what's at stake. Your teams always go in.")
                        Spacer(Modifier.height(20.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            BigGamesBar.entries.forEach { bar ->
                                val selected = state.draft.bigGamesBar == bar
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .smokedSurface(
                                            shape = RoundedCornerShape(16.dp),
                                            elevation = if (selected) 8.dp else 2.dp,
                                            highlightColor = if (selected) StubsColors.Red else null,
                                        )
                                        .clickable { vm.setBigGamesBar(bar) }
                                        .padding(16.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Slashes(count = bar.slashes, height = 11.dp)
                                            Text(bar.label, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StubsColors.Paper)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(bar.detail, fontFamily = StubsFonts.Barlow, fontSize = 13.sp, color = StubsColors.Muted)
                                    }
                                }
                            }
                        }
                    }

                    OnboardingStep.TV_LANGUAGE -> {
                        Spacer(Modifier.height(24.dp))
                        StepHeader("HOW YOU WATCH", "YOUR\nLANGUAGE?", "Games play with their home commentary where Stubs knows it. Yours covers the rest and acts as backup.")
                        Spacer(Modifier.height(20.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                true to ("Local broadcast" to "Bundesliga in German, Premier League in English — home market first."),
                                false to ("One language" to "Every game in your chosen language first, whichever country shows it."),
                            ).forEach { (isLocal, copy) ->
                                val selected = state.draft.broadcastModeLocal == isLocal
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .smokedSurface(
                                            shape = RoundedCornerShape(16.dp),
                                            highlightColor = if (selected) StubsColors.Red else null,
                                        )
                                        .clickable { vm.setBroadcastMode(isLocal) }
                                        .padding(16.dp),
                                ) {
                                    Text(copy.first, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StubsColors.Paper)
                                    Spacer(Modifier.height(4.dp))
                                    Text(copy.second, fontFamily = StubsFonts.Barlow, fontSize = 13.sp, color = StubsColors.Muted)
                                }
                            }
                        }
                    }

                    OnboardingStep.SPOILERS -> {
                        Spacer(Modifier.height(32.dp))
                        StepHeader("HOW YOU WATCH", "HIDE THE\nRESULTS?", "For when you watch games later. You can change this any time in Settings.")
                        Spacer(Modifier.height(24.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .smokedSurface(shape = RoundedCornerShape(16.dp))
                                .padding(16.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Hide scores & results everywhere", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StubsColors.Paper)
                                Text("No spoilers on cards or briefings", fontFamily = StubsFonts.Barlow, fontSize = 13.sp, color = StubsColors.Muted)
                            }
                            Switch(
                                checked = state.draft.hideSpoilers,
                                onCheckedChange = vm::setHideSpoilers,
                                colors = SwitchDefaults.colors(checkedThumbColor = StubsColors.Paper, checkedTrackColor = StubsColors.Red),
                            )
                        }
                    }

                    OnboardingStep.BUILDING -> {
                        Spacer(Modifier.height(20.dp))
                        StepHeader(
                            eyebrow = "YOUR CALENDAR",
                            title = if (state.buildReady) "YOUR GAMES\nARE READY" else "BUILDING\nYOUR GAMES",
                            lead = if (state.buildReady) "Everything you picked is in, and it keeps itself up to date." else "Usually a minute or two.",
                        )
                        Spacer(Modifier.height(22.dp))
                        if (state.saveError != null) {
                            Text(state.saveError!!, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = StubsColors.Red)
                            Spacer(Modifier.height(10.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.clip(CircleShape).background(StubsColors.Red).clickable { vm.retrySave() }
                                    .padding(horizontal = 22.dp, vertical = 10.dp),
                            ) { Text("Try again", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper) }
                            Spacer(Modifier.height(16.dp))
                        }
                        BuildingStoryView(draft = state.draft)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Bottom CTAs
            val ctaLabel = when (state.step) {
                OnboardingStep.WELCOME -> "Get started"
                OnboardingStep.INVITE -> if (state.checkingInvite) "Checking…" else "Continue"
                OnboardingStep.BUILDING -> if (state.buildReady) "Open my games" else "I'm done, open Stubs"
                else -> "Continue"
            }
            val canProceed = when (state.step) {
                OnboardingStep.SPORTS -> state.draft.selectedSports.isNotEmpty()
                OnboardingStep.INVITE -> state.inviteText.isNotBlank() && !state.checkingInvite
                OnboardingStep.NAME -> !vm.usesInvite || state.draft.name.isNotBlank()
                OnboardingStep.BUILDING -> !vm.usesInvite || state.session != null
                else -> true
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(if (canProceed) StubsColors.Red else Color(0xFF2B2B2B))
                        .clickable(enabled = canProceed) {
                            if (state.step == OnboardingStep.BUILDING) {
                                onFinish(state.draft)
                            } else {
                                vm.next()
                            }
                        },
                ) {
                    Text(
                        text = ctaLabel,
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = StubsColors.Paper,
                    )
                }

                // Already-onboarded friend login shortcut on Welcome screen
                if (state.step == OnboardingStep.WELCOME) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .smokedSurface(shape = CircleShape, elevation = 6.dp)
                            .clickable {
                                onClearSignInError()
                                showLinkSheet = true
                            },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = StubsColors.Paper,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "I already have a Stubs link",
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = StubsColors.Paper,
                        )
                    }
                }
            }
        }

        // Friend App Link Sign-In Bottom Sheet
        if (showLinkSheet) {
            FriendLinkSignInSheet(
                isSigningIn = isSigningIn,
                errorText = signInError,
                onDismiss = {
                    if (!isSigningIn) {
                        showLinkSheet = false
                        onClearSignInError()
                    }
                },
                onSubmit = onSignInWithLink,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FriendLinkSignInSheet(
    isSigningIn: Boolean,
    errorText: String?,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var linkText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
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
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text(
                text = "OPEN YOUR STUBS",
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Bold,
                fontSize = PhoneTokens.SHEET_TITLE.sp,
                letterSpacing = 1.sp,
                color = StubsColors.Paper,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Paste your Stubs app link (…/app/#t=…), a playlist link, or the 8-character code from another signed-in device. You'll skip setup and jump straight to your games.",
                fontFamily = StubsFonts.Barlow,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = StubsColors.Muted,
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = linkText,
                onValueChange = { linkText = it },
                label = { Text("Your Stubs link", fontFamily = StubsFonts.Barlow) },
                placeholder = { Text("https://…/app/#t=…", fontFamily = StubsFonts.Barlow) },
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
                                    if (pasted.isNotEmpty()) linkText = pasted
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

            if (!errorText.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = errorText,
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = StubsColors.Red,
                )
            }

            Spacer(Modifier.height(16.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(if (linkText.isNotBlank() && !isSigningIn) StubsColors.Red else Color(0xFF2B2B2B))
                    .clickable(enabled = linkText.isNotBlank() && !isSigningIn) {
                        onSubmit(linkText)
                    },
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
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
internal fun StepHeader(eyebrow: String, title: String, lead: String) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        com.hannes.stubs.phone.ui.theme.Slashes(count = 3, height = 10.dp)
        Text(
            text = eyebrow,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            color = StubsColors.Paper,
        )
    }
    Spacer(Modifier.height(8.dp))
    Text(
        text = title,
        fontFamily = StubsFonts.BarlowCondensed,
        fontWeight = FontWeight.Black,
        fontStyle = FontStyle.Italic,
        fontSize = 44.sp,
        lineHeight = 42.sp,
        color = StubsColors.Paper,
    )
    Spacer(Modifier.height(10.dp))
    Text(
        text = lead,
        fontFamily = StubsFonts.Barlow,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = StubsColors.EyebrowLeague,
    )
}
