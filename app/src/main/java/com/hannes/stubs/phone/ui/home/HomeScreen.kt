package com.hannes.stubs.phone.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.AlwaysWords
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.HeroArtPick
import com.hannes.stubs.phone.core.HeroViewModel
import com.hannes.stubs.phone.core.OnSport
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.buildHeroViewModel
import com.hannes.stubs.phone.core.heroLineups
import com.hannes.stubs.phone.core.heroOut
import com.hannes.stubs.phone.core.onOne
import com.hannes.stubs.phone.core.onTop
import com.hannes.stubs.phone.core.pickHeroArt
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.state.StubsUiState
import com.hannes.stubs.phone.ui.theme.ChannelPill
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.GlassCircleButton
import com.hannes.stubs.phone.ui.theme.GlassPill
import com.hannes.stubs.phone.ui.theme.HeroBackdrop
import com.hannes.stubs.phone.ui.theme.PaperPill
import com.hannes.stubs.phone.ui.theme.SlantTitle
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.Wordmark
import com.hannes.stubs.phone.ui.theme.smokedSurface
import com.hannes.stubs.phone.ui.theme.stubsPressScale
import kotlinx.coroutines.delay
import java.time.Instant

@Composable
fun HomeScreen(
    state: StubsUiState,
    viewModel: StubsAppViewModel,
) {
    val now = remember(state.games, state.lineUp) { Instant.now() }
    val heroes = remember(state.homeBlock, state.games) { viewModel.heroList(now) }
    val alwaysWords = remember(state.brand) { AlwaysWords(state.brand.alwaysOn) }
    val sports = remember(state.lineUp, state.interests, state.games, state.highlights, state.watchedHighlights, state.watchedTvChannels, state.alwaysOnEnabled) {
        if (state.alwaysOnEnabled) viewModel.onSports(now) else emptyList()
    }
    var feed by remember(state.alwaysOnEnabled) {
        mutableStateOf(if (state.alwaysOnEnabled && heroes.isEmpty() && sports.isNotEmpty()) HomeFeed.ON_NOW else HomeFeed.GAMES)
    }
    var sportPageTarget by remember { mutableStateOf<OnSport?>(null) }

    val gamePager = rememberPagerState(pageCount = { maxOf(1, heroes.size) })
    val onNowPager = rememberPagerState(pageCount = { maxOf(1, sports.size) })
    val scope = rememberCoroutineScope()

    // Auto-advance game hero pages every 7s while idle on GAMES feed
    LaunchedEffect(feed, heroes.size, gamePager.isScrollInProgress) {
        if (feed == HomeFeed.GAMES && heroes.size > 1 && !gamePager.isScrollInProgress) {
            delay(7_000)
            val next = (gamePager.currentPage + 1) % heroes.size
            gamePager.animateScrollToPage(next)
        }
    }

    val activeGamePair = heroes.getOrNull(gamePager.currentPage)
    val activeGame = activeGamePair?.first
    val activeHeroVm = remember(activeGamePair, state.brand) {
        activeGamePair?.let { (g, blk) -> buildHeroViewModel(g, blk, state.brand, now) }
    }
    val activeBriefing = activeGame?.let { state.briefingsByGameId[it.tvgId] }
    val activeHeroArtPick = remember(activeHeroVm, state.heroArt, activeBriefing) {
        if (activeHeroVm == null) HeroArtPick.None
        else pickHeroArt(
            art = state.heroArt,
            tier = activeHeroVm.tier,
            clubs = activeHeroVm.clubs,
            competitionKey = activeHeroVm.competitionKey,
            sport = activeGame?.sport,
            lineups = heroLineups(activeBriefing),
            out = heroOut(activeBriefing),
        )
    }

    val anyLiveGame = remember(state.games, now) { state.games.any { it.isLive(now) } }
    val comingUp = remember(state.games, activeGame) {
        state.games
            .filter { !it.hasEnded(now) && it.tvgId != activeGame?.tvgId }
            .sortedBy { it.kickoff ?: Instant.MAX }
    }
    val firstDay = remember(comingUp) { comingUp.firstOrNull()?.kickoff?.let { BerlinTime.tvDay(it) } }
    val oneOnNowSport = remember(sports, anyLiveGame) {
        if (!anyLiveGame && sports.isNotEmpty()) onOne(sports) else null
    }
    val selectedSport = sports.getOrNull(onNowPager.currentPage)
    val showOffer = !state.alwaysOnEnabled && !state.alwaysOnOfferDismissed && !anyLiveGame

    Box(modifier = Modifier.fillMaxSize().background(StubsColors.Bg)) {
        // Full-bleed cross-fading hero backdrop (Tier 1 cutout / Club bg / Tier 2 / On Now cover)
        Crossfade(
            targetState = if (feed == HomeFeed.ON_NOW && selectedSport != null) "on:${selectedSport.id}" else "game:${activeGame?.tvgId ?: "empty"}",
            label = "home_backdrop",
            modifier = Modifier.fillMaxSize(),
        ) { key ->
            if (key.startsWith("on:") && selectedSport != null) {
                ChannelBackdrop(
                    picture = resolveChannelPicture(selectedSport.best, state.heroArt, state.games, now),
                    sport = selectedSport.best.sport.ifBlank { selectedSport.sport },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                HeroBackdrop(
                    pick = activeHeroArtPick,
                    fallbackUrl = activeGame?.background ?: state.heroArt?.backdropFor(activeHeroVm?.competitionKey, activeGame?.sport),
                    fallbackRes = R.drawable.onb_hero_floodlights,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = (PhoneTokens.DOCK_HEIGHT + 34).dp),
        ) {
            // Top bar: Wordmark + Settings gear
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 14.dp),
            ) {
                Wordmark(
                    fontSize = PhoneTokens.WORDMARK.sp,
                    showSlashes = true,
                    modifier = Modifier.padding(start = 10.dp),
                )
                GlassCircleButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    size = PhoneTokens.GEAR.dp,
                    onClick = viewModel::openSettings,
                )
            }

            Spacer(Modifier.height(if (feed == HomeFeed.ON_NOW) 128.dp else 108.dp))

            // Hero Pager (Games or On Now)
            if (feed == HomeFeed.ON_NOW && sports.isNotEmpty()) {
                HorizontalPager(
                    state = onNowPager,
                    modifier = Modifier.fillMaxWidth(),
                ) { page ->
                    val s = sports[page]
                    OnNowHeroBlock(
                        sport = s,
                        words = alwaysWords,
                        onPlay = { viewModel.launchAlwaysOn(s.best) },
                        onOpenPage = { sportPageTarget = s },
                    )
                }
                if (sports.size > 1) {
                    SaberPageIndicator(
                        count = sports.size,
                        current = onNowPager.currentPage,
                        modifier = Modifier.padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 14.dp),
                    )
                }
            } else if (heroes.isNotEmpty()) {
                HorizontalPager(
                    state = gamePager,
                    modifier = Modifier.fillMaxWidth(),
                ) { page ->
                    val (g, blk) = heroes[page]
                    val vm = remember(g, blk, state.brand) { buildHeroViewModel(g, blk, state.brand, now) }
                    val bcLogo = remember(vm.broadcaster, state.heroArt) {
                        state.heroArt?.broadcasterLogo(vm.broadcaster)
                    }
                    HeroMatchupBlock(
                        game = g,
                        hero = vm,
                        broadcasterLogoUrl = bcLogo,
                        onWatch = { viewModel.launchPlayer(g) },
                        onBriefing = { viewModel.openBriefing(g) },
                    )
                }
                if (heroes.size > 1) {
                    SaberPageIndicator(
                        count = heroes.size,
                        current = gamePager.currentPage,
                        modifier = Modifier.padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 14.dp),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 56.dp),
                ) {
                    Text(
                        text = state.brand.stubWord("coming_up_empty"),
                        fontFamily = StubsFonts.Barlow,
                        fontSize = 15.sp,
                        color = StubsColors.Muted,
                    )
                }
            }

            // One-time "Nothing on?" offer card when On Now is off and nothing is live
            AnimatedVisibility(
                visible = showOffer && feed == HomeFeed.GAMES,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                AlwaysOnOfferCard(
                    brand = state.brand,
                    onEnable = { viewModel.toggleAlwaysOn(true) },
                    onDismiss = viewModel::dismissAlwaysOnOffer,
                    modifier = Modifier.padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 8.dp),
                )
            }

            Spacer(Modifier.height(14.dp))

            // Feed headings: COMING UP | ON NOW
            FeedTabs(
                selected = feed,
                showOnNow = sports.isNotEmpty(),
                comingUpLabel = state.brand.stubWord("coming_up"),
                onNowLabel = alwaysWords.say("heading").ifBlank { "On now" },
                trailingText = if (feed == HomeFeed.GAMES) "${comingUp.size} upcoming" else null,
                onSelect = { feed = it },
                modifier = Modifier.padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
            )

            Spacer(Modifier.height(12.dp))

            // Bottom rail: either Coming Up crest tiles (with day dividers + optional single On Now card) or On Now sport tiles
            if (feed == HomeFeed.ON_NOW && sports.isNotEmpty()) {
                SportRow(
                    sports = sports,
                    selectedSportId = selectedSport?.id,
                    words = alwaysWords,
                    heroArt = state.heroArt,
                    games = state.games,
                    now = now,
                    onTapSport = { tapped ->
                        val idx = sports.indexOfFirst { it.id == tapped.id }
                        if (idx == onNowPager.currentPage) {
                            viewModel.launchAlwaysOn(tapped.best)
                        } else if (idx >= 0) {
                            scope.launch { onNowPager.animateScrollToPage(idx) }
                        }
                    },
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = PhoneTokens.SIDE_PADDING.dp),
                    horizontalArrangement = Arrangement.spacedBy(PhoneTokens.TILE_GAP.dp),
                ) {
                    var lastDay = firstDay
                    var insertedOnNow = false
                    comingUp.forEachIndexed { idx, game ->
                        val day = game.kickoff?.let { BerlinTime.tvDay(it) }
                        if (!insertedOnNow && oneOnNowSport != null && day != null && firstDay != null && day != firstDay) {
                            insertedOnNow = true
                            item(key = "on_now_inline") {
                                OnSportTile(
                                    sport = oneOnNowSport,
                                    picture = resolveChannelPicture(oneOnNowSport.best, state.heroArt, state.games, now),
                                    logoUrl = resolveChannelLogo(oneOnNowSport.best, state.heroArt),
                                    topLabel = onTop(oneOnNowSport, alwaysWords),
                                    selected = false,
                                    onClick = { viewModel.launchAlwaysOn(oneOnNowSport.best) },
                                )
                            }
                        }
                        if (idx > 0 && day != null && day != lastDay) {
                            item(key = "day_div_$day") {
                                DayDivider(day = day)
                            }
                        }
                        if (day != null) lastDay = day
                        item(key = game.tvgId) {
                            ComingUpTile(
                                game = game,
                                isLive = game.isLive(now),
                                onClick = { viewModel.openBriefing(game) },
                                onLongClick = { viewModel.openGameMenu(game) },
                            )
                        }
                    }
                    // If all games are today, still show the single On Now card at the end of the row
                    if (!insertedOnNow && oneOnNowSport != null) {
                        item(key = "on_now_inline_end") {
                            OnSportTile(
                                sport = oneOnNowSport,
                                picture = resolveChannelPicture(oneOnNowSport.best, state.heroArt, state.games, now),
                                logoUrl = resolveChannelLogo(oneOnNowSport.best, state.heroArt),
                                topLabel = onTop(oneOnNowSport, alwaysWords),
                                selected = false,
                                onClick = { viewModel.launchAlwaysOn(oneOnNowSport.best) },
                            )
                        }
                    }
                }
            }
        }

        sportPageTarget?.let { target ->
            SportPageSheet(
                sport = target,
                words = alwaysWords,
                heroArt = state.heroArt,
                now = now,
                onDismiss = { sportPageTarget = null },
                onPlayCard = viewModel::launchAlwaysOn,
            )
        }
    }
}

