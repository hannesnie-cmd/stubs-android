package com.hannes.stubs.phone.core

import org.json.JSONArray
import org.json.JSONObject
import java.time.Duration
import java.time.Instant
import kotlin.math.ceil

/**
 * Always on (RULEBOOK 7i & 7j): 1:1 port of iOS `AlwaysOn.swift` / TV `AlwaysOn.kt`.
 * Nothing here opens a stream or video — only a user tap does.
 */
data class OnVideo(
    val id: String,
    val words: String,
    val minutes: Int? = null,
    val name: String? = null,
)

data class OnSeason(
    val from: String,
    val to: String,
)

data class TimeSpan(val start: Instant, val end: Instant) {
    fun contains(now: Instant): Boolean = !now.isBefore(start) && now.isBefore(end)
}

data class OnEvent(
    val name: String,
    val until: String? = null,
    val row: Boolean = false,
    val why: String? = null,
    val times: List<TimeSpan> = emptyList(),
) {
    fun live(now: Instant): Boolean = times.any { it.contains(now) }
    fun next(now: Instant): Instant? = times.map { it.start }.filter { it.isAfter(now) }.minOrNull()
}

data class OnShow(
    val time: TimeSpan,
    val title: String,
    val sport: String,
    val live: Boolean = false,
)

data class OnChannel(
    val id: String,
    val kind: Kind,
    val app: Boolean = false,
    val cover: String = "",
    val season: OnSeason? = null,
    val videos: List<OnVideo> = emptyList(),
    val name: String = "",
    val why: String = "",
    val lang: String? = null,
    val sport: String = "any",
    val scores: Boolean = false,
    val copies: List<Channel> = emptyList(),
    val event: OnEvent? = null,
    val mixed: Boolean = false,
    val shows: List<OnShow> = emptyList(),
) {
    enum class Kind(val raw: String) {
        YOUTUBE("youtube"),
        CLUBS("clubs"),
        WEEK("week"),
        TV("tv"),
        ;

        companion object {
            fun from(raw: String?): Kind? = entries.firstOrNull { it.raw == raw }
        }
    }
}

data class OnClassic(
    val id: String,
    val words: String,
    val minutes: Int,
    val clubs: Set<String>,
)

data class OnInterest(
    val id: String,
    val sports: List<String>,
    val state: State,
    val chosen: Boolean,
) {
    enum class State(val raw: String) {
        FAV("fav"),
        SOME("some"),
        OFF("off"),
        ;

        companion object {
            fun from(raw: String?): State? = entries.firstOrNull { it.raw == raw }
        }
    }
}

data class LineUp(
    val channels: List<OnChannel>,
    val classics: List<OnClassic> = emptyList(),
    val interests: List<OnInterest> = emptyList(),
)

data class AlwaysWords(val byKey: Map<String, String> = BrandDefaults.alwaysOn) {
    fun has(key: String): Boolean = !byKey[key].isNullOrEmpty()
    fun say(key: String): String = byKey[key].orEmpty()
    fun fill(key: String, name: String, value: String): String = say(key).replace("{$name}", value)
    fun count(key: String, n: Int): String = if (n == 1 && has("${key}_one")) say("${key}_one") else fill(key, "n", n.toString())
}

data class OnItem(
    val videoId: String,
    val words: String,
    val minutes: Int? = null,
    val highlightId: String? = null,
) {
    val watchUrl: String get() = "https://www.youtube.com/watch?v=$videoId"
}

data class OnCard(
    val channel: String,
    val a: String,
    val b: String,
    val league: String,
    val by: String,
    val why: String,
    val meta: List<String>,
    val app: Boolean,
    val cover: String,
    val items: List<OnItem>,
    val fits: Boolean,
    val copies: List<Channel> = emptyList(),
    val station: String = "",
    val lead: Boolean = false,
    val sport: String = "any",
    val live: Boolean = false,
    val until: Instant? = null,
) {
    val on: Boolean get() = until != null
    val name: String get() = if (b.isEmpty()) a else "$a $b"
    val tv: Boolean get() = copies.isNotEmpty()
    val id: String get() = PREFIX + channel
    val title: String get() = if (station.isNotEmpty()) station else name

    companion object {
        const val PREFIX = "on:"
    }
}

