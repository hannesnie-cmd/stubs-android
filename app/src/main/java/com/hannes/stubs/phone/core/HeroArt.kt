package com.hannes.stubs.phone.core

import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate

/**
 * Full hero art resolution (port of iOS `HeroArt.swift`):
 *   Tier 1  fresh, left-facing player cutout from `heroes.json` (excluding ruled-out players when briefing loaded)
 *   Club bg club's own `<club>-crest-bg.webp` (mine first, then home, then away)
 *   Tier 2  competition `<key>-bg-portrait.webp` / `<key>-bg.webp` + white league logo, else sport backdrop
 *   None    black hero with grain
 */
data class HeroEntry(
    val id: String,
    val club: String,
    val file: String,
    val railFile: String? = null,
    val facing: String = "L",
    val eyeY: Double = 0.28,
    val kitSeason: String? = null,
    val crestBg: String? = null,
    val sport: String? = null,
) {
    fun playsFor(club: String, sport: String?): Boolean =
        this.club == club && (sport.isNullOrBlank() || this.sport == null || this.sport.equals(sport, ignoreCase = true))
}

sealed interface HeroArtPick {
    val artKey: String

    data object None : HeroArtPick {
        override val artKey: String = "none"
    }

    data class Cutout(
        val url: String,
        val crestBg: String?,
        val eyeY: Double,
        val logo: String?,
    ) : HeroArtPick {
        override val artKey: String get() = "cutout:$url|${crestBg.orEmpty()}|${logo.orEmpty()}"
    }

    data class Competition(
        val bg: String?,
        val logo: String?,
    ) : HeroArtPick {
        override val artKey: String get() = "comp:${bg.orEmpty()}|${logo.orEmpty()}"
    }
}

data class HeroArtIndex(
    val origin: String,
    val files: Map<String, String>,
    val heroes: List<HeroEntry> = emptyList(),
    val clubBackgrounds: Map<String, String> = emptyMap(),
    val sportBackgrounds: Map<String, String> = emptyMap(),
    val myClubs: Set<String> = emptySet(),
) {
    fun has(name: String): Boolean = files.containsKey(name)

    fun portrait(name: String): String {
        if (!name.endsWith(".webp")) return name
        val p = name.removeSuffix(".webp") + "-portrait.webp"
        return if (has(p)) p else name
    }

    fun url(name: String): String {
        val v = files[name].orEmpty()
        return if (origin.startsWith("file:///")) "$origin/$name" else "$origin/hero-art/$name?v=$v"
    }

    fun clubBackground(club: String, sport: String? = null): String? {
        val bySport = !sport.isNullOrBlank() && sportBackgrounds.isNotEmpty()
        val listed = if (bySport) sportBackgrounds["${sport!!.lowercase()}:$club"] else clubBackgrounds[club]
        if (listed != null && has(listed)) return listed
        return heroes.firstOrNull { it.playsFor(club, sport) && it.crestBg != null && has(it.crestBg) }?.crestBg
    }

    fun clubBackground(clubs: List<String>, sport: String? = null): String? {
        val mine = clubs.filter { it in myClubs }
        val order = (if (mine.size == 1) mine else emptyList()) + clubs
        return order.firstNotNullOfOrNull { clubBackground(it, sport) }
    }

    fun logo(competitionKey: String?): String? {
        if (competitionKey.isNullOrBlank()) return null
        return listOf("$competitionKey-logo.png", "$competitionKey-logo.svg").firstOrNull(::has)?.let(::url)
    }

    fun leagueLogo(slug: String?): String? {
        if (slug.isNullOrBlank()) return null
        return competitionLogoKeys(slug).firstNotNullOfOrNull(::logo)
    }

    fun broadcasterLogo(channelName: String?): String? {
        if (channelName.isNullOrBlank()) return null
        val canonical = canonicalBroadcaster(channelName) ?: channelName
        val slug = broadcasterLogoName(canonical)
        return if (has(slug)) url(slug) else null
    }

    fun competitionBackdrop(key: String?, preferPortrait: Boolean = true): Pair<String, Boolean>? {
        if (key.isNullOrBlank()) return null
        if (preferPortrait) {
            val p = "$key-bg-portrait.webp"
            if (has(p)) return url(p) to true
        }
        val w = "$key-bg.webp"
        if (has(w)) return url(w) to false
        return null
    }

    fun backdropFor(competitionKey: String?, sport: String? = null, preferPortrait: Boolean = true): String? {
        val keys = competitionKey?.let(::competitionLogoKeys).orEmpty()
        for (k in keys) {
            competitionBackdrop(k, preferPortrait)?.let { return it.first }
        }
        if (!sport.isNullOrBlank()) {
            return backdropForSport(sport.lowercase(), preferPortrait)
        }
        return null
    }

    fun backdropForSport(sport: String, preferPortrait: Boolean = true): String? {
        val prefixes = when (sport) {
            "soccer", "football" -> listOf(
                "champions-league", "premier-league", "bundesliga", "laliga", "eredivisie",
                "dfb-pokal", "2-bundesliga", "ligue-1", "fa-cup", "carabao-cup", "copa-del-rey",
                "ucl", "epl", "bl1", "ere", "sa",
            )
            "nfl" -> listOf("nfl")
            "f1" -> listOf("f1")
            "cfb" -> listOf("cfb", "ncaaf")
            "mlb" -> listOf("mlb")
            "ufc" -> listOf("ufc")
            else -> listOf(sport)
        }
        if (preferPortrait) {
            for (p in prefixes) {
                val portrait = "$p-bg-portrait.webp"
                if (has(portrait)) return url(portrait)
            }
        }
        for (p in prefixes) {
            val wide = "$p-bg.webp"
            if (has(wide)) return url(wide)
        }
        return null
    }
}

