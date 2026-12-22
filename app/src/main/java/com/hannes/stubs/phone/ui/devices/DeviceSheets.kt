package com.hannes.stubs.phone.ui.devices

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.hannes.stubs.phone.core.BigGamesBar
import com.hannes.stubs.phone.core.CatalogTeam
import com.hannes.stubs.phone.core.DeviceApi
import com.hannes.stubs.phone.core.DeviceCodes
import com.hannes.stubs.phone.core.DeviceLink
import com.hannes.stubs.phone.core.EditChoices
import com.hannes.stubs.phone.core.EditLoad
import com.hannes.stubs.phone.core.OnboardingCatalog
import com.hannes.stubs.phone.core.SportOption
import com.hannes.stubs.phone.state.DeviceSheet
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.state.StubsUiState
import com.hannes.stubs.phone.ui.onboarding.StepHeader
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import kotlinx.coroutines.launch

/** Settings → Change teams / Connect a TV / Sign in another device, and the yes/no behind a stubs:// link. */
@Composable
fun DeviceSheets(state: StubsUiState, viewModel: StubsAppViewModel) {
    when (state.deviceSheet) {
        DeviceSheet.TEAMS -> FullScreen("", viewModel::closeDeviceSheet) { ChangeTeams(viewModel) }
        DeviceSheet.CONNECT_TV -> FullScreen("Connect a TV", viewModel::closeDeviceSheet) { ConnectTv(viewModel) }
        DeviceSheet.PASS -> FullScreen("Sign in another device", viewModel::closeDeviceSheet) { PassCode(viewModel) }
        null -> Unit
    }

    state.pendingLink?.let { link ->
        AlertDialog(
            onDismissRequest = viewModel::dismissPendingLink,
            containerColor = StubsColors.Panel,
            titleContentColor = StubsColors.Paper,
            textContentColor = StubsColors.Muted,
            title = {
                Text(if (link is DeviceLink.PairTv) "Connect a TV: ${link.code}" else "Sign in to this Stubs on this device?")
            },
            text = {
                if (link is DeviceLink.PairTv) {
                    Text("Connect this TV to ${state.pendingLinkName}'s Stubs?\nOnly continue if your TV shows this code.")
                } else if (viewModel.signedIn() != null) {
                    Text("This replaces the sign-in on this device.")
                }
            },
            confirmButton = { TextButton(onClick = viewModel::confirmPendingLink) { Text("Connect", color = StubsColors.Red) } },
            dismissButton = { TextButton(onClick = viewModel::dismissPendingLink) { Text("Cancel", color = StubsColors.Paper) } },
        )
    }
}

@Composable
private fun FullScreen(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    BackHandler { onClose() }
    Column(
        Modifier
            .fillMaxSize()
            .background(StubsColors.Bg)
            .clickable(interactionSource = null, indication = null) {}     // taps don't reach the tabs underneath
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = StubsColors.Paper,
                modifier = Modifier.weight(1f))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(38.dp).smokedSurface(shape = CircleShape, elevation = 4.dp).clickable(onClick = onClose),
            ) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = StubsColors.Paper, modifier = Modifier.size(18.dp)) }
        }
        content()
    }
}

@Composable
private fun Note(text: String, color: Color = StubsColors.Muted) {
    Text(text, fontFamily = StubsFonts.Barlow, fontSize = 15.sp, lineHeight = 22.sp, color = color)
}

@Composable
private fun RedButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(CircleShape)
            .background(if (enabled) StubsColors.Red else Color(0xFF2B2B2B))
            .clickable(enabled = enabled, onClick = onClick),
    ) { Text(text, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StubsColors.Paper) }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = StubsColors.Paper,
    unfocusedBorderColor = StubsColors.Hairline,
    focusedTextColor = StubsColors.Paper,
    unfocusedTextColor = StubsColors.Paper,
    cursorColor = StubsColors.Red,
)

