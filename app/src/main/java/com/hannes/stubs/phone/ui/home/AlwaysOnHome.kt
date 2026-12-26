package com.hannes.stubs.phone.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.ui.theme.StubsImage
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.AlwaysWords
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.HeroArtIndex
import com.hannes.stubs.phone.core.HeroArtPick
import com.hannes.stubs.phone.core.MyTeams
import com.hannes.stubs.phone.core.OnCard
import com.hannes.stubs.phone.core.OnSport
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.onNext
import com.hannes.stubs.phone.core.onState
import com.hannes.stubs.phone.core.onTop
import com.hannes.stubs.phone.core.onUntil
import com.hannes.stubs.phone.core.pickHeroArt
import com.hannes.stubs.phone.ui.theme.Atmosphere
import com.hannes.stubs.phone.ui.theme.GlassPill
import com.hannes.stubs.phone.ui.theme.HeroBackdrop
import com.hannes.stubs.phone.ui.theme.Lightsaber
import com.hannes.stubs.phone.ui.theme.PaperPill
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import com.hannes.stubs.phone.ui.theme.stubsPressScale
import java.time.Instant

enum class HomeFeed { GAMES, ON_NOW }

sealed interface ChannelPicture {
    data class Cover(@DrawableRes val resId: Int, val focusX: Float = 0.5f) : ChannelPicture
    data class Art(val pick: HeroArtPick) : ChannelPicture
}

@DrawableRes
fun onCoverDrawable(key: String): Int? = when (key) {
    "darts" -> R.drawable.on_cover_darts
    "surf" -> R.drawable.on_cover_surf
    "race" -> R.drawable.on_cover_race
    "court" -> R.drawable.on_cover_court
    "climb" -> R.drawable.on_cover_climb
    "snow" -> R.drawable.on_cover_snow
    "wild" -> R.drawable.on_cover_wild
    "clay" -> R.drawable.on_cover_clay
    "green" -> R.drawable.on_cover_green
    "ice" -> R.drawable.on_cover_ice
    else -> null
}

@DrawableRes
fun onSportFallbackDrawable(sport: String?): Int = when (sport?.lowercase()) {
    "soccer", "football" -> R.drawable.onb_hero_soccer
    "nfl" -> R.drawable.onb_hero_nfl
    "f1", "motorsport" -> R.drawable.onb_hero_f1
    "mlb", "baseball" -> R.drawable.onb_hero_mlb
    "cfb" -> R.drawable.onb_hero_cfb
    "ufc", "mma" -> R.drawable.onb_hero_ufc
    "darts" -> R.drawable.on_cover_darts
    "nba" -> R.drawable.on_cover_court
    "nhl" -> R.drawable.on_cover_ice
    "tennis" -> R.drawable.on_cover_clay
    "golf" -> R.drawable.on_cover_green
    "cycling" -> R.drawable.on_cover_climb
    "snow" -> R.drawable.on_cover_snow
    "surfing" -> R.drawable.on_cover_surf
    "adventure" -> R.drawable.on_cover_wild
    else -> R.drawable.onb_hero_floodlights
}

fun resolveChannelPicture(
    card: OnCard,
    heroArt: HeroArtIndex?,
    games: List<Game>,
    now: Instant,
): ChannelPicture {
    val coverRes = onCoverDrawable(card.cover)
    if (coverRes != null) {
        val uploadedName = "on-${card.cover}-bg.webp"
        if (heroArt != null && heroArt.has(uploadedName)) {
            return ChannelPicture.Art(HeroArtPick.Competition(bg = heroArt.url(heroArt.portrait(uploadedName)), logo = null))
        }
        return ChannelPicture.Cover(coverRes)
    }
    if (card.tv && !card.cover.startsWith("comp:")) {
        return ChannelPicture.Art(HeroArtPick.None)
    }
    if (card.cover.startsWith("comp:")) {
        val key = card.cover.removePrefix("comp:")
        return ChannelPicture.Art(pickHeroArt(heroArt, tier = 2, clubs = emptyList(), competitionKey = key))
    }
    if (card.cover == "next") {
        val next = onNext(games, now)
        if (next != null) {
            return ChannelPicture.Art(
                pickHeroArt(
                    heroArt,
                    tier = 1,
                    clubs = listOfNotNull(next.home?.id, next.away?.id),
                    competitionKey = next.competitionKey,
                    sport = next.sport,
                )
            )
        }
    }
    val myClubs = MyTeams.derive(games).mapNotNull { it.id }
    if (myClubs.isNotEmpty()) {
        val pick = pickHeroArt(heroArt, tier = 1, clubs = myClubs, competitionKey = null)
        if (pick != HeroArtPick.None) return ChannelPicture.Art(pick)
    }
    return ChannelPicture.Art(HeroArtPick.None)
}