fun broadcasterLogoName(name: String): String {
    val slug = name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
    return "bc-$slug.png"
}

fun canonicalBroadcaster(channelName: String): String? {
    val trimmed = channelName.trim()
    if (trimmed.isEmpty()) return null
    val rules = listOf(
        Regex("(?i)^\\W*DAZN") to "DAZN",
        Regex("(?i)^\\W*Sky") to "Sky",
        Regex("(?i)^\\W*(Amazon|Prime)") to "Prime Video",
        Regex("(?i)^\\W*ESPN") to "ESPN",
        Regex("(?i)^\\W*(TNT|BT)\\s?Sport") to "TNT Sports",
        Regex("(?i)^\\W*Ziggo") to "Ziggo Sport",
        Regex("(?i)^\\W*Viaplay") to "Viaplay",
        Regex("(?i)^\\W*RTL") to "RTL",
        Regex("(?i)^\\W*(ARD|Das Erste)") to "ARD",
        Regex("(?i)^\\W*ZDF") to "ZDF",
        Regex("(?i)^\\W*SAT\\.?1") to "SAT.1",
        Regex("(?i)^\\W*FOX\\b") to "FOX",
        Regex("(?i)^\\W*CBS\\b") to "CBS",
        Regex("(?i)^\\W*NBC\\b") to "NBC",
        Regex("(?i)^\\W*ABC\\b") to "ABC",
        Regex("(?i)^\\W*Paramount") to "Paramount",
        Regex("(?i)^\\W*BBC\\b") to "BBC",
        Regex("(?i)^\\W*ITV\\b") to "ITV",
        Regex("(?i)^\\W*NOS\\b") to "NOS",
        Regex("(?i)^\\W*Canal") to "Canal",
        Regex("(?i)^\\W*Premier\\s+Sports") to "Premier Sports",
    )
    return rules.firstOrNull { it.first.containsMatchIn(trimmed) }?.second
}

fun parseHeroEntries(json: String): List<HeroEntry> {
    val root = runCatching { JSONObject(json) }.getOrNull() ?: return emptyList()
    val arr = root.optJSONArray("heroes") ?: return emptyList()
    return buildList {
        for (i in 0 until arr.length()) {
            val h = arr.optJSONObject(i) ?: continue
            val id = h.optString("id").trim().takeIf { it.isNotEmpty() } ?: continue
            val club = h.optString("club").trim().takeIf { it.isNotEmpty() } ?: continue
            val file = h.optString("file").trim().takeIf { it.isNotEmpty() } ?: continue
            val eyeY = if (h.has("eyeY")) h.optDouble("eyeY", 0.28).coerceIn(0.05, 0.6) else 0.28
            add(
                HeroEntry(
                    id = id,
                    club = club,
                    file = file,
                    railFile = h.optString("railFile").trim().takeIf { it.isNotEmpty() },
                    facing = h.optString("facing").trim().takeIf { it.isNotEmpty() } ?: "L",
                    eyeY = eyeY,
                    kitSeason = h.optString("kitSeason").trim().takeIf { it.isNotEmpty() },
                    crestBg = h.optString("crestBg").trim().takeIf { it.isNotEmpty() },
                    sport = h.optString("sport").trim().takeIf { it.isNotEmpty() },
                )
            )
        }
    }
}