fun alwaysUrl(playlistUrl: String): String = playlistBase(playlistUrl) + "always.json"

private fun validVideoId(raw: String?): String? {
    if (raw == null || raw.length != 11) return null
    return if (raw.all { it in '0'..'9' || it in 'A'..'Z' || it in 'a'..'z' || it == '-' || it == '_' }) raw else null
}

private fun onDayAndTime(t: Instant, now: Instant): String {
    val days = java.time.temporal.ChronoUnit.DAYS.between(BerlinTime.localDay(now), BerlinTime.localDay(t)).toInt()
    val day = when (days) {
        0 -> "Today"
        1 -> "Tomorrow"
        else -> BerlinTime.shortWeekday(BerlinTime.localDay(t))
            .lowercase()
            .replaceFirstChar { it.uppercase() }
    }
    return "$day ${BerlinTime.clock(t)}"
}

private fun parseWorkerCopy(o: JSONObject?, base: String): Channel? {
    if (o == null) return null
    val rawPlay = o.optString("play").trim().takeIf { it.isNotEmpty() } ?: return null
    val play = resolveAgainst(rawPlay, base)
    if (!play.startsWith("${base}s/") || play.any { it.isWhitespace() }) return null
    val lang = o.optString("lang").trim().takeIf { Regex("^[a-z]{2,3}$").matches(it) }
    val quality = o.optString("quality").trim().lowercase().takeIf { it.isNotEmpty() }
    return Channel(name = o.optString("name").trim(), url = play, lang = lang, quality = quality)
}

private fun parseSpans(arr: JSONArray?): List<TimeSpan> {
    if (arr == null) return emptyList()
    val out = mutableListOf<TimeSpan>()
    for (i in 0 until arr.length()) {
        val pair = arr.optJSONArray(i) ?: continue
        if (pair.length() < 2) continue
        val s = BerlinTime.parseIsoInstant(pair.optString(0)) ?: continue
        val e = BerlinTime.parseIsoInstant(pair.optString(1)) ?: continue
        if (e.isAfter(s)) out.add(TimeSpan(s, e))
    }
    return out
}

private fun parseShows(arr: JSONArray?): List<OnShow> {
    if (arr == null) return emptyList()
    val out = mutableListOf<OnShow>()
    for (i in 0 until arr.length()) {
        val s = arr.optJSONArray(i) ?: continue
        if (s.length() < 4) continue
        val start = BerlinTime.parseIsoInstant(s.optString(0)) ?: continue
        val end = BerlinTime.parseIsoInstant(s.optString(1)) ?: continue
        if (!end.isAfter(start)) continue
        val title = s.optString(2).trim().takeIf { it.isNotEmpty() } ?: continue
        val sport = s.optString(3).trim().takeIf { it.isNotEmpty() } ?: continue
        val live = s.length() > 4 && s.optInt(4, 0) == 1
        out.add(OnShow(TimeSpan(start, end), title, sport, live))
    }
    return out
}

