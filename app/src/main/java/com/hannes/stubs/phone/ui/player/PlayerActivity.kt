package com.hannes.stubs.phone.ui.player

import android.os.Bundle
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.hannes.stubs.phone.StubsApp
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.WatchEngine
import com.hannes.stubs.phone.state.PlaybackPhase
import com.hannes.stubs.phone.state.PlayerSession
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.StubsTheme
import com.hannes.stubs.phone.ui.theme.smokedSurface

@OptIn(UnstableApi::class)
class PlayerActivity : ComponentActivity() {

    companion object {
        var pendingGame: Game? = null
    }

    private var session: PlayerSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        val game = pendingGame
        if (game == null) {
            finish()
            return
        }
        val app = application as StubsApp
        val playerSession = PlayerSession(this, app.httpClient, game)
        session = playerSession

        setContent {
            StubsTheme {
                PlayerScreen(
                    session = playerSession,
                    brand = app.appViewModel.state.value.brand,
                    onClose = { finish() },
                )
            }
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onDestroy() {
        session?.release()
        session = null
        super.onDestroy()
    }
}

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerScreen(
    session: PlayerSession,
    brand: BrandConfig,
    onClose: () -> Unit,
) {
    val state by session.state.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = session::toggleControls,
            ),
    ) {
        // Media3 Video Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = session.exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Connecting / Reconnecting / Error center card
        if (state.phase != PlaybackPhase.PLAYING) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(PhoneTokens.PLAYER_CARD_WIDTH.dp)
                        .smokedSurface(shape = RoundedCornerShape(20.dp), elevation = 16.dp)
                        .padding(22.dp),
                ) {
                    if (state.phase == PlaybackPhase.FAILED) {
                        Text(
                            text = state.errorText ?: "Couldn't play stream",
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = StubsColors.Paper,
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(StubsColors.Red)
                                    .clickable(onClick = session::retryCurrent)
                                    .padding(horizontal = 16.dp, vertical = 9.dp),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = StubsColors.Paper, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Try again", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Paper)
                            }
                            if (state.options.size > 1) {
                                Box(
                                    modifier = Modifier
                                        .smokedSurface(shape = CircleShape, elevation = 4.dp)
                                        .clickable(onClick = session::openStreamSheet)
                                        .padding(horizontal = 16.dp, vertical = 9.dp),
                                ) {
                                    Text("Streams", fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StubsColors.Paper)
                                }
                            }
                        }
                    } else {
                        CircularProgressIndicator(color = StubsColors.Red, strokeWidth = 3.dp)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = state.fallbackBanner ?: if (state.phase == PlaybackPhase.RECONNECTING) "Reconnecting…" else "Connecting…",
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = StubsColors.Paper,
                        )
                        state.currentChannel?.name?.let { ch ->
                            Spacer(Modifier.height(4.dp))
                            Text(ch, fontFamily = StubsFonts.Barlow, fontSize = 12.sp, color = StubsColors.Muted)
                        }
                    }
                }
            }
        }

        // Smoked Obsidian Controls Overlay
        AnimatedVisibility(
            visible = state.showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(20.dp),
            ) {
                // Top bar: Back + Streams picker pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(PhoneTokens.PLAYER_BUTTON.dp)
                            .smokedSurface(shape = CircleShape, elevation = 10.dp)
                            .clickable(onClick = onClose),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close", tint = StubsColors.Paper)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(PhoneTokens.PLAYER_BUTTON.dp)
                                .smokedSurface(shape = CircleShape, elevation = 10.dp)
                                .clickable(onClick = session::toggleMute),
                        ) {
                            Icon(
                                imageVector = if (state.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Mute",
                                tint = StubsColors.Paper,
                            )
                        }

                        if (state.options.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .height(PhoneTokens.PLAYER_BUTTON.dp)
                                    .smokedSurface(shape = CircleShape, elevation = 10.dp)
                                    .clickable(onClick = session::openStreamSheet)
                                    .padding(horizontal = 16.dp),
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, tint = StubsColors.Paper, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Streams (${state.options.size})",
                                    fontFamily = StubsFonts.Barlow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = StubsColors.Paper,
                                )
                            }
                        }
                    }
                }

                // Bottom Smoked Obsidian Lower-Third
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .smokedSurface(shape = RoundedCornerShape(PhoneTokens.LOWER_THIRD_RADIUS.dp), elevation = 16.dp)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = state.gameTitle,
                            fontFamily = StubsFonts.BarlowCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = PhoneTokens.LOWER_THIRD_TITLE.sp,
                            color = StubsColors.Paper,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = listOfNotNull(
                                state.competition.takeIf { it.isNotBlank() },
                                state.currentChannel?.name,
                            ).joinToString(" · "),
                            fontFamily = StubsFonts.Barlow,
                            fontSize = PhoneTokens.LOWER_THIRD_META.sp,
                            color = StubsColors.Muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (state.options.size > 1) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous stream",
                                tint = StubsColors.Paper,
                                modifier = Modifier.size(28.dp).clickable(onClick = session::previousStream),
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(StubsColors.Red)
                                .clickable(onClick = session::togglePlayPause),
                        ) {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = StubsColors.Paper,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        if (state.options.size > 1) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next stream",
                                tint = StubsColors.Paper,
                                modifier = Modifier.size(28.dp).clickable(onClick = session::nextStream),
                            )
                        }
                    }
                }
            }
        }

        // Language-grouped Stream Picker ModalBottomSheet (#111111)
        if (state.showStreamSheet) {
            val groups = remember(state.options, state.currentIndex, brand) {
                WatchEngine.pickerGroups(state.options, state.currentIndex, brand)
            }
            ModalBottomSheet(
                onDismissRequest = session::closeStreamSheet,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = StubsColors.Panel,
                contentColor = StubsColors.Paper,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "STREAMS",
                        fontFamily = StubsFonts.BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = PhoneTokens.SHEET_TITLE.sp,
                        letterSpacing = 1.sp,
                        color = StubsColors.Paper,
                    )
                    Spacer(Modifier.height(14.dp))
                    groups.forEach { group ->
                        Text(
                            text = group.label.uppercase(),
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = StubsColors.Muted,
                            modifier = Modifier.padding(top = 8.dp, bottom = 6.dp),
                        )
                        group.rows.forEach { row ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .height(PhoneTokens.SHEET_ROW.dp)
                                    .smokedSurface(
                                        shape = RoundedCornerShape(PhoneTokens.SHEET_ROW_RADIUS.dp),
                                        elevation = 4.dp,
                                        highlightColor = if (row.playing) StubsColors.Red else null,
                                    )
                                    .clickable { session.playIndex(row.index) }
                                    .padding(horizontal = 16.dp),
                            ) {
                                Text(
                                    text = row.name,
                                    fontFamily = StubsFonts.Barlow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = PhoneTokens.SHEET_ROW_TEXT.sp,
                                    color = StubsColors.Paper,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    row.quality?.let { q ->
                                        Text(
                                            text = brand.qualityLabel(q) ?: q.uppercase(),
                                            fontFamily = StubsFonts.BarlowCondensed,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = StubsColors.Muted,
                                        )
                                    }
                                    if (row.playing) {
                                        Icon(Icons.Rounded.Check, contentDescription = "Playing", tint = StubsColors.Red)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}
