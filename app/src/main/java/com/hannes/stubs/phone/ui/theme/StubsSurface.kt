package com.hannes.stubs.phone.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.HeroArtPick
import com.hannes.stubs.phone.core.PhoneTokens

/**
 * Android-native Smoked Obsidian surface:
 * Deep obsidian fill (#141414 at 94% alpha) + 1dp top-lit specular gradient rim + soft drop shadow.
 */
fun Modifier.smokedSurface(
    shape: Shape = RoundedCornerShape(PhoneTokens.CARD_RADIUS.dp),
    fill: Color = StubsColors.SmokedFill,
    elevation: Dp = 10.dp,
    borderWidth: Dp = 1.dp,
    highlightColor: Color? = null,
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = 0.65f),
        spotColor = Color.Black.copy(alpha = 0.75f),
    )
    .clip(shape)
    .background(fill)
    .border(
        width = borderWidth,
        brush = if (highlightColor != null) {
            Brush.verticalGradient(
                listOf(highlightColor.copy(alpha = 0.85f), highlightColor.copy(alpha = 0.25f))
            )
        } else {
            Brush.verticalGradient(
                listOf(StubsColors.SpecularTop, StubsColors.SpecularBottom)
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
            .shadow(12.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.6f), spotColor = StubsColors.Red.copy(alpha = 0.35f))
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
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = PhoneTokens.ACTION_TEXT.sp,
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
            .padding(horizontal = 16.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = StubsColors.Paper,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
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
            modifier = Modifier.size((size.value * 0.5f).dp),
        )
    }
}

/**
 * Subtle film-grain atmosphere overlay (`grain_dark.png`).
 */
@Composable
fun Atmosphere(
    modifier: Modifier = Modifier,
    opacity: Float = PhoneTokens.GRAIN_OPACITY,
) {
    Image(
        painter = painterResource(id = R.drawable.grain_dark),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxSize()
            .alpha(opacity),
    )
}

/**
 * Stretched Archivo Black STUBS wordmark (`scaleX = 1.34`) with signature italic red slashes.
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
            text = "STUBS",
            fontFamily = StubsFonts.ArchivoBlack,
            fontSize = fontSize,
            color = color,
            letterSpacing = 0.sp,
            maxLines = 1,
            modifier = Modifier.graphicsLayer(scaleX = 1.34f),
        )
        if (showSlashes) {
            Spacer(Modifier.width(14.dp))
            Slashes(count = 3, height = (fontSize.value * 0.62f).dp)
        }
    }
}

/**
 * Diagonal editorial tier slashes (`///` Must watch, `//` Good watch, `/` Optional).
 */
@Composable
fun Slashes(
    count: Int,
    color: Color = StubsColors.Red,
    dimCount: Int = 0,
    height: Dp = 11.dp,
    modifier: Modifier = Modifier,
) {
    val total = count + dimCount
    if (total <= 0) return
    val strokeW = 2.dp
    val gap = 3.dp
    val totalW = (total * 6 + 3).dp
    Canvas(modifier = modifier.size(width = totalW, height = height)) {
        val h = size.height
        val slant = h * 0.34f
        val sw = strokeW.toPx()
        val pitch = (strokeW + gap).toPx()
        for (i in 0 until total) {
            val x = i * pitch + slant
            drawLine(
                color = if (i < count) color else Color(0xFF3A3A3A),
                start = Offset(x, 0f),
                end = Offset(x - slant, h),
                strokeWidth = sw,
            )
        }
    }
}

/**
 * Deterministic slanted 2-line display title with HeroTitleFit sizing (squeezes scaleX to 0.62 before stepping font size down).
 */
