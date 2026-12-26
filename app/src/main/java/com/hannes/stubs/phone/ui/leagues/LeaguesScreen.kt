package com.hannes.stubs.phone.ui.leagues

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import com.hannes.stubs.phone.ui.theme.TopRow
import com.hannes.stubs.phone.ui.theme.slant
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.ui.theme.StubsImage
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.CompetitionTable
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.LgGame
import com.hannes.stubs.phone.core.LgItem
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.toGame
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.state.StubsUiState
import com.hannes.stubs.phone.ui.theme.Atmosphere
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.DirectionalSwapContent
import com.hannes.stubs.phone.ui.theme.GlassCircleButton
import com.hannes.stubs.phone.ui.theme.Lightsaber
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import com.hannes.stubs.phone.ui.theme.stubsPressScale
import java.time.Instant

private enum class LeagueSubTab { FIXTURES, TABLE, TEAMS }

@Composable
fun LeaguesScreen(
    state: StubsUiState,
    viewModel: StubsAppViewModel,
) {
    val now = remember(state.leagues) { Instant.now() }
    val rows = state.leagues?.rows.orEmpty()
    var selectedSlug by remember(rows) { mutableStateOf(rows.firstOrNull()?.slug.orEmpty()) }
    var lastSlugIdx by remember { mutableStateOf(0) }
    var subTab by remember { mutableStateOf(LeagueSubTab.FIXTURES) }
    var lastSubIdx by remember { mutableStateOf(0) }
    val expandedSlots = remember { mutableStateMapOf<String, Boolean>() }
    val activeRow = rows.find { it.slug == selectedSlug } ?: rows.firstOrNull()
    val activeIdx = rows.indexOfFirst { it.slug == activeRow?.slug }.coerceAtLeast(0)

    LaunchedEffect(activeRow?.slug, subTab) {
        val slug = activeRow?.slug ?: return@LaunchedEffect
        if (subTab == LeagueSubTab.TABLE) {
            viewModel.ensureTableLoaded(slug)
        }
    }

    val heroBgUrl = remember(activeRow?.slug, state.heroArt) {
        activeRow?.slug?.let { state.heroArt?.backdropFor(it, "soccer") }
    }

    fun openBriefingFor(g: LgGame) {
        val existing = state.games.firstOrNull { it.tvgId == g.id } ?: g.toGame(state.brand)
        viewModel.openBriefing(existing)
    }

    Box(modifier = Modifier.fillMaxSize().background(StubsColors.Bg)) {
        // Atmospheric top-right dual radial mist (exact port of iOS LeaguesView.swift)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        0.0f to StubsColors.Red.copy(alpha = 0.24f),
                        0.40f to StubsColors.Red.copy(alpha = 0.06f),
                        0.85f to Color.Transparent,
                        center = androidx.compose.ui.geometry.Offset(920f, 180f),
                        radius = 860f,
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        0.0f to StubsColors.Paper.copy(alpha = 0.08f),
                        0.70f to Color.Transparent,
                        center = androidx.compose.ui.geometry.Offset(760f, 70f),
                        radius = 520f,
                    )
                )
        )
        // Atmospheric league backdrop behind top of screen (stronger during breaks)
        if (!heroBgUrl.isNullOrBlank()) {
            StubsImage(
                url = heroBgUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (activeRow?.onBreak == true) 360.dp else 290.dp)
                    .alpha(if (activeRow?.onBreak == true) 0.44f else 0.30f),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (activeRow?.onBreak == true) 360.dp else 290.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to StubsColors.Bg.copy(alpha = 0.35f),
                            0.62f to StubsColors.Bg.copy(alpha = 0.80f),
                            1f to StubsColors.Bg,
                        )
                    )
            )
        }
        Atmosphere(opacity = 0.16f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top bar: Wordmark + Settings gear (matches iOS LeaguesView TopRow)
            TopRow(
                modifier = Modifier.padding(top = 10.dp, bottom = 12.dp),
            ) {
                GlassCircleButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    size = PhoneTokens.GEAR.dp,
                    onClick = viewModel::openSettings,
                )
            }

            if (rows.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(32.dp),
                ) {
                    Text(
                        text = state.brand.phoneWord("leagues_waiting"),
                        fontFamily = StubsFonts.Barlow,
                        fontSize = 15.sp,
                        color = StubsColors.Muted,
                    )
                }
                return@Column
            }

            // Unified 66dp smoked glass capsule league rail (matches iOS LeagueStrip)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp)
                    .height(66.dp)
                    .smokedSurface(shape = CircleShape, elevation = 10.dp),
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(rows, key = { it.slug }) { row ->
                        val selected = row.slug == activeRow?.slug
                        val logoUrl = row.logo ?: state.heroArt?.leagueLogo(row.slug)
                        val caption = leagueStripCaption(row, state.brand, now)
                        val shortName = when (row.label) {
                            "Premier League" -> "Premier"
                            "Champions League" -> "UCL"
                            "Europa League" -> "Europa"
                            "Carabao Cup" -> "Carabao"
                            else -> row.label
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .height(58.dp)
                                .clip(CircleShape)
                                .then(
                                    if (selected) {
                                        Modifier
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.05f))
                                                )
                                            )
                                            .border(
                                                width = 0.75.dp,
                                                brush = Brush.verticalGradient(
                                                    listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.05f))
                                                ),
                                                shape = CircleShape,
                                            )
                                    } else Modifier
                                )
                                .stubsPressScale(pressedScale = 0.94f) {
                                    lastSlugIdx = activeIdx
                                    selectedSlug = row.slug
                                }
                                .padding(horizontal = 12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (!logoUrl.isNullOrBlank()) {
                                    StubsImage(
                                        url = logoUrl,
                                        contentDescription = row.label,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(16.dp).alpha(if (selected || !row.onBreak) 1f else 0.45f),
                                    )
                                }
                                Text(
                                    text = shortName,
                                    fontFamily = StubsFonts.Barlow,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.4.sp,
                                    color = if (selected) StubsColors.Paper else StubsColors.Muted,
                                    maxLines = 1,
                                )
                            }
                            if (caption.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = caption.uppercase(),
                                    fontFamily = StubsFonts.Barlow,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.4.sp,
                                    color = if (row.onBreak) StubsColors.Red else if (selected) StubsColors.Paper else StubsColors.NavInactive,
                                    maxLines = 1,
                                )
                            }
                            if (selected) {
                                Spacer(Modifier.height(3.dp))
                                Lightsaber(width = 26.dp, height = PhoneTokens.DOCK_BEAM_HEIGHT.dp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // LeagueBanner (exact port of iOS LeaguesView LeagueBanner)
            activeRow?.let { row ->
                Column(
                    modifier = Modifier.padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
                ) {
                    val eyebrow = if (row.onBreak) {
                        state.brand.phoneWord("break_winter").ifBlank { "WINTER BREAK" }
                    } else {
                        "${row.items.size} UPCOMING"
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Slashes(count = 3, height = 12.dp)
                        Text(
                            text = eyebrow.uppercase(),
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = (12f * 0.12f).sp,
                            color = StubsColors.EyebrowLeague,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = row.label.uppercase(),
                        fontFamily = StubsFonts.BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        lineHeight = 42.sp,
                        color = StubsColors.Paper,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Sub-tab segmented control (Fixtures / Table / Teams)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp)
                    .height(PhoneTokens.SEGMENT_HEIGHT.dp)
                    .smokedSurface(shape = CircleShape, elevation = 4.dp)
                    .padding(3.dp),
            ) {
                listOf(
                    LeagueSubTab.FIXTURES to state.brand.phoneWord("leagues_fixtures"),
                    LeagueSubTab.TABLE to state.brand.phoneWord("leagues_table"),
                    LeagueSubTab.TEAMS to state.brand.phoneWord("leagues_teams"),
                ).forEach { (tab, label) ->
                    val selected = tab == subTab
                    val bg by animateColorAsState(if (selected) StubsColors.Paper else Color.Transparent, label = "lsub_bg")
                    val fg by animateColorAsState(if (selected) StubsColors.Bg else StubsColors.TabInactive, label = "lsub_fg")
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(bg)
                            .stubsPressScale(pressedScale = 0.96f) {
                                lastSubIdx = subTab.ordinal
                                subTab = tab
                            },
                    ) {
                        Text(text = label, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = fg)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            DirectionalSwapContent(
                targetState = "${activeRow?.slug}:${subTab.name}",
                direction = if (activeIdx >= lastSlugIdx && subTab.ordinal >= lastSubIdx) 1 else -1,
                label = "leagues_swap",
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { _ ->
                when (subTab) {
                    LeagueSubTab.FIXTURES -> {
                        if (activeRow != null && activeRow.onBreak) {
                            LeaguesBreakView(
                                row = activeRow,
                                allRows = rows,
                                brand = state.brand,
                                remindedIds = state.remindedIds,
                                now = now,
                                onToggleRemind = viewModel::toggleReminder,
                                onOpenGame = viewModel::openBriefing,
                                onSelectLeague = { slug ->
                                    lastSlugIdx = activeIdx
                                    selectedSlug = slug
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            val itemsList = activeRow?.items.orEmpty()
                            LazyColumn(
                                contentPadding = PaddingValues(
                                    start = PhoneTokens.SIDE_PADDING.dp,
                                    end = PhoneTokens.SIDE_PADDING.dp,
                                    bottom = (PhoneTokens.DOCK_HEIGHT + 34).dp,
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(itemsList, key = { it.id }) { item ->
                                    when (item) {
                                        is LgItem.SingleGame -> LeagueGameRow(
                                            game = item.game,
                                            brand = state.brand,
                                            onOpen = { openBriefingFor(item.game) },
                                            onLongClick = { viewModel.openGameMenu(item.game.toGame(state.brand)) },
                                            onToggleKeep = { viewModel.toggleKeepGame(item.game.id) },
                                        )
                                        is LgItem.Slot -> {
                                            val expanded = expandedSlots[item.slot.id] ?: false
                                            AllAtOnceSlotCard(
                                                slot = item.slot,
                                                brand = state.brand,
                                                expanded = expanded,
                                                onToggleExpand = { expandedSlots[item.slot.id] = !expanded },
                                                onOpenGame = ::openBriefingFor,
                                                onToggleKeep = viewModel::toggleKeepGame,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LeagueSubTab.TABLE -> {
                        val slug = activeRow?.slug.orEmpty()
                        val table = state.tablesBySlug[slug]
                        when {
                            state.loadingTableSlug == slug -> Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize(),
                            ) { CircularProgressIndicator(color = StubsColors.Red) }
                            table == null -> Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize().padding(32.dp),
                            ) {
                                Text(
                                    text = state.brand.phoneWord("leagues_waiting"),
                                    fontFamily = StubsFonts.Barlow,
                                    fontSize = 15.sp,
                                    color = StubsColors.Muted,
                                )
                            }
                            else -> StandingsTableList(table = table, modifier = Modifier.fillMaxSize())
                        }
                    }

                    LeagueSubTab.TEAMS -> {
                        val teamList = remember(activeRow) {
                            activeRow?.items.orEmpty().flatMap { item ->
                                when (item) {
                                    is LgItem.SingleGame -> listOf(item.game.home, item.game.away)
                                    is LgItem.Slot -> item.slot.games.flatMap { listOf(it.home, it.away) }
                                }
                            }.distinctBy { it.code }
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = PhoneTokens.SIDE_PADDING.dp,
                                end = PhoneTokens.SIDE_PADDING.dp,
                                bottom = (PhoneTokens.DOCK_HEIGHT + 34).dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(teamList, key = { it.code }) { team ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .smokedSurface(shape = RoundedCornerShape(14.dp), elevation = 4.dp)
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                ) {
                                    Crest(url = team.crest, abbr = team.code, size = 30.dp, accentHex = team.colour)
                                    Text(
                                        text = team.name,
                                        fontFamily = StubsFonts.Barlow,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = StubsColors.Paper,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = team.code,
                                        fontFamily = StubsFonts.BarlowCondensed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = StubsColors.Muted,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AllAtOnceSlotCard(
    slot: com.hannes.stubs.phone.core.LgSlot,
    brand: BrandConfig,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenGame: (LgGame) -> Unit,
    onToggleKeep: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .smokedSurface(shape = RoundedCornerShape(18.dp), elevation = 10.dp),
    ) {
        // Artwork header using bundled `all_at_once_bg.webp`
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clickable(onClick = onToggleExpand),
        ) {
            Image(
                painter = painterResource(id = R.drawable.all_at_once_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Black.copy(alpha = 0.78f),
                            0.7f to Color.Black.copy(alpha = 0.42f),
                            1f to Color.Black.copy(alpha = 0.75f),
                        )
                    )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Slashes(count = 2, dimCount = 1, height = 10.dp)
                        Text(
                            text = (slot.konferenz?.label ?: brand.leaguesWords["slot_marker"] ?: "ALL AT ONCE").uppercase(),
                            fontFamily = StubsFonts.BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            color = StubsColors.Paper,
                            modifier = Modifier.slant(),
                        )
                    }
                    Text(
                        text = "${BerlinTime.shortWeekday(BerlinTime.tvDay(slot.kickoff))} ${BerlinTime.clock(slot.kickoff)} · ${slot.games.size} games",
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = StubsColors.EyebrowLeague,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Fold" else "Open",
                    tint = StubsColors.Paper,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        // Compact preview or unfolded full game cards
        AnimatedVisibility(visible = !expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(12.dp)) {
                slot.games.take(4).forEach { g ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(StubsColors.Paper.copy(alpha = 0.05f))
                            .clickable { onOpenGame(g) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                            Crest(url = g.first.crest, abbr = g.first.code, size = 20.dp, accentHex = g.first.colour)
                            Text(g.first.short, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Paper, maxLines = 1)
                            Text(g.sep, fontFamily = StubsFonts.BarlowCondensed, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StubsColors.Red)
                            Text(g.second.short, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Paper, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Crest(url = g.second.crest, abbr = g.second.code, size = 20.dp, accentHex = g.second.colour)
                        }
                        if (g.tier != null) Slashes(count = if (g.tier == "make_time") 3 else 2, height = 8.dp)
                    }
                }
                if (slot.games.size > 4) {
                    Text(
                        text = brand.fill(brand.leaguesWords["more"] ?: "+{n} more", "n" to (slot.games.size - 4)),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = StubsColors.Muted,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }
        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
                slot.games.forEach { g ->
                    LeagueGameRow(
                        game = g,
                        brand = brand,
                        embedded = true,
                        onOpen = { onOpenGame(g) },
                        onToggleKeep = { onToggleKeep(g.id) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LeagueGameRow(
    game: LgGame,
    brand: BrandConfig,
    embedded: Boolean = false,
    onOpen: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onToggleKeep: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val containerModifier = if (embedded) {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1A1A1A))
            .combinedClickable(
                onClick = onOpen,
                onLongClick = onLongClick?.let { cb -> { haptics.performHapticFeedback(HapticFeedbackType.LongPress); cb() } },
            )
            .padding(12.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .smokedSurface(shape = RoundedCornerShape(PhoneTokens.CARD_RADIUS.dp), elevation = 6.dp)
            .combinedClickable(
                onClick = onOpen,
                onLongClick = onLongClick?.let { cb -> { haptics.performHapticFeedback(HapticFeedbackType.LongPress); cb() } },
            )
            .padding(14.dp)
    }

    Column(modifier = containerModifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${BerlinTime.shortWeekday(BerlinTime.tvDay(game.kickoff))} ${BerlinTime.clock(game.kickoff)}",
                    fontFamily = StubsFonts.BarlowSemiCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = StubsColors.EyebrowLeague,
                )
                game.stakes?.let { s ->
                    Text(
                        text = (brand.leaguesStakes[s] ?: s).uppercase(),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = StubsColors.Red,
                    )
                }
                if (game.tier != null) {
                    Slashes(count = if (game.tier == "make_time") 3 else 2, height = 9.dp)
                }
            }
            Icon(
                imageVector = if (game.starred) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = "Keep",
                tint = if (game.starred) StubsColors.Red else StubsColors.Muted,
                modifier = Modifier.size(20.dp).clickable(onClick = onToggleKeep),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Crest(url = game.first.crest, abbr = game.first.code, size = 24.dp, accentHex = game.first.colour)
            Text(
                text = "${game.first.short} ${game.sep} ${game.second.short}",
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = StubsColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Crest(url = game.second.crest, abbr = game.second.code, size = 24.dp, accentHex = game.second.colour)
        }
        game.why?.takeIf { it.isNotBlank() }?.let { why ->
            Spacer(Modifier.height(6.dp))
            Text(
                text = why,
                fontFamily = StubsFonts.Barlow,
                fontSize = 12.sp,
                color = StubsColors.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StandingsTableList(
    table: CompetitionTable,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = PhoneTokens.SIDE_PADDING.dp,
            end = PhoneTokens.SIDE_PADDING.dp,
            bottom = (PhoneTokens.DOCK_HEIGHT + 34).dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier,
    ) {
        items(table.groups, key = { it.id }) { group ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .smokedSurface(shape = RoundedCornerShape(PhoneTokens.CARD_RADIUS.dp), elevation = 6.dp)
                    .padding(vertical = 12.dp, horizontal = 14.dp),
            ) {
                if (!group.name.isNullOrBlank()) {
                    Text(
                        text = group.name.uppercase(),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = StubsColors.Muted,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                ) {
                    Text("#", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = StubsColors.Muted, modifier = Modifier.width(24.dp))
                    Text("TEAM", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = StubsColors.Muted, modifier = Modifier.weight(1f))
                    if (table.isNfl) {
                        Text("W-L", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(48.dp))
                        Text("DIFF", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(44.dp))
                    } else {
                        Text("P", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(28.dp))
                        Text("GD", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                        Text("PTS", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = StubsColors.Paper, textAlign = TextAlign.End, modifier = Modifier.width(36.dp))
                    }
                }
                HorizontalDivider(color = StubsColors.Divider)

                group.rows.forEach { row ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(18.dp)
                                .clip(CircleShape)
                                .background(row.zoneColor?.let { Color(it) } ?: Color.Transparent),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(row.rank.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Muted, modifier = Modifier.width(18.dp))
                        Crest(url = row.crest, abbr = row.code, size = 22.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(row.name, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = StubsColors.Paper, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        if (table.isNfl) {
                            Text(row.nflRecord, fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Paper, textAlign = TextAlign.End, modifier = Modifier.width(48.dp))
                            Text(if (row.diff > 0) "+${row.diff}" else row.diff.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontSize = 13.sp, color = StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(44.dp))
                        } else {
                            Text(row.played.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontSize = 13.sp, color = StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(28.dp))
                            Text(if (row.gd > 0) "+${row.gd}" else row.gd.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontSize = 13.sp, color = StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                            Text(row.points.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper, textAlign = TextAlign.End, modifier = Modifier.width(36.dp))
                        }
                    }
                    HorizontalDivider(color = StubsColors.Divider.copy(alpha = 0.45f))
                }
            }
        }
    }
}
