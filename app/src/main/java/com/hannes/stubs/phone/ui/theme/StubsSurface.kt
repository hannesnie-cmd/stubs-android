package com.hannes.stubs.phone.ui.theme

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.BrandDefaults
import com.hannes.stubs.phone.core.HeroArtPick
import com.hannes.stubs.phone.core.HeroTitleSizing
import com.hannes.stubs.phone.core.PhoneTokens
import kotlin.math.max
import kotlin.math.tan

/**
 * Exact port of iOS `SlantEffect.swift`: geometric forward horizontal shear around the view's vertical center.
 * Avoids ugly synthetic FontStyle.Italic obliquing on fonts without an italic `.ttf` (BarlowCondensed, ArchivoBlack).
 */
fun Modifier.slant(degrees: Float = PhoneTokens.TITLE_SLANT): Modifier = this.drawWithContent {
    val skewX = -tan(Math.toRadians(degrees.toDouble())).toFloat()
    val tx = -skewX * size.height / 2f
    drawIntoCanvas { canvas ->
        canvas.nativeCanvas.save()
        canvas.nativeCanvas.translate(tx, 0f)
        canvas.nativeCanvas.skew(skewX, 0f)
        drawContent()
        canvas.nativeCanvas.restore()
    }
}

/**
 * Exact port of iOS `SharedGlass.swift` `DarkGlass`:
 * Translucent smoked obsidian lens + whisper of top-third specular sheen + 4-stop specular rim + deep shadow.
 */
fun Modifier.smokedSurface(
    shape: Shape = RoundedCornerShape(PhoneTokens.CARD_RADIUS.dp),
    fill: Color = Color(0xB80E0E11),
    elevation: Dp = 14.dp,
    borderWidth: Dp = 0.85.dp,
    highlightColor: Color? = null,
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = 0.72f),
        spotColor = Color.Black.copy(alpha = 0.82f),
    )
    .clip(shape)
    .background(fill)
    .background(
        Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = 0.085f),
            0.36f to Color.Transparent,
            1.0f to Color.Black.copy(alpha = 0.16f),
        )
    )
    .border(
        width = borderWidth,
        brush = if (highlightColor != null) {
            Brush.verticalGradient(
                0.0f to highlightColor.copy(alpha = 0.92f),
                0.5f to highlightColor.copy(alpha = 0.55f),
                1.0f to highlightColor.copy(alpha = 0.30f),
            )
        } else {
            Brush.verticalGradient(
                0.0f to Color.White.copy(alpha = 0.30f),
                0.38f to Color.White.copy(alpha = 0.07f),
                0.70f to Color.White.copy(alpha = 0.03f),
                1.0f to Color.White.copy(alpha = 0.13f),
            )
        },
        shape = shape,
    )

/**
 * Signature Stubs red laser underline (`Lightsaber`).
 */
@Composable
fun Lightsaber(
    width: Dp = PhoneTokens.DOCK_BEAM_WIDTH.dp,
    height: Dp = PhoneTokens.DOCK_BEAM_HEIGHT.dp,
    modifier: Modifier = Modifier,
) {
    SaberGlow(width = width, height = height, modifier = modifier)
}

/**
 * Shared top row every tab uses: STUBS /// wordmark on the left, trailing control (SettingsOrb or MineAllToggle) on right.
 */
@Composable
fun TopRow(
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PhoneTokens.SIDE_PADDING.dp),
    ) {
        Wordmark(fontSize = PhoneTokens.WORDMARK.sp, showSlashes = true)
        trailing()
    }
}

/**
 * Rulebook's single primary action per screen: warm Paper pill (#F3F1ED) with near-black ink and tactile spring.
 */
