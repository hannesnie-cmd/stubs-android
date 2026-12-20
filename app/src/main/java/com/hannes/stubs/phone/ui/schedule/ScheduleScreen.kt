package com.hannes.stubs.phone.ui.schedule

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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.state.StubsUiState
import com.hannes.stubs.phone.ui.theme.Atmosphere
import com.hannes.stubs.phone.ui.theme.ChannelPill
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.Lightsaber
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import java.time.Instant
import java.time.LocalDate

@Composable
fun ScheduleScreen(
    state: StubsUiState,
    viewModel: StubsAppViewModel,
) {
    val now = remember(state.games) { Instant.now() }
    val today = remember(now) { BerlinTime.tvDay(now) }
    val days = remember(today) { (0L..6L).map { today.plusDays(it) } }
    var selectedDay by remember { mutableStateOf(today) }
    var mineOnly by remember { mutableStateOf(false) }

    val dayGames = remember(state.games, selectedDay, mineOnly) {
        state.games
            .filter { g ->
                val d = g.kickoff?.let { BerlinTime.tvDay(it) } ?: today
                d == selectedDay && (!mineOnly || g.mine || g.starred)
            }
            .sortedBy { it.kickoff ?: Instant.MAX }
    }

    Box(modifier = Modifier.fillMaxSize().background(StubsColors.Bg)) {
        Atmosphere(opacity = 0.16f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Header + Settings gear
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 14.dp),
            ) {
                Text(
                    text = state.brand.phoneWord("schedule").uppercase(),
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

            // Segmented control: All / My Games
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp)
                    .height(PhoneTokens.SEGMENT_HEIGHT.dp)
                    .smokedSurface(shape = CircleShape, elevation = 4.dp)
                    .padding(3.dp),
            ) {
                SegmentChip(
                    label = state.brand.phoneWord("all"),
                    selected = !mineOnly,
                    onClick = { mineOnly = false },
                    modifier = Modifier.weight(1f),
                )
                SegmentChip(
                    label = state.brand.phoneWord("mine"),
                    selected = mineOnly,
                    onClick = { mineOnly = true },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(14.dp))

            // 7-day horizontal date strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = PhoneTokens.SIDE_PADDING.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(days, key = { it.toString() }) { day ->
                    val selected = day == selectedDay
                    val count = state.games.count { g ->
                        val d = g.kickoff?.let { BerlinTime.tvDay(it) } ?: today
                        d == day && (!mineOnly || g.mine || g.starred)
                    }
                    DayPill(
                        day = day,
                        isToday = day == today,
                        selected = selected,
                        gameCount = count,
                        onClick = { selectedDay = day },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (dayGames.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 32.dp),
                ) {
                    Text(
                        text = state.brand.phoneWord("day_empty"),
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
                    items(dayGames, key = { it.tvgId }) { game ->
                        FixtureCard(
                            game = game,
                            brand = state.brand,
                            isLive = game.isLive(now),
                            onOpenBriefing = { viewModel.openBriefing(game) },
                            onWatch = { viewModel.launchPlayer(game) },
                            onToggleKeep = { viewModel.toggleKeepGame(game.tvgId) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(if (selected) StubsColors.Paper else Color.Transparent)
            .clickable(onClick = onClick),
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

@Composable
private fun DayPill(
    day: LocalDate,
    isToday: Boolean,
    selected: Boolean,
    gameCount: Int,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .width(58.dp)
            .height(PhoneTokens.DAY_STRIP_HEIGHT.dp)
            .smokedSurface(
                shape = RoundedCornerShape(PhoneTokens.DAY_STRIP_RADIUS.dp),
                elevation = if (selected) 8.dp else 2.dp,
                highlightColor = if (selected) StubsColors.Paper else null,
            )
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        Text(
            text = if (isToday) "TODAY" else BerlinTime.shortWeekday(day),
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.6.sp,
            color = if (selected) StubsColors.Paper else StubsColors.Muted,
        )
        Text(
            text = day.dayOfMonth.toString(),
            fontFamily = StubsFonts.BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = PhoneTokens.DAY_NUMBER.sp,
            color = if (selected) StubsColors.Paper else StubsColors.TabInactive,
        )
        Spacer(Modifier.height(2.dp))
        if (selected) {
            Lightsaber(width = 24.dp, height = 2.5.dp)
        } else if (gameCount > 0) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(StubsColors.Hairline),
            )
        }
    }
}

@Composable
fun FixtureCard(
    game: Game,
    brand: com.hannes.stubs.phone.core.BrandConfig,
    isLive: Boolean,
    onOpenBriefing: () -> Unit,
    onWatch: () -> Unit,
    onToggleKeep: () -> Unit,
) {
    val (line1, line2) = game.displayMatchup(brand)
    val timeText = if (isLive) "LIVE" else game.kickoff?.let { BerlinTime.clock(it) } ?: "TBD"
    val league = game.competitionShort ?: game.competition?.uppercase().orEmpty()
    val playable = game.playable().isNotEmpty() || game.free.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .smokedSurface(
                shape = RoundedCornerShape(PhoneTokens.CARD_RADIUS.dp),
                elevation = 8.dp,
                highlightColor = if (isLive) StubsColors.Red else null,
            )
            .clickable(onClick = onOpenBriefing)
            .padding(16.dp),
    ) {
        // Eyebrow row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = league,
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = PhoneTokens.ROW_EYEBROW.sp,
                    letterSpacing = 0.8.sp,
                    color = StubsColors.EyebrowLeague,
                )
                if (game.tier != null) {
                    Slashes(count = if (game.tier == "make_time") 3 else 2, height = 9.dp)
                }
                if (game.mine) {
                    Text(
                        text = "MY TEAM",
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = StubsColors.Red,
                    )
                }
            }
            Text(
                text = timeText,
                fontFamily = StubsFonts.BarlowSemiCondensed,
                fontWeight = FontWeight.Bold,
                fontSize = PhoneTokens.ROW_TIME.sp,
                color = if (isLive) StubsColors.Red else StubsColors.Paper,
            )
        }

        Spacer(Modifier.height(10.dp))

        // Teams + Crests
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Crest(
                        url = if (game.awayFirst(brand)) game.awayCrest else game.homeCrest,
                        abbr = if (game.awayFirst(brand)) (game.awayAbbr ?: line1.take(3)) else (game.homeAbbr ?: line1.take(3)),
                        size = PhoneTokens.ROW_CREST.dp,
                    )
                    Text(
                        text = line1,
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = PhoneTokens.ROW_TEAM.sp,
                        color = StubsColors.Paper,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!line2.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Crest(
                            url = if (game.awayFirst(brand)) game.homeCrest else game.awayCrest,
                            abbr = if (game.awayFirst(brand)) (game.homeAbbr ?: line2.take(3)) else (game.awayAbbr ?: line2.take(3)),
                            size = PhoneTokens.ROW_CREST.dp,
                        )
                        Text(
                            text = line2,
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = PhoneTokens.ROW_TEAM.sp,
                            color = StubsColors.Paper,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Right actions: Watch button + Keep bookmark
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (playable) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isLive) StubsColors.Red else Color(0xFF232323))
                            .clickable(onClick = onWatch)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Watch",
                            tint = StubsColors.Paper,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "Watch",
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = StubsColors.Paper,
                        )
                    }
                }
                Icon(
                    imageVector = if (game.starred || game.mine) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Keep game",
                    tint = if (game.starred || game.mine) StubsColors.Red else StubsColors.Muted,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onToggleKeep),
                )
            }
        }

        // Story/summary + channel pill footer
        val sub = game.summary ?: game.aim ?: game.story
        if (!sub.isNullOrBlank() || game.channel.name.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = sub.orEmpty(),
                    fontFamily = StubsFonts.Barlow,
                    fontSize = 13.sp,
                    color = StubsColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                if (game.channel.name.isNotBlank()) {
                    ChannelPill(name = game.channel.name, isLive = isLive)
                }
            }
        }
    }
}
