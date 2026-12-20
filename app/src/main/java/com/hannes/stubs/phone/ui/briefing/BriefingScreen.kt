package com.hannes.stubs.phone.ui.briefing

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Briefing
import com.hannes.stubs.phone.core.BriefingAct
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.HeroArtIndex
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.countdownText
import com.hannes.stubs.phone.ui.theme.Atmosphere
import com.hannes.stubs.phone.ui.theme.ChannelPill
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.KenBurnsBackdrop
import com.hannes.stubs.phone.ui.theme.Lightsaber
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import java.time.Instant

@Composable
fun BriefingScreen(
    game: Game,
    briefing: Briefing?,
    isLoading: Boolean,
    brand: BrandConfig,
    heroArt: HeroArtIndex?,
    isReminded: Boolean,
    onBack: () -> Unit,
    onWatch: () -> Unit,
    onToggleReminder: () -> Unit,
) {
    val now = remember { Instant.now() }
    val (line1, line2) = game.displayMatchup(brand)
    val sep = game.matchupSeparator(brand)
    val countdown = countdownText(game.kickoff, now)
    val backdropUrl = game.background ?: heroArt?.backdropFor(game.competitionKey, game.sport)
    var activeAct by remember { mutableStateOf(BriefingAct.WHY) }

    Box(modifier = Modifier.fillMaxSize().background(StubsColors.Bg)) {
        KenBurnsBackdrop(imageUrl = backdropUrl, modifier = Modifier.fillMaxSize())
        Atmosphere(opacity = 0.2f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 32.dp),
        ) {
            // Top bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp, vertical = 14.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .smokedSurface(shape = CircleShape, elevation = 6.dp)
                        .clickable(onClick = onBack),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = StubsColors.Paper,
                        modifier = Modifier.size(20.dp),
                    )
                }

                if (countdown != null) {
                    Box(
                        modifier = Modifier
                            .smokedSurface(shape = CircleShape, elevation = 4.dp)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "KICK-OFF IN $countdown",
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp,
                            color = StubsColors.Paper,
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .smokedSurface(
                            shape = CircleShape,
                            elevation = 6.dp,
                            highlightColor = if (isReminded) StubsColors.Red else null,
                        )
                        .clickable(onClick = onToggleReminder),
                ) {
                    Icon(
                        imageVector = if (isReminded) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                        contentDescription = "Remind me",
                        tint = if (isReminded) StubsColors.Red else StubsColors.Paper,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Matchup Hero Header
            Column(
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
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = StubsColors.EyebrowLeague,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (line2 != null) "${line1.uppercase()} $sep ${line2.uppercase()}" else line1.uppercase(),
                    fontFamily = StubsFonts.BarlowCondensed,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 36.sp,
                    lineHeight = 36.sp,
                    color = StubsColors.Paper,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val kickStr = game.kickoff?.let { "${BerlinTime.homeDayLabel(BerlinTime.tvDay(it), now)} · ${BerlinTime.clock(it)}" }
                    val meta = listOfNotNull(kickStr, briefing?.venue ?: game.venue).joinToString(" · ")
                    Text(
                        text = meta,
                        fontFamily = StubsFonts.BarlowSemiCondensed,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = StubsColors.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    (briefing?.tv ?: game.channel.name).takeIf { it.isNotBlank() }?.let { ch ->
                        ChannelPill(name = ch, isLive = game.isLive(now))
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Primary Watch button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(CircleShape)
                        .background(StubsColors.Red)
                        .clickable(onClick = onWatch),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = StubsColors.Paper, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (game.isLive(now)) "Watch live" else "Watch stream",
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = StubsColors.Paper,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // 3-Act Selector Bar
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
            ) {
                BriefingAct.entries.forEach { act ->
                    val selected = act == activeAct
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .smokedSurface(
                                shape = RoundedCornerShape(14.dp),
                                elevation = if (selected) 8.dp else 2.dp,
                                highlightColor = if (selected) StubsColors.Paper else null,
                            )
                            .clickable { activeAct = act }
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                    ) {
                        Text(
                            text = act.title,
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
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
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
                ) {
                    when (activeAct) {
                        BriefingAct.WHY -> ActWhyContent(game = game, briefing = briefing)
                        BriefingAct.WHO -> ActWhoContent(briefing = briefing)
                        BriefingAct.WATCH -> ActWatchContent(briefing = briefing)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActWhyContent(game: Game, briefing: Briefing?) {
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
                    Text("•", color = StubsColors.Red, fontWeight = FontWeight.Bold)
                    Text(s.text, fontFamily = StubsFonts.Barlow, fontSize = 14.sp, lineHeight = 20.sp, color = StubsColors.EyebrowLeague)
                }
            }
        }
    }

    // Soccer mini-table with If Win projection
    val tableRows = briefing?.table.orEmpty()
    if (tableRows.isNotEmpty()) {
        BriefingCard(title = "TABLE CONTEXT") {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                Text("#", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StubsColors.Muted, modifier = Modifier.width(24.dp))
                Text("CLUB", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StubsColors.Muted, modifier = Modifier.weight(1f))
                Text("PTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(36.dp))
                Text("IF WIN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StubsColors.Red, textAlign = TextAlign.End, modifier = Modifier.width(46.dp))
            }
            HorizontalDivider(color = StubsColors.Divider)
            tableRows.forEach { r ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (r.playing) StubsColors.Paper.copy(alpha = 0.06f) else Color.Transparent)
                        .padding(vertical = 8.dp),
                ) {
                    Text(r.rank.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Muted, modifier = Modifier.width(24.dp))
                    Text(r.name, fontFamily = StubsFonts.Barlow, fontWeight = if (r.playing) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp, color = StubsColors.Paper, modifier = Modifier.weight(1f))
                    Text(r.points.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper, textAlign = TextAlign.End, modifier = Modifier.width(36.dp))
                    Text(r.ifWin?.toString() ?: "—", fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (r.ifWin != null) StubsColors.Red else StubsColors.Muted, textAlign = TextAlign.End, modifier = Modifier.width(46.dp))
                }
            }
        }
    }

    // NFL division table
    val nflDiv = briefing?.nfl?.division.orEmpty()
    if (nflDiv.isNotEmpty()) {
        BriefingCard(title = nflDiv.first().group.uppercase()) {
            nflDiv.forEach { row ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (row.playing) StubsColors.Paper.copy(alpha = 0.06f) else Color.Transparent)
                        .padding(vertical = 7.dp),
                ) {
                    Text(row.rank.toString(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Muted, modifier = Modifier.width(24.dp))
                    Text(row.name, fontFamily = StubsFonts.Barlow, fontWeight = if (row.playing) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp, color = StubsColors.Paper, modifier = Modifier.weight(1f))
                    Text(row.record.orEmpty(), fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.Paper)
                }
            }
        }
    }

    // Head-to-head
    briefing?.h2h?.let { h2h ->
        BriefingCard(title = "HEAD TO HEAD (${h2h.wins}W · ${h2h.draws}D · ${h2h.losses}L)") {
            h2h.games.take(4).forEach { m ->
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                ) {
                    Text("${m.home} v ${m.away}", fontFamily = StubsFonts.Barlow, fontSize = 14.sp, color = StubsColors.Paper)
                    val sc = if (m.homeScore != null && m.awayScore != null) "${m.homeScore}–${m.awayScore}" else m.result.orEmpty()
                    Text(sc, fontFamily = StubsFonts.BarlowSemiCondensed, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StubsColors.EyebrowLeague)
                }
            }
        }
    }
}

@Composable
private fun ActWhoContent(briefing: Briefing?) {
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
                                    .size(22.dp)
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
        BriefingCard(title = "INJURY REPORT") {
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

    // Team news
    briefing?.news?.let { news ->
        BriefingCard(title = "TEAM NEWS") {
            Text(news.summary, fontFamily = StubsFonts.Barlow, fontSize = 14.sp, lineHeight = 20.sp, color = StubsColors.Paper)
        }
    }

    // Line-ups status
    if (briefing?.lineupsIn == true) {
        BriefingCard(title = "CONFIRMED LINE-UPS") {
            listOfNotNull(briefing.lineups?.home, briefing.lineups?.away).forEach { sq ->
                Text(
                    text = "${sq.team}${sq.formation?.let { " · $it" }.orEmpty()}",
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = StubsColors.Red,
                    modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
                )
                Text(
                    text = sq.starters.joinToString(" · ") { it.name },
                    fontFamily = StubsFonts.Barlow,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = StubsColors.EyebrowLeague,
                )
            }
        }
    } else if (briefing?.lineupsAt != null) {
        BriefingCard(title = "LINE-UPS") {
            Text(
                text = "Line-ups are announced at ${BerlinTime.clock(briefing.lineupsAt)} and appear here automatically.",
                fontFamily = StubsFonts.Barlow,
                fontSize = 14.sp,
                color = StubsColors.Muted,
            )
        }
    }
}

@Composable
private fun ActWatchContent(briefing: Briefing?) {
    // Key duel / scoring leaders
    val soccerLeaders = briefing?.leaders.orEmpty()
    if (soccerLeaders.isNotEmpty()) {
        BriefingCard(title = "WHO CARRIES THEM") {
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

    val hooks = (briefing?.worth.orEmpty().ifEmpty { briefing?.hooks.orEmpty() }).take(4)
    if (hooks.isNotEmpty()) {
        BriefingCard(title = "WHAT TO WATCH") {
            hooks.forEach { h ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                    Text("///", fontFamily = StubsFonts.BarlowCondensed, fontWeight = FontWeight.Bold, color = StubsColors.Red, fontSize = 13.sp)
                    Text(h, fontFamily = StubsFonts.Barlow, fontSize = 14.sp, lineHeight = 20.sp, color = StubsColors.Paper)
                }
            }
        }
    }
}

@Composable
private fun BriefingCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .smokedSurface(shape = RoundedCornerShape(PhoneTokens.CARD_RADIUS.dp), elevation = 8.dp)
            .padding(16.dp),
    ) {
        Text(
            text = title,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp,
            color = StubsColors.Muted,
        )
        Spacer(Modifier.height(10.dp))
        content()
    }
}