fun parseLineUp(json: String, base: String = ""): LineUp {
    val root = JSONObject(json)
    val channelsArr = root.optJSONArray("channels") ?: throw IllegalArgumentException("no channels")
    val moreArr = root.optJSONArray("more")
    val combined = buildList {
        for (i in 0 until channelsArr.length()) channelsArr.optJSONObject(i)?.let(::add)
        if (moreArr != null) {
            for (i in 0 until moreArr.length()) moreArr.optJSONObject(i)?.let(::add)
        }
    }

    val seen = mutableSetOf<String>()
    val cleanBase = if (base.isBlank()) "" else playlistBase(base)
    val channels = combined.mapNotNull { c ->
        val id = c.optString("id").trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val kind = OnChannel.Kind.from(c.optString("kind").trim()) ?: return@mapNotNull null
        val season = c.optJSONObject("season")?.let {
            OnSeason(it.optString("from").trim(), it.optString("to").trim())
        }
        if (kind == OnChannel.Kind.TV) {
            val copies = if (cleanBase.isEmpty() || c.optString("play") != "player") emptyList()
            else {
                val ca = c.optJSONArray("copies")
                buildList {
                    if (ca != null) {
                        for (j in 0 until ca.length()) {
                            parseWorkerCopy(ca.optJSONObject(j), cleanBase)?.let(::add)
                            if (size == 8) break
                        }
                    }
                }
            }
            val name = c.optString("name").trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            if (copies.isEmpty() || !seen.add(id)) return@mapNotNull null
            val event = c.optJSONObject("event")?.let { e ->
                val eName = e.optString("name").trim().takeIf { it.isNotEmpty() } ?: return@let null
                OnEvent(
                    name = eName,
                    until = e.optString("until").trim().takeIf { it.isNotEmpty() },
                    row = e.optBoolean("row", false),
                    why = e.optString("why").trim().takeIf { it.isNotEmpty() },
                    times = parseSpans(e.optJSONArray("times")),
                )
            }
            OnChannel(
                id = id,
                kind = kind,
                app = false,
                cover = c.optString("cover").trim(),
                season = season,
                name = name,
                why = c.optString("why").trim(),
                lang = c.optString("lang").trim().takeIf { it.isNotEmpty() },
                sport = c.optString("sport").trim().takeIf { it.isNotEmpty() } ?: "any",
                scores = c.optBoolean("scores", false),
                copies = copies,
                event = event,
                mixed = c.optBoolean("mixed", false),
                shows = parseShows(c.optJSONArray("shows")),
            )
        } else {
            val play = c.optString("play").trim()
            if ((play != "embed" && play != "app") || !seen.add(id)) return@mapNotNull null
            val vids = mutableListOf<OnVideo>()
            val vidIds = mutableSetOf<String>()
            val va = c.optJSONArray("videos")
            if (va != null) {
                for (j in 0 until va.length()) {
                    val v = va.optJSONObject(j) ?: continue
                    val vid = validVideoId(v.optString("id").trim()) ?: continue
                    if (!vidIds.add(vid)) continue
                    val mins = v.optInt("minutes", 0).takeIf { it > 0 }
                    val vName = v.optString("name").trim().takeIf { it.isNotEmpty() }
                    vids.add(OnVideo(vid, v.optString("words").trim(), mins, vName))
                }
            }
            OnChannel(
                id = id,
                kind = kind,
                app = play == "app",
                cover = c.optString("cover").trim(),
                season = season,
                videos = vids,
                sport = c.optString("sport").trim().takeIf { it.isNotEmpty() } ?: "any",
            )
        }
    }

    val classics = buildList {
        val ca = root.optJSONArray("classics") ?: return@buildList
        for (i in 0 until ca.length()) {
            val c = ca.optJSONObject(i) ?: continue
            val vid = validVideoId(c.optString("id").trim()) ?: continue
            val mins = c.optInt("minutes", 0).takeIf { it > 0 } ?: continue
            val clubsArr = c.optJSONArray("clubs") ?: continue
            val clubs = (0 until clubsArr.length()).mapNotNull { clubsArr.optString(it).trim().takeIf { s -> s.isNotEmpty() } }.toSet()
            add(OnClassic(vid, c.optString("words").trim(), mins, clubs))
        }
    }

    val interests = buildList {
        val ia = root.optJSONArray("interests") ?: return@buildList
        val known = mutableSetOf<String>()
        for (i in 0 until ia.length()) {
            val item = ia.optJSONObject(i) ?: continue
            val id = item.optString("id").trim().takeIf { it.isNotEmpty() } ?: continue
            val st = OnInterest.State.from(item.optString("state").trim()) ?: continue
            val sa = item.optJSONArray("sports") ?: continue
            if (!known.add(id)) continue
            val sports = (0 until sa.length()).mapNotNull { sa.optString(it).trim().takeIf { s -> s.isNotEmpty() } }
            add(OnInterest(id, sports, st, item.optBoolean("chosen", false)))
        }
    }

    return LineUp(channels = channels, classics = classics, interests = interests)
}

