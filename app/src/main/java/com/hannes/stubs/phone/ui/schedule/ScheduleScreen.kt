package com.hannes.stubs.phone.ui.schedule

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.GameWindow
import com.hannes.stubs.phone.core.HeroArtIndex
import com.hannes.stubs.phone.core.HeroArtPick
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.pickHeroArt
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.state.StubsUiState
import com.hannes.stubs.phone.ui.theme.ChannelPill
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.HeroBackdrop
import com.hannes.stubs.phone.ui.theme.PaperPill
import com.hannes.stubs.phone.ui.theme.PosterTitle
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.StubsImage
import com.hannes.stubs.phone.ui.theme.TierSlashes
import com.hannes.stubs.phone.ui.theme.TopRow
import com.hannes.stubs.phone.ui.theme.slant
import com.hannes.stubs.phone.ui.theme.smokedSurface
import com.hannes.stubs.phone.ui.theme.stubsPressScale
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val fullWeekdayFmt = DateTimeFormatter.ofPattern("EEEE", Locale.UK)

/**
 * Schedule (exact port of iOS `ScheduleView.swift` "day poster"):
 *   - Edge-to-edge day poster (`SchedulePoster`) with left-aligned `60sp` `PosterTitle`
 *   - Unified 7-day smoked glass capsule (`DayChips`) with solid Paper active thumb
 *   - Inset-grouped frosted day card (`ScheduleRow` + `KonferenzWindowRow`) flowing into upcoming days
 *   - Pinned `TopRow` (`STUBS ///` wordmark + compact `All | My Games` capsule)
 */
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

    val dayCounts = remember(state.games, days, mineOnly) {
        days.associateWith { d ->
            state.games.count { g ->
                val gd = g.kickoff?.let { BerlinTime.tvDay(it) } ?: today
                gd == d && (!mineOnly || g.mine || g.starred)
            }
        }
    }

    val gamesByDay = remember(state.games, mineOnly, today) {
        state.games
            .filter { !mineOnly || it.mine || it.starred }
            .groupBy { g -> g.kickoff?.let { BerlinTime.tvDay(it) } ?: today }
            .mapValues { (_, list) -> list.sortedBy { it.kickoff ?: Instant.MAX } }
    }
    val windowsByDay = remember(state.windows) {
        state.windows.mapNotNull { w ->
            val d = w.start?.let { BerlinTime.tvDay(it) } ?: return@mapNotNull null
            d to w
        }.groupBy({ it.first }, { it.second })
    }

    val effectiveDay = remember(days, selectedDay, gamesByDay) {
        days.firstOrNull { !it.isBefore(selectedDay) && !gamesByDay[it].isNullOrEmpty() } ?: selectedDay
    }
    val dayGames = gamesByDay[effectiveDay].orEmpty()
    val dayWindows = windowsByDay[effectiveDay].orEmpty()
    val featureGame = remember(dayGames) {
        dayGames.firstOrNull { it.hero } ?: dayGames.firstOrNull { it.mine } ?: dayGames.firstOrNull()
    }
    val laterDays = remember(days, effectiveDay, gamesByDay) {
        days.filter { it.isAfter(effectiveDay) && !gamesByDay[it].isNullOrEmpty() }
    }

    val featurePick = remember(featureGame, state.heroArt) {
        if (featureGame == null) HeroArtPick.None
        else pickHeroArt(
            state.heroArt,
            tier = 1,
            clubs = listOfNotNull(featureGame.home?.id, featureGame.away?.id),
            competitionKey = featureGame.competitionKey,
            sport = featureGame.sport,
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(StubsColors.Bg)) {
        val screenW = maxWidth

        // Ambient colour wash (exact port of iOS ScheduleView.wash): blurs poster backdrop behind frosted cards
        ScheduleAmbientWash(
            pick = featurePick,
            fallbackUrl = featureGame?.background,
            modifier = Modifier.fillMaxSize(),
        )

        LazyColumn(
            contentPadding = PaddingValues(bottom = (PhoneTokens.DOCK_HEIGHT + PhoneTokens.DOCK_BOTTOM + 36).dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // 1. Edge-to-edge Schedule Poster
            item(key = "schedule_poster") {
                if (featureGame != null) {
                    SchedulePoster(
                        game = featureGame,
                        brand = state.brand,
                        heroArt = state.heroArt,
                        pick = featurePick,
                        isLive = featureGame.isLive(now),
                        availableWidth = screenW - (PhoneTokens.SIDE_PADDING * 2).dp,
                        onOpen = { viewModel.openBriefing(featureGame) },
                        onLongClick = { viewModel.openGameMenu(featureGame) },
                    )
                } else {
                    Spacer(Modifier.height(120.dp))
                }
            }

            // 2. Unified 7-day glass capsule (exact port of iOS DayChips)
            item(key = "day_chips") {
                DayChips(
                    days = days,
                    today = today,
                    selected = effectiveDay,
                    hasGames = { (dayCounts[it] ?: 0) > 0 },
                    onSelect = { selectedDay = it },
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
                Spacer(Modifier.height(14.dp))
            }

            // 3. Selected day frosted inset-grouped sheet
            if (dayGames.isEmpty() && dayWindows.isEmpty()) {
                item(key = "empty_day") {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 48.dp),
                    ) {
                        Text(
                            text = state.brand.phoneWord("day_empty"),
                            fontFamily = StubsFonts.Barlow,
                            fontSize = 15.sp,
                            color = StubsColors.Muted,
                        )
                    }
                }
            } else {
                item(key = "day_sheet_$effectiveDay") {
                    DaySheet(
                        games = dayGames,
                        windows = dayWindows,
                        brand = state.brand,
                        heroArt = state.heroArt,
                        now = now,
                        onOpenBriefing = viewModel::openBriefing,
                        onWatch = viewModel::launchPlayer,
                        onLongClick = viewModel::openGameMenu,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }

            // 4. Subsequent days under sheared condensed weekday headers
            laterDays.forEach { d ->
                item(key = "heading_$d") {
                    Text(
                        text = d.format(fullWeekdayFmt).uppercase(),
                        fontFamily = StubsFonts.BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = 34.sp,
                        color = StubsColors.Paper,
                        modifier = Modifier
                            .padding(horizontal = (PhoneTokens.SIDE_PADDING + 6).dp)
                            .padding(top = 26.dp, bottom = 12.dp)
                            .slant(),
                    )
                }
                item(key = "sheet_$d") {
                    DaySheet(
                        games = gamesByDay[d].orEmpty(),
                        windows = windowsByDay[d].orEmpty(),
                        brand = state.brand,
                        heroArt = state.heroArt,
                        now = now,
                        onOpenBriefing = viewModel::openBriefing,
                        onWatch = viewModel::launchPlayer,
                        onLongClick = viewModel::openGameMenu,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }
        }

        // 5. Pinned TopRow with Wordmark left + compact MineAllToggle capsule right (light vignette)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to StubsColors.Bg.copy(alpha = 0.56f),
                        0.60f to StubsColors.Bg.copy(alpha = 0.22f),
                        1f to Color.Transparent,
                    )
                )
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 16.dp),
        ) {
            TopRow {
                MineAllToggle(
                    mineOnly = mineOnly,
                    mineLabel = state.brand.phoneWord("mine").ifBlank { "My Games" },
                    allLabel = state.brand.phoneWord("all").ifBlank { "All" },
                    onToggle = { mineOnly = it },
                )
            }
        }
    }
}

