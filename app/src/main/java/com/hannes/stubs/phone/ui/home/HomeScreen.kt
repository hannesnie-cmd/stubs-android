package com.hannes.stubs.phone.ui.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.AlwaysWords
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.BrandDefaults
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
import com.hannes.stubs.phone.ui.theme.HeroPosterTitle
import com.hannes.stubs.phone.ui.theme.Lightsaber
import com.hannes.stubs.phone.ui.theme.PaperPill
import com.hannes.stubs.phone.ui.theme.SlantLinesTitle
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.TopRow
import com.hannes.stubs.phone.ui.theme.stubsPressScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * Home (exact port of iOS `HomeView.swift`):
 * Full-bleed bottom-anchored poster layout. Top 74% hero artwork melts into `Bg`;
 * pinned `TopRow` at top; centred `HeroLockup` / `ChannelLockup` anchored right above
 * the red Lightsaber `PageIndicator`, `FeedTabs` (`COMING UP` | `ON NOW`), and compact
 * bottom tile rail sitting cleanly above the floating dock.
 */
@Composable
fun HomeScreen(
    state: StubsUiState,
    viewModel: StubsAppViewModel,
    initialHeroPage: Int = 0,
    initialCutoutVariant: Int = 0,
) {
    val now = remember(state.games, state.lineUp) { Instant.now() }
    val heroes = remember(state.homeBlock, state.games) { viewModel.heroList(now) }
    val alwaysWords = remember(state.brand) { AlwaysWords(state.brand.alwaysOn) }
    val sports = remember(
        state.lineUp,
        state.interests,
        state.games,
        state.highlights,
        state.watchedHighlights,
        state.watchedTvChannels,
        state.alwaysOnEnabled,
    ) {
        if (state.alwaysOnEnabled) viewModel.onSports(now) else emptyList()
    }
    var feed by remember(state.alwaysOnEnabled) {
        mutableStateOf(if (state.alwaysOnEnabled && heroes.isEmpty() && sports.isNotEmpty()) HomeFeed.ON_NOW else HomeFeed.GAMES)
    }
    var sportPageTarget by remember { mutableStateOf<OnSport?>(null) }

    val safeInitialPage = initialHeroPage.coerceIn(0, maxOf(0, heroes.size - 1))
    val gamePager = rememberPagerState(
        initialPage = safeInitialPage,
        pageCount = { maxOf(1, heroes.size) },
    )
    val onNowPager = rememberPagerState(pageCount = { maxOf(1, sports.size) })
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // Default matches rendered bottom stack (indicator + FeedTabs + tile rail + dock inset) so frame 1 is exact.
    val dockClearance = (PhoneTokens.DOCK_HEIGHT + PhoneTokens.DOCK_BOTTOM + 22).dp
    var bottomStackHeight by remember { mutableStateOf(dockClearance + 162.dp) }

    val activeGamePair = heroes.getOrNull(gamePager.currentPage)
    val activeGame = activeGamePair?.first
    val cutoutVariants = remember { mutableStateMapOf<String, Int>() }
    val activeVariant = activeGame?.tvgId?.let { cutoutVariants[it] ?: initialCutoutVariant } ?: initialCutoutVariant

    // Auto-advance game hero pages every 7s while idle on GAMES feed (also rotates player cutouts after leaving).
    // Do NOT key on `gamePager.isScrollInProgress`: animateScrollToPage sets it true and would cancel itself on frame 1.
    LaunchedEffect(feed, heroes.size) {
        if (feed == HomeFeed.GAMES && heroes.size > 1) {
            while (true) {
                delay(7_000)
                if (!gamePager.isScrollInProgress) {
                    val departingId = heroes.getOrNull(gamePager.currentPage)?.first?.tvgId
                    val next = (gamePager.currentPage + 1) % heroes.size
                    gamePager.animateScrollToPage(next)
                    departingId?.let { id -> cutoutVariants[id] = (cutoutVariants[id] ?: initialCutoutVariant) + 1 }
                }
            }
        }
    }
    val activeHeroVm = remember(activeGamePair, state.brand) {
        activeGamePair?.let { (g, blk) -> buildHeroViewModel(g, blk, state.brand, now) }
    }
    val activeBriefing = activeGame?.let { state.briefingsByGameId[it.tvgId] }
    LaunchedEffect(activeGame?.tvgId, state.playlistUrl, state.isDemoMode) {
        activeGame?.let(viewModel::preloadBriefing)
    }
    val activeHeroArtPick = remember(activeHeroVm, state.heroArt, activeBriefing, activeVariant) {
        if (activeHeroVm == null) HeroArtPick.None
        else pickHeroArt(
            art = state.heroArt,
            tier = activeHeroVm.tier,
            clubs = activeHeroVm.clubs,
            competitionKey = activeHeroVm.competitionKey,
            sport = activeGame?.sport,
            variant = activeVariant,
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

    val activeChannelPicture = remember(feed, selectedSport, state.heroArt, state.games, now) {
        if (feed == HomeFeed.ON_NOW && selectedSport != null) {
            resolveChannelPicture(selectedSport.best, state.heroArt, state.games, now)
        } else null
    }
    val backdropTarget = remember(
        feed,
        selectedSport?.id,
        selectedSport?.best?.sport,
        selectedSport?.sport,
        activeChannelPicture,
        activeGame?.tvgId,
        activeGame?.background,
        activeHeroArtPick,
        state.heroArt,
        activeHeroVm?.competitionKey,
        activeGame?.sport,
    ) {
        if (feed == HomeFeed.ON_NOW && selectedSport != null && activeChannelPicture != null) {
            HomeBackdropTarget(
                isOnNow = true,
                key = "on:${selectedSport.id}:${activeChannelPicture}",
                channelPicture = activeChannelPicture,
                channelSport = selectedSport.best.sport.ifBlank { selectedSport.sport },
                heroPick = HeroArtPick.None,
                fallbackUrl = null,
            )
        } else {
            val fallback = activeGame?.background ?: state.heroArt?.backdropFor(activeHeroVm?.competitionKey, activeGame?.sport)
            HomeBackdropTarget(
                isOnNow = false,
                key = "game:${activeGame?.tvgId ?: "empty"}:${activeHeroArtPick.artKey}:${fallback.orEmpty()}",
                channelPicture = null,
                channelSport = "",
                heroPick = activeHeroArtPick,
                fallbackUrl = fallback,
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(StubsColors.Bg),
    ) {
        val screenH = maxHeight
        val lockupWidth = maxWidth - (PhoneTokens.SIDE_PADDING * 2).dp

        // 1. Top 78% full-bleed cross-fading hero artwork melting cleanly into Bg (no hard seam above FeedTabs)
        Crossfade(
            targetState = backdropTarget,
            label = "home_backdrop",
            modifier = Modifier
                .fillMaxWidth()
                .height(screenH * 0.78f)
                .align(Alignment.TopCenter),
        ) { target ->
            if (target.isOnNow && target.channelPicture != null) {
                ChannelBackdrop(
                    picture = target.channelPicture,
                    sport = target.channelSport,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                HeroBackdrop(
                    pick = target.heroPick,
                    fallbackUrl = target.fallbackUrl,
                    fallbackRes = R.drawable.onb_hero_floodlights,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // 2. Full-screen HorizontalPager with bottom-anchored centred poster lockup
        if (feed == HomeFeed.ON_NOW && sports.isNotEmpty()) {
            HorizontalPager(
                state = onNowPager,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val s = sports[page]
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = PhoneTokens.SIDE_PADDING.dp)
                        .padding(bottom = bottomStackHeight + 24.dp),
                ) {
                    ChannelLockup(
                        sport = s,
                        words = alwaysWords,
                        availableWidth = lockupWidth,
                        onPlay = { viewModel.launchAlwaysOn(s.best) },
                        onOpenPage = { sportPageTarget = s },
                    )
                }
            }
        } else if (heroes.isNotEmpty()) {
            HorizontalPager(
                state = gamePager,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val (g, blk) = heroes[page]
                val vm = remember(g, blk, state.brand) { buildHeroViewModel(g, blk, state.brand, now) }
                val bcLogo = remember(vm.broadcaster, state.heroArt) {
                    state.heroArt?.broadcasterLogo(vm.broadcaster)
                }
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = PhoneTokens.SIDE_PADDING.dp)
                        .padding(bottom = bottomStackHeight + 24.dp),
                ) {
                    HeroLockup(
                        game = g,
                        hero = vm,
                        brand = state.brand,
                        broadcasterLogoUrl = bcLogo,
                        availableWidth = lockupWidth,
                        onWatch = { viewModel.launchPlayer(g) },
                        onBriefing = { viewModel.openBriefing(g) },
                    )
                }
            }
        } else {
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp)
                    .padding(bottom = bottomStackHeight + 48.dp),
            ) {
                Text(
                    text = state.brand.stubWord("coming_up_empty"),
                    fontFamily = StubsFonts.Barlow,
                    fontSize = 15.sp,
                    color = StubsColors.Muted,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // 3. Bottom-anchored stack: PageIndicator/Offer + FeedTabs + tile rail (sits directly above FloatingSmokedDock)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = dockClearance)
                .onSizeChanged { size ->
                    val hDp = with(density) { size.height.toDp() }
                    bottomStackHeight = dockClearance + hDp
                },
        ) {
            when {
                showOffer && feed == HomeFeed.GAMES -> {
                    AlwaysOnOfferCard(
                        brand = state.brand,
                        onEnable = { viewModel.toggleAlwaysOn(true) },
                        onDismiss = viewModel::dismissAlwaysOnOffer,
                        modifier = Modifier
                            .padding(horizontal = PhoneTokens.SIDE_PADDING.dp)
                            .padding(bottom = 20.dp),
                    )
                }
                feed == HomeFeed.GAMES && heroes.size > 1 -> {
                    SaberPageIndicator(
                        count = heroes.size,
                        current = gamePager.currentPage,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 22.dp),
                    )
                }
                feed == HomeFeed.ON_NOW && sports.size > 1 -> {
                    SaberPageIndicator(
                        count = minOf(sports.size, 9),
                        current = onNowPager.currentPage.coerceAtMost(8),
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 22.dp),
                    )
                }
                else -> Spacer(Modifier.height(22.dp))
            }

            FeedTabs(
                selected = feed,
                showOnNow = sports.isNotEmpty(),
                comingUpLabel = state.brand.stubWord("coming_up"),
                onNowLabel = alwaysWords.say("tab").ifBlank { alwaysWords.say("heading").ifBlank { "On now" } },
                trailingText = if (feed == HomeFeed.GAMES && comingUp.isNotEmpty()) "${comingUp.size} upcoming" else null,
                onSelect = { feed = it },
                modifier = Modifier.padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
            )

            Spacer(Modifier.height(12.dp))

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
                                DayMarker(day = day)
                            }
                        }
                        if (day != null) lastDay = day
                        item(key = game.tvgId) {
                            CrestTile(
                                game = game,
                                isLive = game.isLive(now),
                                selected = game.tvgId == activeGame?.tvgId || game.isLive(now),
                                onClick = { viewModel.openBriefing(game) },
                                onLongClick = { viewModel.openGameMenu(game) },
                            )
                        }
                    }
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

        // 4. Pinned top bar: STUBS /// wordmark left + Settings gear orb right
        TopRow(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 10.dp),
        ) {
            GlassCircleButton(
                icon = Icons.Rounded.Settings,
                contentDescription = "Settings",
                size = PhoneTokens.GEAR.dp,
                onClick = viewModel::openSettings,
            )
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

/**
 * Exact port of iOS `PageIndicator`: 22x2dp hairlines spaced 10dp, active page lit by red Lightsaber.
 */
@Composable
private fun SaberPageIndicator(
    count: Int,
    current: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.height(12.dp),
    ) {
        repeat(count) { idx ->
            val active = idx == current
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(22.dp)
                    .height(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(StubsColors.Paper.copy(alpha = 0.22f)),
                )
                if (active) {
                    Lightsaber(width = 22.dp, height = 2.5.dp)
                }
            }
        }
    }
}

