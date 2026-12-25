package com.hannes.stubs.phone.core

/**
 * Where each starter stands on a pitch (1:1 port of iOS `Formation.swift` / TV `Formation.kt`).
 * `depth` from own goal line (0) to halfway (0.5), `across` from left touchline (0) to right (1).
 */
data class FormationSpot(
    val player: SquadPlayer,
    val depth: Double,
    val across: Double,
    val row: Int,
)

data class SideXi(
    val squad: Squad,
    val last: LastXi? = null,
)

object Formation {
    const val KEEPER_DEPTH = 0.045
    private const val FIRST_ROW = 0.16
    private const val LAST_ROW = 0.44

    private val rows: Map<String, List<List<Int>>> = mapOf(
        "4-3-3" to listOf(listOf(3, 6, 5, 2), listOf(8, 4, 7), listOf(11, 9, 10)),
        "4-2-3-1" to listOf(listOf(3, 6, 5, 2), listOf(4, 8), listOf(11, 10, 7), listOf(9)),
        "4-4-2" to listOf(listOf(3, 6, 5, 2), listOf(11, 8, 4, 7), listOf(9, 10)),
        "4-1-4-1" to listOf(listOf(3, 6, 5, 2), listOf(4), listOf(11, 10, 8, 7), listOf(9)),
        "4-4-1-1" to listOf(listOf(3, 6, 5, 2), listOf(11, 8, 4, 7), listOf(10), listOf(9)),
        "4-5-1" to listOf(listOf(3, 6, 5, 2), listOf(11, 8, 10, 4, 7), listOf(9)),
        "4-3-2-1" to listOf(listOf(3, 6, 5, 2), listOf(7, 4, 8), listOf(11, 10), listOf(9)),
        "4-2-2-2" to listOf(listOf(3, 6, 5, 2), listOf(8, 4), listOf(11, 7), listOf(9, 10)),
        "3-4-2-1" to listOf(listOf(4, 5, 6), listOf(3, 8, 7, 2), listOf(11, 10), listOf(9)),
        "3-4-3" to listOf(listOf(4, 5, 6), listOf(3, 8, 7, 2), listOf(11, 9, 10)),
        "3-4-1-2" to listOf(listOf(4, 5, 6), listOf(3, 8, 7, 2), listOf(9), listOf(11, 10)),
        "3-5-2" to listOf(listOf(4, 5, 6), listOf(3, 8, 11, 7, 2), listOf(9, 10)),
        "3-1-4-2" to listOf(listOf(6, 4, 5), listOf(8), listOf(3, 11, 7, 2), listOf(10, 9)),
        "5-3-2" to listOf(listOf(3, 4, 5, 6, 2), listOf(11, 8, 7), listOf(9, 10)),
        "5-4-1" to listOf(listOf(3, 4, 5, 6, 2), listOf(11, 10, 8, 7), listOf(9)),
    )

    fun place(squad: Squad): List<FormationSpot> {
        val xi = squad.starters
        if (xi.size != 11) return emptyList()
        val lines = byTable(squad.formation, xi) ?: byPosition(squad.formation, xi)
        val out = mutableListOf<FormationSpot>()
        val keeper = xi.firstOrNull { it.formationPlace == 1 } ?: xi.firstOrNull { isKeeper(it.position) }
        if (keeper != null) {
            out.add(FormationSpot(player = keeper, depth = KEEPER_DEPTH, across = 0.5, row = 0))
        }
        lines.forEachIndexed { r, line ->
            val depth = if (lines.size == 1) FIRST_ROW else FIRST_ROW + r * (LAST_ROW - FIRST_ROW) / (lines.size - 1)
            line.forEachIndexed { j, p ->
                out.add(FormationSpot(player = p, depth = depth, across = across(j, line.size), row = r + 1))
            }
        }
        return out
    }

    fun across(j: Int, n: Int): Double {
        if (n <= 1) return 0.5
        val half = when (n) {
            2 -> 0.15
            3 -> 0.36
            4 -> 0.40
            else -> 0.42
        }
        return 0.5 - half + j * (2.0 * half / (n - 1))
    }

    fun onPitch(spot: FormationSpot, attacksRight: Boolean): Pair<Double, Double> =
        if (attacksRight) spot.depth to spot.across else (1.0 - spot.depth) to (1.0 - spot.across)

    fun sideXi(briefing: Briefing, teamId: String): SideXi? {
        val l = briefing.lineups ?: return null
        val isHome = teamId == briefing.home.id
        val real = if (isHome) l.home else l.away
        if (real != null) return SideXi(squad = real, last = null)
        val last = if (isHome) l.homeLast else l.awayLast ?: return null
        return if (last != null) SideXi(squad = last.squad, last = last) else null
    }

    fun canDraw(briefing: Briefing): Boolean =
        listOf(briefing.home.id, briefing.away.id).any { id ->
            val s = sideXi(briefing, id)
            s != null && place(s.squad).isNotEmpty()
        }

    private fun isKeeper(pos: String?): Boolean {
        val p = pos?.uppercase()?.trim().orEmpty()
        return p == "G" || p == "GK"
    }

    private fun byTable(formation: String?, xi: List<SquadPlayer>): List<List<SquadPlayer>>? {
        val lines = rows[formation?.trim().orEmpty()] ?: return null
        val at = mutableMapOf<Int, SquadPlayer>()
        for (p in xi) {
            val place = p.formationPlace ?: return null
            if (at.containsKey(place)) return null
            at[place] = p
        }
        val mapped = lines.map { row ->
            row.map { place -> at[place] ?: return null }
        }
        return if (at.containsKey(1)) mapped else null
    }

    private fun positionBucket(pos: String?): Int {
        val p = pos?.uppercase()?.trim().orEmpty()
        return when {
            p in setOf("G", "GK") -> 0
            p.endsWith("B") || p.startsWith("D") || p == "WB" || p == "SW" -> 1
            p.contains("M") && !p.startsWith("A") -> 2
            else -> 3
        }
    }

    private fun byPosition(formation: String?, xi: List<SquadPlayer>): List<List<SquadPlayer>> {
        val keeper = xi.firstOrNull { it.formationPlace == 1 } ?: xi.firstOrNull { isKeeper(it.position) }
        val outfield = xi.filter { it !== keeper }
        val counts = formation?.split("-")?.mapNotNull { it.trim().toIntOrNull() }?.filter { it > 0 }.orEmpty()
        if (counts.isNotEmpty() && counts.sum() == outfield.size) {
            val sorted = outfield.sortedWith(compareBy({ positionBucket(it.position) }, { it.formationPlace ?: 99 }, { it.number ?: 99 }))
            var idx = 0
            return counts.map { c ->
                val slice = sorted.subList(idx, idx + c)
                idx += c
                slice
            }
        }
        return outfield.groupBy { positionBucket(it.position) }
            .toSortedMap()
            .values
            .filter { it.isNotEmpty() }
    }
}
