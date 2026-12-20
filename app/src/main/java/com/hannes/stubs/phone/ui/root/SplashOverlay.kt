package com.hannes.stubs.phone.ui.root

import android.media.MediaPlayer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.ui.theme.Atmosphere
import com.hannes.stubs.phone.ui.theme.Lightsaber
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.Wordmark
import kotlinx.coroutines.delay

@Composable
fun SplashOverlay(
    visible: Boolean,
    tagline: String,
    onFinished: () -> Unit,
) {
    val context = LocalContext.current
    val wordAlpha = remember { Animatable(0f) }
    val beamProgress = remember { Animatable(0f) }
    val tagAlpha = remember { Animatable(0f) }

    DisposableEffect(Unit) {
        val player = runCatching { MediaPlayer.create(context, R.raw.splash_sound) }.getOrNull()
        runCatching { player?.start() }
        onDispose {
            runCatching {
                if (player?.isPlaying == true) player.stop()
                player?.release()
            }
        }
    }

    LaunchedEffect(visible) {
        if (!visible) return@LaunchedEffect
        wordAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        beamProgress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        tagAlpha.animateTo(1f, tween(280))
        delay(650)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(tween(340)),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(StubsColors.HeroBg),
        ) {
            Atmosphere(opacity = 0.28f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Wordmark(
                    fontSize = 34.sp,
                    modifier = Modifier.alpha(wordAlpha.value),
                )
                Spacer(Modifier.height(14.dp))
                Lightsaber(
                    width = (132f * beamProgress.value).dp,
                    height = 3.dp,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = tagline.uppercase(),
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    letterSpacing = 2.6.sp,
                    color = StubsColors.Muted,
                    modifier = Modifier.alpha(tagAlpha.value),
                )
            }
        }
    }
}