/**
 * Centred On Now hero lockup (exact port of iOS `ChannelLockup` in AlwaysOnHome.swift).
 */
@Composable
private fun ChannelLockup(
    sport: OnSport,
    words: AlwaysWords,
    availableWidth: Dp,
    onPlay: () -> Unit,
    onOpenPage: () -> Unit,
) {
    val card = sport.best
    val strong = if (card.lead) words.say("event").ifBlank { sport.name } else sport.name
    val stateWord = when {
        card.live -> words.say("tv_live")
        card.on -> words.say("now_on")
        card.tv && !card.lead -> words.say("tv_chip")
        else -> ""
    }
    val metaItems = remember(card, words) {
        when {
            card.lead && card.until != null -> listOf(
                words.fill("until", "time", BerlinTime.clock(card.until!!)),
                card.station,
            ).filter { it.isNotBlank() }
            card.tv -> card.meta.filter { it.isNotBlank() }
            else -> (listOf(card.by) + card.meta).filter { it.isNotBlank() }
        }
    }
    val subline = remember(card, sport, words) {
        val also = if (card.lead) emptyList() else sport.now.filter { it.id != card.id }.take(2).map { it.name }
        if (also.isEmpty()) card.why else words.fill("also", "name", also.joinToString(", "))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Eyebrow: /// SPORT | STATE
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Slashes(count = 3, height = PhoneTokens.EYEBROW.dp)
            Text(
                text = strong.uppercase(),
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = PhoneTokens.EYEBROW.sp,
                letterSpacing = (PhoneTokens.EYEBROW * 0.13f).sp,
                color = StubsColors.Paper,
                maxLines = 1,
            )
            if (stateWord.isNotBlank()) {
                Box(Modifier.width(1.dp).height(PhoneTokens.EYEBROW.dp).background(StubsColors.Paper.copy(alpha = 0.30f)))
                Text(
                    text = stateWord.uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = PhoneTokens.EYEBROW.sp,
                    letterSpacing = (PhoneTokens.EYEBROW * 0.13f).sp,
                    color = if (card.live) StubsColors.Red else StubsColors.EyebrowLeague,
                    maxLines = 1,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Stacked slanted title (NO horizontal line between ADDED and TIME!)
        SlantLinesTitle(
            lines = listOfNotNull(card.a, card.b.takeIf { it.isNotBlank() }),
            baseSize = PhoneTokens.TITLE_LINE1,
            minSize = 28f,
            availableWidth = availableWidth,
            center = true,
        )

        if (metaItems.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                metaItems.forEachIndexed { i, text ->
                    if (i > 0) {
                        Box(Modifier.width(1.dp).height(PhoneTokens.META.dp).background(StubsColors.Paper.copy(alpha = 0.28f)))
                    }
                    Text(
                        text = text.uppercase(),
                        fontFamily = StubsFonts.BarlowSemiCondensed,
                        fontWeight = if (i == 0) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = PhoneTokens.META.sp,
                        letterSpacing = (PhoneTokens.META * 0.06f).sp,
                        color = if (i == 0) StubsColors.Paper else StubsColors.EyebrowLeague,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (subline.isNotBlank()) {
            Spacer(Modifier.height(9.dp))
            Text(
                text = subline,
                fontFamily = StubsFonts.Barlow,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                color = StubsColors.EyebrowLeague,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }

        Spacer(Modifier.height(18.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PaperPill(
                text = if (card.app) words.say("open_app") else words.say("put_on").ifBlank { "Put it on" },
                icon = Icons.Rounded.PlayArrow,
                height = PhoneTokens.ACTION_HEIGHT.dp,
                modifier = Modifier.width(if (card.app) 178.dp else PhoneTokens.WATCH_WIDTH.dp),
                onClick = onPlay,
            )
            if (sport.more) {
                GlassPill(
                    text = if (sport.sport == OnSport.ANY) words.say("all_any") else words.fill("all_of", "name", sport.name),
                    height = PhoneTokens.ACTION_HEIGHT.dp,
                    onClick = onOpenPage,
                )
            }
        }
    }
}

/**
 * Centred 3-beat Home game hero lockup (exact port of iOS `HeroLockup` in HomeView.swift).
 */
@Composable
private fun HeroLockup(
    game: Game,
    hero: HeroViewModel,
    brand: com.hannes.stubs.phone.core.BrandConfig,
    broadcasterLogoUrl: String?,
    availableWidth: Dp,
    onWatch: () -> Unit,
    onBriefing: () -> Unit,
) {
    val sep = if (game.sport?.lowercase() in BrandDefaults.AWAY_FIRST_SPORTS) BrandDefaults.MATCHUP_AT else "VS"
    val eyebrowStrong = if (hero.isLive) brand.stubWord("live") else hero.tierWord ?: "MATCHDAY"
    val whenStr = listOfNotNull(hero.date, hero.time).joinToString(" · ")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Centred Eyebrow: /// LIVE | BUNDESLIGA
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Slashes(count = 3, height = PhoneTokens.EYEBROW.dp)
            Text(
                text = eyebrowStrong.uppercase(),
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = PhoneTokens.EYEBROW.sp,
                letterSpacing = (PhoneTokens.EYEBROW * 0.13f).sp,
                color = StubsColors.Paper,
                maxLines = 1,
            )
            hero.league?.takeIf { it.isNotBlank() }?.let { league ->
                Box(Modifier.width(1.dp).height(PhoneTokens.EYEBROW.dp).background(StubsColors.Paper.copy(alpha = 0.30f)))
                Text(
                    text = league.uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = PhoneTokens.EYEBROW.sp,
                    letterSpacing = (PhoneTokens.EYEBROW * 0.13f).sp,
                    color = StubsColors.EyebrowLeague,
                    maxLines = 1,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Centred 3-beat slanted poster title: BAYERN / — VS — / DORTMUND
        HeroPosterTitle(
            line1 = hero.line1,
            separator = sep,
            line2 = hero.line2,
            availableWidth = availableWidth,
        )

        Spacer(Modifier.height(12.dp))

        // Centred tracked uppercase meta row: TODAY · 12:21 | [Sky Sport] | ALLIANZ ARENA
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (whenStr.isNotBlank()) {
                Text(
                    text = whenStr.uppercase(),
                    fontFamily = StubsFonts.BarlowSemiCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = PhoneTokens.META.sp,
                    letterSpacing = (PhoneTokens.META * 0.06f).sp,
                    color = StubsColors.Paper,
                    maxLines = 1,
                )
            }
            hero.broadcaster?.takeIf { it.isNotBlank() }?.let { ch ->
                if (whenStr.isNotBlank()) {
                    Box(Modifier.width(1.dp).height(PhoneTokens.META.dp).background(StubsColors.Paper.copy(alpha = 0.28f)))
                }
                ChannelPill(
                    name = ch,
                    logoUrl = broadcasterLogoUrl,
                    sizeSp = PhoneTokens.META * 0.85f,
                )
            }
            hero.venue?.takeIf { it.isNotBlank() }?.let { venue ->
                if (whenStr.isNotBlank() || !hero.broadcaster.isNullOrBlank()) {
                    Box(Modifier.width(1.dp).height(PhoneTokens.META.dp).background(StubsColors.Paper.copy(alpha = 0.28f)))
                }
                Text(
                    text = venue.uppercase(),
                    fontFamily = StubsFonts.BarlowSemiCondensed,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = PhoneTokens.META.sp,
                    letterSpacing = (PhoneTokens.META * 0.06f).sp,
                    color = StubsColors.EyebrowLeague,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // iOS hero pair: solid Paper capsule Watch + single quiet round Briefing glass orb
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PaperPill(
                text = brand.stubWord("watch_short").ifBlank { "Watch" },
                icon = Icons.Rounded.PlayArrow,
                height = PhoneTokens.ACTION_HEIGHT.dp,
                modifier = Modifier.width(PhoneTokens.WATCH_WIDTH.dp),
                onClick = onWatch,
            )
            GlassCircleButton(
                icon = Icons.AutoMirrored.Rounded.Article,
                contentDescription = brand.stubWord("briefing_short").ifBlank { "Briefing" },
                size = PhoneTokens.ACTION_HEIGHT.dp,
                onClick = onBriefing,
            )
        }
    }
}

/**
 * Exact port of iOS `DayMarker` in HomeView.swift: hairline + short weekday over condensed day number.
 */
@Composable
private fun DayMarker(day: java.time.LocalDate) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .height(96.dp)
            .padding(start = 4.dp, end = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .width(0.5.dp)
                .height((PhoneTokens.TILE_HEIGHT * 0.66f).dp)
                .background(StubsColors.Paper.copy(alpha = 0.16f)),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = BerlinTime.shortWeekday(day).uppercase(),
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = PhoneTokens.TILE_TIME.sp,
                letterSpacing = (PhoneTokens.TILE_TIME * 0.08f).sp,
                color = StubsColors.Muted,
            )
            Text(
                text = day.dayOfMonth.toString(),
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 28.sp,
                color = StubsColors.Paper,
            )
        }
    }
}

/**
 * Exact port of iOS `CrestTile` in HomeView.swift (`86 x 82.dp`, red glow when selected/live).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CrestTile(
    game: Game,
    isLive: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val homeAbbr = game.homeAbbr ?: game.home?.name?.take(3)?.uppercase() ?: game.title.take(3).uppercase()
    val awayAbbr = game.awayAbbr ?: game.away?.name?.take(3)?.uppercase().orEmpty()
    val timeLabel = if (isLive) "LIVE" else game.kickoff?.let { BerlinTime.clock(it) } ?: "TBD"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        modifier = Modifier
            .width(PhoneTokens.TILE_WIDTH.dp)
            .height(96.dp)
            .then(
                if (selected) Modifier.shadow(14.dp, RoundedCornerShape(PhoneTokens.TILE_RADIUS.dp), ambientColor = StubsColors.Red.copy(alpha = 0.8f), spotColor = StubsColors.Red.copy(alpha = 0.7f))
                else Modifier
            )
            .clip(RoundedCornerShape(PhoneTokens.TILE_RADIUS.dp))
            .background(
                if (selected) {
                    Brush.verticalGradient(
                        0.0f to Color(0xFF280C10).copy(alpha = 0.88f),
                        0.55f to Color(0xFF1A0A0D).copy(alpha = 0.84f),
                        1.0f to Color(0xFF320B11).copy(alpha = 0.90f),
                    )
                } else {
                    Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.08f),
                        0.45f to StubsColors.CardFrom.copy(alpha = 0.78f),
                        1.0f to StubsColors.CardTo.copy(alpha = 0.86f),
                    )
                }
            )
            .border(
                width = if (selected) 1.5.dp else 0.85.dp,
                brush = if (selected) {
                    Brush.verticalGradient(
                        listOf(StubsColors.Red.copy(alpha = 0.95f), StubsColors.Red.copy(alpha = 0.70f))
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.06f))
                    )
                },
                shape = RoundedCornerShape(PhoneTokens.TILE_RADIUS.dp),
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
    ) {
        Text(
            text = timeLabel.uppercase(),
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = PhoneTokens.TILE_TIME.sp,
            letterSpacing = (PhoneTokens.TILE_TIME * 0.06f).sp,
            color = if (isLive) StubsColors.Red else StubsColors.Paper.copy(alpha = 0.85f),
            maxLines = 1,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Crest(url = game.homeCrest, abbr = homeAbbr, size = PhoneTokens.TILE_CREST.dp)
            if (awayAbbr.isNotEmpty()) {
                Crest(url = game.awayCrest, abbr = awayAbbr, size = PhoneTokens.TILE_CREST.dp)
            }
        }

        Text(
            text = if (awayAbbr.isNotEmpty()) "$homeAbbr · $awayAbbr" else homeAbbr,
            fontFamily = StubsFonts.BarlowSemiCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = (PhoneTokens.TILE_CODES - 1f).sp,
            color = StubsColors.Paper,
            maxLines = 1,
        )
    }
}

private data class HomeBackdropTarget(
    val isOnNow: Boolean,
    val key: String,
    val channelPicture: ChannelPicture?,
    val channelSport: String,
    val heroPick: HeroArtPick,
    val fallbackUrl: String?,
) {
    override fun equals(other: Any?): Boolean =
        other is HomeBackdropTarget && other.key == key

    override fun hashCode(): Int = key.hashCode()
}