@Composable
fun SlantTitle(
    line1: String,
    separator: String = "v",
    line2: String? = null,
    maxFontSize: Float = PhoneTokens.TITLE_LINE1,
    minFontSize: Float = PhoneTokens.TITLE_MIN_SIZE,
    modifier: Modifier = Modifier,
) {
    val maxLen = maxOf(line1.length, line2?.length ?: 0).coerceAtLeast(1)
    val fontSize = when {
        maxLen > 18 -> minFontSize
        maxLen > 14 -> maxOf(minFontSize, maxFontSize * 0.72f)
        maxLen > 11 -> maxOf(minFontSize, maxFontSize * 0.84f)
        else -> maxFontSize
    }
    val scaleX = when {
        maxLen > 14 -> 0.76f
        maxLen > 10 -> 0.84f
        else -> PhoneTokens.TITLE_SCALE_X
    }.coerceAtLeast(PhoneTokens.TITLE_FLOOR_SCALE_X)

    Column(modifier = modifier) {
        Text(
            text = line1.uppercase(),
            fontFamily = StubsFonts.BarlowCondensed,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = fontSize.sp,
            lineHeight = (fontSize * 0.90f).sp,
            color = StubsColors.Paper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.graphicsLayer(scaleX = scaleX, transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)),
        )
        if (!line2.isNullOrBlank()) {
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
                if (separator.isNotBlank()) {
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = separator.uppercase(),
                        fontFamily = StubsFonts.BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSize = (fontSize * 0.45f).coerceIn(18f, PhoneTokens.TITLE_VS).sp,
                        color = StubsColors.Red,
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(PhoneTokens.TITLE_RULE_HEIGHT.dp)
                        .background(StubsColors.Paper.copy(alpha = 0.2f)),
                )
            }
            Text(
                text = line2.uppercase(),
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = fontSize.sp,
                lineHeight = (fontSize * 0.90f).sp,
                color = StubsColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer(scaleX = scaleX, transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)),
            )
        }
    }
}

/**
 * Team crest with Coil AsyncImage + clean club-colour monogram badge fallback.
 */
@Composable
fun Crest(
    url: String?,
    abbr: String,
    size: Dp = PhoneTokens.ROW_CREST.dp,
    accentHex: Long? = null,
    modifier: Modifier = Modifier,
) {
    val bg = accentHex?.let { Color(it).copy(alpha = 0.24f) } ?: StubsColors.CardFrom
    val border = accentHex?.let { Color(it).copy(alpha = 0.58f) } ?: StubsColors.Hairline

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, border, CircleShape),
    ) {
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = url,
                contentDescription = abbr,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding((size.value * 0.14f).dp),
            )
        } else {
            Text(
                text = abbr.take(3).uppercase(),
                fontFamily = StubsFonts.BarlowCondensed,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp,
                color = StubsColors.Paper,
                maxLines = 1,
            )
        }
    }
}

/**
 * Smoked Obsidian broadcaster pill — displays the white broadcaster logo (`bc-*.png`) when available, else name.
 */
@Composable
fun ChannelPill(
    name: String,
    logoUrl: String? = null,
    isLive: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xD91A1A1A))
            .border(1.dp, StubsColors.Paper.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        if (isLive) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(StubsColors.Red)
            )
            Spacer(Modifier.width(5.dp))
        }
        if (!logoUrl.isNullOrBlank()) {
            AsyncImage(
                model = logoUrl,
                contentDescription = name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(14.dp),
            )
        } else {
            Text(
                text = name,
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = PhoneTokens.ROW_CHANNEL.sp,
                color = StubsColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Full hero art renderer: Tier 1 player cutout over club crest bg, Tier 2 competition/sport backdrop, or clean dark fallback.
 */
@Composable
fun HeroBackdrop(
    pick: HeroArtPick,
    fallbackUrl: String? = null,
    @DrawableRes fallbackRes: Int? = null,
    cutoutShiftX: Dp = 44.dp,
    scrimBottomAlpha: Float = 1f,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "hero_kb")
    val scale by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_kb_scale",
    )

    Box(modifier = modifier.fillMaxSize().background(StubsColors.HeroBg)) {
        if (fallbackRes != null) {
            Image(
                painter = painterResource(id = fallbackRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(scaleX = scale, scaleY = scale),
            )
        }
        when (pick) {
            is HeroArtPick.Cutout -> {
                if (!pick.crestBg.isNullOrBlank()) {
                    AsyncImage(
                        model = pick.crestBg,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale),
                    )
                }
                AsyncImage(
                    model = pick.url,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.BottomEnd,
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = cutoutShiftX)
                        .graphicsLayer(scaleX = 1.02f, scaleY = 1.02f),
                )
            }
            is HeroArtPick.Competition -> {
                if (!pick.bg.isNullOrBlank()) {
                    AsyncImage(
                        model = pick.bg,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale),
                    )
                }
            }
            HeroArtPick.None -> {
                if (!fallbackUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = fallbackUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale),
                    )
                }
            }
        }

        // Cinematic dark vignette so slanted paper typography always punches off the art
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to StubsColors.HeroBg.copy(alpha = 0.62f),
                        0.32f to StubsColors.HeroBg.copy(alpha = 0.22f),
                        0.66f to StubsColors.Bg.copy(alpha = 0.80f),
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