@Composable
private fun SaberPageIndicator(
    count: Int,
    current: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        repeat(count) { idx ->
            val active = idx == current
            val width by animateDpAsState(
                targetValue = if (active) 24.dp else 7.dp,
                animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
                label = "pager_tick_w",
            )
            Box(
                modifier = Modifier
                    .width(width)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(if (active) StubsColors.Red else StubsColors.Paper.copy(alpha = 0.28f)),
            )
        }
    }
}

@Composable
private fun OnNowHeroBlock(
    sport: OnSport,
    words: AlwaysWords,
    onPlay: () -> Unit,
    onOpenPage: () -> Unit,
) {
    val card = sport.best
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Slashes(count = 3, height = 10.dp)
            Text(
                text = onTop(sport, words).uppercase(),
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = PhoneTokens.EYEBROW.sp,
                letterSpacing = 1.2.sp,
                color = if (card.live) StubsColors.Red else StubsColors.EyebrowLeague,
            )
        }
        Spacer(Modifier.height(10.dp))
        SlantTitle(
            line1 = card.a,
            separator = "",
            line2 = card.b.takeIf { it.isNotBlank() },
        )
        if (card.meta.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = card.meta.joinToString(" · "),
                fontFamily = StubsFonts.BarlowSemiCondensed,
                fontWeight = FontWeight.SemiBold,
                fontSize = PhoneTokens.META.sp,
                color = StubsColors.EyebrowLeague,
            )
        }
        if (card.why.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = card.why,
                fontFamily = StubsFonts.Barlow,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = StubsColors.Paper.copy(alpha = 0.86f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            PaperPill(
                text = if (card.app) words.say("open_app") else words.say("put_on").ifBlank { "Put it on" }.lowercase().replaceFirstChar { it.uppercase() },
                icon = Icons.Rounded.PlayArrow,
                onClick = onPlay,
            )
            if (sport.more) {
                GlassPill(
                    text = words.fill("all_of", "name", sport.name),
                    onClick = onOpenPage,
                )
            }
        }
    }
}

