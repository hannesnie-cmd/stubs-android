package com.hannes.stubs.phone.core

import java.time.Instant
import kotlin.math.ceil

/**
 * Buffering, reconnect, stats, and player UI text rules (port of iOS `PlaybackRules.swift`).
 */
object Cushion {
    const val TARGET_SECONDS = 30.0
    const val MIN_BUFFER_MS = 20_000
    const val MAX_BUFFER_MS = 45_000
    const val PLAYBACK_MS = 1_500
    const val REBUFFER_MS = 2_500
}

object Reconnect {
    const val SAME_STREAM_RETRIES = 2
    const val FEED_STARVING_SECONDS = 6.0
    const val SWITCH_AHEAD_SECONDS = 4.0
    const val FIRST_FRAME_TIMEOUT_MS = 8_000L
    const val STALL_TIMEOUT_MS = 10_000L

    fun retrySameDue(hasNext: Boolean, picture: Boolean, failed: Boolean, retries: Int): Boolean =
        picture && !failed && retries < if (hasNext) 1 else SAME_STREAM_RETRIES

    fun feedStarving(loading: Boolean, nowSec: Double, lastGrowthSec: Double): Boolean =
        loading && (nowSec - lastGrowthSec) >= FEED_STARVING_SECONDS

    fun switchAheadDue(starving: Boolean, aheadSeconds: Double, hasNext: Boolean): Boolean =
        starving && hasNext && aheadSeconds <= SWITCH_AHEAD_SECONDS

    fun aheadTarget(options: List<Channel>, copy: Int): Int? {
        if (copy + 1 >= options.size) return null
        return (copy + 1 until options.size).firstOrNull { i ->
            val o = options[i]
            !o.isPublic && o.handoff == null && o.alive != false && o.url.isNotEmpty()
        }
    }
}

data class PlaybackStats(
    val width: Int = 0,
    val height: Int = 0,
    val fps: Double? = null,
    val codec: String = "—",
    val refreshHz: Double? = null,
    val cushionSeconds: Double = 0.0,
    val capSeconds: Double = Cushion.TARGET_SECONDS,
    val rate: Float = 1f,
    val droppedFrames: Int = 0,
    val form: String = "hls",
    val reconnects: Int = 0,
)

object PlayerUIText {
    private fun num(v: Double): String {
        if (v == v.toInt().toDouble()) return v.toInt().toString()
        var s = String.format(java.util.Locale.US, "%.2f", v)
        while (s.endsWith("0")) s = s.dropLast(1)
        if (s.endsWith(".")) s = s.dropLast(1)
        return s
    }

    fun statsLine(s: PlaybackStats, brand: BrandConfig): String = listOfNotNull(
        if (s.width > 0 && s.height > 0) "${s.width}×${s.height}" else "—",
        s.fps?.let { brand.fill(brand.playerWord("stats_fps"), "n" to num(it)) } ?: brand.playerWord("stats_no_fps"),
        s.codec,
        s.refreshHz?.let { "${num(it)} Hz" },
        brand.fill(brand.playerWord("stats_cushion"), "now" to s.cushionSeconds.toInt(), "cap" to s.capSeconds.toInt()),
        "${num(s.rate.toDouble())}×",
        brand.fill(brand.playerWord("stats_dropped"), "n" to s.droppedFrames),
        s.form.uppercase(),
        if (s.reconnects > 0) brand.fill(brand.playerWord("stats_reconnects"), "n" to s.reconnects) else null,
    ).joinToString(" · ")

    fun preKickoffSpan(kickoff: Instant?, now: Instant, brand: BrandConfig): String? {
        if (kickoff == null || !kickoff.isAfter(now)) return null
        val mins = maxOf(1, ceil((kickoff.toEpochMilli() - now.toEpochMilli()) / 60_000.0).toInt())
        return when {
            mins == 1 -> brand.playerWord("ui_span_minute")
            mins < 60 -> brand.fill(brand.playerWord("ui_span_minutes"), "n" to mins)
            mins % 60 == 0 -> brand.fill(brand.playerWord("ui_span_hours_even"), "h" to (mins / 60))
            else -> brand.fill(brand.playerWord("ui_span_hours"), "h" to (mins / 60), "m" to (mins % 60))
        }
    }

    fun tabLabel(group: PickerGroup, brand: BrandConfig): String =
        "${(group.code ?: brand.playerWord("picker_other")).uppercase()} ${group.rows.size}"

    fun liveOthers(games: List<Game>, current: Game?, now: Instant, windowIds: Set<String>): List<Game> {
        val seen = mutableSetOf<String>()
        return games.filter { g ->
            g.tvgId != current?.tvgId &&
                g.tvgId !in windowIds &&
                g.isLive(now) &&
                g.watchUrl == null &&
                (g.unconfirmed || g.playable().isNotEmpty() || g.free.isNotEmpty()) &&
                seen.add(g.tvgId)
        }
    }
}
