package com.hannes.stubs.phone.ui.schedule

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Description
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.GameWindow
import com.hannes.stubs.phone.core.HeroArtIndex
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.pickHeroArt
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.state.StubsUiState
import com.hannes.stubs.phone.ui.theme.Atmosphere
import com.hannes.stubs.phone.ui.theme.ChannelPill
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.DirectionalSwapContent
import com.hannes.stubs.phone.ui.theme.GlassCircleButton
import com.hannes.stubs.phone.ui.theme.GlassPill
import com.hannes.stubs.phone.ui.theme.HeroBackdrop
import com.hannes.stubs.phone.ui.theme.Lightsaber
import com.hannes.stubs.phone.ui.theme.PaperPill
import com.hannes.stubs.phone.ui.theme.SlantTitle
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import com.hannes.stubs.phone.ui.theme.stubsPressScale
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
    var lastDay by remember { mutableStateOf(today) }
    var mineOnly by remember { mutableStateOf(false) }

    val dayCounts = remember(state.games, days, mineOnly) {
        days.associateWith { d ->
            state.games.count { g ->
                val gd = g.kickoff?.let { BerlinTime.tvDay(it) } ?: today
                gd == d && (!mineOnly || g.mine || g.starred)
            }
        }
    }

    val dayGames = remember(state.games, selectedDay, mineOnly) {
        state.games
            .filter { g ->
                val d = g.kickoff?.let { BerlinTime.tvDay(it) } ?: today
                d == selectedDay && (!mineOnly || g.mine || g.starred)
            }
            .sortedBy { it.kickoff ?: Instant.MAX }
    }
    val dayWindows = remember(state.windows, selectedDay) {
        state.windows.filter { w ->
            val d = w.start?.let { BerlinTime.tvDay(it) } ?: return@filter false
            d == selectedDay
        }
    }
    val featureGame = remember(dayGames) {
        dayGames.firstOrNull { it.hero } ?: dayGames.firstOrNull { it.mine } ?: dayGames.firstOrNull()
    }
    val listGames = remember(dayGames, featureGame) {
        if (dayGames.size > 1 && featureGame != null) dayGames.filter { it.tvgId != featureGame.tvgId } else dayGames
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
                GlassCircleButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    size = PhoneTokens.GEAR.dp,
                    onClick = viewModel::openSettings,
                )
            }

            // Segmented control: All / My Games
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp)
                    .height(PhoneTokens.SEGMENT_HEIGHT.dp)
                    .smokedSurface(shape = CircleShape, elevation = 6.dp)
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

            // 7-day horizontal date strip (empty days dimmed & disabled)
            LazyRow(
                contentPadding = PaddingValues(horizontal = PhoneTokens.SIDE_PADDING.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(days, key = { it.toString() }) { day ->
                    val selected = day == selectedDay
                    val count = dayCounts[day] ?: 0
                    DayPill(
                        day = day,
                        isToday = day == today,
                        selected = selected,
                        gameCount = count,
                        onClick = {
                            if (count > 0 || selected) {
                                lastDay = selectedDay
                                selectedDay = day
                            }
                        },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            DirectionalSwapContent(
                targetState = selectedDay,
                direction = if (!selectedDay.isBefore(lastDay)) 1 else -1,
                label = "schedule_day",
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { _ ->
                if (dayGames.isEmpty() && dayWindows.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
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
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        if (featureGame != null && dayGames.size > 1) {
                            item(key = "feature_${featureGame.tvgId}") {
                                ScheduleFeatureCard(
                                    game = featureGame,
                                    brand = state.brand,
                                    heroArt = state.heroArt,
                                    isLive = featureGame.isLive(now),
                                    onWatch = { viewModel.launchPlayer(featureGame) },
                                    onBriefing = { viewModel.openBriefing(featureGame) },
                                    onLongClick = { viewModel.openGameMenu(featureGame) },
                                )
                            }
                        }

                        items(dayWindows, key = { "win_${it.id}" }) { win ->
                            KonferenzWindowRow(
                                window = win,
                                brand = state.brand,
                                isLive = win.isLive(now),
                                onWatch = {
                                    val first = win.copies.firstOrNull() ?: return@KonferenzWindowRow
                                    viewModel.launchPlayer(
                                        Game(
                                            tvgId = win.id,
                                            title = win.label,
                                            channel = first,
                                            copies = win.copies,
                                            kickoff = win.start,
                                            end = win.end,
                                            competition = win.competition,
                                        )
                                    )
                                },
                            )
                        }

                        items(listGames, key = { it.tvgId }) { game ->
                            FixtureCard(
                                game = game,
                                brand = state.brand,
                                heroArt = state.heroArt,
                                isLive = game.isLive(now),
                                onOpenBriefing = { viewModel.openBriefing(game) },
                                onWatch = { viewModel.launchPlayer(game) },
                                onToggleKeep = { viewModel.toggleKeepGame(game.tvgId) },
                                onLongClick = { viewModel.openGameMenu(game) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ScheduleFeatureCard(
    game: Game,
    brand: BrandConfig,
    heroArt: HeroArtIndex?,
    isLive: Boolean,
    onWatch: () -> Unit,
    onBriefing: () -> Unit,
    onLongClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val (l1, l2) = game.displayMatchup(brand)
    val sep = game.matchupSeparator(brand)
    val pick = remember(game, heroArt) {
        pickHeroArt(heroArt, tier = 1, clubs = listOfNotNull(game.home?.id, game.away?.id), competitionKey = game.competitionKey, sport = game.sport)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
            .smokedSurface(
                shape = RoundedCornerShape(22.dp),
                elevation = 12.dp,
                highlightColor = if (isLive) StubsColors.Red else null,
            )
            .combinedClickable(
                onClick = onBriefing,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            ),
    ) {
        HeroBackdrop(
            pick = pick,
            fallbackUrl = game.background,
            fallbackRes = R.drawable.onb_hero_floodlights,
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier.fillMaxSize().padding(18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isLive) {
                    Text(
                        text = brand.stubWord("live"),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = StubsColors.Paper,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(StubsColors.Red).padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = (game.competitionShort ?: game.competition.orEmpty()).uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = StubsColors.EyebrowLeague,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (game.tier != null) {
                    Slashes(count = if (game.tier == "make_time") 3 else 2, height = 9.dp)
                }
                Spacer(Modifier.weight(1f))
                (game.broadcaster ?: game.channel.name).takeIf { it.isNotBlank() }?.let { ch ->
                    ChannelPill(name = ch, logoUrl = heroArt?.broadcasterLogo(ch), isLive = isLive)
                }
            }
            Spacer(Modifier.height(6.dp))
            SlantTitle(line1 = l1, separator = sep, line2 = l2, maxFontSize = 36f, minFontSize = 26f)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PaperPill(text = if (isLive) brand.stubWord("watch_live") else brand.stubWord("watch_short"), icon = Icons.Rounded.PlayArrow, height = 38.dp, onClick = onWatch)
                GlassPill(text = brand.stubWord("briefing_short"), icon = Icons.Rounded.Description, height = 38.dp, onClick = onBriefing)
            }
        }
    }
}

@Composable
private fun KonferenzWindowRow(
    window: GameWindow,
    brand: BrandConfig,
    isLive: Boolean,
    onWatch: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .smokedSurface(
                shape = RoundedCornerShape(PhoneTokens.CARD_RADIUS.dp),
                elevation = 8.dp,
                highlightColor = if (isLive) StubsColors.Red else null,
            )
            .background(
                Brush.horizontalGradient(
                    0f to StubsColors.Red.copy(alpha = 0.24f),
                    0.55f to Color.Transparent,
                )
            )
            .stubsPressScale(pressedScale = 0.97f, onClick = onWatch)
            .padding(16.dp),
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Slashes(count = 3, height = 9.dp)
                Text(
                    text = (brand.windowMarkers["football"] ?: "KONFERENZ").uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = StubsColors.Red,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = window.label,
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 21.sp,
                color = StubsColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${window.children.size} games · ${window.start?.let { BerlinTime.clock(it) }.orEmpty()}",
                fontFamily = StubsFonts.Barlow,
                fontSize = 12.sp,
                color = StubsColors.Muted,
            )
        }
        PaperPill(text = brand.stubWord("watch_short"), icon = Icons.Rounded.PlayArrow, height = 36.dp, onClick = onWatch)
    }
}

@Composable
private fun SegmentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(if (selected) StubsColors.Paper else Color.Transparent, label = "seg_bg")
    val fg by animateColorAsState(if (selected) StubsColors.Bg else StubsColors.TabInactive, label = "seg_fg")
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(bg)
            .stubsPressScale(pressedScale = 0.96f, onClick = onClick),
    ) {
        Text(
            text = label,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = fg,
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
    val hasGames = gameCount > 0 || selected
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .width(58.dp)
            .height(PhoneTokens.DAY_STRIP_HEIGHT.dp)
            .alpha(if (hasGames) 1f else 0.42f)
            .smokedSurface(
                shape = RoundedCornerShape(PhoneTokens.DAY_STRIP_RADIUS.dp),
                elevation = if (selected) 8.dp else 2.dp,
                highlightColor = if (selected) StubsColors.Paper else null,
            )
            .clickable(enabled = hasGames, onClick = onClick)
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FixtureCard(
    game: Game,
    brand: BrandConfig,
    heroArt: HeroArtIndex? = null,
    isLive: Boolean,
    onOpenBriefing: () -> Unit,
    onWatch: () -> Unit,
    onToggleKeep: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val haptics = LocalHapticFeedback.current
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
            .combinedClickable(
                onClick = onOpenBriefing,
                onLongClick = onLongClick?.let { cb ->
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        cb()
                    }
                },
            )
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
                            .background(if (isLive) StubsColors.Paper else Color(0xFF232323))
                            .stubsPressScale(pressedScale = 0.94f, onClick = onWatch)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Watch",
                            tint = if (isLive) StubsColors.Bg else StubsColors.Paper,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "Watch",
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isLive) StubsColors.Bg else StubsColors.Paper,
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
                    ChannelPill(name = game.channel.name, logoUrl = heroArt?.broadcasterLogo(game.channel.name), isLive = isLive)
                }
            }
        }
    }
}
