package com.hannes.stubs.phone.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hannes.stubs.phone.R

/**
 * Tactile spring press scale with subtle haptic tap — makes every Stubs control feel physical and responsive.
 */
fun Modifier.stubsPressScale(
    pressedScale: Float = 0.96f,
    enabled: Boolean = true,
    haptic: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = 460f,
        ),
        label = "stubs_press_scale",
    )
    val haptics = LocalHapticFeedback.current
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            onClick = {
                if (haptic) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        )
}

/**
 * Luminous multi-layered Stubs red laser bar (soft bloom + vivid core + hot center filament).
 */
@Composable
fun SaberGlow(
    width: Dp,
    height: Dp = 3.dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.width(width).height(height)) {
        // Soft red ambient bloom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = StubsColors.Red,
                    spotColor = StubsColors.Red,
                )
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            StubsColors.Red.copy(alpha = 0.55f),
                            StubsColors.Red,
                            StubsColors.Red.copy(alpha = 0.55f),
                        )
                    )
                )
        )
        // Subtle bright center filament for crisp laser feel
        Box(
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.Center)
                .width(width * 0.72f)
                .height((height.value * 0.4f).coerceAtLeast(1f).dp)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            StubsColors.Paper.copy(alpha = 0.42f),
                            Color.Transparent,
                        )
                    )
                )
        )
    }
}

/**
 * Spring-animated horizontal Lightsaber indicator that glides between tabs, days, or acts.
 */
@Composable
fun SlidingLightsaber(
    offsetX: Dp,
    width: Dp,
    height: Dp = 3.dp,
    modifier: Modifier = Modifier,
) {
    val animX by animateDpAsState(
        targetValue = offsetX,
        animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
        label = "saber_x",
    )
    val animW by animateDpAsState(
        targetValue = width,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "saber_w",
    )
    SaberGlow(
        width = animW,
        height = height,
        modifier = modifier.offset(x = animX),
    )
}

/**
 * Dual-club atmospheric mist backdrop blending `mist_back.webp` + `mist_front.webp` with subtle club colour washes.
 */
@Composable
fun ClubMistBackdrop(
    leftColour: Color? = null,
    rightColour: Color? = null,
    alpha: Float = 0.5f,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (leftColour != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(leftColour.copy(alpha = 0.36f * alpha), Color.Transparent),
                            center = Offset(120f, 180f),
                            radius = 780f,
                        )
                    )
            )
        }
        if (rightColour != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(rightColour.copy(alpha = 0.34f * alpha), Color.Transparent),
                            center = Offset(960f, 220f),
                            radius = 780f,
                        )
                    )
            )
        }
        Image(
            painter = painterResource(id = R.drawable.mist_back),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.22f * alpha),
        )
        Image(
            painter = painterResource(id = R.drawable.mist_front),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.14f * alpha),
        )
    }
}

/**
 * Smooth directional slide + fade transition for tab/day/league/act switches (mirrors iOS `SwapReveal`).
 */
@Composable
fun <T> DirectionalSwapContent(
    targetState: T,
    direction: Int = 1,
    label: String = "directional_swap",
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(T) -> Unit,
) {
    AnimatedContent(
        targetState = targetState,
        transitionSpec = {
            val slideDist = if (direction >= 0) 44 else -44
            (fadeIn(tween(240)) + slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = 360f)) { slideDist }) togetherWith
                (fadeOut(tween(160)) + slideOutHorizontally(tween(180)) { -slideDist / 2 })
        },
        label = label,
        modifier = modifier,
    ) { state ->
        Box(modifier = Modifier.fillMaxSize()) {
            content(state)
        }
    }
}
