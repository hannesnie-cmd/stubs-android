package com.hannes.stubs.phone

import com.hannes.stubs.phone.core.*
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class StubsCoreTest {

    @Test
    fun tvDayRollsOverAt0600Berlin() {
        val lateNight = Instant.parse("2026-12-20T02:30:00Z")
        assertEquals(LocalDate.of(2026, 12, 19), BerlinTime.tvDay(lateNight))

        val morning = Instant.parse("2026-12-20T07:00:00Z")
        assertEquals(LocalDate.of(2026, 12, 20), BerlinTime.tvDay(morning))
    }

    @Test
    fun watchEngineGroupsStreamsByLanguageAndSkipsPublicInFallback() {
        val options = listOf(
            Channel("Sky DE UHD", "https://example.com/1.ts", lang = "de", quality = "fhd"),
            Channel("ESPN EN", "https://example.com/2.m3u8", lang = "en", quality = "hd"),
            Channel("EmbedSportex · FHD", "https://streams.esportex.site/p", quality = "fhd", isPublic = true),
        )
        val brand = BrandConfig()
        val groups = WatchEngine.pickerGroups(options, playingIndex = 0, brand = brand)
        assertEquals(3, groups.size)
        assertEquals("German", groups[0].label)
        assertEquals("English", groups[1].label)
        assertEquals("Other", groups[2].label)

        assertEquals(1, WatchEngine.fallbackTarget(options, 0))
        assertNull(WatchEngine.fallbackTarget(options, 1))
    }

    @Test
    fun awayFirstMatchupFormattingMatchesBrandRules() {
        val brand = BrandConfig()
        val nflGame = Game(
            tvgId = "espn-1",
            title = "Miami Dolphins @ Buffalo Bills",
            channel = Channel("CBS", "https://example.com/nfl"),
            sport = "nfl",
            home = Team(name = "Buffalo Bills"),
            away = Team(name = "Miami Dolphins"),
        )
        val (line1, line2) = nflGame.displayMatchup(brand)
        assertEquals("Miami Dolphins", line1)
        assertEquals("Bills", line2)
        assertEquals("@", nflGame.matchupSeparator(brand))
    }

    @Test
    fun friendLinkParserHandlesAppLinksPortalLinksAndPersonalPlaylists() {
        val token = "aB3dE5fG7hJ9kL2mN4pQ6rS8tU0vW2xY4zA6"

        val fromApp = FriendLinkParser.parseExistingSignIn(
            "https://sports-calendar.hannesniedbala.workers.dev/app/#t=$token"
        )
        assertTrue(fromApp is FriendLinkParser.ExistingSignIn.FriendToken)
        assertEquals(
            "https://sports-calendar.hannesniedbala.workers.dev/p/$token/mygames.m3u",
            (fromApp as FriendLinkParser.ExistingSignIn.FriendToken).playlistUrl,
        )

        val fromPortal = FriendLinkParser.parseExistingSignIn(
            "https://sports-calendar.hannesniedbala.workers.dev/p/$token/mygames.m3u"
        )
        assertEquals(fromApp, fromPortal)

        val fromScheme = FriendLinkParser.parseExistingSignIn("stubs://open?t=$token")
        assertEquals(fromApp, fromScheme)

        val fromPersonal = FriendLinkParser.parseExistingSignIn(
            "https://sports-calendar.hannesniedbala.workers.dev/secretpath/mygames.m3u"
        )
        assertTrue(fromPersonal is FriendLinkParser.ExistingSignIn.PersonalPlaylist)

        assertNull(FriendLinkParser.parseExistingSignIn("https://example.com/not-a-stubs-link"))
        assertNull(FriendLinkParser.parseExistingSignIn("short-bad-token"))
    }
}