fun inSeason(s: OnSeason?, on: Instant): Boolean {
    if (s == null || s.from.isEmpty() || s.to.isEmpty()) return true
    val d = BerlinTime.localDay(on)
    val today = String.format("%02d-%02d", d.monthValue, d.dayOfMonth)
    return if (s.from <= s.to) today in s.from..s.to else today >= s.from || today <= s.to
}

fun onTime(minutes: Int): String = when {
    minutes < 60 -> "$minutes min"
    minutes % 60 == 0 -> "${minutes / 60} h"
    else -> "${minutes / 60} h ${minutes % 60} min"
}

fun onCountdown(from: Instant, to: Instant): String {
    val m = maxOf(1, ceil((to.toEpochMilli() - from.toEpochMilli()) / 60_000.0).toInt())
    return when {
        m < 60 -> "$m MIN"
        m % 60 == 0 -> "${m / 60} H"
        else -> "${m / 60} H ${m % 60}"
    }
}

fun fitting(items: List<OnItem>, minutes: Int): List<OnItem> {
    if (minutes !in 15..240) return emptyList()
    val best = arrayOfNulls<List<Int>>(minutes + 1)
    best[0] = emptyList()
    items.forEachIndexed { i, v ->
        val m = v.minutes ?: return@forEachIndexed
        if (m <= 0 || m > minutes) return@forEachIndexed
        for (t in minutes downTo m) {
            if (best[t] == null) {
                val before = best[t - m]
                if (before != null) best[t] = before + i
            }
        }
    }
    val foundT = (minutes downTo 1).firstOrNull { best[it] != null } ?: return emptyList()
    val found = best[foundT] ?: return emptyList()
    return if (minutes - foundT <= maxOf(15, minutes / 5)) found.map { items[it] } else emptyList()
}

private fun normSportKey(sport: String?): String {
    val s = sport?.lowercase()?.trim().orEmpty()
    return if (s.isEmpty() || s == "football") "soccer" else s
}

private fun matchupVersus(home: Team?, away: Team?, title: String, sport: String?, brand: BrandConfig): String {
    val h = home?.name ?: return title
    val a = away?.name ?: return title
    return if (sport?.lowercase() in brand.awayFirstSports) {
        "${brand.short(a)} ${brand.matchupAt} ${brand.short(h)}"
    } else {
        "${brand.short(h)} ${brand.matchupVersus} ${brand.short(a)}"
    }
}

fun onGame(g: Game, brand: BrandConfig): String = matchupVersus(g.home, g.away, g.title, g.sport, brand)

fun onNext(games: List<Game>, now: Instant): Game? =
    games.filter { it.kickoff?.isAfter(now) == true }.minByOrNull { it.kickoff ?: Instant.MAX }

fun onKickedOff(games: List<Game>, since: Instant, now: Instant, asked: Set<String> = emptySet()): Game? {
    val started = games.filter { g ->
        val k = g.kickoff ?: return@filter false
        g.tvgId !in asked && k.isAfter(since) && !k.isAfter(now) && !g.hasEnded(now)
    }
    return started.firstOrNull { it.mine } ?: started.firstOrNull()
}

