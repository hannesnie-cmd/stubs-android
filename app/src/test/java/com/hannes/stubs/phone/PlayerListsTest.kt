package com.hannes.stubs.phone

import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Channel
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.OnCard
import com.hannes.stubs.phone.core.PlayerLists
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class PlayerListsTest {
    private val now = Instant.parse("2026-12-25T15:00:00Z")
    private val ch = Channel(name = "Sky DE", url = "https://example.com/s/1", lang = "de", quality = "fhd")
    private val brand = BrandConfig()

    private fun game(id: String, offsetMin: Long, mine: Boolean = false, endMin: Long = offsetMin + 110) = Game(
        tvgId = id,
        title = id,
        channel = ch,
        copies = listOf(ch),
        mine = mine,
        kickoff = now.plusSeconds(offsetMin * 60),
        end = now.plusSeconds(endMin * 60),
    )

    private fun tvCard(id: String) = OnCard(
        channel = id,
        a = id,
        b = "",
        league = "TV channel",
        by = "",
        why = "",
        meta = emptyList(),
        app = false,
        cover = "plain",
        items = emptyList(),
        fits = false,
        copies = listOf(ch),
    )

    @Test
    fun liveOrdersMineFirst_excludesCurrentAndWindows() {
        val games = listOf(
            game("cur", -20),
            game("win1", -10),
            game("otherLive", -15, mine = false),
            game("mineLive", -30, mine = true),
            game("later1", 60),
            game("tomorrow", 24 * 60),
        )
        val lists = PlayerLists.build(
            games = games,
            current = "cur",
            windowIds = setOf("win1"),
            channels = listOf(tvCard("sky_de")),
            now = now,
        )
        assertEquals(listOf("mineLive", "otherLive"), lists.live.map { it.tvgId })
        assertEquals(listOf("later1"), lists.nextUp.map { it.tvgId })
        assertEquals(listOf(PlayerLists.Tab.NEXT_UP, PlayerLists.Tab.LIVE, PlayerLists.Tab.CHANNELS), lists.tabs)
        assertEquals(PlayerLists.Tab.NEXT_UP, lists.first)
    }

    @Test
    fun on247Channel_opensChannelsTabFirst_andOmitsEmptyTabs() {
        val lists = PlayerLists.build(
            games = emptyList(),
            current = "${OnCard.PREFIX}dazn_1",
            windowIds = emptySet(),
            channels = listOf(tvCard("dazn_1"), tvCard("sky_de")),
            now = now,
        )
        assertEquals(listOf(PlayerLists.Tab.CHANNELS), lists.tabs)
        assertEquals(PlayerLists.Tab.CHANNELS, lists.first)
        assertEquals(listOf("${OnCard.PREFIX}sky_de"), lists.channels.map { it.id })
    }

    @Test
    fun streamLabel_formatsWithoutCopyNumbers() {
        assertEquals("Sky DE · DE · FHD", PlayerLists.streamLabel(ch, brand))
    }
}
