package com.hannes.stubs.phone.core

/**
 * On now (RULEBOOK 7i & 7j): 1:1 port of iOS `OnNow.swift` / TV `OnNow.kt`.
 * Tested directly against the shared cross-app fixture `src/test/resources/on_now.json`.
 */
data class OnSport(
    val sport: String,
    val name: String,
    val best: OnCard,
    val now: List<OnCard>,
    val channels: List<OnCard>,
    val videos: List<OnCard>,
) {
    val id: String get() = "sport:$sport"
    val more: Boolean get() = now.size + channels.size + videos.size > 1

    companion object {
        const val ANY = "any"
    }
}

private val together = mapOf("f1" to "motorsport", "snooker" to "darts")

fun onTitleLines(title: String): Pair<String, String> {
    val v = title.split(" v ")
    if (v.size == 2) return v[0].trim() to "v ${v[1].trim()}"
    val parts = title.split(" - ")
    if (parts.size == 2) return parts[0].trim() to parts[1].trim()
    return onLines(title)
}

private val sportCovers = mapOf(
    "nfl" to "comp:nfl",
    "f1" to "comp:f1",
    "motorsport" to "race",
    "darts" to "darts",
    "nba" to "court",
    "nhl" to "ice",
    "tennis" to "clay",
    "golf" to "green",
    "cycling" to "climb",
    "snow" to "snow",
    "surfing" to "surf",
    "adventure" to "wild",
)

private val leagueCovers = mapOf(
    "premier league" to "premier-league",
    "champions league" to "champions-league",
    "la liga" to "laliga",
    "laliga" to "laliga",
    "serie a" to "serie-a",
    "ligue 1" to "ligue-1",
    "eredivisie" to "eredivisie",
    "bundesliga" to "bundesliga",
)

fun onCover(c: OnChannel, s: OnShow): String {
    if (s.sport == c.sport && c.cover != "plain") return c.cover
    sportCovers[s.sport]?.let { return it }
    if (s.sport == "soccer") {
        leagueCovers[s.title.lowercase()]?.let { return "comp:$it" }
    }
    return "plain"
}

fun onSports(cards: List<OnCard>, interests: List<OnInterest>, words: AlwaysWords): List<OnSport> {
    fun idOf(sport: String): String =
        if (sport == OnSport.ANY) sport
        else interests.firstOrNull { sport in it.sports }?.id ?: together[sport] ?: sport

    val order = interests.filter { it.state != OnInterest.State.OFF }.map { it.id }.toMutableList()
    val by = mutableMapOf<String, MutableList<OnCard>>()
    val offSports = interests.filter { it.state == OnInterest.State.OFF }.flatMap { it.sports }.toSet()

    for (c in cards) {
        if (c.sport in offSports) continue
        val id = idOf(c.sport)
        if (!words.has("in_$id")) continue
        if (id !in order) order.add(id)
        by.getOrPut(id) { mutableListOf() }.add(c)
    }

    val sports = order.mapNotNull { id ->
        val all = by[id]
        if (all.isNullOrEmpty()) return@mapNotNull null
        val on = all.filter { it.on }
        val now = on.filter { it.lead } +
            on.filter { !it.lead && it.live } +
            on.filter { !it.lead && !it.live }
        val tv = all.filter { !it.on && it.tv }
        val videos = all.filter { !it.on && !it.tv }
        val best = all.firstOrNull { it.lead && it.live }
            ?: now.firstOrNull { it.live }
            ?: all.firstOrNull { it.lead }
            ?: now.firstOrNull()
            ?: videos.firstOrNull()
            ?: tv[0]
        OnSport(
            sport = id,
            name = words.say(if (words.has("short_$id")) "short_$id" else "in_$id"),
            best = best,
            now = now,
            channels = tv.filter { it.lead } + tv.filter { !it.lead },
            videos = videos,
        )
    }

    fun rank(s: OnSport): Int = when {
        s.best.lead -> if (s.best.live) 0 else 1
        interests.firstOrNull { it.id == s.sport }?.state == OnInterest.State.FAV -> if (s.best.on) 2 else 3
        s.sport == OnSport.ANY -> 4
        else -> if (s.best.on) 5 else 6
    }

    return sports.withIndex()
        .sortedWith(compareBy({ rank(it.value) }, { it.index }))
        .map { it.value }
}

fun onOne(sports: List<OnSport>): OnSport? =
    sports.firstOrNull { it.best.on } ?: sports.firstOrNull()

fun onState(c: OnCard, words: AlwaysWords): String? = when {
    c.live -> words.say("live")
    c.on -> words.say("now_on")
    c.tv && !c.lead -> words.say("tv_chip")
    else -> null
}

fun onTop(s: OnSport, words: AlwaysWords): String =
    listOfNotNull(if (s.best.lead) words.say("event") else s.name, onState(s.best, words))
        .joinToString(" · ")

fun onUntil(c: OnCard, words: AlwaysWords): String? =
    c.until?.let { end ->
        listOfNotNull(
            if (c.live) words.say("live") else null,
            words.fill("until", "time", BerlinTime.clock(end)),
        ).joinToString(" · ")
    }
