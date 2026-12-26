package com.hannes.stubs.phone

import com.hannes.stubs.phone.core.BriefTeam
import com.hannes.stubs.phone.core.Briefing
import com.hannes.stubs.phone.core.BriefLineups
import com.hannes.stubs.phone.core.Formation
import com.hannes.stubs.phone.core.HeroArtIndex
import com.hannes.stubs.phone.core.HeroEntry
import com.hannes.stubs.phone.core.LineupBoard
import com.hannes.stubs.phone.core.Squad
import com.hannes.stubs.phone.core.SquadPlayer
import com.hannes.stubs.phone.core.Team
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.Channel
import com.hannes.stubs.phone.core.MyTeams
import com.hannes.stubs.phone.core.NoticeKind
import com.hannes.stubs.phone.core.NoticeWords
import com.hannes.stubs.phone.core.PlannerGame
import com.hannes.stubs.phone.core.ReminderChoices
import com.hannes.stubs.phone.core.ReminderPlanner
import com.hannes.stubs.phone.core.breakProgress
import com.hannes.stubs.phone.core.pickHeroArt
import com.hannes.stubs.phone.core.HeroArtPick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class ParityCoreTests {

    @Test
    fun formation_placesAll11PlayersIn433AndFallback() {
        val starters = (1..11).map { i ->
            SquadPlayer(number = i, name = "Player $i", position = if (i == 1) "GK" else "CM", formationPlace = i, captain = i == 4)
        }
        val squad = Squad("132", "4-3-3", starters, emptyList())
        val spots = Formation.place(squad)
        assertEquals(11, spots.size)
        assertEquals(Formation.KEEPER_DEPTH, spots.first().depth, 0.001)

        // Unknown formation falls back to position buckets
        val fallback = Formation.place(squad.copy(formation = "9-9-9"))
        assertEquals(11, fallback.size)
    }

    @Test
    fun lineupBoard_diacriticMatchingAndPillState() {
        assertTrue(LineupBoard.shows("bruno-fernandes-2526-home", listOf("Bruno Fernandes")))
        assertTrue(LineupBoard.shows("thomas-muller-2526-home", listOf("Thomas Müller")))
        assertFalse(LineupBoard.shows("manuel-neuer-2526-home", listOf("Harry Kane")))

        val now = Instant.parse("2026-12-25T15:00:00Z")
        val b = Briefing(
            id = "1", sport = "soccer", competition = "BL1", round = null, kickoff = now.plusSeconds(7200),
            started = false, spoilers = true, home = BriefTeam("132", "Bayern"), away = BriefTeam("124", "Dortmund"),
            mine = "132", venue = null, tv = null, lineupsAt = now.plusSeconds(3600), story = null, hooks = emptyList(),
            stakes = emptyList(), table = emptyList(), form = emptyList(), h2h = null, leaders = emptyList(),
            lineups = null, floor = null, worth = emptyList(), news = null, nfl = null,
        )
        val pill = LineupBoard.pill(b, now)
        assertTrue(pill is LineupBoard.Pill.Due)
        assertEquals("1h 0m", LineupBoard.span((pill as LineupBoard.Pill.Due).seconds))
    }

    @Test
    fun reminderPlanner_plansKickoffAndLineupsAndMigratesLegacy() {
        val now = Instant.parse("2026-12-25T15:00:00Z")
        val pg = PlannerGame("g1", "Bayern v Dortmund", "soccer", "make_time", now.plusSeconds(7200), kept = true, homeId = "132", awayId = "124", hasLineups = true)
        val choices = ReminderPlanner.migrateLegacy(setOf("g2"), ReminderChoices(leadMinutes = 15, keepRemind = true, keepLineups = true))
        val words = NoticeWords("Kick-off in {minutes} min", "Lineups", "{game}")
        val planned = ReminderPlanner.plan(listOf(pg), choices, words, now)
        assertEquals(2, planned.size)
        assertEquals(NoticeKind.LINEUPS, planned[0].kind)
        assertEquals(NoticeKind.REMIND, planned[1].kind)
        assertEquals("Kick-off in 15 min", planned[1].body)
    }

    @Test
    fun myTeams_heroArtPortrait_andBreakProgress() {
        val ch = Channel("Sky", "https://example.com/s/1")
        val bayern = Team("132", "Bayern Munich")
        val games = listOf(
            Game("1", "A", ch, mine = true, home = bayern, away = Team("124", "Dortmund")),
            Game("2", "B", ch, mine = true, home = bayern, away = Team("131", "Leverkusen")),
        )
        assertEquals(listOf("132"), MyTeams.derive(games).mapNotNull { it.id })

        val art = HeroArtIndex(
            origin = "https://example.workers.dev",
            files = mapOf(
                "bundesliga-bg.webp" to "1",
                "bundesliga-bg-portrait.webp" to "2",
                "kane.webp" to "1",
                "132-crest-bg.webp" to "1",
            ),
            heroes = listOf(HeroEntry("harry-kane-2526", "132", "kane.webp", crestBg = "132-crest-bg.webp", kitSeason = "2025/26", sport = "soccer")),
        )
        assertEquals("bundesliga-bg-portrait.webp", art.portrait("bundesliga-bg.webp"))
        val pick = pickHeroArt(art, clubs = listOf("132"), competitionKey = "bl1", sport = "soccer", today = LocalDate.of(2026, 12, 25))
        assertTrue(pick is HeroArtPick.Cutout)

        val (left, done) = breakProgress(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 30), LocalDate.of(2026, 12, 25))
        assertEquals(5, left)
        assertEquals(0.5, done!!, 0.01)
    }
}