fun onTvOrder(
    channels: List<OnChannel>,
    games: List<Game>,
    watched: List<String>,
    lang: String?,
    interests: List<OnInterest> = emptyList(),
): List<OnChannel> {
    val mine = if (interests.isEmpty()) games.map { normSportKey(it.sport) }.toSet()
    else interests.filter { it.state == OnInterest.State.FAV }.flatMap { it.sports }.toSet()
    return channels.withIndex()
        .sortedWith(
            compareBy(
                { val i = watched.indexOf(it.value.id); if (i >= 0) i else Int.MAX_VALUE },
                { if (it.value.sport in mine) 0 else if (it.value.sport == "any") 1 else 2 },
                { if (lang == null || it.value.lang == lang) 0 else 1 },
                { it.index },
            )
        )
        .map { it.value }
}

fun onWatched(before: List<String>, id: String): List<String> =
    (listOf(id) + before.filter { it != id }).take(3)

fun onLines(name: String): Pair<String, String> {
    val clean = name.trim()
    val w = clean.split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (clean.length <= 7 || w.size <= 1) return clean to ""
    fun longest(i: Int): Int = maxOf(w.subList(0, i).joinToString(" ").length, w.subList(i, w.size).joinToString(" ").length)
    val cut = (1 until w.size).minByOrNull { longest(it) } ?: 1
    return w.subList(0, cut).joinToString(" ") to w.subList(cut, w.size).joinToString(" ")
}

fun onGameOf(c: OnCard): Game? {
    val first = c.copies.firstOrNull() ?: return null
    return Game(tvgId = c.id, title = c.title, channel = first, competition = c.league, copies = c.copies)
}

fun isAllDay(g: Game): Boolean = g.tvgId.startsWith(OnCard.PREFIX)

