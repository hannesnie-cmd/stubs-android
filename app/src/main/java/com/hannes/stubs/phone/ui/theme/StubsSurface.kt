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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.PhoneTokens

/**
 * Android-native Smoked Obsidian surface:
 * Deep obsidian fill (#141414 at 94% alpha) + 1dp top-lit specular gradient rim (#F3F1ED 22% -> 5%) + soft drop shadow.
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
                listOf(highlightColor.copy(alpha = 0.75f), highlightColor.copy(alpha = 0.25f))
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
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = StubsColors.Red,
                spotColor = StubsColors.Red,
            )
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        StubsColors.Red.copy(alpha = 0.75f),
                        StubsColors.Red,
                        StubsColors.Red.copy(alpha = 0.75f),
                    )
                )
            )
    )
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
 * Stretched Archivo Black STUBS wordmark (`scaleX = 1.34`).
 */
@Composable
fun Wordmark(
    fontSize: TextUnit = PhoneTokens.WORDMARK.sp,
    color: Color = StubsColors.Paper,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "STUBS",
        fontFamily = StubsFonts.ArchivoBlack,
        fontSize = fontSize,
        color = color,
        letterSpacing = 0.sp,
        maxLines = 1,
        modifier = modifier.graphicsLayer(scaleX = 1.34f),
    )
}

/**
 * Diagonal editorial tier slashes (`///` Must watch, `//` Good watch, `/` Optional).
 */
@Composable
fun Slashes(
    count: Int,
    color: Color = StubsColors.Red,
    height: Dp = 11.dp,
    modifier: Modifier = Modifier,
) {
    if (count <= 0) return
    val strokeW = 2.dp
    val gap = 3.dp
    val totalW = (count * 6 + 3).dp
    Canvas(modifier = modifier.size(width = totalW, height = height)) {
        val h = size.height
        val slant = h * 0.34f
        val sw = strokeW.toPx()
        val pitch = (strokeW + gap).toPx()
        for (i in 0 until count) {
            val x = i * pitch + slant
            drawLine(
                color = color,
                start = Offset(x, 0f),
                end = Offset(x - slant, h),
                strokeWidth = sw,
            )
        }
    }
}

/**
 * Team crest with Coil AsyncImage + clean monogram badge fallback.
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
    val border = accentHex?.let { Color(it).copy(alpha = 0.55f) } ?: StubsColors.Hairline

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
                fontSize = (size.value * 0.38f).sp,
                color = StubsColors.Paper,
                maxLines = 1,
            )
        }
    }
}

/**
 * Smoked Obsidian broadcaster pill.
 */
@Composable
fun ChannelPill(
    name: String,
    isLive: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1A1A1A))
            .border(1.dp, StubsColors.Paper.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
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

/**
 * Slow Ken Burns stadium backdrop with atmospheric dark gradient scrim.
 */
@Composable
fun KenBurnsBackdrop(
    imageUrl: String? = null,
    @DrawableRes drawableRes: Int? = null,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "ken_burns")
    val scale by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "kb_scale",
    )

    Box(modifier = modifier.fillMaxSize().background(StubsColors.HeroBg)) {
        val imgModifier = Modifier
            .fillMaxSize()
            .graphicsLayer(scaleX = scale, scaleY = scale)

        when {
            !imageUrl.isNullOrBlank() -> AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = imgModifier,
            )
            drawableRes != null -> Image(
                painter = painterResource(id = drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = imgModifier,
            )
        }

        // Top & bottom cinematic vignette so white/paper type always reads crisply
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to StubsColors.HeroBg.copy(alpha = 0.62f),
                        0.32f to StubsColors.HeroBg.copy(alpha = 0.25f),
                        0.68f to StubsColors.Bg.copy(alpha = 0.78f),
                        1.0f to StubsColors.Bg,
                    )
                )
        )
        Atmosphere(opacity = PhoneTokens.GRAIN_OPACITY)
    }
}
