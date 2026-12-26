package com.hannes.stubs.phone.ui.briefing

import android.graphics.Paint
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import com.hannes.stubs.phone.ui.theme.slant
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Briefing
import com.hannes.stubs.phone.core.FormationSpot
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.HeroArtIndex
import com.hannes.stubs.phone.core.LineupBoard
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.HeroBackdrop
import com.hannes.stubs.phone.ui.theme.SlantLinesTitle
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import com.hannes.stubs.phone.ui.theme.stubsPressScale
import java.time.Instant

/**
 * Frosted Line-ups pitch section (port of iOS `BriefingLineups.swift`, round 3).
 * Hollow stroked shirt numbers for projected `LastXi`, solid bright paper numbers for confirmed `Today's XI`.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LineupsSection(
    briefing: Briefing,
    game: Game,
    brand: BrandConfig,
    heroArt: HeroArtIndex?,
    modifier: Modifier = Modifier,
) {
    val sides = remember(briefing) { LineupBoard.sides(briefing) } ?: return
    var selectedId by remember(briefing.id) { mutableStateOf(LineupBoard.openingTeam(briefing)) }
    val activeSide = sides.firstOrNull { it.team.id == selectedId } ?: sides.first()
    val clubTint = activeSide.team.colour?.let { Color(it) } ?: StubsColors.Red
    val pill = remember(briefing) { LineupBoard.pill(briefing, Instant.now()) }
    val lineupPick = remember(heroArt, activeSide, game) {
        LineupBoard.art(heroArt, activeSide, game.competitionKey, game.sport)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Club Line-up Cutout Poster (exact port of iOS BriefingLineups.swift round 3)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
        ) {
            HeroBackdrop(
                pick = lineupPick,
                fallbackUrl = game.background,
                fallbackRes = R.drawable.onb_hero_stadium,
                cutoutShiftX = 68.dp,
                modifier = Modifier.fillMaxSize(),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Slashes(count = 3, height = 12.dp)
                    Text(
                        text = brand.phoneWord(
                            if (activeSide.xi == null) "xi_lineup" else if (activeSide.isToday) "xi_today" else "xi_last"
                        ).uppercase(),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = (12f * 0.11f).sp,
                        color = if (activeSide.isToday) StubsColors.Paper else StubsColors.EyebrowLeague,
                    )
                }
                Spacer(Modifier.height(6.dp))
                SlantLinesTitle(
                    lines = listOf(brand.short(activeSide.team.name)),
                    baseSize = 52f,
                    minSize = 30f,
                    availableWidth = 220.dp,
                    center = false,
                )
            }
        }

        // Frosted Smoked Obsidian Pitch Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .smokedSurface(shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp), elevation = 12.dp)
                .background(
                    Brush.verticalGradient(
                        0f to clubTint.copy(alpha = 0.22f),
                        0.4f to StubsColors.SmokedFill,
                        1f to StubsColors.Panel,
                    )
                )
                .padding(16.dp),
        ) {
            // Card Header: formation + status note + crest switcher
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    activeSide.xi?.squad?.formation?.let { form ->
                        Text(
                            text = form,
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = StubsColors.Paper,
                        )
                    }
                    val meta = buildList {
                        if (activeSide.xi?.last != null) {
                            add(brand.fill(brand.phoneWord("xi_last_v"), "team" to brand.short(activeSide.xi.last.opponent)))
                        }
                        when (pill) {
                            is LineupBoard.Pill.Due -> add(brand.fill(brand.phoneWord("lineups_in"), "time" to LineupBoard.span(pill.seconds)))
                            LineupBoard.Pill.BothIn -> add(brand.phoneWord("lineups_confirmed"))
                            is LineupBoard.Pill.ToCome -> add(brand.fill(brand.phoneWord("xi_none"), "team" to brand.short(pill.team.name)))
                            null -> Unit
                        }
                    }.joinToString(" · ")
                    if (meta.isNotBlank()) {
                        Text(
                            text = meta,
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = StubsColors.Paper.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Animated Home/Away Crest Switcher
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.dp, StubsColors.Paper.copy(alpha = 0.14f), CircleShape)
                        .padding(4.dp),
                ) {
                    sides.forEach { side ->
                        val on = side.team.id == activeSide.team.id
                        val crestUrl = if (side.team.id == briefing.home.id) game.homeCrest else game.awayCrest
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (on) StubsColors.Paper.copy(alpha = 0.18f) else Color.Transparent)
                                .border(
                                    width = if (on) 1.5.dp else 0.dp,
                                    color = if (on) StubsColors.Red else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .stubsPressScale(pressedScale = 0.90f, onClick = { selectedId = side.team.id }),
                        ) {
                            Crest(
                                url = crestUrl,
                                abbr = side.team.abbr ?: side.team.name.take(3),
                                size = 26.dp,
                                accentHex = side.team.colour,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Pitch canvas + formation players
            Crossfade(targetState = activeSide, label = "lineups_side") { side ->
                if (side.spots.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                    ) {
                        Text(
                            text = brand.fill(brand.phoneWord("xi_none"), "team" to brand.short(side.team.name)),
                            fontFamily = StubsFonts.Barlow,
                            fontSize = 14.sp,
                            color = StubsColors.Muted,
                        )
                    }
                } else {
                    PitchFormationBoard(
                        spots = side.spots,
                        confirmed = side.isToday,
                        clubColour = side.team.colour?.let { Color(it) } ?: StubsColors.Red,
                    )
                }
            }
        }

        // Changes since last XI
        val changes = activeSide.changes
        if (changes != null && (changes.ins.isNotEmpty() || changes.outs.isNotEmpty())) {
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .smokedSurface(shape = RoundedCornerShape(16.dp), elevation = 6.dp)
                    .padding(14.dp),
            ) {
                Text(
                    text = brand.phoneWord("xi_changes_title").uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = StubsColors.Muted,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    changes.ins.forEach { name ->
                        ChangeChip(label = brand.phoneWord("xi_in"), name = name, color = StubsColors.GreenWin)
                    }
                    changes.outs.forEach { name ->
                        ChangeChip(label = brand.phoneWord("xi_out"), name = name, color = StubsColors.Red)
                    }
                }
            }
        }

        // Bench chips
        val bench = activeSide.xi?.squad?.bench.orEmpty()
        if (bench.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .smokedSurface(shape = RoundedCornerShape(16.dp), elevation = 6.dp)
                    .padding(14.dp),
            ) {
                Text(
                    text = brand.phoneWord("xi_bench").uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = StubsColors.Muted,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    bench.forEach { p ->
                        Text(
                            text = "${p.number?.let { "$it " }.orEmpty()}${p.name.substringAfterLast(" ")}",
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = StubsColors.EyebrowLeague,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(StubsColors.Paper.copy(alpha = 0.06f))
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PitchFormationBoard(
    spots: List<FormationSpot>,
    confirmed: Boolean,
    clubColour: Color,
) {
    val grouped = remember(spots) { spots.groupBy { it.row }.toSortedMap() }
    val numRows = grouped.size

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(366f / 372f)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF0E0F12),
                    1f to Color(0xFF15161A),
                )
            )
            .border(1.dp, StubsColors.Paper.copy(alpha = 0.14f), RoundedCornerShape(16.dp)),
    ) {
        val boardW = maxWidth
        val boardH = maxHeight

        // Minimalist pitch markings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val lineColor = Color(0xFFF3F1ED).copy(alpha = 0.16f)
            val stroke = Stroke(width = 1.2.dp.toPx())
            // Top halfway line + arc
            drawLine(lineColor, Offset(0f, 1f), Offset(size.width, 1f), strokeWidth = 1.2.dp.toPx())
            drawCircle(lineColor, radius = size.width * 0.16f, center = Offset(size.width / 2f, 0f), style = stroke)
            // Outer penalty box (bottom)
            val boxW = size.width * 0.62f
            val boxH = size.height * 0.24f
            drawRect(lineColor, topLeft = Offset((size.width - boxW) / 2f, size.height - boxH), size = Size(boxW, boxH), style = stroke)
            // Six-yard box
            val sixW = size.width * 0.28f
            val sixH = size.height * 0.09f
            drawRect(lineColor, topLeft = Offset((size.width - sixW) / 2f, size.height - sixH), size = Size(sixW, sixH), style = stroke)
            // Penalty spot
            drawCircle(lineColor, radius = 2.5.dp.toPx(), center = Offset(size.width / 2f, size.height - boxH * 0.66f))
        }

        // Players positioned by Formation row (front row top, keeper bottom)
        grouped.entries.forEachIndexed { visualRowIdx, (_, rowPlayers) ->
            val yShare = LineupBoard.rowTop(visualRowIdx, numRows) / 372.0
            rowPlayers.forEachIndexed { i, spot ->
                val xShare = LineupBoard.across(i, rowPlayers.size)
                val x = boardW * xShare.toFloat() - 38.dp
                val y = boardH * yShare.toFloat() - 6.dp
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(76.dp)
                        .offset(x = x, y = y),
                ) {
                    ShirtNumber(
                        number = spot.player.number?.toString() ?: "—",
                        solid = confirmed,
                        accent = clubColour,
                    )
                    val surname = spot.player.name.substringAfterLast(" ") + if (spot.player.captain) " (C)" else ""
                    Text(
                        text = surname.uppercase(),
                        fontFamily = StubsFonts.BarlowSemiCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.3.sp,
                        color = if (confirmed) StubsColors.Paper else StubsColors.Paper.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Barlow Condensed Black slanted shirt number — solid bright paper when confirmed, hollow outline when last XI.
 */