@Composable
private fun ScheduleAmbientWash(
    pick: HeroArtPick,
    fallbackUrl: String?,
    modifier: Modifier = Modifier,
) {
    val bgUrl = when (pick) {
        is HeroArtPick.Cutout -> pick.crestBg
        is HeroArtPick.Competition -> pick.bg
        HeroArtPick.None -> fallbackUrl
    }
    Box(modifier = modifier) {
        if (!bgUrl.isNullOrBlank()) {
            StubsImage(
                url = bgUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.56f)
                    .blur(radius = 52.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded),
            )
        }
        // Subtle warm crimson/obsidian ambient gradient so frosted DayChips & DaySheet pop richly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        0.0f to StubsColors.Red.copy(alpha = 0.22f),
                        0.55f to Color(0xFF281216).copy(alpha = 0.16f),
                        1.0f to Color.Transparent,
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to StubsColors.Bg.copy(alpha = 0.25f),
                        0.42f to StubsColors.Bg.copy(alpha = 0.34f),
                        0.82f to StubsColors.Bg.copy(alpha = 0.72f),
                        1.0f to StubsColors.Bg.copy(alpha = 0.92f),
                    )
                )
        )
    }
}

@Composable
private fun MineAllToggle(
    mineOnly: Boolean,
    mineLabel: String,
    allLabel: String,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .height(PhoneTokens.SEGMENT_HEIGHT.dp)
            .smokedSurface(shape = CircleShape, elevation = 8.dp)
            .padding(3.dp),
    ) {
        ToggleSegment(label = mineLabel, selected = mineOnly, onClick = { onToggle(true) })
        ToggleSegment(label = allLabel, selected = !mineOnly, onClick = { onToggle(false) })
    }
}

