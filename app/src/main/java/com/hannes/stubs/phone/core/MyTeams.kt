package com.hannes.stubs.phone.core

/**
 * The person's teams, derived from the games flagged `mine` (port of iOS `MyTeams.swift`).
 * A club plays every game of its own, an opponent only a few.
 */
object MyTeams {
    fun derive(games: List<Game>): List<Team> {
        val counts = mutableMapOf<String, Int>()
        val teams = mutableMapOf<String, Team>()
        for (g in games) {
            if (!g.mine) continue
            for (t in listOfNotNull(g.home, g.away)) {
                val id = t.id ?: continue
                counts[id] = (counts[id] ?: 0) + 1
                teams[id] = t
            }
        }
        val top = counts.values.maxOrNull() ?: return emptyList()
        if (top < 2) return emptyList()
        val floor = maxOf(2, (top + 1) / 2)
        return counts.entries
            .filter { it.value >= floor }
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .mapNotNull { teams[it.key] }
    }

    fun team(game: Game, mine: List<Team>): Team? {
        val ids = mine.mapNotNull { it.id }.toSet()
        return listOfNotNull(game.home, game.away).firstOrNull { it.id != null && it.id in ids }
    }
}