@Composable
fun PaperPill(
    text: String,
    icon: ImageVector? = null,
    height: Dp = PhoneTokens.ACTION_HEIGHT.dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(height)
            .shadow(12.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.35f))
            .clip(CircleShape)
            .background(StubsColors.Paper)
            .stubsPressScale(pressedScale = 0.95f, onClick = onClick)
            .padding(horizontal = 20.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = StubsColors.Bg,
                modifier = Modifier.size((PhoneTokens.ACTION_TEXT + 2f).dp),
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = (PhoneTokens.ACTION_TEXT + 2f).sp,
            color = StubsColors.Bg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Secondary smoked-glass action pill.
 */
@Composable
fun GlassPill(
    text: String,
    icon: ImageVector? = null,
    height: Dp = PhoneTokens.ACTION_HEIGHT.dp,
    highlightColor: Color? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(height)
            .smokedSurface(shape = CircleShape, elevation = 8.dp, highlightColor = highlightColor)
            .stubsPressScale(pressedScale = 0.95f, onClick = onClick)
            .padding(horizontal = 18.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = StubsColors.Paper,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = (PhoneTokens.ACTION_TEXT + 1f).sp,
            color = StubsColors.Paper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Circular smoked-glass icon button (Close, Briefing, Settings, PiP, Fullscreen).
 */
@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp = 40.dp,
    active: Boolean = false,
    tint: Color = if (active) StubsColors.Red else StubsColors.Paper,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .smokedSurface(
                shape = CircleShape,
                elevation = 8.dp,
                highlightColor = if (active) StubsColors.Red else null,
            )
            .stubsPressScale(pressedScale = 0.92f, onClick = onClick),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size((size.value * 0.48f).dp),
        )
    }
}

/**
 * Subtle film-grain atmosphere + faint top radial haze (exact port of iOS `Atmosphere` in Theme.swift).
 */
@Composable
fun Atmosphere(
    modifier: Modifier = Modifier,
    opacity: Float = PhoneTokens.GRAIN_OPACITY,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(StubsColors.Paper.copy(alpha = 0.045f), Color.Transparent),
                        center = Offset(0.52f * 1000f, 0.08f * 1000f),
                        radius = 420f,
                    )
                )
        )
        Image(
            painter = painterResource(id = R.drawable.grain_dark),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(opacity),
        )
    }
}

/**
 * Exact port of iOS `Wordmark`: STUBS in ArchivoBlack (`scaleX = 1.15`, leading-anchored) + sheared red `///`.
 */
@Composable
fun Wordmark(
    fontSize: TextUnit = PhoneTokens.WORDMARK.sp,
    color: Color = StubsColors.Paper,
    showSlashes: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Text(
            text = BrandDefaults.NAME.uppercase(),
            fontFamily = StubsFonts.ArchivoBlack,
            fontSize = fontSize,
            color = color,
            letterSpacing = 0.sp,
            maxLines = 1,
            modifier = Modifier
                .graphicsLayer(scaleX = 1.15f, transformOrigin = TransformOrigin(0f, 0.5f))
                .padding(end = (fontSize.value * 0.15f * 2.4f).dp),
        )
        if (showSlashes) {
            Spacer(Modifier.width(2.dp))
            Text(
                text = "///",
                fontFamily = StubsFonts.ArchivoBlack,
                fontSize = fontSize,
                color = StubsColors.Red,
                maxLines = 1,
                modifier = Modifier.slant(),
            )
        }
    }
}

/**
 * Typographic `///` mark in Barlow Bold sheared red (matches iOS `Slashes`).
 */
@Composable
fun Slashes(
    count: Int,
    color: Color = StubsColors.Red,
    dimCount: Int = 0,
    height: Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    val total = count + dimCount
    if (total <= 0) return
    val textSize = height.value.sp
    Text(
        text = buildAnnotatedString {
            repeat(count) {
                withStyle(SpanStyle(color = color)) { append("/") }
            }
            repeat(dimCount) {
                withStyle(SpanStyle(color = StubsColors.Paper.copy(alpha = 0.24f))) { append("/") }
            }
        },
        fontFamily = StubsFonts.Barlow,
        fontWeight = FontWeight.Bold,
        fontSize = textSize,
        lineHeight = textSize,
        maxLines = 1,
        modifier = modifier.slant(),
    )
}

/**
 * Three tier slashes matching iOS `TierSlashes` in ScheduleView.swift:
 * 3 = Must watch (red), 2 = Good watch (litColor), 1 = Optional (litColor).
 */