fun resolveChannelLogo(card: OnCard, heroArt: HeroArtIndex?): String? {
    if (!card.tv || heroArt == null) return null
    val words = card.title.split(Regex("\\s+")).filter { it.isNotEmpty() }
    for (n in words.size downTo 1) {
        heroArt.broadcasterLogo(words.take(n).joinToString(" "))?.let { return it }
    }
    return null
}

@Composable
fun ChannelBackdrop(
    picture: ChannelPicture,
    sport: String? = null,
    modifier: Modifier = Modifier,
) {
    when (picture) {
        is ChannelPicture.Cover -> Box(modifier = modifier.fillMaxSize().background(StubsColors.HeroBg)) {
            Image(
                painter = painterResource(id = picture.resId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to StubsColors.HeroBg.copy(alpha = 0.56f),
                            0.38f to StubsColors.HeroBg.copy(alpha = 0.25f),
                            0.70f to StubsColors.Bg.copy(alpha = 0.84f),
                            1.0f to StubsColors.Bg,
                        )
                    )
            )
            Atmosphere(opacity = PhoneTokens.GRAIN_OPACITY)
        }
        is ChannelPicture.Art -> HeroBackdrop(
            pick = picture.pick,
            fallbackRes = onSportFallbackDrawable(sport),
            modifier = modifier,
        )
    }
}

/**
 * COMING UP / ON NOW feed heading row (RULEBOOK 7j) — matches iOS `FeedTabs` with ArchivoBlack + red Lightsaber.
 */
@Composable
fun FeedTabs(
    selected: HomeFeed,
    showOnNow: Boolean,
    comingUpLabel: String,
    onNowLabel: String,
    trailingText: String? = null,
    onSelect: (HomeFeed) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FeedHeadingTab(
                label = comingUpLabel.uppercase(),
                selected = selected == HomeFeed.GAMES,
                onClick = { onSelect(HomeFeed.GAMES) },
            )
            if (showOnNow) {
                FeedHeadingTab(
                    label = onNowLabel.uppercase(),
                    selected = selected == HomeFeed.ON_NOW,
                    onClick = { onSelect(HomeFeed.ON_NOW) },
                )
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText.uppercase(),
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = PhoneTokens.SECTION_NOTE.sp,
                letterSpacing = (PhoneTokens.SECTION_NOTE * 0.10f).sp,
                color = StubsColors.Muted,
            )
        }
    }
}

@Composable
private fun FeedHeadingTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val textColor by animateColorAsState(
        targetValue = if (selected) StubsColors.Paper else StubsColors.NavInactive.copy(alpha = 0.72f),
        label = "feed_tab_color",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.stubsPressScale(pressedScale = 0.96f, onClick = onClick),
    ) {
        Text(
            text = label,
            fontFamily = StubsFonts.ArchivoBlack,
            fontSize = PhoneTokens.SECTION_HEADING.sp,
            letterSpacing = (PhoneTokens.SECTION_HEADING * 0.08f).sp,
            color = textColor,
        )
        Spacer(Modifier.height(5.dp))
        if (selected) {
            Lightsaber(width = 40.dp, height = 2.5.dp)
        } else {
            Spacer(Modifier.height(2.5.dp))
        }
    }
}

/**
 * One-time Smoked Obsidian offer card shown over COMING UP when On Now is off and no game is live.
 */
