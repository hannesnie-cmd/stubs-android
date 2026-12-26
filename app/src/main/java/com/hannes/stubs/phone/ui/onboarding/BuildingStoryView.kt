package com.hannes.stubs.phone.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.core.OnboardingDraft
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import kotlinx.coroutines.delay

private data class StoryBeat(
    val tag: String,
    val line: String,
    val chips: List<String> = emptyList(),
)

/**
 * Animated 4-beat editorial explainer ("Behind the Watch button") ported from iOS `BuildingStoryView.swift`.
 */
@Composable
fun BuildingStoryView(
    draft: OnboardingDraft,
    modifier: Modifier = Modifier,
) {
    val beats = remember(draft) {
        val team = draft.leadTeamName
        val matchLine = if (draft.broadcastModeLocal) {
            "It finds $team in the TV listings, built around your market: the home channel first, other countries as backups."
        } else {
            "It finds $team in the TV listings, built around your language first, with other countries as backups."
        }
        listOf(
            StoryBeat(
                tag = "YOUR CHANNELS",
                line = "It reads your provider's channel list. It never opens a stream, and your login stays encrypted, never shown or shared.",
            ),
            StoryBeat(
                tag = "YOUR GAME",
                line = matchLine,
            ),
            StoryBeat(
                tag = "BEST COPY",
                line = "Most games are on several copies. 4K first, then Full HD. Weak copies go last.",
                chips = listOf("4K", "FULL HD", "HD"),
            ),
            StoryBeat(
                tag = "SMOOTH START",
                line = "Before kick-off it checks which copies work. If one drops, it's built to move on to the next.",
            ),
        )
    }

    var beatIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4_200)
            beatIndex = (beatIndex + 1) % beats.size
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .smokedSurface(shape = RoundedCornerShape(18.dp), elevation = 10.dp)
            .padding(18.dp),
    ) {
        Text(
            text = "BEHIND THE WATCH BUTTON",
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp,
            color = StubsColors.Red,
        )
        Spacer(Modifier.height(10.dp))

        // Glowing Lightsaber progress bars
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            beats.indices.forEach { i ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(if (i <= beatIndex) StubsColors.Red else StubsColors.Hairline),
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        AnimatedContent(
            targetState = beats[beatIndex],
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "building_story_beat",
        ) { beat ->
            Column {
                Text(
                    text = beat.tag,
                    fontFamily = StubsFonts.BarlowCondensed,
                    fontWeight = FontWeight.Black,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    fontSize = 24.sp,
                    letterSpacing = 0.8.sp,
                    color = StubsColors.Paper,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = beat.line,
                    fontFamily = StubsFonts.Barlow,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = StubsColors.EyebrowLeague,
                )
                if (beat.chips.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        beat.chips.forEachIndexed { idx, chip ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (idx == 0) StubsColors.Red else Color(0xFF232323))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = chip,
                                    fontFamily = StubsFonts.BarlowCondensed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = StubsColors.Paper,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "No scrolling, no guessing.",
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = StubsColors.Muted,
        )
    }
}