@Composable
fun TierSlashes(
    tier: String?,
    sizeSp: Float = 14f,
    litColor: Color = StubsColors.Paper,
    modifier: Modifier = Modifier,
) {
    val count = BrandDefaults.tierSpecs.firstOrNull { it.key == tier }?.slashes ?: 0
    if (count <= 0) return
    Slashes(
        count = count,
        color = if (count == 3) StubsColors.Red else litColor,
        dimCount = (3 - count).coerceAtLeast(0),
        height = sizeSp.dp,
        modifier = modifier,
    )
}

/**
 * Helper to measure a line width in BarlowCondensed Black at `baseSize` sp, with deterministic fallback
 * in case a headless environment reports 0 width.
 */
@Composable
private fun measureCondensedWidthPx(text: String, baseSizeSp: Float): Float {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val style = remember(baseSizeSp) {
        TextStyle(
            fontFamily = StubsFonts.BarlowCondensed,
            fontWeight = FontWeight.Black,
            fontSize = baseSizeSp.sp,
        )
    }
    val measured = remember(text, style, measurer) {
        runCatching {
            measurer.measure(
                text = AnnotatedString(text),
                style = style,
                maxLines = 1,
                softWrap = false,
                constraints = Constraints(),
            ).size.width.toFloat()
        }.getOrDefault(0f)
    }
    return if (measured > 1f) measured else text.length * baseSizeSp * 0.44f * density.density
}

/**
 * 1) Exact port of iOS Home Hero `HeroLockup.title`: centred 3-beat slanted poster.
 * Both team names share ONE solved `(fontSize, scaleX)`, separated by symmetric `[Paper 75% rule]  VS  [Paper 75% rule]`.
 */
@Composable
fun HeroPosterTitle(
    line1: String,
    separator: String = "VS",
    line2: String?,
    availableWidth: Dp,
    baseSize: Float = PhoneTokens.TITLE_LINE1,
    minSize: Float = PhoneTokens.TITLE_MIN_SIZE,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val first = line1.uppercase()
    val second = line2?.uppercase()?.takeIf { it.isNotBlank() }
    val w1 = measureCondensedWidthPx(first, baseSize)
    val w2 = second?.let { measureCondensedWidthPx(it, baseSize) } ?: 0f
    val fit = HeroTitleSizing.solvePosterFit(
        w1AtBasePx = w1,
        w2AtBasePx = w2,
        availablePx = availableWidth.value * density,
        density = density,
        baseSize = baseSize,
        minSize = minSize,
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.width(availableWidth),
    ) {
        Text(
            text = first,
            fontFamily = StubsFonts.BarlowCondensed,
            fontWeight = FontWeight.Black,
            fontSize = fit.fontSize.sp,
            lineHeight = (fit.fontSize * 0.88f).sp,
            color = StubsColors.Paper,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
            modifier = Modifier
                .wrapContentWidth(align = Alignment.CenterHorizontally, unbounded = true)
                .graphicsLayer(scaleX = fit.scaleX, transformOrigin = TransformOrigin.Center)
                .slant(),
        )
        if (second != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(fit.ruleWidth.dp)
                        .height(PhoneTokens.TITLE_RULE_HEIGHT.dp)
                        .background(StubsColors.Paper.copy(alpha = 0.75f)),
                )
                Text(
                    text = separator.uppercase(),
                    fontFamily = StubsFonts.BarlowCondensed,
                    fontWeight = FontWeight.Black,
                    fontSize = PhoneTokens.TITLE_VS.sp,
                    lineHeight = (PhoneTokens.TITLE_VS * 0.90f).sp,
                    color = StubsColors.Red,
                    maxLines = 1,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    modifier = Modifier.slant(),
                )
                Box(
                    modifier = Modifier
                        .width(fit.ruleWidth.dp)
                        .height(PhoneTokens.TITLE_RULE_HEIGHT.dp)
                        .background(StubsColors.Paper.copy(alpha = 0.75f)),
                )
            }
            Text(
                text = second,
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Black,
                fontSize = fit.fontSize.sp,
                lineHeight = (fit.fontSize * 0.88f).sp,
                color = StubsColors.Paper,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                modifier = Modifier
                    .wrapContentWidth(align = Alignment.CenterHorizontally, unbounded = true)
                    .graphicsLayer(scaleX = fit.scaleX, transformOrigin = TransformOrigin.Center)
                    .slant(),
            )
        }
    }
}