fun parseHeroStringMap(json: String, field: String): Map<String, String> {
    val root = runCatching { JSONObject(json) }.getOrNull() ?: return emptyMap()
    val obj = root.optJSONObject(field) ?: return emptyMap()
    val out = mutableMapOf<String, String>()
    obj.keys().forEach { k ->
        obj.optString(k).trim().takeIf { it.isNotEmpty() }?.let { out[k] = it }
    }
    return out
}

fun kitStale(kitSeason: String?, today: LocalDate): Boolean {
    val start = kitSeason?.trim()?.take(4)?.toIntOrNull() ?: return false
    val current = if (today.monthValue >= 7) today.year else today.year - 1
    return start <= current - 2
}

fun heroLineups(briefing: Briefing?): Map<String, List<String>> {
    if (briefing == null) return emptyMap()
    val out = mutableMapOf<String, List<String>>()
    listOfNotNull(briefing.lineups?.home, briefing.lineups?.away).forEach { sq ->
        if (sq.starters.isNotEmpty()) out[sq.team] = sq.starters.map { it.name }
    }
    return out
}

fun heroOut(briefing: Briefing?): Map<String, List<String>> {
    if (briefing == null) return emptyMap()
    val out = mutableMapOf<String, MutableList<String>>()
    briefing.nfl?.injuries.orEmpty()
        .filter { it.status.equals("Out", ignoreCase = true) }
        .forEach { out.getOrPut(it.team) { mutableListOf() }.add(it.name) }
    return out
}

fun eligibleHeroCutouts(
    art: HeroArtIndex?,
    clubs: List<String>,
    myClubs: Set<String> = emptySet(),
    sport: String? = null,
    lineups: Map<String, List<String>> = emptyMap(),
    out: Map<String, List<String>> = emptyMap(),
    today: LocalDate = BerlinTime.localDay(Instant.now()),
): List<HeroEntry> {
    if (art == null) return emptyList()
    val order = mutableListOf<String>()
    clubs.firstOrNull()?.let(order::add)
    clubs.drop(1).filter { it in myClubs && it !in order }.forEach(order::add)
    clubs.filter { it !in order }.forEach(order::add)

    val starting = mutableListOf<HeroEntry>()
    val unknown = mutableListOf<HeroEntry>()
    for (c in order) {
        val matches = art.heroes.filter { h ->
            h.playsFor(c, sport) &&
                h.facing == "L" &&
                art.has(h.file) &&
                !kitStale(h.kitSeason, today) &&
                (out[c] == null || !LineupBoard.shows(h.id, out[c].orEmpty()))
        }
        val xi = lineups[c]
        if (xi != null) starting.addAll(matches.filter { LineupBoard.shows(it.id, xi) })
        else unknown.addAll(matches)
    }
    return starting + unknown
}

fun pickHeroArt(
    art: HeroArtIndex?,
    tier: Int = 2,
    clubs: List<String>,
    competitionKey: String?,
    sport: String? = null,
    myClubs: Set<String> = art?.myClubs.orEmpty(),
    variant: Int = 0,
    preferPortrait: Boolean = true,
    lineups: Map<String, List<String>> = emptyMap(),
    out: Map<String, List<String>> = emptyMap(),
    today: LocalDate = BerlinTime.localDay(Instant.now()),
    allow: (HeroEntry) -> Boolean = { true },
): HeroArtPick {
    if (art == null) return HeroArtPick.None
    val logo = competitionKey?.let { k -> competitionLogoKeys(k).firstNotNullOfOrNull { art.logo(it) } }
    val cutouts = eligibleHeroCutouts(art, clubs, myClubs, sport, lineups, out, today).filter(allow)
    if (cutouts.isNotEmpty()) {
        val idx = ((variant % cutouts.size) + cutouts.size) % cutouts.size
        val picked = cutouts[idx]
        val bgFile = picked.crestBg?.takeIf { art.has(it) }
            ?: art.clubBackground(picked.club, sport)
        val bgUrl = bgFile?.let { art.url(if (preferPortrait) art.portrait(it) else it) }
            ?: art.backdropFor(competitionKey, sport, preferPortrait)
        return HeroArtPick.Cutout(
            url = art.url(picked.file),
            crestBg = bgUrl,
            eyeY = picked.eyeY,
            logo = logo,
        )
    }
    val clubBg = art.clubBackground(clubs, sport)
    if (clubBg != null) {
        return HeroArtPick.Competition(
            bg = art.url(if (preferPortrait) art.portrait(clubBg) else clubBg),
            logo = logo,
        )
    }
    val compBg = art.backdropFor(competitionKey, sport, preferPortrait)
    return if (compBg != null || logo != null) HeroArtPick.Competition(bg = compBg, logo = logo) else HeroArtPick.None
}
