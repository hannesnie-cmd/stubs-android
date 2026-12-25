package com.hannes.stubs.phone.ui.player

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hannes.stubs.phone.ui.theme.StubsImage
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Channel
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.HeroArtIndex
import com.hannes.stubs.phone.core.OnCard
import com.hannes.stubs.phone.core.PhoneTokens
import com.hannes.stubs.phone.core.PlayerLists
import com.hannes.stubs.phone.core.PlayerUIText
import com.hannes.stubs.phone.core.WatchEngine
import com.hannes.stubs.phone.state.PlayerUiState
import com.hannes.stubs.phone.state.TrackOption
import com.hannes.stubs.phone.ui.home.resolveChannelLogo
import com.hannes.stubs.phone.ui.theme.Crest
import com.hannes.stubs.phone.ui.theme.Lightsaber
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.smokedSurface
import com.hannes.stubs.phone.ui.theme.stubsPressScale

@Composable
fun StreamChip(
    channel: Channel?,
    brand: BrandConfig,
    heroArt: HeroArtIndex?,
    optionCount: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val label = channel?.let { PlayerLists.streamLabel(it, brand) }?.ifBlank { brand.playerWord("streams") }
        ?: brand.playerWord("streams")
    val logoUrl = remember(channel?.name, heroArt) { heroArt?.broadcasterLogo(channel?.name) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .height(44.dp)
            .smokedSurface(shape = CircleShape, elevation = 8.dp)
            .stubsPressScale(pressedScale = 0.96f, onClick = onClick)
            .padding(horizontal = 14.dp),
    ) {
        if (!logoUrl.isNullOrBlank()) {
            StubsImage(
                url = logoUrl,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(14.dp),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = StubsColors.Paper,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = label,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = StubsColors.Paper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (optionCount > 1) {
            Text(
                text = "▾",
                color = StubsColors.Muted,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
fun PlayerPin(text: String, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .smokedSurface(shape = CircleShape, elevation = 10.dp)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Slashes(count = 3, height = 8.dp)
        Text(
            text = text,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = StubsColors.Paper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * NEXT UP / LIVE GAMES / CHANNELS tabs with red Lightsaber underline (RULEBOOK 7k).
 */
@Composable
fun PlayerTabs(
    tabs: List<PlayerLists.Tab>,
    selected: PlayerLists.Tab,
    brand: BrandConfig,
    onSelect: (PlayerLists.Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        tabs.forEach { tab ->
            val on = tab == selected
            val label = when (tab) {
                PlayerLists.Tab.NEXT_UP -> brand.playerWord("ui_next_up")
                PlayerLists.Tab.LIVE -> brand.playerWord("ui_on_now")
                PlayerLists.Tab.CHANNELS -> brand.alwaysOn["tv_player_tab"] ?: "Channels"
            }.uppercase()
            val color by animateColorAsState(if (on) StubsColors.Paper else StubsColors.Muted, label = "ptab_col")
            Column(
                modifier = Modifier.stubsPressScale(pressedScale = 0.95f, onClick = { onSelect(tab) }),
            ) {
                Text(
                    text = label,
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = color,
                )
                Spacer(Modifier.height(4.dp))
                if (on) Lightsaber(width = 36.dp, height = 2.5.dp) else Spacer(Modifier.height(2.5.dp))
            }
        }
    }
}

/**
 * Upright horizontal thumb-reach rail for NEXT UP, LIVE GAMES, or CHANNELS.
 */
@Composable
fun PlayerRail(
    lists: PlayerLists,
    tab: PlayerLists.Tab,
    brand: BrandConfig,
    heroArt: HeroArtIndex?,
    onSelectGame: (Game) -> Unit,
    onToggleKeep: (String) -> Unit,
    onSelectChannel: (OnCard) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        when (tab) {
            PlayerLists.Tab.NEXT_UP -> items(lists.nextUp, key = { it.tvgId }) { g ->
                PlayerGameCard(
                    game = g,
                    brand = brand,
                    isLive = false,
                    onClick = { onToggleKeep(g.tvgId) },
                )
            }
            PlayerLists.Tab.LIVE -> items(lists.live, key = { it.tvgId }) { g ->
                PlayerGameCard(
                    game = g,
                    brand = brand,
                    isLive = true,
                    onClick = { onSelectGame(g) },
                )
            }
            PlayerLists.Tab.CHANNELS -> items(lists.channels, key = { it.id }) { c ->
                PlayerChannelCard(
                    card = c,
                    logoUrl = resolveChannelLogo(c, heroArt),
                    onClick = { onSelectChannel(c) },
                )
            }
        }
    }
}

@Composable
private fun PlayerGameCard(
    game: Game,
    brand: BrandConfig,
    isLive: Boolean,
    onClick: () -> Unit,
) {
    val homeAbbr = game.homeAbbr ?: game.home?.name?.take(3)?.uppercase() ?: game.title.take(3).uppercase()
    val awayAbbr = game.awayAbbr ?: game.away?.name?.take(3)?.uppercase().orEmpty()
    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .width(PhoneTokens.PLAYER_LIST_CARD_WIDTH.dp)
            .height(PhoneTokens.PLAYER_LIST_CARD_HEIGHT.dp)
            .smokedSurface(
                shape = RoundedCornerShape(PhoneTokens.PLAYER_LIST_CARD_RADIUS.dp),
                elevation = 6.dp,
                highlightColor = if (isLive) StubsColors.Red else if (game.starred) StubsColors.Paper.copy(alpha = 0.5f) else null,
            )
            .stubsPressScale(pressedScale = 0.95f, onClick = onClick)
            .padding(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (isLive) brand.playerWord("ui_live") else game.kickoff?.let { BerlinTime.clock(it) } ?: "TBD",
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = if (isLive) StubsColors.Red else StubsColors.Muted,
            )
            if (!isLive) {
                Icon(
                    imageVector = if (game.starred || game.mine) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Keep",
                    tint = if (game.starred || game.mine) StubsColors.Red else StubsColors.Muted,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Crest(url = game.homeCrest, abbr = homeAbbr, size = PhoneTokens.PLAYER_CREST.dp)
            if (awayAbbr.isNotEmpty()) {
                Crest(url = game.awayCrest, abbr = awayAbbr, size = PhoneTokens.PLAYER_CREST.dp)
            }
        }
        Text(
            text = if (awayAbbr.isNotEmpty()) "$homeAbbr·$awayAbbr" else homeAbbr,
            fontFamily = StubsFonts.BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = StubsColors.Paper,
            maxLines = 1,
        )
    }
}

@Composable
private fun PlayerChannelCard(
    card: OnCard,
    logoUrl: String?,
    onClick: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .width(PhoneTokens.PLAYER_LIST_CARD_WIDTH.dp)
            .height(PhoneTokens.PLAYER_LIST_CARD_HEIGHT.dp)
            .smokedSurface(shape = RoundedCornerShape(PhoneTokens.PLAYER_LIST_CARD_RADIUS.dp), elevation = 6.dp)
            .stubsPressScale(pressedScale = 0.95f, onClick = onClick)
            .padding(10.dp),
    ) {
        Text(
            text = "24/7",
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = StubsColors.Muted,
        )
        if (!logoUrl.isNullOrBlank()) {
            StubsImage(url = logoUrl, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.height(20.dp))
        } else {
            Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = StubsColors.Paper, modifier = Modifier.size(22.dp))
        }
        Text(
            text = card.title,
            fontFamily = StubsFonts.BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = StubsColors.Paper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Sideways Games column beside the shrunken rounded picture.
 */
@Composable
fun GamesColumn(
    lists: PlayerLists,
    selectedTab: PlayerLists.Tab,
    brand: BrandConfig,
    heroArt: HeroArtIndex?,
    onSelectTab: (PlayerLists.Tab) -> Unit,
    onSelectGame: (Game) -> Unit,
    onToggleKeep: (String) -> Unit,
    onSelectChannel: (OnCard) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PlayerTabs(
            tabs = lists.tabs,
            selected = selectedTab,
            brand = brand,
            onSelect = onSelectTab,
        )
        Spacer(Modifier.height(2.dp))
        when (selectedTab) {
            PlayerLists.Tab.NEXT_UP -> lists.nextUp.forEach { g ->
                PlayerSideRow(
                    title = g.title,
                    sub = g.kickoff?.let { BerlinTime.clock(it) } ?: "TBD",
                    trailing = {
                        Icon(
                            imageVector = if (g.starred || g.mine) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Keep",
                            tint = if (g.starred || g.mine) StubsColors.Red else StubsColors.Muted,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    highlighted = g.starred,
                    onClick = { onToggleKeep(g.tvgId) },
                )
            }
            PlayerLists.Tab.LIVE -> lists.live.forEach { g ->
                PlayerSideRow(
                    title = g.title,
                    sub = brand.playerWord("ui_live"),
                    highlighted = true,
                    onClick = { onSelectGame(g) },
                )
            }
            PlayerLists.Tab.CHANNELS -> lists.channels.forEach { c ->
                PlayerSideRow(
                    title = c.title,
                    sub = c.league,
                    highlighted = false,
                    onClick = { onSelectChannel(c) },
                )
            }
        }
    }
}

@Composable
private fun PlayerSideRow(
    title: String,
    sub: String,
    highlighted: Boolean,
    trailing: @Composable (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .height(PhoneTokens.PLAYER_ROW_HEIGHT.dp)
            .smokedSurface(
                shape = RoundedCornerShape(14.dp),
                elevation = 4.dp,
                highlightColor = if (highlighted) StubsColors.Red else null,
            )
            .stubsPressScale(pressedScale = 0.97f, onClick = onClick)
            .padding(horizontal = 14.dp),
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = StubsColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = sub.uppercase(),
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = if (highlighted) StubsColors.Red else StubsColors.Muted,
            )
        }
        trailing?.invoke()
    }
}

/**
 * Streams picker (used both in Upright bottom sheet & Sideways right column):
 * language tabs, quality pills, currently playing marker, audio tracks, subtitles, stats toggle, and Report button.
 */
@Composable
fun StreamsContent(
    state: PlayerUiState,
    brand: BrandConfig,
    onPickStream: (Int) -> Unit,
    onPickTrack: (TrackOption) -> Unit,
    onDisableSubtitles: () -> Unit,
    onToggleStats: () -> Unit,
    onReportWrong: () -> Unit,
) {
    val groups = remember(state.options, state.currentIndex, brand) {
        WatchEngine.pickerGroups(state.options, state.currentIndex, brand)
    }
    var selectedGroupCode by remember(groups) {
        mutableStateOf(groups.firstOrNull { it.playing }?.code ?: groups.firstOrNull()?.code)
    }
    val activeGroup = groups.firstOrNull { it.code == selectedGroupCode } ?: groups.firstOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        // Language tabs
        if (groups.size > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(groups, key = { it.code ?: "_other" }) { g ->
                    val on = g.code == activeGroup?.code
                    Column(modifier = Modifier.stubsPressScale(pressedScale = 0.95f, onClick = { selectedGroupCode = g.code })) {
                        Text(
                            text = PlayerUIText.tabLabel(g, brand),
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 0.8.sp,
                            color = if (on) StubsColors.Paper else StubsColors.Muted,
                        )
                        Spacer(Modifier.height(4.dp))
                        if (on) Lightsaber(width = 30.dp, height = 2.5.dp) else Spacer(Modifier.height(2.5.dp))
                    }
                }
            }
        }

        // Stream rows in selected language
        activeGroup?.rows.orEmpty().forEach { row ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .smokedSurface(
                        shape = RoundedCornerShape(14.dp),
                        elevation = 4.dp,
                        highlightColor = if (row.playing) StubsColors.Red else null,
                    )
                    .stubsPressScale(pressedScale = 0.97f, onClick = { onPickStream(row.index) })
                    .padding(horizontal = 14.dp),
            ) {
                Text(
                    text = row.name,
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = StubsColors.Paper,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.quality?.let { q ->
                        Text(
                            text = brand.qualityLabel(q) ?: q.uppercase(),
                            fontFamily = StubsFonts.BarlowCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = StubsColors.EyebrowLeague,
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .border(1.dp, StubsColors.Hairline, RoundedCornerShape(5.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    if (row.playing) {
                        Icon(Icons.Rounded.Check, contentDescription = "Playing", tint = StubsColors.Red, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Audio tracks
        if (state.audioTracks.size > 1) {
            HorizontalDivider(color = StubsColors.Divider.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = StubsColors.Muted, modifier = Modifier.size(15.dp))
                Text(brand.playerWord("audio").uppercase(), fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp, color = StubsColors.Muted)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.audioTracks, key = { it.id }) { t ->
                    TrackChip(label = t.label, selected = t.selected, onClick = { onPickTrack(t) })
                }
            }
        }

        // Subtitles
        if (state.subtitleTracks.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = StubsColors.Muted, modifier = Modifier.size(15.dp))
                Text(brand.playerWord("ui_subtitles").uppercase(), fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp, color = StubsColors.Muted)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    TrackChip(
                        label = brand.playerWord("ui_subtitles_off"),
                        selected = state.subtitleTracks.none { it.selected },
                        onClick = onDisableSubtitles,
                    )
                }
                items(state.subtitleTracks, key = { it.id }) { t ->
                    TrackChip(label = t.label, selected = t.selected, onClick = { onPickTrack(t) })
                }
            }
        }

        HorizontalDivider(color = StubsColors.Divider.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))

        // Stats toggle + live line
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.QueryStats, contentDescription = null, tint = StubsColors.Muted, modifier = Modifier.size(18.dp))
                Text(brand.playerWord("stats"), fontFamily = StubsFonts.Barlow, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = StubsColors.Paper)
            }
            Switch(
                checked = state.showStats,
                onCheckedChange = { onToggleStats() },
                colors = SwitchDefaults.colors(checkedThumbColor = StubsColors.Paper, checkedTrackColor = StubsColors.Red),
            )
        }
        if (state.showStats) {
            Text(
                text = PlayerUIText.statsLine(state.stats, brand),
                fontFamily = StubsFonts.BarlowSemiCondensed,
                fontSize = 12.sp,
                color = StubsColors.EyebrowLeague,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A1A1A))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }

        // Report wrong stream (hidden on 24/7 channels)
        if (!state.isAllDayChannel) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onReportWrong)
                    .padding(vertical = 10.dp, horizontal = 4.dp),
            ) {
                Icon(Icons.Rounded.Flag, contentDescription = null, tint = StubsColors.Muted, modifier = Modifier.size(17.dp))
                Text(
                    text = brand.channels["wrong_game"] ?: "Wrong game",
                    fontFamily = StubsFonts.Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = StubsColors.Muted,
                )
            }
        }
    }
}

@Composable
private fun TrackChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .smokedSurface(
                shape = CircleShape,
                elevation = 2.dp,
                highlightColor = if (selected) StubsColors.Red else null,
            )
            .stubsPressScale(pressedScale = 0.95f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            fontFamily = StubsFonts.Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (selected) StubsColors.Paper else StubsColors.Muted,
        )
    }
}