/**
 * 2) Exact port of iOS `SlantTitle` in AlwaysOnHome.swift: stacks 1..N lines with NO separator rule,
 * all sharing one solved `(fontSize, scaleX)` with tight poster line spacing.
 */
@Composable
fun SlantLinesTitle(
    lines: List<String>,
    baseSize: Float = PhoneTokens.TITLE_LINE1,
    minSize: Float = 18f,
    availableWidth: Dp,
    center: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val clean = lines.map { it.uppercase() }.filter { it.isNotBlank() }
    if (clean.isEmpty()) return
    val density = LocalDensity.current.density
    var maxW = 0f
    clean.forEach { t -> maxW = max(maxW, measureCondensedWidthPx(t, baseSize)) }
    val availDp = max(40.0, (availableWidth.value - baseSize * 0.2f).toDouble())
    val (solvedSize, solvedScaleX) = HeroTitleSizing.solve(
        longestWidthAtBase = (maxW / density).toDouble(),
        baseSize = baseSize.toDouble(),
        baseScaleX = PhoneTokens.TITLE_SCALE_X.toDouble(),
        floorScaleX = PhoneTokens.TITLE_FLOOR_SCALE_X.toDouble(),
        minSize = minOf(baseSize, minSize).toDouble(),
        available = availDp,
    )
    val fs = solvedSize.toFloat()
    val sx = solvedScaleX.toFloat()

    Column(
        horizontalAlignment = if (center) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        modifier = modifier.width(availableWidth),
    ) {
        clean.forEach { line ->
            Text(
                text = line,
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Black,
                fontSize = fs.sp,
                lineHeight = (fs * 0.90f).sp,
                color = StubsColors.Paper,
                maxLines = 1,
                softWrap = false,
                textAlign = if (center) TextAlign.Center else TextAlign.Start,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                modifier = Modifier
                    .wrapContentWidth(
                        align = if (center) Alignment.CenterHorizontally else Alignment.Start,
                        unbounded = true,
                    )
                    .graphicsLayer(
                        scaleX = sx,
                        transformOrigin = if (center) TransformOrigin.Center else TransformOrigin(0f, 0.5f),
                    )
                    .slant(),
            )
        }
    }
}

/**
 * 3) Exact port of iOS `SchedulePoster.title` & `PosterTitle` (PlayerParts.swift):
 * Leading-aligned 2-line poster title with red `VS` or `@` inline before line 2, sharing ONE `(fontSize, scaleX)`.
 */
@Composable
fun PosterTitle(
    line1: String,
    separator: String = "VS",
    line2: String?,
    baseSize: Float = 60f,
    minSize: Float = 30f,
    availableWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val first = line1.uppercase()
    val secondRaw = line2?.uppercase()?.takeIf { it.isNotBlank() }
    val sep = separator.uppercase()
    val secondMeasured = secondRaw?.let { if (sep.isNotBlank()) "$sep $it" else it }
    val w1 = measureCondensedWidthPx(first, baseSize)
    val w2 = secondMeasured?.let { measureCondensedWidthPx(it, baseSize) } ?: 0f
    val slantPadDp = baseSize * tan(Math.toRadians(PhoneTokens.TITLE_SLANT.toDouble())).toFloat() * 0.45f
    val availDp = max(80.0, (availableWidth.value - slantPadDp).toDouble())
    val (solvedSize, solvedScaleX) = HeroTitleSizing.solve(
        longestWidthAtBase = (max(w1, w2) / density).toDouble(),
        baseSize = baseSize.toDouble(),
        baseScaleX = 0.9,
        floorScaleX = PhoneTokens.TITLE_FLOOR_SCALE_X.toDouble(),
        minSize = minOf(baseSize, minSize).toDouble(),
        available = availDp,
    )
    val fs = solvedSize.toFloat()
    val sx = solvedScaleX.toFloat()

    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.width(availableWidth),
    ) {
        Text(
            text = first,
            fontFamily = StubsFonts.BarlowCondensed,
            fontWeight = FontWeight.Black,
            fontSize = fs.sp,
            lineHeight = (fs * 0.88f).sp,
            color = StubsColors.Paper,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
            modifier = Modifier
                .wrapContentWidth(align = Alignment.Start, unbounded = true)
                .graphicsLayer(scaleX = sx, transformOrigin = TransformOrigin(0f, 0.5f))
                .slant(),
        )
        if (secondRaw != null) {
            Text(
                text = buildAnnotatedString {
                    if (sep.isNotBlank()) {
                        withStyle(SpanStyle(color = StubsColors.Red)) { append("$sep ") }
                    }
                    withStyle(SpanStyle(color = StubsColors.Paper)) { append(secondRaw) }
                },
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Black,
                fontSize = fs.sp,
                lineHeight = (fs * 0.88f).sp,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                modifier = Modifier
                    .wrapContentWidth(align = Alignment.Start, unbounded = true)
                    .graphicsLayer(scaleX = sx, transformOrigin = TransformOrigin(0f, 0.5f))
                    .slant(),
            )
        }
    }
}

