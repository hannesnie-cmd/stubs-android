package com.hannes.stubs.phone.core

import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import kotlin.math.abs

/**
 * Pure local notification planning rules (1:1 port of iOS `ReminderPlanner.swift`, SPEC v17).
 * Decides what kick-off and line-up pings should be scheduled; `ReminderScheduler` applies the diff to AlarmManager.
 */
data class PlannerGame(
    val id: String,
    val title: String,
    val sport: String?,
    val tier: String?,
    val kickoff: Instant?,
    val kept: Boolean,
    val homeId: String?,
    val awayId: String?,
    val hasLineups: Boolean,
    val channelName: String? = null,
) {
    companion object {
        fun from(game: Game, brand: BrandConfig): PlannerGame {
            val (l1, l2) = game.displayMatchup(brand)
            val title = if (l2 != null) "$l1 ${game.matchupSeparator(brand)} $l2" else l1
            val s = game.sport?.lowercase()
            return PlannerGame(
                id = game.tvgId,
                title = title,
                sport = s,
                tier = game.tier,
                kickoff = game.kickoff,
                kept = game.starred || game.mine,
                homeId = game.home?.id,
                awayId = game.away?.id,
                hasLineups = s == null || s == "soccer" || s == "football",
                channelName = game.channel.name.takeIf { it.isNotBlank() },
            )
        }

        fun from(lg: LgGame, brand: BrandConfig): PlannerGame = PlannerGame(
            id = lg.id,
            title = "${brand.short(lg.first.name)} ${lg.sep} ${brand.short(lg.second.name)}",
            sport = lg.sport.lowercase(),
            tier = lg.tier,
            kickoff = lg.kickoff,
            kept = lg.starred || lg.pin == "mine",
            homeId = lg.home.code,
            awayId = lg.away.code,
            hasLineups = lg.sport.equals("soccer", ignoreCase = true) || lg.sport.equals("football", ignoreCase = true),
            channelName = lg.channelName,
        )
    }
}

enum class NoticeKind(val key: String) { REMIND("remind"), LINEUPS("lineups") }

data class ReminderChoices(
    val leadMinutes: Int = 15,
    val remindGames: Set<String> = emptySet(),
    val lineupGames: Set<String> = emptySet(),
    val keepRemind: Boolean = true,
    val keepLineups: Boolean = false,
    val mustRemind: Boolean = false,
    val mustLineups: Boolean = false,
    val teamRemind: Set<String> = emptySet(),
    val teamLineups: Set<String> = emptySet(),
) {
    fun teamKey(sport: String?, id: String): String = "${(sport ?: "soccer").lowercase()}:$id"

    fun teamOn(kind: NoticeKind, sport: String?, id: String): Boolean {
        val k = teamKey(sport, id)
        return if (kind == NoticeKind.REMIND) k in teamRemind else k in teamLineups
    }

    fun withTeam(kind: NoticeKind, sport: String?, id: String, on: Boolean): ReminderChoices {
        val k = teamKey(sport, id)
        return if (kind == NoticeKind.REMIND) {
            copy(teamRemind = if (on) teamRemind + k else teamRemind - k)
        } else {
            copy(teamLineups = if (on) teamLineups + k else teamLineups - k)
        }
    }

    fun toJson(): String {
        val o = JSONObject()
        o.put("leadMinutes", leadMinutes)
        o.put("remindGames", JSONArray(remindGames.sorted()))
        o.put("lineupGames", JSONArray(lineupGames.sorted()))
        o.put("keepRemind", keepRemind)
        o.put("keepLineups", keepLineups)
        o.put("mustRemind", mustRemind)
        o.put("mustLineups", mustLineups)
        o.put("teamRemind", JSONArray(teamRemind.sorted()))
        o.put("teamLineups", JSONArray(teamLineups.sorted()))
        return o.toString()
    }

    companion object {
        fun fromJson(json: String?): ReminderChoices {
            if (json.isNullOrBlank()) return ReminderChoices()
            val o = runCatching { JSONObject(json) }.getOrNull() ?: return ReminderChoices()
            fun strSet(key: String): Set<String> {
                val arr = o.optJSONArray(key) ?: return emptySet()
                return (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }.toSet()
            }
            return ReminderChoices(
                leadMinutes = o.optInt("leadMinutes", 15).takeIf { it in listOf(5, 15, 30, 60) } ?: 15,
                remindGames = strSet("remindGames"),
                lineupGames = strSet("lineupGames"),
                keepRemind = o.optBoolean("keepRemind", true),
                keepLineups = o.optBoolean("keepLineups", false),
                mustRemind = o.optBoolean("mustRemind", false),
                mustLineups = o.optBoolean("mustLineups", false),
                teamRemind = strSet("teamRemind"),
                teamLineups = strSet("teamLineups"),
            )
        }
    }
}