@Composable
private fun ToggleSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(if (selected) StubsColors.Paper else Color.Transparent, label = "seg_bg")
    val fg by animateColorAsState(if (selected) StubsColors.Bg else StubsColors.NavInactive, label = "seg_fg")
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height((PhoneTokens.SEGMENT_HEIGHT - 6).dp)
            .clip(CircleShape)
            .background(bg)
            .stubsPressScale(pressedScale = 0.95f, onClick = onClick)
            .padding(horizontal = 13.dp),
    ) {
        Text(
            text = label,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = fg,
            maxLines = 1,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SchedulePoster(
    game: Game,
    brand: BrandConfig,
    heroArt: HeroArtIndex?,
    pick: HeroArtPick,
    isLive: Boolean,
    availableWidth: Dp,
    onOpen: () -> Unit,
    onLongClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val (l1, l2) = game.displayMatchup(brand)
    val sep = if (game.awayFirst(brand)) "@" else "VS"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
            .combinedClickable(
                onClick = onOpen,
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
            cutoutShiftX = 62.dp,
            scrimBottomAlpha = 0.85f,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = PhoneTokens.SIDE_PADDING.dp)
                .padding(bottom = 16.dp),
        ) {
            // Eyebrow: /// MUST WATCH | BUNDESLIGA
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (game.tier != null) {
                    TierSlashes(tier = game.tier, sizeSp = 14f, litColor = StubsColors.Red)
                    Text(
                        text = brand.tierLabel(game.tier).uppercase(),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = (12f * 0.11f).sp,
                        color = StubsColors.Paper,
                        maxLines = 1,
                    )
                    Box(Modifier.width(1.dp).height(11.dp).background(StubsColors.Paper.copy(alpha = 0.30f)))
                }
                Text(
                    text = (game.competitionShort ?: game.competition.orEmpty()).uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    letterSpacing = (12f * 0.11f).sp,
                    color = StubsColors.EyebrowLeague,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(10.dp))

            // 60sp left-aligned 2-line PosterTitle with inline red VS
            PosterTitle(
                line1 = l1,
                separator = sep,
                line2 = l2,
                baseSize = 58f,
                minSize = 30f,
                availableWidth = availableWidth,
            )

            Spacer(Modifier.height(14.dp))

            // When and where (exact port of ScheduleView.swift)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                val timeText = if (isLive) brand.stubWord("live").uppercase()
                else game.kickoff?.let { BerlinTime.clock(it) } ?: "TBD"
                Text(
                    text = timeText,
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = if (isLive) StubsColors.Red else StubsColors.Paper,
                )
                val ch = game.broadcaster ?: game.channel.name
                if (ch.isNotBlank()) {
                    Box(Modifier.width(1.dp).height(14.dp).background(StubsColors.Paper.copy(alpha = 0.40f)))
                    ChannelPill(
                        name = ch,
                        logoUrl = heroArt?.broadcasterLogo(ch),
                        sizeSp = 12f,
                    )
                }
                Spacer(Modifier.weight(1f))
                if (game.starred) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Kept",
                        tint = StubsColors.Red,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DayChips(
    days: List<LocalDate>,
    today: LocalDate,
    selected: LocalDate,
    hasGames: (LocalDate) -> Boolean,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .smokedSurface(
                shape = CircleShape,
                fill = Color(0x8A181216),
                elevation = 10.dp,
            )
            .padding(4.dp),
    ) {
        days.forEach { d ->
            val on = d == selected
            val empty = !hasGames(d)
            val bg by animateColorAsState(if (on) StubsColors.Paper else Color.Transparent, label = "day_bg")
            val fg by animateColorAsState(if (on) StubsColors.Bg else StubsColors.Paper, label = "day_fg")
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(PhoneTokens.DAY_STRIP_HEIGHT.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .alpha(if (empty && !on) 0.36f else 1f)
                    .clickable(enabled = !empty || on) { onSelect(d) },
            ) {
                Text(
                    text = if (d == today) "Today" else BerlinTime.shortWeekday(d).lowercase().replaceFirstChar { it.uppercase() },
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.2.sp,
                    color = fg.copy(alpha = if (on) 0.65f else 0.72f),
                    maxLines = 1,
                )
                Text(
                    text = d.dayOfMonth.toString(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = fg,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DaySheet(
    games: List<Game>,
    windows: List<GameWindow>,
    brand: BrandConfig,
    heroArt: HeroArtIndex?,
    now: Instant,
    onOpenBriefing: (Game) -> Unit,
    onWatch: (Game) -> Unit,
    onLongClick: (Game) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(28.dp)
    val grouped = remember(games) {
        games.groupBy { it.competitionShort ?: it.competition ?: "" }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0x8A1A1418))
            .background(StubsColors.Paper.copy(alpha = 0.055f))
            .border(
                width = 0.85.dp,
                brush = Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = 0.24f),
                    0.45f to Color.White.copy(alpha = 0.09f),
                    1.0f to Color.White.copy(alpha = 0.12f),
                ),
                shape = shape,
            )
            .padding(bottom = 8.dp),
    ) {
        windows.forEach { win ->
            KonferenzWindowRow(
                window = win,
                brand = brand,
                isLive = win.isLive(now),
                onWatch = {
                    val first = win.copies.firstOrNull() ?: return@KonferenzWindowRow
                    onWatch(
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
            HorizontalDivider(
                thickness = 0.5.dp,
                color = StubsColors.Paper.copy(alpha = 0.12f),
                modifier = Modifier.padding(horizontal = 18.dp),
            )
        }

        grouped.entries.forEach { (league, sectionGames) ->
            if (league.isNotBlank()) {
                val logoUrl = remember(sectionGames, league, heroArt) {
                    sectionGames.firstNotNullOfOrNull { heroArt?.logo(it.competitionKey) }
                        ?: heroArt?.leagueLogo(league.lowercase())
                }
                val displayLeague = sectionGames.firstOrNull()?.competition?.takeIf { it.isNotBlank() } ?: league
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(top = 16.dp, bottom = 4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        if (!logoUrl.isNullOrBlank()) {
                            StubsImage(
                                url = logoUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Text(
                            text = displayLeague,
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = StubsColors.Paper.copy(alpha = 0.78f),
                            maxLines = 1,
                        )
                    }
                    sectionGames.firstOrNull { !it.round.isNullOrBlank() }?.round?.let { round ->
                        Text(
                            text = round,
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = StubsColors.Paper.copy(alpha = 0.48f),
                            maxLines = 1,
                        )
                    }
                }
            }
            sectionGames.forEachIndexed { i, g ->
                if (i > 0) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = StubsColors.Paper.copy(alpha = 0.12f),
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                }
                ScheduleRow(
                    game = g,
                    brand = brand,
                    isLive = g.isLive(now),
                    onOpen = { onOpenBriefing(g) },
                    onLongClick = { onLongClick(g) },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ScheduleRow(
    game: Game,
    brand: BrandConfig,
    isLive: Boolean,
    onOpen: () -> Unit,
    onLongClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val (l1, l2) = game.displayMatchup(brand)
    val timeText = if (isLive) brand.stubWord("live").uppercase()
    else game.kickoff?.let { BerlinTime.clock(it) } ?: "TBD"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onOpen,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .padding(horizontal = 18.dp, vertical = 13.dp),
    ) {
        Text(
            text = timeText,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = if (isLive) StubsColors.Red else StubsColors.Paper,
            maxLines = 1,
            modifier = Modifier.width(50.dp),
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Crest(url = game.homeCrest, abbr = game.homeAbbr ?: l1.take(3), size = 24.dp)
                Text(
                    text = l1,
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = StubsColors.Paper,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!l2.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Crest(url = game.awayCrest, abbr = game.awayAbbr ?: l2.take(3), size = 24.dp)
                    Text(
                        text = l2,
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = StubsColors.Paper,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (game.starred) {
                    Icon(Icons.Rounded.Star, contentDescription = "Kept", tint = StubsColors.Red, modifier = Modifier.size(12.dp))
                }
                TierSlashes(tier = game.tier, sizeSp = 15f)
            }
            val ch = game.broadcaster ?: game.channel.name
            if (ch.isNotBlank()) {
                Text(
                    text = ch,
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = StubsColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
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
            .background(
                Brush.horizontalGradient(
                    0f to StubsColors.Red.copy(alpha = 0.22f),
                    0.6f to Color.Transparent,
                )
            )
            .stubsPressScale(pressedScale = 0.98f, onClick = onWatch)
            .padding(horizontal = 18.dp, vertical = 14.dp),
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = (brand.windowMarkers["football"] ?: "KONFERENZ").uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.9.sp,
                    color = StubsColors.Paper,
                    modifier = Modifier
                        .border(1.dp, StubsColors.Red, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
                Text(
                    text = "${window.children.size} MATCHES · ${window.start?.let { BerlinTime.clock(it) }.orEmpty()}".uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.6.sp,
                    color = StubsColors.Muted,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = window.label,
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = StubsColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        PaperPill(
            text = if (isLive) brand.stubWord("watch_live") else brand.stubWord("watch_short"),
            icon = Icons.Rounded.PlayArrow,
            height = 36.dp,
            onClick = onWatch,
        )
    }
}

/**
 * Shared FixtureCard kept exported for callers outside ScheduleScreen.
 */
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = league,
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = PhoneTokens.ROW_EYEBROW.sp,
                    letterSpacing = 0.8.sp,
                    color = StubsColors.EyebrowLeague,
                )
                TierSlashes(tier = game.tier, sizeSp = 12f)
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
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isLive) StubsColors.Red else StubsColors.Paper,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Crest(url = game.homeCrest, abbr = game.homeAbbr ?: line1.take(3), size = 24.dp)
                    Text(line1, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = StubsColors.Paper, maxLines = 1)
                }
                if (!line2.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Crest(url = game.awayCrest, abbr = game.awayAbbr ?: line2.take(3), size = 24.dp)
                        Text(line2, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = StubsColors.Paper, maxLines = 1)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (game.starred) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Keep",
                    tint = if (game.starred) StubsColors.Red else StubsColors.Muted,
                    modifier = Modifier.size(22.dp).clickable(onClick = onToggleKeep),
                )
                if (playable) {
                    PaperPill(text = brand.stubWord("watch_short"), icon = Icons.Rounded.PlayArrow, height = 34.dp, onClick = onWatch)
                }
            }
        }
    }
}
