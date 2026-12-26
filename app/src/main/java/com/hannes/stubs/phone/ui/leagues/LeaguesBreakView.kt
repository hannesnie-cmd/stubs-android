package com.hannes.stubs.phone.ui.leagues

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.hannes.stubs.phone.ui.theme.slant
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.LgBreak
import com.hannes.stubs.phone.core.LgGame
import com.hannes.stubs.phone.core.LgRow
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.breakProgress
import com.hannes.stubs.phone.core.gamesWhileYouWait
import com.hannes.stubs.phone.core.leaguesComingBack
import com.hannes.stubs.phone.core.toGame
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.GlassPill
import com.hannes.stubs.phone.ui.theme.Lightsaber
import com.hannes.stubs.phone.ui.theme.PaperPill
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import com.hannes.stubs.phone.ui.theme.stubsPressScale
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.Locale

private val shortDayFmt = DateTimeFormatter.ofPattern("d MMM", Locale.UK)
private val fullDayFmt = DateTimeFormatter.ofPattern("EEE d MMM", Locale.UK)

/**
 * Date caption under a league's logo in the strip: next game's day or when it is back from a break.
 */
fun leagueStripCaption(row: LgRow, brand: BrandConfig, now: Instant): String {
    if (row.onBreak) {
        return row.back?.format(shortDayFmt) ?: brand.phoneWord("break_tbc")
    }
    val next = row.games.firstOrNull { it.end.isAfter(now) } ?: return ""
    if (!next.kickoff.isAfter(now)) return brand.phoneWord("break_now")
    return if (BerlinTime.tvDay(next.kickoff) == BerlinTime.tvDay(now)) {
        brand.phoneWord("today")
    } else {
        BerlinTime.shortWeekday(BerlinTime.tvDay(next.kickoff))
    }
}

/**
 * Leagues Break View (port of iOS `LeaguesBreakView.swift`):
 *   - Slanted oversized days-left countdown card with glowing red Lightsaber progress bar
 *   - "Remind me" toggle for the opener
 *   - "First games back"
 *   - "On while you wait" rail across other leagues
 *   - "Who's back when" sorted calendar of paused leagues
 */
