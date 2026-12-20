package com.hannes.stubs.phone.ui.home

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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.HeroViewModel
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.buildHeroViewModel
import com.hannes.stubs.phone.state.StubsAppViewModel
import com.hannes.stubs.phone.state.StubsUiState
import com.hannes.stubs.phone.ui.theme.ChannelPill
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.KenBurnsBackdrop
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.Wordmark
import com.hannes.stubs.phone.ui.theme.smokedSurface
import java.time.Instant

@Composable
fun HomeScreen(
    state: StubsUiState,
    viewModel: StubsAppViewModel,
) {
    val now = remember(state.games) { Instant.now() }
    val heroes = remember(state.homeBlock, state.games) { viewModel.heroList(now) }
    val pagerState = rememberPagerState(pageCount = { maxOf(1, heroes.size) })
    val activeHeroPair = heroes.getOrNull(pagerState.currentPage)
    val activeGame = activeHeroPair?.first
    val activeHeroVm = remember(activeHeroPair, state.brand) {
        activeHeroPair?.let { (g, blk) -> buildHeroViewModel(g, blk, state.brand, now) }
    }
    val comingUp = remember(state.games, activeGame) {
        state.games
            .filter { !it.hasEnded(now) && it.tvgId != activeGame?.tvgId }
            .sortedBy { it.kickoff ?: Instant.MAX }
    }

    val backdropUrl = remember(activeHeroVm, state.heroArt) {
        activeGame?.background
            ?: state.heroArt?.backdropFor(activeHeroVm?.competitionKey, activeGame?.sport)
    }

    Box(modifier = Modifier.fillMaxSize().background(StubsColors.Bg)) {
        // Full-bleed stadium backdrop with Ken Burns motion + film grain
        KenBurnsBackdrop(
            imageUrl = backdropUrl,
            drawableRes = if (backdropUrl == null) R.drawable.onb_hero_floodlights else null,
            modifier = Modifier.fillMaxSize(),
        )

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
                    modifier = Modifier.padding(start = 12.dp),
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

            Spacer(Modifier.height(100.dp))

            // Hero Pager (swipeable across up to 3 marquee fixtures)
            if (heroes.isNotEmpty()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth(),
                ) { page ->
                    val (g, blk) = heroes[page]
                    val vm = remember(g, blk, state.brand) { buildHeroViewModel(g, blk, state.brand, now) }
                    HeroMatchupBlock(
                        game = g,
                        hero = vm,
                        onWatch = { viewModel.launchPlayer(g) },
                        onBriefing = { viewModel.openBriefing(g) },
                    )
                }

                if (heroes.size > 1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 14.dp),
                    ) {
                        repeat(heroes.size) { idx ->
                            val active = idx == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .width(if (active) 22.dp else 6.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(if (active) StubsColors.Red else StubsColors.Paper.copy(alpha = 0.28f)),
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 48.dp),
                ) {
                    Text(
                        text = state.brand.stubWord("coming_up_empty"),
                        fontFamily = StubsFonts.Barlow,
                        fontSize = 15.sp,
                        color = StubsColors.Muted,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Coming Up rail
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
            ) {
                Text(
                    text = state.brand.stubWord("coming_up").uppercase(),
                    fontFamily = StubsFonts.ArchivoBlack,
                    fontSize = PhoneTokens.SECTION_HEADING.sp,
                    letterSpacing = 0.8.sp,
                    color = StubsColors.Paper,
                )
                Text(
                    text = "${comingUp.size} upcoming",
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = PhoneTokens.SECTION_NOTE.sp,
                    color = StubsColors.Muted,
                )
            }

            Spacer(Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = PhoneTokens.SIDE_PADDING.dp),
                horizontalArrangement = Arrangement.spacedBy(PhoneTokens.TILE_GAP.dp),
            ) {
                items(comingUp, key = { it.tvgId }) { game ->
                    ComingUpTile(
                        game = game,
                        isLive = game.isLive(now),
                        onClick = { viewModel.openBriefing(game) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMatchupBlock(
    game: Game,
    hero: HeroViewModel,
    onWatch: () -> Unit,
    onBriefing: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
    ) {
        // Eyebrow: League + tier slashes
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
                Slashes(count = if (game.tier == "make_time") 3 else 2, height = 10.dp)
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

        // 3-Beat Slanted Condensed Matchup Lockup
        val maxLen = maxOf(hero.line1.length, hero.line2?.length ?: 0)
        val titleSize = when {
            maxLen > 16 -> 42.sp
            maxLen > 12 -> 50.sp
            else -> PhoneTokens.TITLE_LINE1.sp
        }

        Text(
            text = hero.line1.uppercase(),
            fontFamily = StubsFonts.BarlowCondensed,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = titleSize,
            lineHeight = (titleSize.value * 0.92f).sp,
            color = StubsColors.Paper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.graphicsLayer(scaleX = PhoneTokens.TITLE_SCALE_X),
        )

        if (!hero.line2.isNullOrBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(PhoneTokens.TITLE_RULE_HEIGHT.dp)
                        .background(StubsColors.Red),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = hero.separator.uppercase(),
                    fontFamily = StubsFonts.BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    fontSize = PhoneTokens.TITLE_VS.sp,
                    color = StubsColors.Red,
                )
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(PhoneTokens.TITLE_RULE_HEIGHT.dp)
                        .background(StubsColors.Paper.copy(alpha = 0.22f)),
                )
            }
            Text(
                text = hero.line2.uppercase(),
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = titleSize,
                lineHeight = (titleSize.value * 0.92f).sp,
                color = StubsColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer(scaleX = PhoneTokens.TITLE_SCALE_X),
            )
        }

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
                ChannelPill(name = ch, isLive = hero.isLive)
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

        // Action row: Red Watch pill + Smoked Obsidian Briefing pill
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .width(PhoneTokens.WATCH_WIDTH.dp)
                    .height(PhoneTokens.ACTION_HEIGHT.dp)
                    .shadow(10.dp, CircleShape, ambientColor = StubsColors.Red, spotColor = StubsColors.Red)
                    .clip(CircleShape)
                    .background(StubsColors.Red)
                    .clickable(onClick = onWatch),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = StubsColors.Paper,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (hero.isLive) "Watch now" else "Watch",
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = PhoneTokens.ACTION_TEXT.sp,
                    color = StubsColors.Paper,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .height(PhoneTokens.ACTION_HEIGHT.dp)
                    .smokedSurface(shape = CircleShape, elevation = 8.dp)
                    .clickable(onClick = onBriefing)
                    .padding(horizontal = 18.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = StubsColors.Paper,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Briefing",
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = PhoneTokens.ACTION_TEXT.sp,
                    color = StubsColors.Paper,
                )
            }
        }
    }
}

@Composable
private fun ComingUpTile(
    game: Game,
    isLive: Boolean,
    onClick: () -> Unit,
) {
    val homeAbbr = game.homeAbbr ?: game.home?.name?.take(3)?.uppercase() ?: game.title.take(3).uppercase()
    val awayAbbr = game.awayAbbr ?: game.away?.name?.take(3)?.uppercase().orEmpty()
    val timeLabel = if (isLive) "LIVE" else game.kickoff?.let { BerlinTime.clock(it) } ?: "TBD"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .width(PhoneTokens.TILE_WIDTH.dp)
            .height(PhoneTokens.TILE_HEIGHT.dp)
            .smokedSurface(
                shape = RoundedCornerShape(PhoneTokens.TILE_RADIUS.dp),
                elevation = 8.dp,
                highlightColor = if (isLive) StubsColors.Red else null,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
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
