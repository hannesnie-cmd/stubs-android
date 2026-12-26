package com.hannes.stubs.phone.ui.briefing

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.hannes.stubs.phone.ui.theme.slant
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Briefing
import com.hannes.stubs.phone.core.BriefingAct
import com.hannes.stubs.phone.core.CompetitionTable
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.HeroArtIndex
import com.hannes.stubs.phone.core.HeroArtPick
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.heroLineups
import com.hannes.stubs.phone.core.heroOut
import com.hannes.stubs.phone.core.pickHeroArt
import com.hannes.stubs.phone.ui.theme.ChannelPill
import com.hannes.stubs.phone.ui.theme.ClubMistBackdrop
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
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BriefingScreen(
    game: Game,
    briefing: Briefing?,
    isLoading: Boolean,
    brand: BrandConfig,
    heroArt: HeroArtIndex?,
    isReminded: Boolean,
    fullTable: CompetitionTable? = null,
    onRequestFullTable: (() -> Unit)? = null,
    onToggleKeep: (() -> Unit)? = null,
    onLongPressKeep: (() -> Unit)? = null,
    onBack: () -> Unit,
    onWatch: () -> Unit,
    onToggleReminder: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var now by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            now = Instant.now()
        }
    }

    val (line1, line2) = game.displayMatchup(brand)
    val sep = if (game.awayFirst(brand)) "@" else "VS"
    val heroPick = remember(game, heroArt, briefing) {
        val raw = pickHeroArt(
            art = heroArt,
            tier = 1,
            clubs = listOfNotNull(game.home?.id, game.away?.id),
            competitionKey = game.competitionKey,
            sport = game.sport,
            lineups = heroLineups(briefing),
            out = heroOut(briefing),
        )
        // Match iOS BriefingView.artURL: use the atmospheric crest/stadium backdrop in the header (no duplicate cutout behind centred names).
        when (raw) {
            is HeroArtPick.Cutout -> HeroArtPick.Competition(bg = raw.crestBg, logo = raw.logo)
            else -> raw
        }
    }
    val leftClubColour = briefing?.home?.colour?.let { Color(it) } ?: StubsColors.Red
    val rightClubColour = briefing?.away?.colour?.let { Color(it) }
    var activeAct by remember { mutableStateOf(BriefingAct.WHY) }
    var lastActIdx by remember { mutableStateOf(0) }
    var showFullTableSheet by remember { mutableStateOf(false) }

    val secondsToKickoff = game.kickoff?.let { Duration.between(now, it).seconds }
    val watchWindowOpen = game.isLive(now) || (secondsToKickoff != null && secondsToKickoff <= 3600)

    Box(modifier = Modifier.fillMaxSize().background(StubsColors.Bg)) {
        // Club-coloured mist + Hero backdrop
        HeroBackdrop(
            pick = heroPick,
            fallbackUrl = game.background,
            fallbackRes = R.drawable.onb_hero_stadium,
            modifier = Modifier.fillMaxSize(),
        )
        ClubMistBackdrop(
            leftColour = leftClubColour,
            rightColour = rightClubColour,
            alpha = 0.68f,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 136.dp),
        ) {
            // Top bar: Back, Keep bookmark (long-press opens GameMenu), Reminder bell
            // Top bar: Back + BRIEFING /// on left, Keep + Reminder bell on right (matches iOS BriefingView)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GlassCircleButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                    )
                    Text(
                        text = brand.phoneWord("briefing_title").ifBlank { "BRIEFING" }.uppercase(),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = (14f * 0.12f).sp,
                        color = StubsColors.Paper,
                    )
                    Slashes(count = 3, height = 14.dp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onToggleKeep != null) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .smokedSurface(
                                    shape = CircleShape,
                                    elevation = 8.dp,
                                    highlightColor = if (game.starred || game.mine) StubsColors.Red else null,
                                )
                                .combinedClickable(
                                    onClick = onToggleKeep,
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onLongPressKeep?.invoke()
                                    },
                                ),
                        ) {
                            Icon(
                                imageVector = if (game.starred || game.mine) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Keep",
                                tint = if (game.starred || game.mine) StubsColors.Red else StubsColors.Paper,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                    GlassCircleButton(
                        icon = if (isReminded) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                        contentDescription = "Remind me",
                        active = isReminded,
                        onClick = onToggleReminder,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Matchup Hero Header (exact port of iOS MatchHeader: 56dp crests flanking centred stacked names)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
            ) {
                Text(
                    text = listOfNotNull(
                        briefing?.competition ?: game.competitionShort ?: game.competition,
                        briefing?.round ?: game.round,
                    ).joinToString(" · ").uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = (13f * 0.14f).sp,
                    color = StubsColors.EyebrowLeague,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Crest(
                        url = game.homeCrest,
                        abbr = game.homeAbbr ?: line1.take(3),
                        size = 56.dp,
                        accentHex = briefing?.home?.colour,
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = line1.uppercase(),
                            fontFamily = StubsFonts.BarlowCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 42.sp,
                            lineHeight = 38.sp,
                            color = StubsColors.Paper,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!line2.isNullOrBlank()) {
                            Text(
                                text = sep.uppercase(),
                                fontFamily = StubsFonts.BarlowCondensed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                lineHeight = 20.sp,
                                color = StubsColors.Red,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = line2.uppercase(),
                                fontFamily = StubsFonts.BarlowCondensed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 42.sp,
                                lineHeight = 38.sp,
                                color = StubsColors.Paper,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (!line2.isNullOrBlank()) {
                        Crest(
                            url = game.awayCrest,
                            abbr = game.awayAbbr ?: line2.take(3),
                            size = 56.dp,
                            accentHex = briefing?.away?.colour,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val kickStr = game.kickoff?.let { "${BerlinTime.homeDayLabel(BerlinTime.tvDay(it), now)}, ${BerlinTime.clock(it)}" }
                    val meta = listOfNotNull(kickStr, briefing?.venue ?: game.venue).joinToString("  ·  ")
                    Text(
                        text = meta,
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = StubsColors.Paper,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    (briefing?.tv ?: game.channel.name).takeIf { it.isNotBlank() }?.let { ch ->
                        Spacer(Modifier.width(10.dp))
                        ChannelPill(
                            name = ch,
                            logoUrl = heroArt?.broadcasterLogo(ch),
                            sizeSp = 11f,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(thickness = 0.5.dp, color = StubsColors.Hairline)
            }

            Spacer(Modifier.height(20.dp))

            // Unified DarkGlass 3-Act Segmented Bar with glowing Lightsaber
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp)
                    .smokedSurface(shape = RoundedCornerShape(22.dp), elevation = 8.dp)
                    .padding(4.dp),
            ) {
                BriefingAct.entries.forEach { act ->
                    val selected = act == activeAct
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (selected) StubsColors.Paper.copy(alpha = 0.09f) else Color.Transparent)
                            .stubsPressScale(pressedScale = 0.96f) {
                                lastActIdx = activeAct.ordinal
                                activeAct = act
                            }
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                    ) {
                        Text(
                            text = act.title,
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = if (selected) StubsColors.Paper else StubsColors.Muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(5.dp))
                        if (selected) Lightsaber(width = 32.dp, height = 2.5.dp) else Spacer(Modifier.height(2.5.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (isLoading && briefing == null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().padding(48.dp),
                ) {
                    CircularProgressIndicator(color = StubsColors.Red)
                }
            } else {
                DirectionalSwapContent(
                    targetState = activeAct,
                    direction = if (activeAct.ordinal >= lastActIdx) 1 else -1,
                    label = "briefing_act",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
                ) { act ->
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                        when (act) {
                            BriefingAct.WHY -> ActWhyContent(
                                game = game,
                                briefing = briefing,
                                brand = brand,
                                onOpenFullTable = {
                                    onRequestFullTable?.invoke()
                                    showFullTableSheet = true
                                },
                            )
                            BriefingAct.WHO -> ActWhoContent(
                                game = game,
                                briefing = briefing,
                                brand = brand,
                                heroArt = heroArt,
                            )
                            BriefingAct.WATCH -> ActWatchContent(briefing = briefing, brand = brand)
                        }
                    }
                }
            }
        }

        // Soft bottom fade so scrolled content & pitch players glide cleanly behind KickoffBar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(108.dp)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.55f to StubsColors.Bg.copy(alpha = 0.85f),
                        1f to StubsColors.Bg,
                    )
                )
        )

        // Sticky Bottom Kick-off Bar
        StickyKickoffBar(
            game = game,
            briefing = briefing,
            brand = brand,
            now = now,
            watchWindowOpen = watchWindowOpen,
            onWatch = onWatch,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 12.dp),
        )

        if (showFullTableSheet && fullTable != null) {
            FullTableSheet(
                table = fullTable,
                brand = brand,
                onDismiss = { showFullTableSheet = false },
            )
        }
    }
}

@Composable
private fun StickyKickoffBar(
    game: Game,
    briefing: Briefing?,
    brand: BrandConfig,
    now: Instant,
    watchWindowOpen: Boolean,
    onWatch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLive = game.isLive(now)
    val secsLeft = game.kickoff?.let { Duration.between(now, it).seconds }?.coerceAtLeast(0L)
    val countdownLabel = when {
        isLive -> brand.stubWord("live")
        secsLeft != null && secsLeft > 0 -> {
            val h = secsLeft / 3600
            val m = (secsLeft % 3600) / 60
            val s = secsLeft % 60
            if (h > 0) String.format("%02d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
        }
        else -> brand.phoneWord("kicked_off")
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .smokedSurface(shape = CircleShape, elevation = 16.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        if (watchWindowOpen) {
            PaperPill(
                text = if (isLive) brand.stubWord("watch_live") else brand.stubWord("watch_short"),
                icon = Icons.Rounded.PlayArrow,
                height = 42.dp,
                onClick = onWatch,
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isLive) "ON AIR" else brand.phoneWord("countdown_kickoff"),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = if (isLive) StubsColors.Red else StubsColors.Muted,
                )
                Text(
                    text = countdownLabel,
                    fontFamily = StubsFonts.BarlowCondensed,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = StubsColors.Paper,
                )
            }
        } else {
            Column {
                Text(
                    text = brand.phoneWord("countdown_kickoff"),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = StubsColors.Muted,
                )
                Text(
                    text = countdownLabel,
                    fontFamily = StubsFonts.BarlowCondensed,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = StubsColors.Paper,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                ReadinessDot(label = "TV", ready = game.playable().isNotEmpty() || game.free.isNotEmpty())
                if (game.sport == null || game.sport.equals("soccer", true)) {
                    ReadinessDot(label = "XI", ready = briefing?.lineupsIn == true)
                }
                GlassPill(text = brand.stubWord("watch_short"), icon = Icons.Rounded.PlayArrow, height = 36.dp, onClick = onWatch)
            }
        }
    }
}

@Composable
private fun ReadinessDot(label: String, ready: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(
            imageVector = if (ready) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (ready) StubsColors.GreenWin else StubsColors.Muted,
            modifier = Modifier.size(14.dp),
        )
        Text(label, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = StubsColors.EyebrowLeague)
    }
}

@Composable
private fun ActWhyContent(
    game: Game,
    briefing: Briefing?,
    brand: BrandConfig,
    onOpenFullTable: () -> Unit,
) {
    val lead = briefing?.story ?: briefing?.hooks?.firstOrNull() ?: game.summary ?: game.aim
    if (!lead.isNullOrBlank()) {
        BriefingCard(title = "THE STORY") {
            Text(
                text = lead,
                fontFamily = StubsFonts.Barlow,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = StubsColors.Paper,
            )
            briefing?.stakes.orEmpty().forEach { s ->
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("///", fontFamily = StubsFonts.BarlowCondensed, fontWeight = FontWeight.Bold, color = StubsColors.Red, fontSize = 12.sp)
                    Text(s.text, fontFamily = StubsFonts.Barlow, fontSize = 14.sp, lineHeight = 20.sp, color = StubsColors.EyebrowLeague)
                }
            }
        }
    }

    // Soccer mini-table with If Win + Full table button
    val tableRows = briefing?.table.orEmpty()
    if (tableRows.isNotEmpty()) {
        BriefingCard(
            title = "TABLE CONTEXT",
            actionLabel = brand.phoneWord("full_table"),
            onAction = onOpenFullTable,
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp)) {
                Text("#", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StubsColors.Muted, modifier = Modifier.width(24.dp))
                Text(brand.phoneWord("club").uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StubsColors.Muted, modifier = Modifier.weight(1f))
                Text(brand.phoneWord("points").uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(38.dp))
                Text(brand.phoneWord("if_win").uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StubsColors.Red, textAlign = TextAlign.End, modifier = Modifier.width(52.dp))
            }
            HorizontalDivider(color = StubsColors.Divider)
            tableRows.forEach { r ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (r.playing) StubsColors.Paper.copy(alpha = 0.08f) else Color.Transparent)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Text(r.rank.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Muted, modifier = Modifier.width(22.dp))
                    Text(r.name, fontFamily = StubsFonts.Barlow, fontWeight = if (r.playing) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp, color = StubsColors.Paper, modifier = Modifier.weight(1f))
                    Text(r.points.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper, textAlign = TextAlign.End, modifier = Modifier.width(38.dp))
                    Text(r.ifWin?.toString() ?: "—", fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (r.ifWin != null) StubsColors.Red else StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(50.dp))
                }
            }
        }
    }

    // NFL division table
    val nflDiv = briefing?.nfl?.division.orEmpty()
    if (nflDiv.isNotEmpty()) {
        BriefingCard(title = nflDiv.first().group.uppercase(), actionLabel = brand.phoneWord("full_table"), onAction = onOpenFullTable) {
            nflDiv.forEach { row ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (row.playing) StubsColors.Paper.copy(alpha = 0.07f) else Color.Transparent)
                        .padding(vertical = 7.dp),
                ) {
                    Text(row.rank.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Muted, modifier = Modifier.width(24.dp))
                    Text(row.name, fontFamily = StubsFonts.Barlow, fontWeight = if (row.playing) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp, color = StubsColors.Paper, modifier = Modifier.weight(1f))
                    Text(row.record.orEmpty(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper)
                }
            }
        }
    }

    // NFL Last Meeting
    briefing?.nfl?.lastMeeting?.let { lm ->
        BriefingCard(title = brand.phoneWord("last_meeting").uppercase()) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("${lm.away.name} @ ${lm.home.name}", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper)
                val sc = if (lm.away.score != null && lm.home.score != null) "${lm.away.score}–${lm.home.score}" else "—"
                Text(sc, fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StubsColors.Red)
            }
        }
    }

    // Head-to-head
    briefing?.h2h?.let { h2h ->
        BriefingCard(title = "HEAD TO HEAD (${h2h.wins}W · ${h2h.draws}D · ${h2h.losses}L)") {
            h2h.games.take(4).forEach { m ->
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                ) {
                    Text("${m.home} v ${m.away}", fontFamily = StubsFonts.Barlow, fontSize = 14.sp, color = StubsColors.Paper)
                    val sc = if (m.homeScore != null && m.awayScore != null) "${m.homeScore}–${m.awayScore}" else m.result.orEmpty()
                    Text(sc, fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.EyebrowLeague)
                }
            }
        }
    }

    // Press conference quotes
    val quotes = briefing?.videos.orEmpty().flatMap { v -> v.quotes.map { q -> v to q } }.take(3)
    if (quotes.isNotEmpty()) {
        val ctx = LocalContext.current
        BriefingCard(title = (brand.quotes["label"] ?: "From the press conference").uppercase()) {
            quotes.forEachIndexed { idx, (video, q) ->
                if (idx > 0) Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(StubsColors.Paper.copy(alpha = 0.05f))
                        .clickable {
                            runCatching {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${video.videoId}&t=${q.t}s")))
                            }
                        }
                        .padding(12.dp),
                ) {
                    Text(
                        text = "“${q.text}”",
                        fontFamily = StubsFonts.Barlow,
                        fontStyle = FontStyle.Italic,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = StubsColors.Paper,
                    )
                    q.speaker?.let { sp ->
                        Spacer(Modifier.height(4.dp))
                        Text(sp, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = StubsColors.Red)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActWhoContent(
    game: Game,
    briefing: Briefing?,
    brand: BrandConfig,
    heroArt: HeroArtIndex?,
) {
    // Frosted Line-ups Pitch Section (soccer)
    if (briefing != null) {
        LineupsSection(briefing = briefing, game = game, brand = brand, heroArt = heroArt)
    }

    // Recent form
    val forms = briefing?.form.orEmpty()
    if (forms.isNotEmpty()) {
        BriefingCard(title = "RECENT FORM") {
            forms.forEach { tf ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                ) {
                    Text(tf.name, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        tf.games.take(5).forEach { fg ->
                            val pillColor = when (fg.result) {
                                "W" -> StubsColors.GreenWin
                                "D" -> StubsColors.AmberDraw
                                else -> StubsColors.Red
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(pillColor.copy(alpha = 0.22f)),
                            ) {
                                Text(fg.result, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = pillColor)
                            }
                        }
                    }
                }
            }
        }
    }

    // NFL Injuries
    val injuries = briefing?.nfl?.injuries.orEmpty()
    if (injuries.isNotEmpty()) {
        BriefingCard(title = brand.phoneWord("injury_report").uppercase()) {
            injuries.take(8).forEach { inj ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${inj.name} (${inj.pos.orEmpty()})", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = StubsColors.Paper)
                        inj.detail?.let { Text(it, fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted) }
                    }
                    Text(
                        text = inj.status.uppercase(),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (inj.status.equals("Out", true)) StubsColors.Red else StubsColors.AmberDraw,
                    )
                }
            }
        }
    }

    // NFL Weather card
    briefing?.nfl?.weather?.let { w ->
        BriefingCard(title = "CONDITIONS") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Icon(Icons.Rounded.Air, contentDescription = null, tint = StubsColors.EyebrowLeague, modifier = Modifier.size(20.dp))
                val parts = listOfNotNull(
                    w.tempC?.let { "${it.toInt()}°C" },
                    w.gustKmh?.let { brand.fill(brand.phoneWord("weather_wind"), "kmh" to it.toInt()) },
                    if (w.outdoor == false) "Indoor" else if (w.outdoor == true) "Outdoor" else null,
                )
                Text(parts.joinToString(" · "), fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = StubsColors.Paper)
            }
        }
    }

    // Team news
    briefing?.news?.let { news ->
        val ctx = LocalContext.current
        BriefingCard(title = brand.phoneWord("team_news").uppercase()) {
            Text(news.summary, fontFamily = StubsFonts.Barlow, fontSize = 14.sp, lineHeight = 20.sp, color = StubsColors.Paper)
            news.articles.take(3).forEach { art ->
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = art.url != null) {
                            art.url?.let { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) } }
                        }
                        .padding(vertical = 4.dp),
                ) {
                    Text(art.headline, fontFamily = StubsFonts.Barlow, fontSize = 13.sp, color = StubsColors.EyebrowLeague, modifier = Modifier.weight(1f))
                    if (art.url != null) Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = StubsColors.Muted, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun ActWatchContent(briefing: Briefing?, brand: BrandConfig) {
    // Soccer scoring leaders
    val soccerLeaders = briefing?.leaders.orEmpty()
    if (soccerLeaders.isNotEmpty()) {
        BriefingCard(title = brand.phoneWord("carries").uppercase()) {
            soccerLeaders.take(4).forEach { l ->
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                ) {
                    Column {
                        Text(l.name, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper)
                        l.teamName?.let { Text(it, fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted) }
                    }
                    Text("${l.value} ${l.kind}", fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StubsColors.Red)
                }
            }
        }
    }

    // NFL Matchup breakdown comparison bars
    val units = briefing?.nfl?.units
    if (units != null && briefing.home.id in units && briefing.away.id in units) {
        val hMap = units[briefing.home.id].orEmpty()
        val aMap = units[briefing.away.id].orEmpty()
        val metrics = hMap.keys.intersect(aMap.keys).take(4)
        if (metrics.isNotEmpty()) {
            BriefingCard(title = brand.phoneWord("matchup_breakdown").uppercase()) {
                metrics.forEach { key ->
                    val hv = hMap[key] ?: 0.0
                    val av = aMap[key] ?: 0.0
                    val max = maxOf(kotlin.math.abs(hv), kotlin.math.abs(av), 1.0)
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(String.format("%.1f", av), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Paper)
                            Text(key.replace("_", " ").uppercase(), fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = StubsColors.Muted)
                            Text(String.format("%.1f", hv), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Paper)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().height(6.dp)) {
                            Box(modifier = Modifier.weight(1f).clip(CircleShape).background(StubsColors.Hairline.copy(alpha = 0.4f))) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .fillMaxWidth((kotlin.math.abs(av) / max).toFloat().coerceIn(0.1f, 1f))
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(briefing.away.colour?.let { Color(it) } ?: StubsColors.Paper)
                                )
                            }
                            Box(modifier = Modifier.weight(1f).clip(CircleShape).background(StubsColors.Hairline.copy(alpha = 0.4f))) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .fillMaxWidth((kotlin.math.abs(hv) / max).toFloat().coerceIn(0.1f, 1f))
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(briefing.home.colour?.let { Color(it) } ?: StubsColors.Red)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val nflLeaders = briefing?.nfl?.leaders.orEmpty()
    if (nflLeaders.isNotEmpty()) {
        BriefingCard(title = "PLAYERS TO WATCH") {
            nflLeaders.take(6).forEach { l ->
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${l.name} (${l.pos.orEmpty()})", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper)
                        l.line?.let { Text(it, fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted) }
                    }
                    Text("${l.value} ${l.unit.orEmpty()}", fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper)
                }
            }
        }
    }

    // Videos horizontal rail
    val videos = briefing?.videos.orEmpty()
    if (videos.isNotEmpty()) {
        val ctx = LocalContext.current
        BriefingCard(title = "VIDEOS") {
            LazyRow(
                contentPadding = PaddingValues(0.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(videos, key = { it.videoId }) { v ->
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .width(210.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(StubsColors.Paper.copy(alpha = 0.06f))
                            .clickable {
                                runCatching {
                                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${v.videoId}")))
                                }
                            }
                            .padding(12.dp),
                    ) {
                        Text(v.title, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Paper, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = StubsColors.Red, modifier = Modifier.size(14.dp))
                            Text(v.channel ?: "YouTube", fontFamily = StubsFonts.Barlow, fontSize = 11.sp, color = StubsColors.Muted)
                        }
                    }
                }
            }
        }
    }

    val hooks = (briefing?.worth.orEmpty().ifEmpty { briefing?.hooks.orEmpty() }).take(4)
    if (hooks.isNotEmpty()) {
        BriefingCard(title = brand.phoneWord("act_watch").uppercase()) {
            hooks.forEach { h ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                    Text("///", fontFamily = StubsFonts.BarlowCondensed, fontWeight = FontWeight.Bold, color = StubsColors.Red, fontSize = 13.sp)
                    Text(h, fontFamily = StubsFonts.Barlow, fontSize = 14.sp, lineHeight = 20.sp, color = StubsColors.Paper)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FullTableSheet(
    table: CompetitionTable,
    brand: BrandConfig,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = StubsColors.Panel,
        contentColor = StubsColors.Paper,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text(
                text = "${table.name.uppercase()} · ${brand.phoneWord("full_table").uppercase()}",
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                color = StubsColors.Paper,
                modifier = Modifier.slant(),
            )
            Spacer(Modifier.height(12.dp))
            table.groups.forEach { g ->
                g.name?.let {
                    Text(it.uppercase(), fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = StubsColors.Muted, modifier = Modifier.padding(vertical = 6.dp))
                }
                g.rows.forEach { r ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text(r.rank.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Muted, modifier = Modifier.width(24.dp))
                        Text(r.name, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = StubsColors.Paper, modifier = Modifier.weight(1f))
                        Text(if (table.isNfl) r.nflRecord else "${r.points} pts", fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Paper)
                    }
                    HorizontalDivider(color = StubsColors.Divider.copy(alpha = 0.4f))
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun BriefingCard(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .smokedSurface(shape = RoundedCornerShape(PhoneTokens.CARD_RADIUS.dp), elevation = 8.dp)
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = title,
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                color = StubsColors.Muted,
            )
            if (actionLabel != null && onAction != null) {
                Text(
                    text = actionLabel,
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = StubsColors.Red,
                    modifier = Modifier.clickable(onClick = onAction),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}