@Composable
private fun ShirtNumber(
    number: String,
    solid: Boolean,
    accent: Color,
) {
    val ctx = LocalContext.current
    val density = LocalDensity.current
    val tf = remember(ctx) {
        runCatching { ResourcesCompat.getFont(ctx, R.font.barlow_condensed_black) }.getOrNull()
    }
    val textSizePx = with(density) { 28.sp.toPx() }
    val fillArgb = StubsColors.Paper.toArgb()
    val strokeArgb = StubsColors.Paper.copy(alpha = 0.85f).toArgb()

    Box(modifier = Modifier.height(30.dp).width(44.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawIntoCanvas { canvas ->
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = tf
                    textSize = textSizePx
                    textSkewX = -0.16f
                    textAlign = Paint.Align.CENTER
                    if (solid) {
                        style = Paint.Style.FILL
                        color = fillArgb
                        setShadowLayer(8f, 0f, 2f, accent.copy(alpha = 0.55f).toArgb())
                    } else {
                        style = Paint.Style.STROKE
                        strokeWidth = 2.4f
                        color = strokeArgb
                    }
                }
                val y = size.height / 2f - (paint.descent() + paint.ascent()) / 2f
                canvas.nativeCanvas.drawText(number, size.width / 2f, y, paint)
            }
        }
    }
}

@Composable
private fun ChangeChip(label: String, name: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp),
    ) {
        Text(
            text = label.uppercase(),
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = color,
        )
        Text(
            text = name,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = StubsColors.Paper,
        )
    }
}
