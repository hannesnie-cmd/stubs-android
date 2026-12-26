package com.hannes.stubs.phone.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.hannes.stubs.phone.ui.theme.slant
import com.hannes.stubs.phone.ui.theme.stubsPressScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.FreeHandoff
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.HeroArtIndex
import com.hannes.stubs.phone.core.HeroArtPick
import com.hannes.stubs.phone.core.OnCard
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.PlayerLists
import com.hannes.stubs.phone.core.PlayerUIText
import com.hannes.stubs.phone.core.pickHeroArt
import com.hannes.stubs.phone.state.PlaybackPhase
import com.hannes.stubs.phone.state.PlayerUiState
import com.hannes.stubs.phone.state.TrackOption
import com.hannes.stubs.phone.ui.theme.GlassCircleButton
import com.hannes.stubs.phone.ui.theme.GlassPill
import com.hannes.stubs.phone.ui.theme.HeroBackdrop
import com.hannes.stubs.phone.ui.theme.PaperPill
import com.hannes.stubs.phone.ui.theme.SlantTitle
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import java.time.Instant

enum class PlayerPanel { GAMES, STREAMS }

/**
 * Decoupled Rulebook 7k player UI:
 *   - Upright: game poster on top (art + slanted title), full-width 16:9 video below (never covered while playing),
 *     thumb-reach Play/Stream/Fullscreen row, then NEXT UP / LIVE GAMES / CHANNELS rail.
 *   - Sideways: clean picture alone; tap reveals dark foot & flanking controls; Games / Streams slide the rounded
 *     picture left and open the column beside it.
 * Accepts `videoSlot` so PlayerActivity passes the single persistent Media3 PlayerView and Robolectric tests pass a clean frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreenContent(
    state: PlayerUiState,
    lists: PlayerLists,
    brand: BrandConfig,
    heroArt: HeroArtIndex?,
    isLandscape: Boolean,
    isInPip: Boolean,
    kickOffPrompt: Game?,
    onClose: () -> Unit,
    onToggleControls: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onEnterPip: () -> Unit,
    onOpenBriefing: () -> Unit,
    onOpenStreamsSheet: () -> Unit,
    onCloseStreamsSheet: () -> Unit,
    onPickStream: (Int) -> Unit,
    onRetry: () -> Unit,
    onNextStream: () -> Unit,
    onConfirmPublic: () -> Unit,
    onOpenHandoff: (FreeHandoff) -> Unit,
    onTryAnyway: () -> Unit,
    onToggleFill: () -> Unit,
    onPickTrack: (TrackOption) -> Unit,
    onDisableSubtitles: () -> Unit,
    onToggleStats: () -> Unit,
    onReportWrong: () -> Unit,
    onSelectGame: (Game) -> Unit,
    onToggleKeep: (String) -> Unit,
    onSelectChannel: (OnCard) -> Unit,
    onDismissKickOff: () -> Unit,
    videoSlot: @Composable (Modifier) -> Unit,
) {
    // Clean video-only PiP window
    if (isInPip) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            videoSlot(Modifier.fillMaxSize())
        }
        return
    }

    var sidePanel by remember { mutableStateOf<PlayerPanel?>(null) }
    var activeTab by remember(lists.first) { mutableStateOf(lists.first) }
    var swipeDragY by remember { mutableFloatStateOf(0f) }

    val game = state.game
    val heroPick = remember(game, heroArt) {
        if (game == null) HeroArtPick.None
        else pickHeroArt(
            art = heroArt,
            tier = 1,
            clubs = listOfNotNull(game.home?.id, game.away?.id),
            competitionKey = game.competitionKey,
            sport = game.sport,
        )
    }
    val (line1, line2) = game?.displayMatchup(brand) ?: (state.gameTitle to null)
    val sep = if (game?.awayFirst(brand) == true) "@" else "VS"
    val isTrouble = state.phase == PlaybackPhase.FAILED ||
        state.phase == PlaybackPhase.PUBLIC_PROMPT ||
        state.phase == PlaybackPhase.HANDOFF ||
        state.phase == PlaybackPhase.PRE_KICKOFF

    val gestureMod = Modifier.pointerInput(isLandscape) {
        detectTransformGestures { _, _, zoom, _ ->
            if (isLandscape && (zoom > 1.15f || zoom < 0.85f)) {
                onToggleFill()
            }
        }
    }

    if (isLandscape) {
        // SIDEWAYS (RULEBOOK 7k, Picked A: beside)
        val openPanel = sidePanel ?: if (isTrouble && state.options.size > 1) PlayerPanel.STREAMS else null
        val pictureRadius by animateDpAsState(
            targetValue = if (openPanel != null) PhoneTokens.PLAYER_PICTURE_RADIUS.dp else 0.dp,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f),
            label = "pic_radius",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .then(gestureMod)
                .pointerInput(Unit) { detectTapGestures { onToggleControls() } },
        ) {
            if (openPanel != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 14.dp),
                ) {
                    // Left: shrunken rounded video + title underneath
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(pictureRadius))
                                .background(Color.Black),
                        ) {
                            videoSlot(Modifier.fillMaxSize())
                            TroubleVideoOverlay(
                                state = state,
                                brand = brand,
                                onRetry = onRetry,
                                onNextStream = onNextStream,
                                onConfirmPublic = onConfirmPublic,
                                onOpenHandoff = onOpenHandoff,
                                onTryAnyway = onTryAnyway,
                            )
                            GlassCircleButton(
                                icon = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Close",
                                size = 38.dp,
                                modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                                onClick = { if (sidePanel != null) sidePanel = null else onClose() },
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Slashes(count = 3, height = 9.dp)
                            Text(
                                text = state.competition.ifBlank { brand.splashName }.uppercase(),
                                fontFamily = StubsFonts.Barlow,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                                color = StubsColors.EyebrowLeague,
                            )
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = StubsColors.Paper)) { append(line1.uppercase()) }
                                    if (line2 != null) {
                                        withStyle(SpanStyle(color = StubsColors.Red)) { append(" $sep ") }
                                        withStyle(SpanStyle(color = StubsColors.Paper)) { append(line2.uppercase()) }
                                    }
                                },
                                fontFamily = StubsFonts.BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = PhoneTokens.PLAYER_UNDER_TITLE.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.slant(),
                            )
                        }
                    }

                    Spacer(Modifier.width(18.dp))

                    // Right: Games or Streams column
                    Column(
                        modifier = Modifier
                            .width(PhoneTokens.PLAYER_COLUMN.dp)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                    ) {
                        if (openPanel == PlayerPanel.GAMES && activeTab != null) {
                            GamesColumn(
                                lists = lists,
                                selectedTab = activeTab!!,
                                brand = brand,
                                heroArt = heroArt,
                                onSelectTab = { activeTab = it },
                                onSelectGame = { sidePanel = null; onSelectGame(it) },
                                onToggleKeep = onToggleKeep,
                                onSelectChannel = { sidePanel = null; onSelectChannel(it) },
                            )
                        } else {
                            StreamsContent(
                                state = state,
                                brand = brand,
                                onPickStream = onPickStream,
                                onPickTrack = onPickTrack,
                                onDisableSubtitles = onDisableSubtitles,
                                onToggleStats = onToggleStats,
                                onReportWrong = onReportWrong,
                            )
                        }
                    }
                }
            } else {
                // Full-screen clean video
                videoSlot(Modifier.fillMaxSize())
                TroubleVideoOverlay(
                    state = state,
                    brand = brand,
                    onRetry = onRetry,
                    onNextStream = onNextStream,
                    onConfirmPublic = onConfirmPublic,
                    onOpenHandoff = onOpenHandoff,
                    onTryAnyway = onTryAnyway,
                )

                // Auto-hiding dark foot + flanking controls
                AnimatedVisibility(
                    visible = state.showControls || isTrouble,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Subtle edge fades so buttons always stay legible on 16:9 phones
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .align(Alignment.BottomCenter)
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))))
                        )
                        // Left edge: Down chevron top, Play/Pause bottom
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxHeight().align(Alignment.CenterStart).padding(20.dp),
                        ) {
                            GlassCircleButton(icon = Icons.Rounded.KeyboardArrowDown, contentDescription = "Close", size = 44.dp, onClick = onClose)
                            GlassCircleButton(
                                icon = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                size = 44.dp,
                                onClick = onTogglePlayPause,
                            )
                        }
                        // Bottom foot: Eyebrow + slanted 1-line title with bold red VS/@
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 82.dp, bottom = 22.dp, end = 96.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Slashes(count = 3, height = 9.dp)
                                Text(
                                    text = listOfNotNull(
                                        if (state.phase == PlaybackPhase.PLAYING) brand.playerWord("ui_live") else null,
                                        state.competition.takeIf { it.isNotBlank() },
                                    ).joinToString(" · ").uppercase(),
                                    fontFamily = StubsFonts.Barlow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp,
                                    color = StubsColors.EyebrowLeague,
                                )
                            }
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = StubsColors.Paper)) { append(line1.uppercase()) }
                                    if (line2 != null) {
                                        withStyle(SpanStyle(color = StubsColors.Red)) { append(" $sep ") }
                                        withStyle(SpanStyle(color = StubsColors.Paper)) { append(line2.uppercase()) }
                                    }
                                },
                                fontFamily = StubsFonts.BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = PhoneTokens.PLAYER_SIDE_TITLE.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.slant(),
                            )
                        }
                        // Right edge: captioned GlassCircleButtons matching ios_player_sideways.webp
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxHeight().align(Alignment.CenterEnd).padding(horizontal = 18.dp, vertical = 14.dp),
                        ) {
                            if (lists.tabs.isNotEmpty()) {
                                SideRailButton(
                                    icon = Icons.Rounded.ViewAgenda,
                                    label = brand.playerWord("ui_games").ifBlank { "Games" },
                                    onClick = { sidePanel = PlayerPanel.GAMES },
                                )
                            }
                            SideRailButton(
                                icon = Icons.Rounded.Tune,
                                label = brand.playerWord("streams").ifBlank { "Streams" },
                                onClick = { sidePanel = PlayerPanel.STREAMS },
                            )
                            if (game != null && !state.isAllDayChannel) {
                                SideRailButton(
                                    icon = Icons.Rounded.Description,
                                    label = brand.playerWord("briefing").ifBlank { "Briefing" },
                                    onClick = onOpenBriefing,
                                )
                            }
                            SideRailButton(
                                icon = Icons.Rounded.PictureInPictureAlt,
                                label = brand.playerWord("ui_pip").ifBlank { "PiP" },
                                onClick = onEnterPip,
                            )
                            SideRailButton(
                                icon = Icons.Rounded.FullscreenExit,
                                label = "Exit",
                                onClick = onToggleFullscreen,
                            )
                        }
                    }
                }
            }

            state.noticeText?.let { notice ->
                PlayerPin(text = notice, modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp))
            }

            kickOffPrompt?.let { ko ->
                KickOffCard(
                    game = ko,
                    brand = brand,
                    onWatch = { onDismissKickOff(); onSelectGame(ko) },
                    onKeep = onDismissKickOff,
                    modifier = Modifier.align(Alignment.BottomCenter).width(340.dp).padding(bottom = 18.dp),
                )
            }
        }
    } else {
        // UPRIGHT (RULEBOOK 7k, Picked B: poster with the stream in it)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(StubsColors.Bg)
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (swipeDragY > 140f) onClose()
                            swipeDragY = 0f
                        },
                        onDragCancel = { swipeDragY = 0f },
                        onVerticalDrag = { _, dy -> if (dy > 0f) swipeDragY += dy },
                    )
                },
        ) {
            // 1. Poster zone on top (art + slanted title + auto-fading top circle buttons)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onToggleControls,
                    ),
            ) {
                HeroBackdrop(
                    pick = heroPick,
                    fallbackUrl = game?.background,
                    fallbackRes = R.drawable.onb_hero_stadium,
                    cutoutShiftX = 68.dp,
                    modifier = Modifier.fillMaxSize(),
                )

                // Top circle buttons (auto-fade after 3.5 s)
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.showControls || isTrouble,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .align(Alignment.TopCenter),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        GlassCircleButton(icon = Icons.Rounded.KeyboardArrowDown, contentDescription = "Close", size = 42.dp, onClick = onClose)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (game != null && !state.isAllDayChannel) {
                                GlassCircleButton(
                                    icon = Icons.Rounded.Description,
                                    contentDescription = brand.playerWord("briefing"),
                                    size = 42.dp,
                                    onClick = onOpenBriefing,
                                )
                            }
                            GlassCircleButton(
                                icon = if (state.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Mute",
                                size = 42.dp,
                                onClick = onToggleMute,
                            )
                            GlassCircleButton(
                                icon = Icons.Rounded.PictureInPictureAlt,
                                contentDescription = brand.playerWord("ui_pip"),
                                size = 42.dp,
                                onClick = onEnterPip,
                            )
                        }
                    }
                }

                // Poster title at bottom of poster area (switches to WON'T START on failure)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Slashes(count = 3, height = 9.dp)
                        Text(
                            text = (if (state.phase == PlaybackPhase.FAILED) state.currentChannel?.name else state.competition.ifBlank { brand.splashName })
                                .orEmpty().uppercase(),
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = StubsColors.EyebrowLeague,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    if (state.phase == PlaybackPhase.FAILED) {
                        SlantTitle(line1 = brand.playerWord("ui_wont_start"), separator = "", maxFontSize = 46f)
                    } else {
                        SlantTitle(line1 = line1, separator = sep, line2 = line2, maxFontSize = 44f, minFontSize = 30f)
                    }
                }
            }

            // 2. Full-width 16:9 video frame — NEVER covered while playing!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onToggleControls,
                    ),
            ) {
                videoSlot(Modifier.fillMaxSize())
                TroubleVideoOverlay(
                    state = state,
                    brand = brand,
                    onRetry = onRetry,
                    onNextStream = onNextStream,
                    onConfirmPublic = onConfirmPublic,
                    onOpenHandoff = onOpenHandoff,
                    onTryAnyway = onTryAnyway,
                )
            }

            // 3. Thumb-reach controls (1:1 ios_player_upright.webp): 52dp Paper circle Play/Pause + wide glass StreamChip + 52dp Fullscreen circle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(StubsColors.Paper)
                        .stubsPressScale(pressedScale = 0.92f, onClick = onTogglePlayPause),
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isPlaying) brand.playerWord("ui_pause") else brand.playerWord("ui_play"),
                        tint = StubsColors.Bg,
                        modifier = Modifier.size(26.dp),
                    )
                }
                StreamChip(
                    channel = state.currentChannel,
                    brand = brand,
                    heroArt = heroArt,
                    optionCount = state.options.size,
                    modifier = Modifier.weight(1f).height(52.dp),
                    onClick = onOpenStreamsSheet,
                )
                GlassCircleButton(
                    icon = Icons.Rounded.Fullscreen,
                    contentDescription = brand.playerWord("ui_full_screen"),
                    size = 52.dp,
                    onClick = onToggleFullscreen,
                )
            }

            if (state.showStats) {
                Text(
                    text = PlayerUIText.statsLine(state.stats, brand),
                    fontFamily = StubsFonts.BarlowSemiCondensed,
                    fontSize = 11.sp,
                    color = StubsColors.Muted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
                )
            }

            state.noticeText?.let { notice ->
                PlayerPin(text = notice, modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
            }

            kickOffPrompt?.let { ko ->
                KickOffCard(
                    game = ko,
                    brand = brand,
                    onWatch = { onDismissKickOff(); onSelectGame(ko) },
                    onKeep = onDismissKickOff,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }

            Spacer(Modifier.height(10.dp))

            // 4. Lists: NEXT UP / LIVE GAMES / CHANNELS
            if (lists.tabs.isNotEmpty() && activeTab != null) {
                PlayerTabs(
                    tabs = lists.tabs,
                    selected = activeTab!!,
                    brand = brand,
                    onSelect = { activeTab = it },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(Modifier.height(12.dp))
                PlayerRail(
                    lists = lists,
                    tab = activeTab!!,
                    brand = brand,
                    heroArt = heroArt,
                    onSelectGame = onSelectGame,
                    onToggleKeep = onToggleKeep,
                    onSelectChannel = onSelectChannel,
                )
            }

            Spacer(Modifier.weight(1f).navigationBarsPadding())
        }

        if (state.showStreamSheet) {
            ModalBottomSheet(
                onDismissRequest = onCloseStreamsSheet,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = StubsColors.Panel,
                contentColor = StubsColors.Paper,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 8.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(StubsColors.Hairline),
                    )
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = brand.playerWord("picker_title").uppercase(),
                        fontFamily = StubsFonts.BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = PhoneTokens.SHEET_TITLE.sp,
                        color = StubsColors.Paper,
                        modifier = Modifier.slant(),
                    )
                    Spacer(Modifier.height(12.dp))
                    StreamsContent(
                        state = state,
                        brand = brand,
                        onPickStream = onPickStream,
                        onPickTrack = onPickTrack,
                        onDisableSubtitles = onDisableSubtitles,
                        onToggleStats = onToggleStats,
                        onReportWrong = onReportWrong,
                    )
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun TroubleVideoOverlay(
    state: PlayerUiState,
    brand: BrandConfig,
    onRetry: () -> Unit,
    onNextStream: () -> Unit,
    onConfirmPublic: () -> Unit,
    onOpenHandoff: (FreeHandoff) -> Unit,
    onTryAnyway: () -> Unit,
) {
    when (state.phase) {
        PlaybackPhase.PLAYING, PlaybackPhase.IDLE -> Unit
        PlaybackPhase.CONNECTING, PlaybackPhase.RECONNECTING -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (state.hasPicture) 0.56f else 0.72f)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = StubsColors.Red, strokeWidth = 3.dp, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.height(10.dp))
                    PlayerPin(
                        text = state.fallbackBanner ?: if (state.phase == PlaybackPhase.RECONNECTING) {
                            brand.playerWord("ui_getting_picture")
                        } else {
                            brand.phoneWord("connecting")
                        },
                    )
                }
            }
        }
        PlaybackPhase.FAILED -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.84f)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = state.errorText ?: brand.playerWord("ui_wont_start"),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = StubsColors.EyebrowLeague,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (state.options.size > 1) {
                            PaperPill(text = brand.playerWord("ui_try_next"), icon = Icons.Rounded.PlayArrow, height = 38.dp, onClick = onNextStream)
                        }
                        GlassPill(text = brand.playerWord("ui_try_again"), icon = Icons.Rounded.Refresh, height = 38.dp, onClick = onRetry)
                    }
                }
            }
        }
        PlaybackPhase.PUBLIC_PROMPT -> {
            val ch = state.pendingPublicChannel
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.86f)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = brand.playerWord("try_label").uppercase(),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = StubsColors.Red,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = brand.fill(brand.playerWord("try_title"), "name" to (ch?.name ?: BrandConfig().playerWord("source_public"))),
                        fontFamily = StubsFonts.BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        color = StubsColors.Paper,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = brand.playerWord("try_body"),
                        fontFamily = StubsFonts.Barlow,
                        fontSize = 12.sp,
                        color = StubsColors.Muted,
                    )
                    Spacer(Modifier.height(12.dp))
                    PaperPill(text = brand.playerWord("try_play"), icon = Icons.Rounded.PlayArrow, height = 38.dp, onClick = onConfirmPublic)
                }
            }
        }
        PlaybackPhase.HANDOFF -> {
            val h = state.pendingHandoff
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.86f)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = h?.note ?: brand.fill(brand.freetv["handoff_open"] ?: "Open {app}", "app" to (h?.app ?: "app")),
                        fontFamily = StubsFonts.Barlow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = StubsColors.Paper,
                    )
                    Spacer(Modifier.height(12.dp))
                    h?.let { handoff ->
                        PaperPill(
                            text = brand.fill(brand.freetv["handoff_open"] ?: "Open {app}", "app" to handoff.app),
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            height = 38.dp,
                            onClick = { onOpenHandoff(handoff) },
                        )
                    }
                }
            }
        }
        PlaybackPhase.PRE_KICKOFF -> {
            val span = PlayerUIText.preKickoffSpan(state.game?.kickoff, Instant.now(), brand)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.82f)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = brand.playerWord("ui_pre_kickoff_title").uppercase(),
                        fontFamily = StubsFonts.BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        color = StubsColors.Paper,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = span?.let { brand.fill(brand.playerWord("ui_pre_kickoff_in"), "in" to it) }
                            ?: brand.playerWord("ui_pre_kickoff_line"),
                        fontFamily = StubsFonts.Barlow,
                        fontSize = 12.sp,
                        color = StubsColors.Muted,
                    )
                    Spacer(Modifier.height(12.dp))
                    GlassPill(text = brand.playerWord("ui_try_again"), height = 36.dp, onClick = onTryAnyway)
                }
            }
        }
    }
}

@Composable
private fun SideRailButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        GlassCircleButton(
            icon = icon,
            contentDescription = label,
            size = 42.dp,
            onClick = onClick,
        )
        Text(
            text = label,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            color = StubsColors.Paper.copy(alpha = 0.88f),
            maxLines = 1,
        )
    }
}