@Composable
private fun HeroMatchupBlock(
    game: Game,
    hero: HeroViewModel,
    broadcasterLogoUrl: String?,
    onWatch: () -> Unit,
    onBriefing: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
    ) {
        // Eyebrow: LIVE + League + tier slashes
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (hero.isLive) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(StubsColors.Red)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "LIVE",
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = StubsColors.Paper,
                    )
                }
            }
            hero.league?.let { league ->
                Text(
                    text = league.uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = PhoneTokens.EYEBROW.sp,
                    letterSpacing = 1.2.sp,
                    color = StubsColors.EyebrowLeague,
                )
            }
            if (hero.tierWord != null) {
                val lit = if (game.tier == "make_time") 3 else if (game.tier == "worth_it") 2 else 1
                Slashes(count = lit, dimCount = 3 - lit, height = 10.dp)
                Text(
                    text = hero.tierWord.uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp,
                    color = StubsColors.Paper,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        SlantTitle(
            line1 = hero.line1,
            separator = hero.separator,
            line2 = hero.line2,
        )

        Spacer(Modifier.height(12.dp))

        // Metadata row: Date · Time · Venue + Broadcaster Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            val metaText = listOfNotNull(hero.date, hero.time, hero.venue).joinToString(" · ")
            Text(
                text = metaText,
                fontFamily = StubsFonts.BarlowSemiCondensed,
                fontWeight = FontWeight.SemiBold,
                fontSize = PhoneTokens.META.sp,
                color = StubsColors.EyebrowLeague,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            hero.broadcaster?.takeIf { it.isNotBlank() }?.let { ch ->
                ChannelPill(name = ch, logoUrl = broadcasterLogoUrl, isLive = hero.isLive)
            }
        }

        hero.summary?.takeIf { it.isNotBlank() }?.let { summary ->
            Spacer(Modifier.height(10.dp))
            Text(
                text = summary,
                fontFamily = StubsFonts.Barlow,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = StubsColors.Paper.copy(alpha = 0.86f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(18.dp))

        // Rulebook: PaperPill Watch (one primary) + Smoked Glass Briefing orb/pill
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PaperPill(
                text = if (hero.isLive) "Watch now" else "Watch",
                icon = Icons.Rounded.PlayArrow,
                modifier = Modifier.width(PhoneTokens.WATCH_WIDTH.dp),
                onClick = onWatch,
            )
            GlassPill(
                text = "Briefing",
                icon = Icons.Rounded.Description,
                onClick = onBriefing,
            )
        }
    }
}

@Composable
private fun DayDivider(day: java.time.LocalDate) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .height(92.dp)
            .padding(horizontal = 6.dp),
    ) {
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(16.dp)
                .background(StubsColors.Hairline),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = BerlinTime.shortWeekday(day),
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            letterSpacing = 0.6.sp,
            color = StubsColors.Muted,
        )
        Text(
            text = day.dayOfMonth.toString(),
            fontFamily = StubsFonts.BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = StubsColors.Paper,
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(16.dp)
                .background(StubsColors.Hairline),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ComingUpTile(
    game: Game,
    isLive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val homeAbbr = game.homeAbbr ?: game.home?.name?.take(3)?.uppercase() ?: game.title.take(3).uppercase()
    val awayAbbr = game.awayAbbr ?: game.away?.name?.take(3)?.uppercase().orEmpty()
    val timeLabel = if (isLive) "LIVE" else game.kickoff?.let { BerlinTime.clock(it) } ?: "TBD"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .width(PhoneTokens.TILE_WIDTH.dp)
            .height(92.dp)
            .smokedSurface(
                shape = RoundedCornerShape(PhoneTokens.TILE_RADIUS.dp),
                elevation = 8.dp,
                highlightColor = if (isLive) StubsColors.Red else if (game.starred) StubsColors.Paper.copy(alpha = 0.55f) else null,
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .padding(horizontal = 6.dp, vertical = 7.dp),
    ) {
        Text(
            text = timeLabel,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = PhoneTokens.TILE_TIME.sp,
            color = if (isLive) StubsColors.Red else StubsColors.Muted,
            maxLines = 1,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Crest(url = game.homeCrest, abbr = homeAbbr, size = PhoneTokens.TILE_CREST.dp)
            if (awayAbbr.isNotEmpty()) {
                Crest(url = game.awayCrest, abbr = awayAbbr, size = PhoneTokens.TILE_CREST.dp)
            }
        }

        Text(
            text = if (awayAbbr.isNotEmpty()) "$homeAbbr·$awayAbbr" else homeAbbr,
            fontFamily = StubsFonts.BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = PhoneTokens.TILE_CODES.sp,
            color = StubsColors.Paper,
            maxLines = 1,
        )
    }
}