data class NoticeWords(
    val remindBody: String,
    val lineupsTitle: String,
    val lineupsBody: String,
) {
    companion object {
        fun from(brand: BrandConfig) = NoticeWords(
            remindBody = brand.phoneWord("notice_remind_body"),
            lineupsTitle = brand.phoneWord("notice_lineups_title"),
            lineupsBody = brand.phoneWord("notice_lineups_body"),
        )
    }
}

data class PlannedNotice(
    val id: String,
    val gameId: String,
    val kind: NoticeKind,
    val fireDate: Instant,
    val title: String,
    val body: String,
)

data class PendingNotice(
    val id: String,
    val fireDate: Instant?,
    val title: String,
    val body: String,
)

object ReminderPlanner {
    const val ID_PREFIX = "stubs.notice."
    const val LINEUPS_LEAD_SECONDS = 55 * 60L
    const val MAX_PENDING = 48
    const val MUST_WATCH_TIER = "make_time"

    fun remindId(gameId: String): String = "${ID_PREFIX}remind.$gameId"
    fun lineupsId(gameId: String): String = "${ID_PREFIX}lineups.$gameId"

    private fun teamSwitched(g: PlannerGame, kind: NoticeKind, c: ReminderChoices): Boolean =
        listOfNotNull(g.homeId, g.awayId).any { c.teamOn(kind, g.sport, it) }

    fun wantsRemind(g: PlannerGame, c: ReminderChoices): Boolean =
        g.id in c.remindGames || (g.kept && c.keepRemind) || (g.tier == MUST_WATCH_TIER && c.mustRemind) ||
            teamSwitched(g, NoticeKind.REMIND, c)

    fun wantsLineups(g: PlannerGame, c: ReminderChoices): Boolean =
        g.hasLineups && (
            g.id in c.lineupGames || (g.kept && c.keepLineups) || (g.tier == MUST_WATCH_TIER && c.mustLineups) ||
                teamSwitched(g, NoticeKind.LINEUPS, c)
            )

    fun plan(
        games: List<PlannerGame>,
        choices: ReminderChoices,
        words: NoticeWords,
        now: Instant = Instant.now(),
    ): List<PlannedNotice> {
        val out = mutableListOf<PlannedNotice>()
        for (g in games) {
            val k = g.kickoff ?: continue
            if (wantsRemind(g, choices)) {
                val t = k.minusSeconds(choices.leadMinutes * 60L)
                if (t.isAfter(now)) {
                    out.add(
                        PlannedNotice(
                            id = remindId(g.id),
                            gameId = g.id,
                            kind = NoticeKind.REMIND,
                            fireDate = t,
                            title = g.title,
                            body = words.remindBody.replace("{minutes}", choices.leadMinutes.toString()),
                        )
                    )
                }
            }
            if (wantsLineups(g, choices)) {
                val t = k.minusSeconds(LINEUPS_LEAD_SECONDS)
                if (t.isAfter(now)) {
                    out.add(
                        PlannedNotice(
                            id = lineupsId(g.id),
                            gameId = g.id,
                            kind = NoticeKind.LINEUPS,
                            fireDate = t,
                            title = words.lineupsTitle,
                            body = words.lineupsBody.replace("{game}", g.title),
                        )
                    )
                }
            }
        }
        return out.sortedWith(compareBy({ it.fireDate }, { it.id })).take(MAX_PENDING)
    }

    fun diff(planned: List<PlannedNotice>, pending: List<PendingNotice>): Pair<List<PlannedNotice>, List<String>> {
        val ours = pending.filter { it.id.startsWith(ID_PREFIX) }
        val byId = ours.associateBy { it.id }
        val wanted = planned.map { it.id }.toSet()
        val add = planned.filter { p ->
            val cur = byId[p.id] ?: return@filter true
            val fire = cur.fireDate ?: return@filter true
            abs(fire.epochSecond - p.fireDate.epochSecond) > 1 || cur.title != p.title || cur.body != p.body
        }
        val remove = ours.map { it.id }.filter { it !in wanted }
        return add to remove
    }

    fun migrateLegacy(oldIds: Set<String>, into: ReminderChoices): ReminderChoices =
        into.copy(remindGames = into.remindGames + oldIds)

    fun shouldUpgradeLineupsNotice(
        lineupsIn: Boolean,
        alreadyUpgraded: Boolean,
        now: Instant,
        kickoff: Instant?,
    ): Boolean = lineupsIn && !alreadyUpgraded && kickoff != null && now.isBefore(kickoff)
}
