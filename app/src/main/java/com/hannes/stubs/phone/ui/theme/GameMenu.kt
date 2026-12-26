package com.hannes.stubs.phone.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Game
import java.time.Instant

/**
 * Shared long-press game menu (port of iOS `GameMenu.swift`, SPEC v17 §3.1).
 * Smoked Obsidian sheet with Keep, Kick-off reminder, Line-ups ping, Live Countdown, Briefing, and Watch.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameMenuSheet(
    game: Game,
    brand: BrandConfig,
    isReminded: Boolean,
    isLineupPinged: Boolean,
    isLiveCountdownActive: Boolean,
    onDismiss: () -> Unit,
    onToggleKeep: () -> Unit,
    onToggleReminder: () -> Unit,
    onToggleLineupPing: () -> Unit,
    onToggleLiveCountdown: () -> Unit,
    onOpenBriefing: () -> Unit,
    onWatch: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val now = Instant.now()
    val (l1, l2) = game.displayMatchup(brand)
    val hasLineups = game.sport == null || game.sport.equals("soccer", true) || game.sport.equals("football", true)
    val isKept = game.starred || game.mine

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 6.dp),
        ) {
            // Matchup header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                    Crest(url = game.homeCrest, abbr = game.homeAbbr ?: l1.take(3), size = 34.dp)
                    if (!l2.isNullOrBlank()) {
                        Crest(url = game.awayCrest, abbr = game.awayAbbr ?: l2.take(3), size = 34.dp)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (l2 != null) "$l1 ${game.matchupSeparator(brand)} $l2" else l1,
                        fontFamily = StubsFonts.BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp,
                        color = StubsColors.Paper,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val meta = listOfNotNull(
                        game.competitionShort ?: game.competition,
                        game.kickoff?.let { "${BerlinTime.homeDayLabel(BerlinTime.tvDay(it), now)} · ${BerlinTime.clock(it)}" },
                    ).joinToString(" · ")
                    Text(
                        text = meta,
                        fontFamily = StubsFonts.Barlow,
                        fontSize = 12.sp,
                        color = StubsColors.Muted,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Primary Watch + Briefing pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                PaperPill(
                    text = if (game.isLive(now)) brand.stubWord("watch_live") else brand.stubWord("watch_short"),
                    icon = Icons.Rounded.PlayArrow,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        onWatch()
                    },
                )
                GlassPill(
                    text = brand.stubWord("briefing_short"),
                    icon = Icons.Rounded.Description,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        onOpenBriefing()
                    },
                )
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = StubsColors.Divider.copy(alpha = 0.7f))
            Spacer(Modifier.height(6.dp))

            MenuActionRow(
                icon = if (isKept) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                label = brand.phoneWord(if (isKept) "menu_unkeep" else "menu_keep"),
                active = isKept,
                onClick = {
                    onToggleKeep()
                    onDismiss()
                },
            )
            MenuActionRow(
                icon = if (isReminded) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                label = brand.phoneWord(if (isReminded) "menu_remind_cancel" else "menu_remind"),
                active = isReminded,
                onClick = {
                    onToggleReminder()
                    onDismiss()
                },
            )
            if (hasLineups) {
                MenuActionRow(
                    icon = Icons.Rounded.Groups,
                    label = brand.phoneWord(if (isLineupPinged) "menu_lineups_cancel" else "menu_lineups"),
                    active = isLineupPinged,
                    onClick = {
                        onToggleLineupPing()
                        onDismiss()
                    },
                )
            }
            MenuActionRow(
                icon = Icons.Rounded.Timer,
                label = brand.phoneWord(if (isLiveCountdownActive) "menu_countdown_stop" else "menu_countdown"),
                active = isLiveCountdownActive,
                onClick = {
                    onToggleLiveCountdown()
                    onDismiss()
                },
            )

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 13.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) StubsColors.Red else StubsColors.Paper,
            modifier = Modifier.size(21.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = if (active) StubsColors.Red else StubsColors.Paper,
        )
    }
}
