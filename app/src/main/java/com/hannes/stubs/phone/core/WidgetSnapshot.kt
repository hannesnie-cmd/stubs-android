package com.hannes.stubs.phone.core

import android.content.Context
import org.json.JSONObject
import java.time.Instant

/**
 * Shared snapshot for the Android Home-Screen Next Game widget (port of iOS `WidgetSnapshot.swift`).
 */
data class WidgetSnapshot(
    val gameId: String?,
    val title: String,
    val league: String,
    val timeLabel: String,
    val broadcaster: String,
    val isLive: Boolean,
    val updatedAtEpochSec: Long,
) {
    fun toJson(): String = JSONObject()
        .put("gameId", gameId ?: JSONObject.NULL)
        .put("title", title)
        .put("league", league)
        .put("timeLabel", timeLabel)
        .put("broadcaster", broadcaster)
        .put("isLive", isLive)
        .put("updatedAt", updatedAtEpochSec)
        .toString()

    companion object {
        private const val PREFS = "stubs_widget_snapshot"
        private const val KEY = "snapshot_json"

        fun from(games: List<Game>, brand: BrandConfig, now: Instant = Instant.now()): WidgetSnapshot {
            val active = games.filter { !it.hasEnded(now) }
                .sortedWith(
                    compareByDescending<Game> { it.isLive(now) }
                        .thenByDescending { it.mine }
                        .thenBy { it.kickoff ?: Instant.MAX }
                )
                .firstOrNull()
            if (active == null) {
                return WidgetSnapshot(
                    gameId = null,
                    title = brand.phoneWord("widget_empty"),
                    league = brand.splashName.uppercase(),
                    timeLabel = "",
                    broadcaster = "",
                    isLive = false,
                    updatedAtEpochSec = now.epochSecond,
                )
            }
            val (l1, l2) = active.displayMatchup(brand)
            val title = if (l2 != null) "$l1 ${active.matchupSeparator(brand)} $l2" else l1
            val live = active.isLive(now)
            val timeLabel = when {
                live -> brand.stubWord("live")
                active.kickoff != null -> "${BerlinTime.homeDayLabel(BerlinTime.tvDay(active.kickoff), now)} · ${BerlinTime.clock(active.kickoff)}"
                else -> "TBD"
            }
            return WidgetSnapshot(
                gameId = active.tvgId,
                title = title,
                league = (active.competitionShort ?: active.competition.orEmpty()).uppercase(),
                timeLabel = timeLabel,
                broadcaster = active.broadcaster ?: active.channel.name,
                isLive = live,
                updatedAtEpochSec = now.epochSecond,
            )
        }

        fun save(context: Context, snapshot: WidgetSnapshot) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, snapshot.toJson())
                .apply()
        }

        fun load(context: Context): WidgetSnapshot? {
            val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null) ?: return null
            val o = runCatching { JSONObject(raw) }.getOrNull() ?: return null
            return WidgetSnapshot(
                gameId = o.optString("gameId").takeIf { it.isNotBlank() && it != "null" },
                title = o.optString("title"),
                league = o.optString("league"),
                timeLabel = o.optString("timeLabel"),
                broadcaster = o.optString("broadcaster"),
                isLive = o.optBoolean("isLive", false),
                updatedAtEpochSec = o.optLong("updatedAt", 0L),
            )
        }
    }
}