fun onCards(
    lineUp: LineUp?,
    words: AlwaysWords,
    games: List<Game>,
    highlights: List<Highlight>,
    watchedHighlights: Set<String>,
    brand: BrandConfig,
    now: Instant,
    tvWatched: List<String> = emptyList(),
    lang: String? = null,
): List<OnCard> {
    if (lineUp == null) return emptyList()
    val next = onNext(games, now)
    val aheadSeconds = next?.kickoff?.let { Duration.between(now, it).seconds }

    fun card(
        id: String,
        items: List<OnItem>,
        app: Boolean,
        cover: String,
        why: String? = null,
        league: String? = null,
    ): OnCard {
        val fit = if (app || aheadSeconds == null) emptyList()
        else fitting(items, minOf((aheadSeconds / 60).toInt(), 10_000))
        val shown = fit.ifEmpty { items }
        val lengths = shown.mapNotNull { it.minutes }
        val long = if (lengths.size == shown.size) {
            words.fill("about", "time", onTime(lengths.sum()))
        } else {
            words.count(if (id == "week") "count_games" else "count", items.size)
        }
        val firstIds = fit.map { it.videoId }.toSet()
        return OnCard(
            channel = id,
            a = words.say("${id}_a"),
            b = words.say("${id}_b"),
            league = league ?: words.say("${id}_league"),
            by = words.say("${id}_by"),
            why = why ?: words.say("${id}_why"),
            meta = if (fit.isEmpty()) listOf(long) else listOf(long, words.say("fits")),
            app = app,
            cover = cover,
            items = fit + items.filter { it.videoId !in firstIds },
            fits = fit.isNotEmpty(),
            sport = lineUp.channels.firstOrNull { it.id == id }?.sport ?: "any",
        )
    }

    val off = lineUp.interests.filter { it.state == OnInterest.State.OFF }.flatMap { it.sports }.toSet()

    fun tvCard(c: OnChannel): OnCard? {
        if (c.event == null) {
            val show = c.shows.firstOrNull { it.time.contains(now) && it.sport !in off }
            if (show != null) {
                val (a, b) = onTitleLines(show.title)
                return OnCard(
                    channel = c.id,
                    a = a,
                    b = b,
                    league = c.name,
                    by = words.say("tv_by"),
                    why = c.why,
                    meta = listOf(words.fill("until", "time", BerlinTime.clock(show.time.end)), c.name),
                    app = false,
                    cover = onCover(c, show),
                    items = emptyList(),
                    fits = false,
                    copies = c.copies,
                    station = c.name,
                    sport = show.sport,
                    live = show.live,
                    until = show.time.end,
                )
            }
            if (c.mixed || c.sport in off) return null
        }
        val (a, b) = onLines(c.event?.name ?: c.name)
        val facts = listOfNotNull(
            c.lang?.let { brand.languageName(it) },
            if (c.scores) words.say("tv_scores") else null,
        ).filter { it.isNotEmpty() }.joinToString(" · ")
        val first = if (c.event != null) {
            val e = c.event
            val nextStart = e.next(now)
            when {
                e.live(now) -> words.say("tv_live")
                nextStart != null -> words.fill("tv_next", "time", onDayAndTime(nextStart, now))
                else -> e.until?.let { words.fill("tv_until", "day", it) }.orEmpty()
            }
        } else {
            words.say("tv_meta")
        }
        return OnCard(
            channel = c.id,
            a = a,
            b = b,
            league = if (c.event == null) words.say("tv_league") else c.name,
            by = words.say("tv_by"),
            why = if (c.event == null) c.why else c.event.why ?: words.fill("tv_event_why", "name", c.name),
            meta = listOf(first, facts).filter { it.isNotEmpty() },
            app = false,
            cover = c.cover,
            items = emptyList(),
            fits = false,
            copies = c.copies,
            station = if (c.event == null) "" else c.name,
            lead = c.event?.row == true,
            sport = c.sport,
            live = c.event?.live(now) == true,
            until = c.event?.times?.firstOrNull { it.contains(now) }?.end,
        )
    }

    val out = mutableListOf<OnCard>()
    // Big events lead
    lineUp.channels.filter { it.event?.row == true && inSeason(it.season, now) }.mapNotNull(::tvCard).forEach(out::add)

    // Classic match warm-up before next game within 48h
    if (next != null && aheadSeconds != null && aheadSeconds <= 48 * 3600L) {
        val keys = listOfNotNull(next.home?.id, next.away?.id).map { "${normSportKey(next.sport)}:$it" }
        val old = lineUp.classics.withIndex()
            .map { Triple(it.index, it.value, keys.count { k -> k in it.value.clubs }) }
            .filter { it.third > 0 && words.has("v_${it.second.words}") }
            .sortedWith(compareByDescending<Triple<Int, OnClassic, Int>> { it.third }.thenBy { it.first })
            .map { OnItem(it.second.id, words.say("v_${it.second.words}"), it.second.minutes) }
        if (old.isNotEmpty()) {
            out.add(card("classic", old, app = false, cover = "next", why = words.fill("classic_why", "name", onGame(next, brand))))
        }
    }

    // YouTube / Clubs / Week highlight channels
    for (c in lineUp.channels) {
        if (c.kind == OnChannel.Kind.TV || !words.has("${c.id}_a") || !inSeason(c.season, now)) continue
        val items = when (c.kind) {
            OnChannel.Kind.TV -> continue
            OnChannel.Kind.WEEK -> {
                val cutoff = now.minusSeconds(8 * 86_400L)
                val fresh = highlights.filter { it.ready && it.kickoff.isAfter(cutoff) }
                orderHighlights(fresh, watchedHighlights).mapNotNull { h ->
                    h.video?.let { v ->
                        OnItem(
                            videoId = v.id,
                            words = matchupVersus(h.home, h.away, h.title, h.sport, brand),
                            minutes = null,
                            highlightId = h.id,
                        )
                    }
                }
            }
            OnChannel.Kind.YOUTUBE, OnChannel.Kind.CLUBS -> c.videos.mapNotNull { v ->
                when {
                    v.words == "new" -> OnItem(v.id, words.fill("v_new", "name", v.name ?: words.say("${c.id}_by")), v.minutes)
                    words.has("v_${v.words}") -> OnItem(v.id, words.say("v_${v.words}"), v.minutes)
                    else -> null
                }
            }
        }
        if (items.isEmpty()) continue
        val clubs = if (c.kind == OnChannel.Kind.CLUBS) c.videos.mapNotNull { it.name }.distinct() else emptyList()
        val leagueLabel = if (clubs.isEmpty()) null else clubs.take(4).joinToString(", ") { brand.short(it) }
        out.add(card(c.id, items, app = c.app, cover = c.cover, league = leagueLabel))
    }

    // 24/7 channels in user-preferred order
    val tv = lineUp.channels.filter { it.kind == OnChannel.Kind.TV && it.event?.row != true && inSeason(it.season, now) }
    for (c in onTvOrder(tv, games, tvWatched, lang, lineUp.interests)) {
        tvCard(c)?.let(out::add)
    }
    return out
}