/**
 * Legacy wrapper delegating cleanly to `PosterTitle` (with separator) or `SlantLinesTitle` (no separator)
 * so every screen gets true geometric `SlantEffect` + `HeroTitleSizing`.
 */
@Composable
fun SlantTitle(
    line1: String,
    separator: String = "VS",
    line2: String? = null,
    maxFontSize: Float = PhoneTokens.TITLE_LINE1,
    minFontSize: Float = PhoneTokens.TITLE_MIN_SIZE,
    modifier: Modifier = Modifier,
) {
    if (separator.isNotBlank() && !line2.isNullOrBlank()) {
        PosterTitle(
            line1 = line1,
            separator = separator,
            line2 = line2,
            baseSize = maxFontSize,
            minSize = minFontSize,
            availableWidth = 340.dp,
            modifier = modifier,
        )
    } else {
        SlantLinesTitle(
            lines = listOfNotNull(line1, line2?.takeIf { it.isNotBlank() }),
            baseSize = maxFontSize,
            minSize = minFontSize,
            availableWidth = 340.dp,
            center = false,
            modifier = modifier,
        )
    }
}

private object AssetBitmapCache {
    private val cache = LruCache<String, ImageBitmap>(64)

    fun load(context: android.content.Context, assetPath: String): ImageBitmap? {
        cache.get(assetPath)?.let { return it }
        return runCatching {
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()?.also { bmp ->
            cache.put(assetPath, bmp)
        }
    }
}

/**
 * Synchronous image loader for bundled `file:///android_asset/...` files (eliminating Coil async races in
 * headless Robolectric tests and giving instant first-frame artwork), delegating `https://` URLs to Coil `AsyncImage`.
 */
@Composable
fun StubsImage(
    url: String?,
    contentDescription: String?,
    contentScale: ContentScale = ContentScale.Fit,
    alignment: Alignment = Alignment.Center,
    modifier: Modifier = Modifier,
) {
    if (url.isNullOrBlank()) return
    if (url.startsWith("file:///android_asset/")) {
        val ctx = LocalContext.current
        val assetPath = url.removePrefix("file:///android_asset/")
        val bitmap = remember(assetPath) { AssetBitmapCache.load(ctx, assetPath) }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                alignment = alignment,
                modifier = modifier,
            )
        }
    } else {
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            contentScale = contentScale,
            alignment = alignment,
            modifier = modifier,
        )
    }
}

/**
 * Team crest with synchronous bundled asset decoding & Coil AsyncImage, plus clean club-colour monogram fallback.
 * Matches iOS `Theme.swift`: transparent crest images render cleanly without an enclosing grey circle.
 */
@Composable
fun Crest(
    url: String?,
    abbr: String,
    size: Dp = PhoneTokens.ROW_CREST.dp,
    accentHex: Long? = null,
    modifier: Modifier = Modifier,
) {
    if (!url.isNullOrBlank()) {
        StubsImage(
            url = url,
            contentDescription = abbr,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size),
        )
    } else {
        val bg = accentHex?.let { Color(it).copy(alpha = 0.24f) } ?: StubsColors.Panel
        val border = accentHex?.let { Color(it).copy(alpha = 0.58f) } ?: StubsColors.CardBorder
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(bg)
                .border(1.dp, border, CircleShape),
        ) {
            Text(
                text = abbr.take(3).uppercase(),
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).sp,
                color = StubsColors.Paper,
                maxLines = 1,
            )
        }
    }
}