@Composable
private fun PickRow(title: String, sub: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .smokedSurface(shape = RoundedCornerShape(14.dp), elevation = if (selected) 8.dp else 2.dp,
                highlightColor = if (selected) StubsColors.Red else null)
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Text(title, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StubsColors.Paper)
        if (sub.isNotBlank()) Text(sub, fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChangeTeams(viewModel: StubsAppViewModel) {
    var id by remember { mutableStateOf("") }
    var load by remember { mutableStateOf<EditLoad?>(null) }
    var choices by remember { mutableStateOf<EditChoices?>(null) }
    var query by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val (origin, token) = viewModel.signedIn() ?: run { message = "This device isn't signed in to your Stubs any more."; return@LaunchedEffect }
        runCatching { viewModel.devices.load(origin, token) }
            .onSuccess { (who, loaded) -> id = who; load = loaded; choices = loaded.choices() }
            .onFailure { message = DeviceApi.message(it) }
    }

    val loaded = load
    val c = choices
    if (loaded == null || c == null) {
        Box(Modifier.fillMaxWidth().padding(top = 80.dp), contentAlignment = Alignment.Center) {
            message?.let { Note(it, StubsColors.Red) } ?: CircularProgressIndicator(color = StubsColors.Paper)
        }
        return
    }

    val catalogue = loaded.start.sports.associateBy { it.key }
    fun teamSport(sp: SportOption): String? = catalogue[sp.key]?.takeIf { it.teams }?.let { it.teamSport ?: it.key }
    fun maxTeams(sport: String): Int = loaded.start.sports.firstOrNull { it.teams && (it.teamSport ?: it.key) == sport }?.maxTeams ?: 0
    val teamSports = c.sports.mapNotNull(::teamSport).toSet()

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            StepHeader("CHANGE TEAMS", "YOUR SPORTS\n& TEAMS", "Your watch sources and other settings stay as they are.")
            Spacer(Modifier.height(4.dp))
            SportOption.entries.filter { it.key in catalogue }.forEach { sp ->
                PickRow(sp.title, "", sp in c.sports) {
                    choices = c.copy(sports = if (sp in c.sports) c.sports - sp else c.sports + sp)
                }
            }

            if (teamSports.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Note("Your teams", StubsColors.Paper)
                val picked = c.teams.filter { it.sport in teamSports }
                if (picked.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    picked.forEach { t ->
                        Text(
                            "${t.name}  ×", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = StubsColors.Paper,
                            modifier = Modifier.clip(CircleShape).background(StubsColors.Red)
                                .clickable { choices = c.copy(teams = c.teams - t) }.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    placeholder = { Text("Search all clubs & teams", fontFamily = StubsFonts.Barlow) },
                    colors = fieldColors(), modifier = Modifier.fillMaxWidth(),
                )
                val q = query.trim()
                val server = loaded.start.teams.filter { it.sport in teamSports }
                val shown = if (q.length >= 2) {
                    server.filter { it.name.contains(q, true) || it.full.contains(q, true) || it.abbr.equals(q, true) }.take(20)
                } else {
                    val popular = OnboardingCatalog.teams.map { it.sport to it.id }.toSet()
                    server.filter { (it.sport to it.id) in popular }
                }
                shown.filter { s -> c.teams.none { it.sport == s.sport && it.id == s.id } }.forEach { s ->
                    val full = c.teams.count { it.sport == s.sport } >= maxTeams(s.sport)
                    PickRow(s.name, if (full) "Remove a team first" else s.league, false) {
                        if (!full) {
                            choices = c.copy(teams = c.teams + CatalogTeam(s.id, s.sport, s.name, s.league, s.abbr, s.full))
                            query = ""
                        }
                    }
                }
            }

            if (c.sports.any { catalogue[it.key]?.bar == true }) {
                Spacer(Modifier.height(8.dp))
                Note("How good must big games be?", StubsColors.Paper)
                val current = c.bar ?: loaded.savedBar() ?: BigGamesBar.WORTH_IT
                BigGamesBar.entries.forEach { bar ->
                    PickRow(bar.label, bar.detail, current == bar) { choices = c.copy(bar = bar) }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        message?.let { Note(it, StubsColors.Red); Spacer(Modifier.height(6.dp)) }
        RedButton(if (busy) "Saving…" else "Save changes", !busy && c.sports.isNotEmpty()) {
            val (origin, token) = viewModel.signedIn() ?: return@RedButton
            busy = true
            message = null
            scope.launch {
                runCatching { viewModel.devices.save(origin, id, token, loaded.payload(c)) }
                    .onSuccess { viewModel.teamsSaved() }
                    .onFailure { message = DeviceApi.message(it) }
                busy = false
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ConnectTv(viewModel: StubsAppViewModel) {
    var input by remember { mutableStateOf("") }
    var name by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var done by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val code = DeviceCodes.normalize(input)

    LaunchedEffect(Unit) {
        val (origin, token) = viewModel.signedIn() ?: return@LaunchedEffect
        runCatching { viewModel.devices.settings(origin, token).second }
            .onSuccess { name = it }
            .onFailure { message = DeviceApi.message(it) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Note(if (done) "Your TV is connecting. Usually a few seconds." else "Type the six-character code your TV shows.")
        if (!done) {
            OutlinedTextField(
                value = input, onValueChange = { input = it; message = null }, singleLine = true, colors = fieldColors(),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = StubsFonts.BarlowCondensed, fontWeight = FontWeight.Bold, fontSize = 32.sp,
                    letterSpacing = 6.sp, textAlign = TextAlign.Center,
                ),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false),
                modifier = Modifier.fillMaxWidth(),
            )
            val who = name
            if (who != null && DeviceCodes.validTv(code)) Note("Connect this TV to $who's Stubs?", StubsColors.Paper)
            message?.let { Note(it, StubsColors.Red) }
            RedButton("Connect", !busy && name != null && DeviceCodes.validTv(code)) {
                val (origin, token) = viewModel.signedIn() ?: return@RedButton
                busy = true
                scope.launch {
                    runCatching { viewModel.devices.pairTv(origin, code, token) }
                        .onSuccess { done = true }
                        .onFailure { message = DeviceApi.message(it) }
                    busy = false
                }
            }
        }
    }
}

@Composable
private fun PassCode(viewModel: StubsAppViewModel) {
    var code by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    val origin = viewModel.signedIn()?.first.orEmpty()

    LaunchedEffect(Unit) {
        val (o, token) = viewModel.signedIn() ?: run { message = "This device isn't signed in to your Stubs any more."; return@LaunchedEffect }
        runCatching { viewModel.devices.pass(o, token) }
            .onSuccess { code = it }
            .onFailure { message = DeviceApi.message(it) }
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Note("Scan this on the other device, or type the code there. It works once, for 10 minutes.")
        if (code.isNotEmpty()) {
            Qr(DeviceCodes.passPageUrl(origin, code))
            SelectionContainer {
                Text(code, fontFamily = StubsFonts.BarlowCondensed, fontWeight = FontWeight.Bold, fontSize = 40.sp,
                    letterSpacing = 6.sp, color = StubsColors.Paper)
            }
        } else {
            message?.let { Note(it, StubsColors.Red) } ?: CircularProgressIndicator(color = StubsColors.Paper)
        }
    }
}

@Composable
private fun Qr(text: String) {
    val modules = remember(text) {
        val hints = mapOf(EncodeHintType.MARGIN to 0)
        QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, hints)
    }
    Box(Modifier.size(240.dp).background(Color.White, RoundedCornerShape(18.dp)).padding(16.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val cell = size.width / modules.width
            for (y in 0 until modules.height) for (x in 0 until modules.width) {
                if (modules.get(x, y)) drawRect(Color.Black, Offset(x * cell, y * cell), Size(cell + 0.5f, cell + 0.5f))
            }
        }
    }
}
