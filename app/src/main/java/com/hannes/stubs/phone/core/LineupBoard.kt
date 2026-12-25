package com.hannes.stubs.phone.core

import java.text.Normalizer
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import kotlin.math.ceil

/**
 * Pure rules for the Android Briefing's frosted Line-ups section (port of iOS `LineupBoard.swift`).
 */
object LineupBoard {
    data class Side(
        val team: BriefTeam,
        val xi: SideXi?,
        val spots: List<FormationSpot>,
        val changes: XiChanges?,
    ) {
        val isToday: Boolean get() = xi != null && xi.last == null
    }

    fun sides(b: Briefing): List<Side>? {
        if (b.sport == "nfl" || !Formation.canDraw(b)) return null
        return listOf(b.home, b.away).map { team ->
            val xi = Formation.sideXi(b, team.id)
            val changes = if (team.id == b.home.id) b.lineups?.homeChanges else b.lineups?.awayChanges
            Side(
                team = team,
                xi = xi,
                spots = xi?.let { Formation.place(it.squad) }.orEmpty(),
                changes = if (xi?.last == null) changes else null,
            )
        }
    }

    fun openingTeam(b: Briefing): String = b.myTeam.id

    sealed interface Pill {
        data class Due(val seconds: Long) : Pill
        data class ToCome(val team: BriefTeam) : Pill
        data object BothIn : Pill
    }

    fun pill(b: Briefing, now: Instant = Instant.now()): Pill? {
        val hasHome = b.lineups?.home != null
        val hasAway = b.lineups?.away != null
        return when {
            hasHome && hasAway -> Pill.BothIn
            hasHome -> Pill.ToCome(b.away)
            hasAway -> Pill.ToCome(b.home)
            else -> {
                val at = b.lineupsAt ?: return null
                if (!at.isAfter(now)) null
                else Pill.Due(Duration.between(now, at).seconds)
            }
        }
    }

    fun span(seconds: Long): String {
        val minutes = maxOf(1, ceil(seconds / 60.0).toInt())
        return if (minutes >= 60) "${minutes / 60}h ${minutes % 60}m" else "${minutes}m"
    }

    fun rowTop(row: Int, ofRows: Int): Double {
        if (ofRows <= 1) return 18.0
        return 18.0 + (ofRows - 1 - row) * (372.0 - 66.0) / (ofRows - 1)
    }

    fun across(index: Int, count: Int): Double {
        if (count <= 1) return 0.5
        val half = when (count) {
            2 -> 0.17
            3 -> 0.335
            4 -> 0.385
            else -> 0.41
        }
        return 0.5 - half + 2.0 * half * index / (count - 1)
    }

    fun shows(cutoutId: String, names: List<String>): Boolean {
        fun slug(text: String): String {
            val normalized = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
                .lowercase()
            return normalized.split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }.joinToString("-")
        }
        val id = "-${slug(cutoutId)}-"
        return names.any { name ->
            val surname = name.trim().split(Regex("\\s+")).lastOrNull()?.let(::slug).orEmpty()
            surname.isNotEmpty() && id.contains("-$surname-")
        }
    }

    fun art(
        art: HeroArtIndex?,
        side: Side,
        competitionKey: String?,
        sport: String?,
        today: LocalDate = BerlinTime.localDay(Instant.now()),
    ): HeroArtPick {
        val names = side.xi?.squad?.starters?.map { it.name }.orEmpty()
        return pickHeroArt(
            art = art,
            tier = 1,
            clubs = listOf(side.team.id),
            competitionKey = competitionKey,
            sport = sport,
            today = today,
            allow = { shows(it.id, names) },
        )
    }
}