/**
 * Exact port of iOS `ChannelPill`: crisp 1dp Paper-32% outlined pill (6dp radius) with white logo or uppercase tracked name.
 */
@Composable
fun ChannelPill(
    name: String,
    logoUrl: String? = null,
    isLive: Boolean = false,
    sizeSp: Float = 11f,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .border(1.dp, StubsColors.Paper.copy(alpha = 0.32f), RoundedCornerShape(6.dp))
            .padding(horizontal = (sizeSp * 0.55f).dp, vertical = (sizeSp * 0.30f).dp),
    ) {
        if (!logoUrl.isNullOrBlank()) {
            StubsImage(
                url = logoUrl,
                contentDescription = name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.height((sizeSp + 2f).dp),
            )
        } else {
            Text(
                text = name.uppercase(),
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = sizeSp.sp,
                letterSpacing = (sizeSp * 0.06f).sp,
                color = StubsColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Full hero art renderer matching iOS `HeroBackdrop`:
 *   - Tier 1 player cutout centered top (`cutoutShiftX = 0.dp` on Home, `+62..70.dp` on left-aligned posters) over club crest bg
 *   - Tier 2 competition portrait bg
 *   - Fallback drawable shown only when `pick == HeroArtPick.None` and `fallbackUrl` is blank
 *   - 6-stop iOS `HeroScrim` melting into `StubsColors.Bg`
 */
@Composable
fun HeroBackdrop(
    pick: HeroArtPick,
    fallbackUrl: String? = null,
    @DrawableRes fallbackRes: Int? = null,
    cutoutShiftX: Dp = 0.dp,
    scrimBottomAlpha: Float = 1f,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "hero_kb")
    val scale by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_kb_scale",
    )

    Box(modifier = modifier.fillMaxSize().background(StubsColors.HeroBg)) {
        when (pick) {
            is HeroArtPick.Cutout -> {
                if (!pick.crestBg.isNullOrBlank()) {
                    StubsImage(
                        url = pick.crestBg,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale),
                    )
                } else if (fallbackRes != null) {
                    Image(
                        painter = painterResource(id = fallbackRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale),
                    )
                }
                StubsImage(
                    url = pick.url,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 34.dp)
                        .offset(x = cutoutShiftX)
                        .graphicsLayer(scaleX = 1.0f, scaleY = 1.0f),
                )
            }
            is HeroArtPick.Competition -> {
                if (!pick.bg.isNullOrBlank()) {
                    StubsImage(
                        url = pick.bg,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale),
                    )
                } else if (fallbackRes != null) {
                    Image(
                        painter = painterResource(id = fallbackRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale),
                    )
                }
            }
            HeroArtPick.None -> {
                when {
                    !fallbackUrl.isNullOrBlank() -> StubsImage(
                        url = fallbackUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale),
                    )
                    fallbackRes != null -> Image(
                        painter = painterResource(id = fallbackRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale),
                    )
                }
            }
        }

        // Exact 6-stop iOS HeroScrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to StubsColors.Bg.copy(alpha = 0.55f),
                        0.22f to StubsColors.Bg.copy(alpha = 0.05f),
                        0.42f to StubsColors.Bg.copy(alpha = 0.15f),
                        0.62f to StubsColors.Bg.copy(alpha = 0.80f),
                        0.80f to StubsColors.Bg.copy(alpha = 0.95f),
                        1.0f to StubsColors.Bg.copy(alpha = scrimBottomAlpha),
                    )
                )
        )
        Atmosphere(opacity = PhoneTokens.GRAIN_OPACITY)
    }
}

/**
 * Slow Ken Burns stadium backdrop with atmospheric dark gradient scrim.
 */
@Composable
fun KenBurnsBackdrop(
    imageUrl: String? = null,
    @DrawableRes drawableRes: Int? = null,
    modifier: Modifier = Modifier,
) {
    HeroBackdrop(
        pick = HeroArtPick.None,
        fallbackUrl = imageUrl,
        fallbackRes = drawableRes,
        modifier = modifier,
    )
}