@Composable
fun LeaguesBreakView(
    row: LgRow,
    allRows: List<LgRow>,
    brand: BrandConfig,
    remindedIds: Set<String>,
    now: Instant,
    onToggleRemind: (Game) -> Unit,
    onOpenGame: (Game) -> Unit,
    onSelectLeague: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember(now) { BerlinTime.localDay(now) }
    val pause = row.pause ?: LgBreak()
    val whileWaiting = remember(allRows, now) {
        gamesWhileYouWait(allRows.filter { !it.onBreak }, now, limit = 6)
    }
    val comingBack = remember(allRows) { leaguesComingBack(allRows) }

    LazyColumn(
        contentPadding = PaddingValues(
            start = PhoneTokens.SIDE_PADDING.dp,
            end = PhoneTokens.SIDE_PADDING.dp,
            bottom = (PhoneTokens.DOCK_HEIGHT + 34).dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier,
    ) {
        // Countdown Card with warm crimson atmospheric wash
        item(key = "break_card") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .smokedSurface(shape = RoundedCornerShape(24.dp), elevation = 14.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.radialGradient(
                            0.0f to StubsColors.Red.copy(alpha = 0.22f),
                            0.75f to androidx.compose.ui.graphics.Color.Transparent,
                            center = androidx.compose.ui.geometry.Offset(120f, 80f),
                            radius = 540f,
                        )
                    )
                    .padding(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Slashes(count = 3, height = 9.dp)
                    val kindKey = when (pause.kind) {
                        LgBreak.Kind.WINTER -> "break_winter"
                        LgBreak.Kind.ROUNDS -> "break_rounds"
                        LgBreak.Kind.OTHER -> "break_break"
                    }
                    Text(
                        text = brand.phoneWord(kindKey).uppercase(),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = StubsColors.Red,
                    )
                }

                Spacer(Modifier.height(10.dp))

                val back = row.back
                if (back != null) {
                    val (daysLeft, done) = breakProgress(pause.last, back, today)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (daysLeft > 0) {
                            Text(
                                text = daysLeft.toString(),
                                fontFamily = StubsFonts.BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 72.sp,
                                lineHeight = 64.sp,
                                color = StubsColors.Paper,
                                modifier = Modifier.slant(),
                            )
                        }
                        Column {
                            Text(
                                text = brand.phoneWord(
                                    when (daysLeft) {
                                        0 -> "break_today"
                                        1 -> "break_day"
                                        else -> "break_days"
                                    }
                                ),
                                fontFamily = StubsFonts.Barlow,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = StubsColors.Paper,
                            )
                            val opener = pause.first.firstOrNull()
                            val detail = buildString {
                                append(back.format(fullDayFmt))
                                if (opener != null && !opener.tbd) append(", ${BerlinTime.clock(opener.kickoff)}")
                                opener?.round?.let { append(" · $it") }
                            }
                            Text(detail, fontFamily = StubsFonts.Barlow, fontSize = 13.sp, color = StubsColors.EyebrowLeague)
                        }
                    }

                    if (pause.last != null && done != null) {
                        Spacer(Modifier.height(16.dp))
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(4.dp)) {
                            val totalW = maxWidth
                            val litW = (totalW * done.toFloat()).coerceAtLeast(12.dp)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .align(Alignment.CenterStart)
                                    .clip(CircleShape)
                                    .background(StubsColors.Paper.copy(alpha = 0.16f)),
                            )
                            Lightsaber(width = litW, height = 3.dp, modifier = Modifier.align(Alignment.CenterStart))
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = brand.fill(brand.phoneWord("break_last"), "date" to pause.last.format(shortDayFmt)),
                                fontFamily = StubsFonts.Barlow,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = StubsColors.NavInactive,
                            )
                            Text(
                                text = back.format(shortDayFmt),
                                fontFamily = StubsFonts.Barlow,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = StubsColors.NavInactive,
                            )
                        }
                    }

                    pause.first.firstOrNull()?.takeIf { !it.tbd }?.let { opener ->
                        val openerGame = opener.toGame(brand)
                        val isOn = opener.id in remindedIds
                        Spacer(Modifier.height(16.dp))
                        if (isOn) {
                            GlassPill(
                                text = brand.phoneWord("break_remind_set"),
                                icon = Icons.Rounded.NotificationsActive,
                                highlightColor = StubsColors.Red,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onToggleRemind(openerGame) },
                            )
                        } else {
                            PaperPill(
                                text = brand.phoneWord("menu_remind"),
                                icon = Icons.Rounded.NotificationsNone,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onToggleRemind(openerGame) },
                            )
                        }
                    }
                } else {
                    Text(
                        text = pause.nextRound?.let { brand.fill(brand.phoneWord("break_next_round"), "round" to it) }
                            ?: brand.phoneWord("leagues_empty"),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = StubsColors.Paper,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = brand.phoneWord("break_no_dates"),
                        fontFamily = StubsFonts.Barlow,
                        fontSize = 14.sp,
                        color = StubsColors.EyebrowLeague,
                    )
                }
            }
        }

        // First games back
        if (pause.first.isNotEmpty()) {
            item(key = "first_back_head") {
                BreakHeading(brand.phoneWord("break_first_games"))
            }
            items(pause.first, key = { "fb_${it.id}" }) { g ->
                CompactBreakGameRow(g) { onOpenGame(g.toGame(brand)) }
            }
        }

        // On while you wait rail
        if (whileWaiting.isNotEmpty()) {
            item(key = "wait_rail") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BreakHeading(brand.phoneWord("break_meanwhile"))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(whileWaiting, key = { "w_${it.id}" }) { g ->
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .width(156.dp)
                                    .height(92.dp)
                                    .smokedSurface(shape = RoundedCornerShape(14.dp), elevation = 6.dp)
                                    .stubsPressScale(pressedScale = 0.95f) { onOpenGame(g.toGame(brand)) }
                                    .padding(12.dp),
                            ) {
                                Text(
                                    text = "${BerlinTime.shortWeekday(BerlinTime.tvDay(g.kickoff))} ${BerlinTime.clock(g.kickoff)}",
                                    fontFamily = StubsFonts.Barlow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = StubsColors.Muted,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Crest(url = g.first.crest, abbr = g.first.code, size = 24.dp, accentHex = g.first.colour)
                                    Crest(url = g.second.crest, abbr = g.second.code, size = 24.dp, accentHex = g.second.colour)
                                }
                                Text(
                                    text = "${g.first.code} ${g.sep} ${g.second.code}",
                                    fontFamily = StubsFonts.BarlowCondensed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = StubsColors.Paper,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Who's back when
        if (comingBack.isNotEmpty()) {
            item(key = "coming_back") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .smokedSurface(shape = RoundedCornerShape(18.dp), elevation = 6.dp)
                        .padding(16.dp),
                ) {
                    BreakHeading(brand.phoneWord("break_calendar"))
                    Spacer(Modifier.height(10.dp))
                    comingBack.forEachIndexed { idx, (r, backDate) ->
                        if (idx > 0) HorizontalDivider(color = StubsColors.Divider.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))
                        val (left, _) = breakProgress(r.pause?.last, backDate, today)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .stubsPressScale(pressedScale = 0.98f) { onSelectLeague(r.slug) },
                        ) {
                            Column {
                                Text(r.label, fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StubsColors.Paper)
                                Text(backDate.format(fullDayFmt), fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
                            }
                            Text(
                                text = if (left == 0) brand.phoneWord("break_today")
                                else if (left == 1) brand.phoneWord("break_day_short")
                                else brand.fill(brand.phoneWord("break_days_short"), "n" to left),
                                fontFamily = StubsFonts.BarlowSemiCondensed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = StubsColors.Red,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakHeading(text: String) {
    Text(
        text = text.uppercase(),
        fontFamily = StubsFonts.Barlow,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.2.sp,
        color = StubsColors.Muted,
    )
}

@Composable
private fun CompactBreakGameRow(g: LgGame, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .smokedSurface(shape = RoundedCornerShape(14.dp), elevation = 6.dp)
            .stubsPressScale(pressedScale = 0.97f, onClick = onClick)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            Crest(url = g.first.crest, abbr = g.first.code, size = 24.dp, accentHex = g.first.colour)
            Text(
                text = "${g.first.short} ${g.sep} ${g.second.short}",
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = StubsColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = if (g.tbd) "TBD" else "${BerlinTime.shortWeekday(BerlinTime.tvDay(g.kickoff))} ${BerlinTime.clock(g.kickoff)}",
            fontFamily = StubsFonts.BarlowSemiCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = StubsColors.EyebrowLeague,
        )
    }
}