@Composable
fun AlwaysOnOfferCard(
    brand: BrandConfig,
    onEnable: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .smokedSurface(shape = RoundedCornerShape(22.dp), elevation = 10.dp)
            .padding(start = 16.dp, end = 6.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = brand.alwaysWord("offer"),
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = StubsColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = brand.alwaysWord("offer_help"),
                fontFamily = StubsFonts.Barlow,
                fontSize = 13.sp,
                color = StubsColors.EyebrowLeague,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        PaperPill(
            text = brand.alwaysWord("offer_on"),
            height = 36.dp,
            onClick = onEnable,
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .clickable(onClick = onDismiss),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Dismiss",
                tint = StubsColors.Muted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/**
 * Horizontal row of ON NOW sport tiles (never uses YouTube thumbnails — only Stubs covers/art).
 */
@Composable
fun SportRow(
    sports: List<OnSport>,
    selectedSportId: String?,
    words: AlwaysWords,
    heroArt: HeroArtIndex?,
    games: List<Game>,
    now: Instant,
    onTapSport: (OnSport) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = PhoneTokens.SIDE_PADDING.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(sports, key = { it.id }) { sport ->
            val selected = sport.id == selectedSportId
            val picture = resolveChannelPicture(sport.best, heroArt, games, now)
            val logoUrl = resolveChannelLogo(sport.best, heroArt)
            OnSportTile(
                sport = sport,
                picture = picture,
                logoUrl = logoUrl,
                topLabel = onTop(sport, words),
                selected = selected,
                onClick = { onTapSport(sport) },
            )
        }
    }
}

@Composable
fun OnSportTile(
    sport: OnSport,
    picture: ChannelPicture,
    logoUrl: String?,
    topLabel: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .width(148.dp)
            .height(96.dp)
            .then(
                if (selected) Modifier.shadow(14.dp, RoundedCornerShape(PhoneTokens.TILE_RADIUS.dp), ambientColor = StubsColors.Red.copy(alpha = 0.8f), spotColor = StubsColors.Red.copy(alpha = 0.7f))
                else Modifier
            )
            .smokedSurface(
                shape = RoundedCornerShape(PhoneTokens.TILE_RADIUS.dp),
                elevation = if (selected) 12.dp else 6.dp,
                highlightColor = if (selected) StubsColors.Red else null,
                borderWidth = if (selected) 1.5.dp else 0.85.dp,
            )
            .stubsPressScale(pressedScale = 0.95f, onClick = onClick),
    ) {
        // Cover image (with moody sport photo fallback whenever no cutout/cover URL is resolved)
        val fallbackRes = onSportFallbackDrawable(sport.best.sport.ifBlank { sport.sport })
        when (picture) {
            is ChannelPicture.Cover -> Image(
                painter = painterResource(id = picture.resId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            is ChannelPicture.Art -> {
                when (val p = picture.pick) {
                    is HeroArtPick.Cutout -> {
                        if (!p.crestBg.isNullOrBlank()) {
                            StubsImage(url = p.crestBg, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Image(painter = painterResource(id = fallbackRes), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                        StubsImage(
                            url = p.url,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.TopEnd,
                            modifier = Modifier.fillMaxSize().padding(start = 36.dp, top = 2.dp),
                        )
                    }
                    is HeroArtPick.Competition -> if (!p.bg.isNullOrBlank()) {
                        StubsImage(url = p.bg, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Image(painter = painterResource(id = fallbackRes), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                    HeroArtPick.None -> Image(
                        painter = painterResource(id = fallbackRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        // Horizontal + bottom scrim so slanted titles pop sharply over vivid art (exact port of iOS ChannelTile)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to StubsColors.Bg.copy(alpha = 0.95f),
                        0.48f to StubsColors.Bg.copy(alpha = 0.82f),
                        0.80f to StubsColors.Bg.copy(alpha = 0.28f),
                        1.0f to StubsColors.Bg.copy(alpha = 0.05f),
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.65f to Color.Transparent,
                        1.0f to StubsColors.Bg.copy(alpha = 0.55f),
                    )
                )
        )
        // Content
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = topLabel.uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 0.6.sp,
                    color = if (sport.best.live) StubsColors.Red else StubsColors.EyebrowLeague,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (!logoUrl.isNullOrBlank()) {
                    StubsImage(
                        url = logoUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(11.dp),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            com.hannes.stubs.phone.ui.theme.SlantLinesTitle(
                lines = listOfNotNull(sport.best.a, sport.best.b.takeIf { it.isNotBlank() }),
                baseSize = 21f,
                minSize = 14f,
                availableWidth = 114.dp,
                center = false,
            )
        }
    }
}

/**
 * Full page for one On Now sport (RULEBOOK 7j): On now, All day (2-column grid), and Videos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportPageSheet(
    sport: OnSport,
    words: AlwaysWords,
    heroArt: HeroArtIndex?,
    now: Instant,
    onDismiss: () -> Unit,
    onPlayCard: (OnCard) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Slashes(count = 3, height = 16.dp)
                    com.hannes.stubs.phone.ui.theme.SlantLinesTitle(
                        lines = listOf(sport.name),
                        baseSize = 30f,
                        minSize = 20f,
                        availableWidth = 260.dp,
                        center = false,
                    )
                }
            }

            if (sport.now.isNotEmpty()) {
                item {
                    SectionLabel(words.say("page_now"))
                }
                items(sport.now, key = { it.id }) { card ->
                    SportListCard(
                        card = card,
                        eyebrow = onUntil(card, words) ?: onState(card, words),
                        logoUrl = resolveChannelLogo(card, heroArt),
                        words = words,
                        onClick = { onDismiss(); onPlayCard(card) },
                    )
                }
            }

            if (sport.channels.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    SectionLabel(words.say("page_channels"))
                }
                val pairs = sport.channels.chunked(2)
                items(pairs.size) { rowIndex ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        pairs[rowIndex].forEach { card ->
                            ChannelGridTile(
                                card = card,
                                logoUrl = resolveChannelLogo(card, heroArt),
                                words = words,
                                modifier = Modifier.weight(1f),
                                onClick = { onDismiss(); onPlayCard(card) },
                            )
                        }
                        if (pairs[rowIndex].size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            if (sport.videos.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    SectionLabel(words.say("page_videos"))
                }
                items(sport.videos, key = { it.id }) { card ->
                    SportListCard(
                        card = card,
                        eyebrow = card.meta.firstOrNull(),
                        logoUrl = null,
                        words = words,
                        onClick = { onDismiss(); onPlayCard(card) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        fontFamily = StubsFonts.Barlow,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.2.sp,
        color = StubsColors.Muted,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun SportListCard(
    card: OnCard,
    eyebrow: String?,
    logoUrl: String?,
    words: AlwaysWords,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .smokedSurface(shape = RoundedCornerShape(16.dp), elevation = 6.dp)
            .stubsPressScale(pressedScale = 0.97f, onClick = onClick)
            .padding(14.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1D1D1D)),
        ) {
            if (!logoUrl.isNullOrBlank()) {
                StubsImage(url = logoUrl, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.padding(6.dp))
            } else {
                Icon(
                    imageVector = if (card.tv) Icons.Rounded.LiveTv else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = if (card.live) StubsColors.Red else StubsColors.Paper,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            if (!eyebrow.isNullOrBlank()) {
                Text(
                    text = eyebrow.uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    color = if (card.live) StubsColors.Red else StubsColors.Muted,
                )
            }
            Text(
                text = card.name,
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = StubsColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (card.why.isNotBlank()) {
                Text(
                    text = card.why,
                    fontFamily = StubsFonts.Barlow,
                    fontSize = 12.sp,
                    color = StubsColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (card.tv && card.station.isNotBlank() && card.meta.any { it.contains(words.say("tv_scores")) }) {
            Text(
                text = words.say("tv_scores").uppercase(),
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = StubsColors.Red,
            )
        }
    }
}

@Composable
private fun ChannelGridTile(
    card: OnCard,
    logoUrl: String?,
    words: AlwaysWords,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .height(82.dp)
            .smokedSurface(shape = RoundedCornerShape(14.dp), elevation = 4.dp)
            .stubsPressScale(pressedScale = 0.96f, onClick = onClick)
            .padding(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (!logoUrl.isNullOrBlank()) {
                StubsImage(url = logoUrl, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.height(15.dp))
            } else {
                Text(
                    text = words.say("tv_chip"),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = StubsColors.Muted,
                )
            }
        }
        Text(
            text = card.title,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = StubsColors.Paper,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