class OnQueue(val items: List<OnItem>) {
    var at: Int = 0
        private set
    var playing: Boolean = false
        private set
    val refused: MutableSet<Int> = mutableSetOf()

    val dead: Boolean get() = refused.size >= items.size
    val current: OnItem? get() = items.getOrNull(at)

    private fun after(): Int? {
        if (items.isEmpty()) return null
        return (1..items.size).map { (at + it) % items.size }.firstOrNull { it !in refused }
    }

    fun played() { playing = true }

    fun skip(): Boolean {
        playing = false
        val next = after() ?: return false
        at = next
        return true
    }

    fun ended(): Boolean = playing && skip()

    fun refuse(): Boolean {
        refused.add(at)
        return skip()
    }

    fun goTo(i: Int) {
        if (i !in items.indices) return
        refused.remove(i)
        playing = false
        at = i
    }
}

sealed interface YouTubeEvent {
    data object Ready : YouTubeEvent
    data object Playing : YouTubeEvent
    data object Paused : YouTubeEvent
    data object Ended : YouTubeEvent
    data object Refused : YouTubeEvent
    data object Broken : YouTubeEvent

    companion object {
        fun parse(kind: String, value: String): YouTubeEvent? = when (kind to value) {
            "state" to "0" -> Ended
            "state" to "1" -> Playing
            "state" to "2" -> Paused
            else -> when (kind) {
                "ready" -> Ready
                "error" -> Refused
                "broken" -> Broken
                else -> null
            }
        }
    }
}

object YouTubePage {
    fun origin(packageName: String): String = "https://${packageName.lowercase()}"

    private fun jsQuoted(s: String): String = JSONObject.quote(s).replace("<", "\\u003c")

    fun put(id: String): String = "put(${jsQuoted(id)})"
    fun hold(on: Boolean): String = "hold($on)"

    fun html(first: String, origin: String): String = """
        <!DOCTYPE html><html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">
        <meta name="referrer" content="strict-origin-when-cross-origin">
        <style>html,body,#p{margin:0;width:100%;height:100%;background:#000;overflow:hidden;border:0}</style></head><body><div id="p"></div><script>
        var p=null;
        function say(k,v){try{if(window.StubsYT)window.StubsYT.post(k,String(v==null?"":v))}catch(e){}}
        function onYouTubeIframeAPIReady(){p=new YT.Player("p",{width:"100%",height:"100%",videoId:${jsQuoted(first)},
        playerVars:{autoplay:1,controls:1,fs:0,rel:0,playsinline:1,iv_load_policy:3,origin:${jsQuoted(origin)}},
        events:{onReady:function(){say("ready","");p.playVideo()},onStateChange:function(e){say("state",e.data)},onError:function(e){say("error",e.data)}}})}
        function put(id){if(p&&p.loadVideoById)p.loadVideoById(id)}
        function hold(on){if(p&&p.pauseVideo){if(on)p.pauseVideo();else p.playVideo()}}
        </script><script src="https://www.youtube.com/iframe_api" onerror="say('broken','')"></script></body></html>
    """.trimIndent()
}
