package com.hannes.stubs.phone.ui.leagues

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.CompetitionTable
import com.hannes.stubs.phone.core.LgGame
import com.hannes.stubs.phone.core.LgItem
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.state.StubsUiState
import com.hannes.stubs.phone.ui.theme.Atmosphere
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface

private enum class LeagueSubTab { FIXTURES, TABLE, TEAMS }

@Composable
fun LeaguesScreen(
    state: StubsUiState,
    viewModel: StubsAppViewModel,
) {
    val rows = state.leagues?.rows.orEmpty()
    var selectedSlug by remember(rows) { mutableStateOf(rows.firstOrNull()?.slug.orEmpty()) }
    var subTab by remember { mutableStateOf(LeagueSubTab.FIXTURES) }
    val activeRow = rows.find { it.slug == selectedSlug } ?: rows.firstOrNull()

    LaunchedEffect(activeRow?.slug, subTab) {
        val slug = activeRow?.slug ?: return@LaunchedEffect
        if (subTab == LeagueSubTab.TABLE) {
            viewModel.ensureTableLoaded(slug)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(StubsColors.Bg)) {
        Atmosphere(opacity = 0.16f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 14.dp),
            ) {
                Text(
                    text = state.brand.phoneWord("leagues").uppercase(),
                    fontFamily = StubsFonts.ArchivoBlack,
                    fontSize = 22.sp,
                    letterSpacing = 0.8.sp,
                    color = StubsColors.Paper,
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(PhoneTokens.GEAR.dp)
                        .smokedSurface(shape = CircleShape, elevation = 6.dp)
                        .clickable(onClick = viewModel::openSettings),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = StubsColors.Paper,
                        modifier = Modifier.size(19.dp),
                    )
                }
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

            // League selector rail
            LazyRow(
                contentPadding = PaddingValues(horizontal = PhoneTokens.SIDE_PADDING.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(rows, key = { it.slug }) { row ->
                    val selected = row.slug == activeRow?.slug
                    val logoUrl = row.logo ?: state.heroArt?.leagueLogo(row.slug)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .smokedSurface(
                                shape = CircleShape,
                                elevation = if (selected) 8.dp else 2.dp,
                                highlightColor = if (selected) StubsColors.Red else null,
                            )
                            .clickable { selectedSlug = row.slug }
                            .padding(horizontal = 14.dp),
                    ) {
                        if (!logoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = logoUrl,
                                contentDescription = row.label,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = row.label,
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) StubsColors.Paper else StubsColors.TabInactive,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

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
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(if (selected) StubsColors.Paper else Color.Transparent)
                            .clickable { subTab = tab },
                    ) {
                        Text(
                            text = label,
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) StubsColors.Bg else StubsColors.TabInactive,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            when (subTab) {
                LeagueSubTab.FIXTURES -> {
                    val itemsList = activeRow?.items.orEmpty()
                    if (itemsList.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxWidth().weight(1f).padding(32.dp),
                        ) {
                            Text(
                                text = state.brand.phoneWord("leagues_empty"),
                                fontFamily = StubsFonts.Barlow,
                                fontSize = 15.sp,
                                color = StubsColors.Muted,
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = PhoneTokens.SIDE_PADDING.dp,
                                end = PhoneTokens.SIDE_PADDING.dp,
                                bottom = (PhoneTokens.DOCK_HEIGHT + 34).dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            items(itemsList, key = { it.id }) { item ->
                                when (item) {
                                    is LgItem.SingleGame -> LeagueGameRow(
                                        game = item.game,
                                        onToggleKeep = { viewModel.toggleKeepGame(item.game.id) },
                                    )
                                    is LgItem.Slot -> Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .smokedSurface(shape = RoundedCornerShape(PhoneTokens.CARD_RADIUS.dp))
                                            .padding(14.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = item.slot.konferenz?.label ?: "ALL AT ONCE",
                                                fontFamily = StubsFonts.Barlow,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                letterSpacing = 0.8.sp,
                                                color = StubsColors.Red,
                                            )
                                            Text(
                                                text = BerlinTime.clock(item.slot.kickoff),
                                                fontFamily = StubsFonts.BarlowSemiCondensed,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = StubsColors.Paper,
                                            )
                                        }
                                        item.slot.games.forEach { g ->
                                            LeagueGameRow(
                                                game = g,
                                                embedded = true,
                                                onToggleKeep = { viewModel.toggleKeepGame(g.id) },
                                            )
                                        }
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
                            modifier = Modifier.fillMaxWidth().weight(1f),
                        ) {
                            CircularProgressIndicator(color = StubsColors.Red)
                        }
                        table == null -> Box(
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
                        else -> StandingsTableList(
                            table = table,
                            modifier = Modifier.weight(1f),
                        )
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
                        modifier = Modifier.weight(1f),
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

@Composable
private fun LeagueGameRow(
    game: LgGame,
    embedded: Boolean = false,
    onToggleKeep: () -> Unit,
) {
    val containerModifier = if (embedded) {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1A1A1A))
            .padding(12.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .smokedSurface(shape = RoundedCornerShape(PhoneTokens.CARD_RADIUS.dp), elevation = 6.dp)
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
                        text = s.uppercase(),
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

                // Header row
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
                        Text(
                            text = row.rank.toString(),
                            fontFamily = StubsFonts.BarlowSemiCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = StubsColors.Muted,
                            modifier = Modifier.width(18.dp),
                        )
                        Crest(url = row.crest, abbr = row.code, size = 22.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = row.name,
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = StubsColors.Paper,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (table.isNfl) {
                            Text(row.nflRecord, fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Paper, textAlign = TextAlign.End, modifier = Modifier.width(48.dp))
                            Text(
                                text = if (row.diff > 0) "+${row.diff}" else row.diff.toString(),
                                fontFamily = StubsFonts.BarlowSemiCondensed,
                                fontSize = 13.sp,
                                color = StubsColors.Muted,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(44.dp),
                            )
                        } else {
                            Text(row.played.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontSize = 13.sp, color = StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(28.dp))
                            Text(
                                text = if (row.gd > 0) "+${row.gd}" else row.gd.toString(),
                                fontFamily = StubsFonts.BarlowSemiCondensed,
                                fontSize = 13.sp,
                                color = StubsColors.Muted,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(34.dp),
                            )
                            Text(row.points.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper, textAlign = TextAlign.End, modifier = Modifier.width(36.dp))
                        }
                    }
                    HorizontalDivider(color = StubsColors.Divider.copy(alpha = 0.45f))
                }
            }
        }
    }
}
