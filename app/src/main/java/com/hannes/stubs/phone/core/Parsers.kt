package com.hannes.stubs.phone.core

import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

const val PLAYLIST_FILE = "mygames.m3u"

fun playlistBase(playlistUrl: String): String {
    val trimmed = playlistUrl.trim()
    if (trimmed.endsWith(PLAYLIST_FILE)) {
        return trimmed.dropLast(PLAYLIST_FILE.length)
    }
    return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
}

fun myGamesJsonUrl(playlistUrl: String): String = playlistBase(playlistUrl) + "mygames.json"
fun guideUrl(playlistUrl: String): String = playlistBase(playlistUrl) + "epg.xml"
fun leaguesUrl(playlistUrl: String): String = playlistBase(playlistUrl) + "leagues.json"

fun tableUrl(playlistUrl: String, slug: String): String? {
    val clean = slug.trim()
    if (clean.isEmpty() || clean.length > 32) return null
    val valid = clean == "nfl" || Regex("^[a-z0-9]+(?:\\.[a-z0-9_]+)+$").matches(clean)
    return if (valid) playlistBase(playlistUrl) + "table/$clean.json" else null
}

fun briefingUrl(playlistUrl: String, game: Game): String? {
    if (!game.briefing || !game.tvgId.startsWith("espn-")) return null
    val id = game.tvgId.removePrefix("espn-")
    if (id.isEmpty() || id.length > 12 || !id.all { it.isDigit() }) return null
    return playlistBase(playlistUrl) + "briefing/$id.json"
}

fun workerOrigin(playlistUrl: String): String? {
    val uri = runCatching { URI(playlistUrl.trim()) }.getOrNull() ?: return null
    if (uri.scheme != "https" || uri.host.isNullOrBlank()) return null
    return if (uri.port > 0) "https://${uri.host}:${uri.port}" else "https://${uri.host}"
}

fun resolveAgainst(raw: String, base: String): String {
    if (raw.startsWith("https://") || raw.startsWith("http://")) return raw
    return runCatching { URI(base).resolve(raw).toString() }.getOrDefault(raw)
}

fun parseHexColour(raw: String?): Long? {
    if (raw.isNullOrBlank()) return null
    val clean = raw.trim().removePrefix("#")
    if (clean.length != 6) return null
    val rgb = clean.toLongOrNull(16) ?: return null
    return 0xFF000000L or rgb
}

private fun JSONObject.str(key: String): String? =
    if (has(key) && !isNull(key)) optString(key).trim().takeIf { it.isNotEmpty() } else null

private fun JSONObject.httpsUrl(key: String): String? =
    str(key)?.takeIf { it.startsWith("https://") }

private fun JSONObject.intOrNull(key: String): Int? =
    if (has(key) && !isNull(key)) runCatching { getInt(key) }.getOrNull() else null

private fun JSONObject.doubleOrNull(key: String): Double? =
    if (has(key) && !isNull(key)) runCatching { getDouble(key) }.getOrNull() else null

private fun JSONObject.dateOrNull(key: String): Instant? =
    BerlinTime.parseIsoInstant(str(key))

private fun JSONObject.strings(key: String): List<String> {
    val arr = optJSONArray(key) ?: return emptyList()
    return buildList {
        for (i in 0 until arr.length()) {
            arr.optString(i).trim().takeIf { it.isNotEmpty() }?.let(::add)
        }
    }
}

private fun JSONObject.objs(key: String): List<JSONObject> {
    val arr = optJSONArray(key) ?: return emptyList()
    return buildList {
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.let(::add)
        }
    }
}

fun resolveCrestUrl(raw: String?, base: String): String? {
    if (raw.isNullOrBlank()) return null
    if (raw.startsWith("https://") || raw.startsWith("file:///android_asset/")) return raw
    if (Regex("^/crests/[a-z0-9]{2,12}/\\d{1,9}$").matches(raw) ||
        Regex("^/league-logos/[a-z0-9._-]{1,32}$").matches(raw)
    ) {
        return resolveAgainst(raw, base)
    }
    return null
}

private fun parseWorkerChannel(o: JSONObject?, base: String): Channel? {
    if (o == null) return null
    val rawPlay = o.str("play") ?: return null
    val play = resolveAgainst(rawPlay, base)
    if (!play.startsWith("${base}s/") || play.any { it.isWhitespace() }) return null
    val lang = o.str("lang")?.takeIf { Regex("^[a-z]{2,3}$").matches(it) }
    val quality = o.str("quality")?.lowercase()
    return Channel(name = o.str("name") ?: "", url = play, lang = lang, quality = quality)
}

private fun parseFreeOptions(arr: JSONArray?): List<FreeOption> {
    if (arr == null) return emptyList()
    val out = mutableListOf<FreeOption>()
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val channel = o.str("channel") ?: continue
        val label = o.str("label") ?: continue
        val stream = o.httpsUrl("stream")
        val playback = o.str("playback")
        val h = o.optJSONObject("handoff")
        val handoff = h?.str("app")?.let { app ->
            FreeHandoff(
                app = app,
                pkg = h.str("package"),
                url = h.httpsUrl("url"),
                deepLink = h.httpsUrl("deep_link"),
                needs = o.str("needs"),
                note = o.str("note"),
                account = o.str("account"),
            )
        }
        val kind = when {
            playback == "in_app" && stream != null -> FreeKind.PLAY
            handoff != null && (handoff.pkg != null || handoff.url != null) -> FreeKind.HANDOFF
            else -> FreeKind.INFO
        }
        out.add(
            FreeOption(
                channel = channel,
                name = o.str("name") ?: channel,
                label = label,
                kind = kind,
                stream = if (kind == FreeKind.PLAY) stream else null,
                handoff = if (kind == FreeKind.HANDOFF) handoff else null,
                login = o.optBoolean("login", false),
                lang = o.str("lang"),
            )
        )
    }
    return out
}

// MARK: - mygames.json Parser

fun parseMyGamesList(json: String, playlistUrl: String): LoadedGames {
    val root = JSONObject(json)
    val list = root.optJSONArray("games") ?: throw IllegalArgumentException("no games")
    val watch = root.optBoolean("watch", true)
    val ready = root.optBoolean("ready", true)
    val base = playlistBase(playlistUrl)
    val games = mutableListOf<Game>()

    for (i in 0 until list.length()) {
        val o = list.optJSONObject(i) ?: continue
        val id = o.str("id") ?: continue
        val title = o.str("title") ?: continue
        val cObj = o.optJSONObject("channel")
        val workerCh = parseWorkerChannel(cObj, base)
        val channel = workerCh ?: Channel(name = cObj?.str("name") ?: o.str("channel_name") ?: "", url = "")
        val copies = buildList {
            val arr = o.optJSONArray("copies")
            if (arr != null) {
                for (j in 0 until arr.length()) {
                    parseWorkerChannel(arr.optJSONObject(j), base)?.let(::add)
                    if (size == 8) break
                }
            } else {
                if (channel.url.isNotEmpty()) add(channel)
                parseWorkerChannel(o.optJSONObject("backup"), base)?.let(::add)
            }
        }
        val homeObj = o.optJSONObject("home")
        val awayObj = o.optJSONObject("away")
        val mine = o.optBoolean("mine", false)
        val tier = o.str("tier")?.takeIf { it in Game.VALID_TIERS }
        games.add(
            Game(
                tvgId = id,
                title = title,
                channel = channel,
                backup = parseWorkerChannel(o.optJSONObject("backup"), base),
                logo = o.httpsUrl("logo"),
                mine = mine,
                marker = if (mine) BrandDefaults.MY_TEAM_MARKER else "",
                kickoff = o.dateOrNull("kickoff"),
                end = o.dateOrNull("end"),
                liveInName = o.optBoolean("live", false),
                sport = o.str("sport"),
                competition = o.str("competition"),
                tier = tier,
                aim = o.str("aim"),
                facts = o.str("facts"),
                home = homeObj?.str("name")?.let {
                    Team(id = homeObj.str("id"), name = it, logo = homeObj.httpsUrl("logo"), aliases = homeObj.strings("aliases"))
                },
                away = awayObj?.str("name")?.let {
                    Team(id = awayObj.str("id"), name = it, logo = awayObj.httpsUrl("logo"), aliases = awayObj.strings("aliases"))
                },
                background = o.optJSONObject("background")?.httpsUrl("url"),
                opens = o.dateOrNull("opens"),
                closes = o.dateOrNull("closes"),
                story = o.str("story"),
                briefing = o.optBoolean("briefing", false),
                crest = resolveCrestUrl(o.str("crest"), base),
                homeAbbr = o.str("home_abbr"),
                awayAbbr = o.str("away_abbr"),
                homeCrest = resolveCrestUrl(o.str("home_crest"), base),
                awayCrest = resolveCrestUrl(o.str("away_crest"), base),
                copies = copies,
                window = o.str("window"),
                starred = o.optBoolean("starred", false),
                unconfirmed = cObj?.optBoolean("unconfirmed", false) == true && workerCh == null,
                hero = o.optBoolean("hero", false),
                free = parseFreeOptions(o.optJSONArray("free")),
                publicSlug = o.str("public_slug"),
                publicPlayers = PublicStreams.parsePlayers(o),
                competitionShort = o.str("competition_short"),
                competitionKey = o.str("competition_key"),
                matchday = o.intOrNull("matchday"),
                round = o.str("round"),
                season = o.str("season"),
                venue = o.str("venue"),
                broadcaster = o.str("broadcaster"),
                summary = o.str("summary"),
            )
        )
    }

    val windows = root.objs("windows").mapNotNull { w ->
        val id = w.str("id") ?: return@mapNotNull null
        val label = w.str("label") ?: return@mapNotNull null
        val start = w.dateOrNull("start") ?: return@mapNotNull null
        val worthObj = w.optJSONObject("worth")
        GameWindow(
            id = id,
            competition = w.str("competition"),
            label = label,
            start = start,
            end = w.dateOrNull("end"),
            children = w.strings("children"),
            worth = WindowWorth(
                score = worthObj?.doubleOrNull("score") ?: 0.0,
                reasons = worthObj?.strings("reasons") ?: emptyList(),
            ),
            rootFor = w.objs("rootFor").map { r ->
                RootFor(uid = r.str("uid") ?: r.str("gameId"), team = r.str("team"), why = r.str("why"))
            },
            copies = w.objs("copies").mapNotNull { parseWorkerChannel(it, base) }.take(8),
        )
    }

    val home = root.optJSONObject("home")?.let { h ->
        val hero = h.optJSONObject("hero")?.let(::parseHomeHero)
        val heroes = h.objs("heroes").mapNotNull(::parseHomeHero)
        val tabs = h.objs("tabs").mapNotNull { t ->
            val label = t.str("label") ?: return@mapNotNull null
            HomeTabBlock(key = t.str("key"), label = label, date = t.str("date"), uids = t.strings("uids"))
        }
        HomeBlock(
            hero = hero ?: heroes.firstOrNull(),
            heroes = heroes.ifEmpty { listOfNotNull(hero) },
            tabs = tabs,
        )
    }

    return LoadedGames(
        games = games,
        fromJson = true,
        watch = watch,
        ready = ready,
        windows = windows,
        publicAsk = root.optBoolean("public_ask", false),
        home = home,
    )
}

private fun parseHomeHero(h: JSONObject): HomeHero? {
    val uid = h.str("uid") ?: return null
    val eyebrow = h.optJSONObject("eyebrow")
    val meta = h.optJSONObject("meta")
    return HomeHero(
        uid = uid,
        candidates = h.strings("candidates"),
        tier = h.intOrNull("tier") ?: 2,
        marquee = h.optBoolean("marquee", false),
        competitionKey = h.str("competition_key"),
        clubs = h.strings("clubs"),
        eyebrowLeague = eyebrow?.str("league"),
        tierWord = eyebrow?.str("tier_word"),
        stripLabel = h.str("strip_label"),
        date = meta?.str("date"),
        time = meta?.str("time"),
        venue = meta?.str("venue"),
        broadcaster = meta?.str("broadcaster"),
        summary = h.str("summary"),
    )
}

// MARK: - Home Resolution

fun fallbackHome(games: List<Game>, now: Instant): HomeBlock {
    val open = games.filter { !it.hasEnded(now) }.sortedBy { it.kickoff ?: Instant.MAX }
    val hero = open.firstOrNull { it.mine && it.isLive(now) }
        ?: open.firstOrNull { it.mine }
        ?: open.firstOrNull()
    val candidates = open.filter { it.mine && it.isLive(now) && it.tvgId != hero?.tvgId }.take(3).map { it.tvgId }
    val byDay = LinkedHashMap<LocalDate, MutableList<String>>()
    for (g in open) {
        if (g.tvgId == hero?.tvgId) continue
        val k = g.kickoff ?: continue
        val d = BerlinTime.tvDay(k)
        byDay.getOrPut(d) { mutableListOf() }.add(g.tvgId)
    }
    val heroObj = hero?.let { HomeHero(uid = it.tvgId, candidates = candidates, tier = if (it.mine) 1 else 2) }
    return HomeBlock(
        hero = heroObj,
        heroes = listOfNotNull(heroObj),
        tabs = byDay.map { (d, ids) ->
            HomeTabBlock(key = null, label = BerlinTime.homeDayLabel(d, now), date = d.toString(), uids = ids)
        },
    )
}

fun pickHeroes(home: HomeBlock?, games: List<Game>, now: Instant, limit: Int = 3): List<Pair<Game, HomeHero?>> {
    val resolvedHome = home ?: fallbackHome(games, now)
    val byId = games.associateBy { it.tvgId }
    val out = mutableListOf<Pair<Game, HomeHero?>>()
    val blocks = resolvedHome.heroes.ifEmpty { listOfNotNull(resolvedHome.hero) }

    for (b in blocks) {
        if (out.size >= limit) break
        val g = byId[b.uid]
        if (g != null && !g.hasEnded(now) && out.none { it.first.tvgId == g.tvgId }) {
            out.add(g to b)
        }
    }
    if (out.isEmpty()) {
        games.filter { !it.hasEnded(now) }
            .sortedBy { it.kickoff ?: Instant.MAX }
            .take(limit)
            .forEach { out.add(it to null) }
    }
    return out
}

fun buildHeroViewModel(game: Game, block: HomeHero?, brand: BrandConfig, now: Instant): HeroViewModel {
    val b = if (block?.uid == game.tvgId) block else null
    val league = b?.eyebrowLeague ?: game.competitionShort ?: game.competition?.uppercase()
    val mid = game.matchday?.let { "MATCHDAY $it" } ?: game.round?.uppercase()
    val stripParts = listOfNotNull(league, mid, game.season)
    val (line1, line2) = game.displayMatchup(brand)
    val sep = game.matchupSeparator(brand)
    val kickDay = game.kickoff?.let { BerlinTime.localDay(it) }
    val clubs = b?.clubs?.takeIf { it.isNotEmpty() } ?: listOfNotNull(game.home?.id, game.away?.id)

    return HeroViewModel(
        uid = game.tvgId,
        line1 = line1,
        line2 = line2,
        separator = sep,
        homeCrest = game.homeCrest,
        awayCrest = game.awayCrest,
        homeAbbr = game.homeAbbr ?: game.home?.name?.take(3)?.uppercase().orEmpty(),
        awayAbbr = game.awayAbbr ?: game.away?.name?.take(3)?.uppercase().orEmpty(),
        competitionKey = b?.competitionKey ?: game.competitionKey,
        clubs = clubs,
        tier = b?.tier ?: if (game.mine) 1 else 2,
        league = league,
        tierWord = b?.tierWord ?: game.tier?.let { brand.tiers[it] },
        stripLabel = b?.stripLabel ?: stripParts.takeIf { it.isNotEmpty() }?.joinToString(" — "),
        date = b?.date ?: kickDay?.let { BerlinTime.homeDayLabel(it, now) },
        time = b?.time ?: game.kickoff?.let { BerlinTime.clock(it) },
        venue = b?.venue ?: game.venue,
        broadcaster = b?.broadcaster ?: game.broadcaster ?: game.channel.name.takeIf { it.isNotBlank() },
        summary = b?.summary ?: game.summary ?: game.aim ?: game.story,
        isLive = game.isLive(now),
    )
}

// MARK: - M3U & XMLTV Fallback Parser

fun parsePlaylistM3u(m3u: String, guide: Map<String, Pair<Instant, Instant>>): List<Game> {
    val attrRegex = Regex("""([a-z-]+)="([^"]*)"""")
    val games = mutableListOf<Game>()
    var pendingInfo: String? = null

    for (raw in m3u.lineSequence()) {
        val line = raw.trim()
        when {
            line.startsWith("#EXTINF") -> pendingInfo = line
            line.isEmpty() || line.startsWith("#") -> continue
            pendingInfo != null -> {
                val head = pendingInfo.substringBefore(",")
                val name = pendingInfo.substringAfter(",", "").trim()
                val attrs = attrRegex.findAll(head).associate { it.groupValues[1] to it.groupValues[2] }
                val tvg = attrs["tvg-id"]
                if (tvg != null && tvg != "mygames.none") {
                    val times = guide[tvg]
                    val mine = (attrs["group-title"] ?: "").startsWith("⭐")
                    games.add(
                        Game(
                            tvgId = tvg,
                            title = name.removePrefix("🔴 LIVE ").trim(),
                            channel = Channel(name = name.substringAfterLast(" · ", ""), url = line),
                            logo = attrs["tvg-logo"]?.takeIf { it.startsWith("https://") },
                            mine = mine,
                            marker = if (mine) BrandDefaults.MY_TEAM_MARKER else "",
                            kickoff = times?.first,
                            end = times?.second,
                            liveInName = name.startsWith("🔴 LIVE"),
                        )
                    )
                }
                pendingInfo = null
            }
        }
    }
    return games
}

fun parseGuideXml(xml: String): Map<String, Pair<Instant, Instant>> {
    val regex = Regex("""<programme start="(\d{14}) \+0000" stop="(\d{14}) \+0000" channel="([^"]+)"><title>([^<]*)</title>""")
    val fmt = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC)
    val out = mutableMapOf<String, Pair<Instant, Instant>>()
    for (m in regex.findAll(xml)) {
        if (m.groupValues[4].startsWith("Not on yet")) continue
        val start = runCatching { Instant.from(fmt.parse(m.groupValues[1])) }.getOrNull() ?: continue
        val end = runCatching { Instant.from(fmt.parse(m.groupValues[2])) }.getOrNull() ?: continue
        out[m.groupValues[3]] = start to end
    }
    return out
}

// MARK: - Leagues & Standings Parsers

fun parseLeaguesJson(json: String, playlistUrl: String): LeaguesData {
    val root = JSONObject(json)
    val base = playlistBase(playlistUrl)
    val rows = root.objs("rows").mapNotNull { r ->
        val slug = r.str("slug") ?: return@mapNotNull null
        val pauseObj = r.optJSONObject("break")?.let { b ->
            LgBreak(
                kind = LgBreak.Kind.from(b.str("kind")),
                last = BerlinTime.parseIsoDate(b.str("last")),
                nextRound = b.str("next_round"),
                first = b.objs("first").mapNotNull { parseLgGame(it, base) },
            )
        }
        LgRow(
            slug = slug,
            label = r.str("label") ?: slug,
            logo = resolveCrestUrl(r.str("logo"), base),
            mine = r.optBoolean("mine", false),
            worth = maxOf(0, r.intOrNull("worth") ?: 0),
            back = BerlinTime.parseIsoDate(r.str("back")),
            items = parseLgItems(r.optJSONArray("items"), base),
            pause = pauseObj,
        )
    }
    return LeaguesData(
        builtAt = root.dateOrNull("built_at"),
        playBeforeMinutes = root.intOrNull("play_before_minutes")?.takeIf { it > 0 } ?: 120,
        nowNext = parseLgItems(root.optJSONArray("now_next"), base),
        nextKickoff = root.dateOrNull("next_kickoff"),
        rows = rows,
    )
}

private fun parseLgItems(arr: JSONArray?, base: String): List<LgItem> {
    if (arr == null) return emptyList()
    val out = mutableListOf<LgItem>()
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        if (o.str("type") == "slot") {
            val games = o.objs("games").mapNotNull { parseLgGame(it, base) }
            val id = o.str("id") ?: continue
            val kickoff = o.dateOrNull("kickoff") ?: continue
            val end = o.dateOrNull("end") ?: continue
            if (games.size < 2) continue
            val ko = o.optJSONObject("konferenz")
            val konf = ko?.str("label")?.let { lbl ->
                LgKonferenz(
                    window = ko.str("window"),
                    label = lbl,
                    play = ko.str("play")?.let { resolveAgainst(it, base) } ?: "",
                    inIptv = ko.optBoolean("in_iptv", false),
                )
            }
            out.add(
                LgItem.Slot(
                    LgSlot(
                        id = id,
                        league = o.str("league") ?: "",
                        kickoff = kickoff,
                        end = end,
                        konferenz = konf,
                        games = games,
                        face = (o.intOrNull("face") ?: games.size).coerceIn(1, games.size),
                        more = maxOf(0, o.intOrNull("more") ?: 0),
                    )
                )
            )
        } else {
            parseLgGame(o, base)?.let { out.add(LgItem.SingleGame(it)) }
        }
    }
    return out
}

private fun parseLgSide(o: JSONObject?, crest: String?): LgSide? {
    if (o == null) return null
    val name = o.str("name") ?: o.str("short") ?: return null
    val short = o.str("short") ?: name
    val code = o.str("code") ?: o.str("abbr") ?: name.uppercase().filter { it.isLetter() }.take(3).ifEmpty { "?" }
    return LgSide(code = code, name = name, short = short, colour = parseHexColour(o.str("colour")), crest = crest)
}

private fun parseLgGame(o: JSONObject, base: String): LgGame? {
    val id = o.str("id") ?: return null
    val kickoff = o.dateOrNull("kickoff") ?: return null
    val end = o.dateOrNull("end") ?: return null
    val home = parseLgSide(o.optJSONObject("home"), resolveCrestUrl(o.str("home_crest"), base)) ?: return null
    val away = parseLgSide(o.optJSONObject("away"), resolveCrestUrl(o.str("away_crest"), base)) ?: return null
    val c = o.optJSONObject("channel")
    val pos = o.optJSONObject("pos")
    return LgGame(
        id = id,
        league = o.str("league") ?: "",
        kickoff = kickoff,
        end = end,
        tbd = o.optBoolean("tbd", false),
        home = home,
        away = away,
        round = o.str("round"),
        tier = o.str("tier"),
        why = o.str("why"),
        stakes = o.str("stakes"),
        posHome = pos?.intOrNull("home"),
        posAway = pos?.intOrNull("away"),
        channelName = c?.str("name"),
        play = parseWorkerChannel(c, base)?.url ?: "",
        inIptv = o.optBoolean("in_iptv", false),
        starred = o.optBoolean("starred", false),
        pin = o.str("pin"),
        window = o.str("window"),
        full = o.str("briefing") == "full",
        sure = c?.optBoolean("sure", false) == true,
        unconfirmed = c?.optBoolean("unconfirmed", false) == true,
        sport = o.str("sport") ?: "soccer",
        at = o.str("at"),
    )
}

fun parseCompetitionTableJson(json: String, playlistUrl: String): CompetitionTable {
    val root = JSONObject(json)
    val slug = root.str("slug") ?: throw IllegalArgumentException("no slug")
    val base = playlistBase(playlistUrl)
    val sport = (root.str("sport") ?: if (slug == "nfl") "nfl" else "soccer").lowercase()
    val groups = root.objs("groups").mapIndexedNotNull { idx, g ->
        val rows = g.objs("rows").mapIndexedNotNull { rIdx, r ->
            val id = r.str("id") ?: return@mapIndexedNotNull null
            val name = r.str("name") ?: return@mapIndexedNotNull null
            val pf = r.intOrNull("pf") ?: 0
            val pa = r.intOrNull("pa") ?: 0
            StandingsRow(
                id = id,
                rank = r.intOrNull("rank") ?: (rIdx + 1),
                name = name,
                abbr = r.str("abbr"),
                crest = resolveCrestUrl(r.str("crest"), base),
                played = r.intOrNull("played") ?: 0,
                won = r.intOrNull("won") ?: 0,
                drawn = r.intOrNull("drawn") ?: 0,
                lost = r.intOrNull("lost") ?: 0,
                gf = r.intOrNull("gf") ?: 0,
                ga = r.intOrNull("ga") ?: 0,
                gd = r.intOrNull("gd") ?: 0,
                points = r.intOrNull("points") ?: 0,
                zone = r.str("zone"),
                zoneColor = parseHexColour(r.str("zone_color")),
                form = r.str("form"),
                tied = r.intOrNull("tied") ?: 0,
                pct = r.doubleOrNull("pct"),
                pf = pf,
                pa = pa,
                diff = r.intOrNull("diff") ?: (pf - pa),
                seed = r.intOrNull("seed")?.takeIf { it > 0 },
                clincher = r.str("clincher"),
                streak = r.str("streak"),
            )
        }
        if (rows.isEmpty()) return@mapIndexedNotNull null
        StandingsGroup(
            id = "${g.str("conference") ?: ""}-${g.str("name") ?: ""}-$idx",
            name = g.str("name"),
            conference = g.str("conference"),
            rows = rows,
        )
    }
    return CompetitionTable(
        slug = slug,
        sport = sport,
        name = root.str("name") ?: slug,
        season = root.str("season"),
        logo = resolveCrestUrl(root.str("logo"), base),
        groups = groups,
        fetchedAt = root.dateOrNull("fetched_at"),
    )
}

// MARK: - Briefing Parser

fun parseBriefingJson(json: String): Briefing {
    val o = JSONObject(json)
    val id = o.str("id") ?: throw IllegalArgumentException("no id")
    val h = o.optJSONObject("home") ?: throw IllegalArgumentException("no home")
    val a = o.optJSONObject("away") ?: throw IllegalArgumentException("no away")

    val home = BriefTeam(h.str("id") ?: "home", h.str("name") ?: "Home", h.str("abbr"), parseHexColour(h.str("colour")))
    val away = BriefTeam(a.str("id") ?: "away", a.str("name") ?: "Away", a.str("abbr"), parseHexColour(a.str("colour")))

    val stakes = o.objs("stakes").mapNotNull { s ->
        val txt = s.str("text") ?: return@mapNotNull null
        BriefStake(forTeam = s.str("for") ?: "both", text = txt)
    }

    val table = o.objs("table").mapNotNull { r ->
        val rid = r.str("id") ?: return@mapNotNull null
        val name = r.str("name") ?: return@mapNotNull null
        val rank = r.intOrNull("rank") ?: return@mapNotNull null
        val pts = r.intOrNull("points") ?: return@mapNotNull null
        val mine = r.optBoolean("mine", false)
        val opp = r.optBoolean("opponent", false)
        BriefTableRow(
            id = rid,
            rank = rank,
            name = name,
            points = pts,
            ifWin = r.intOrNull("ifWin"),
            mine = mine,
            opponent = opp,
            gapBefore = r.optBoolean("gapBefore", false),
            playing = r.optBoolean("playing", mine || opp),
        )
    }

    val form = o.objs("form").mapNotNull { f ->
        val team = f.str("team") ?: return@mapNotNull null
        val games = f.objs("games").mapNotNull { g ->
            val res = g.str("result")?.takeIf { it in setOf("W", "D", "L") } ?: return@mapNotNull null
            FormGame(res, g.str("opponent"), if (g.has("home")) g.optBoolean("home") else null, g.str("score"))
        }
        TeamForm(team = team, name = f.str("name") ?: "", games = games)
    }

    val h2h = o.optJSONObject("h2h")?.let { ho ->
        val team = ho.str("team") ?: return@let null
        val games = ho.objs("games").mapNotNull { m ->
            val hn = m.optJSONObject("home")?.str("name") ?: return@mapNotNull null
            val an = m.optJSONObject("away")?.str("name") ?: return@mapNotNull null
            Meeting(m.dateOrNull("date"), hn, an, m.intOrNull("homeScore"), m.intOrNull("awayScore"), m.str("result"))
        }
        if (games.isEmpty()) null else HeadToHead(team, games, ho.intOrNull("wins") ?: 0, ho.intOrNull("draws") ?: 0, ho.intOrNull("losses") ?: 0)
    }

    val leaders = o.objs("leaders").mapNotNull { l ->
        val kind = l.str("kind") ?: return@mapNotNull null
        val name = l.str("name") ?: return@mapNotNull null
        val value = l.intOrNull("value") ?: return@mapNotNull null
        val t = l.optJSONObject("team")
        BriefLeader(kind, name, value, t?.str("id"), t?.str("name"), l.intOrNull("matches"))
    }

    val lineups = o.optJSONObject("lineups")?.let { lo ->
        fun parseSq(s: JSONObject?): Squad? {
            if (s == null) return null
            val team = s.str("team") ?: return null
            val starters = s.objs("starters").mapNotNull { p ->
                val nm = p.str("name") ?: return@mapNotNull null
                SquadPlayer(p.intOrNull("number"), nm, p.str("position"), p.intOrNull("formationPlace"), p.optBoolean("captain", false))
            }
            if (starters.isEmpty()) return null
            val bench = s.objs("bench").mapNotNull { p ->
                val nm = p.str("name") ?: return@mapNotNull null
                SquadPlayer(p.intOrNull("number"), nm, p.str("position"), p.intOrNull("formationPlace"), p.optBoolean("captain", false))
            }
            return Squad(team, s.str("formation"), starters, bench)
        }
        fun parseLast(l: JSONObject?): LastXi? {
            if (l == null) return null
            val sq = parseSq(l.optJSONObject("squad") ?: l) ?: return null
            return LastXi(
                opponent = l.str("opponent") ?: return null,
                date = l.dateOrNull("date"),
                competition = l.str("competition"),
                squad = sq,
            )
        }
        fun parseChanges(c: JSONObject?): XiChanges? {
            if (c == null) return null
            val ins = c.strings("in")
            val outs = c.strings("out")
            return if (ins.isEmpty() && outs.isEmpty()) null else XiChanges(ins, outs)
        }
        val hs = parseSq(lo.optJSONObject("home"))
        val asq = parseSq(lo.optJSONObject("away"))
        val hl = parseLast(lo.optJSONObject("homeLast"))
        val al = parseLast(lo.optJSONObject("awayLast"))
        val hc = parseChanges(lo.optJSONObject("homeChanges"))
        val ac = parseChanges(lo.optJSONObject("awayChanges"))
        if (hs == null && asq == null && hl == null && al == null) null
        else BriefLineups(hs, asq, hl, al, hc, ac)
    }

    val videos = o.objs("videos").mapNotNull { v ->
        val vid = v.str("videoId") ?: v.str("id") ?: return@mapNotNull null
        if (!Regex("^[A-Za-z0-9_-]{6,20}$").matches(vid)) return@mapNotNull null
        val quotes = v.objs("quotes").mapNotNull { q ->
            val txt = q.str("text") ?: return@mapNotNull null
            BriefQuote(txt, q.str("speaker"), q.intOrNull("t") ?: 0, q.str("lang") ?: "en")
        }.take(3)
        BriefVideo(
            title = v.str("title") ?: return@mapNotNull null,
            channel = v.str("channel"),
            published = v.dateOrNull("published"),
            videoId = vid,
            quotes = quotes,
        )
    }

    val otherGames = o.objs("otherGames").mapNotNull { og ->
        OtherGame(
            start = og.dateOrNull("start"),
            state = og.str("state"),
            home = og.str("home") ?: return@mapNotNull null,
            away = og.str("away") ?: return@mapNotNull null,
            score = og.str("score"),
        )
    }

    val news = o.optJSONObject("news")?.let { n ->
        val summary = n.str("summary") ?: n.str("headline") ?: return@let null
        val articles = n.objs("articles").mapNotNull { art ->
            val hl = art.str("headline") ?: return@mapNotNull null
            BriefNewsArticle(hl, art.str("source") ?: "", art.dateOrNull("published"), art.httpsUrl("url"))
        }
        BriefNews(summary, articles)
    }

    val nfl = o.optJSONObject("nfl")?.let { n ->
        fun parseMetricMap(obj: JSONObject?): Map<String, Map<String, Double>>? {
            if (obj == null) return null
            val map = mutableMapOf<String, Map<String, Double>>()
            obj.keys().forEach { tid ->
                val row = obj.optJSONObject(tid) ?: return@forEach
                val metrics = mutableMapOf<String, Double>()
                row.keys().forEach { k -> row.doubleOrNull(k)?.let { metrics[k] = it } }
                if (metrics.isNotEmpty()) map[tid] = metrics
            }
            return map.ifEmpty { null }
        }
        NflBlock(
            week = n.intOrNull("week"),
            kicker = n.str("kicker"),
            tag = n.str("tag"),
            division = n.objs("division").mapNotNull { r ->
                NflDivisionRow(
                    group = r.str("group") ?: return@mapNotNull null,
                    rank = r.intOrNull("rank") ?: return@mapNotNull null,
                    id = r.str("id") ?: return@mapNotNull null,
                    name = r.str("name") ?: return@mapNotNull null,
                    record = r.str("record"),
                    seed = r.intOrNull("seed"),
                    clincher = r.str("clincher"),
                    playing = r.optBoolean("playing", false),
                )
            },
            leaders = n.objs("leaders").mapNotNull { l ->
                val kind = l.str("kind") ?: return@mapNotNull null
                val team = l.str("team") ?: return@mapNotNull null
                val name = l.str("name") ?: return@mapNotNull null
                val value = l.opt("value")?.toString() ?: return@mapNotNull null
                NflLeader(team, kind, name, l.str("short"), l.str("pos"), value, l.str("unit"), l.str("line"))
            },
            injuries = if (n.has("injuries")) {
                n.objs("injuries").mapNotNull { x ->
                    NflInjury(
                        team = x.str("team") ?: return@mapNotNull null,
                        name = x.str("name") ?: return@mapNotNull null,
                        pos = x.str("pos"),
                        status = x.str("status") ?: return@mapNotNull null,
                        detail = x.str("detail"),
                    )
                }
            } else null,
            units = parseMetricMap(n.optJSONObject("units")),
            extra = parseMetricMap(n.optJSONObject("extra")),
            weather = n.optJSONObject("weather")?.let { w ->
                NflWeather(w.doubleOrNull("tempC"), w.doubleOrNull("gustKmh"), w.doubleOrNull("precip"), if (w.has("outdoor")) w.optBoolean("outdoor") else null)
            },
            lastMeeting = n.optJSONObject("lastMeeting")?.let { lm ->
                val lh = lm.optJSONObject("home") ?: return@let null
                val la = lm.optJSONObject("away") ?: return@let null
                NflLastMeeting(
                    date = lm.str("date"),
                    season = lm.intOrNull("season"),
                    week = lm.intOrNull("week"),
                    home = NflMeetingSide(lh.str("id"), lh.str("name") ?: "Home", lh.intOrNull("score")),
                    away = NflMeetingSide(la.str("id"), la.str("name") ?: "Away", la.intOrNull("score")),
                )
            },
            records = n.optJSONObject("records")?.let { recs ->
                val map = mutableMapOf<String, NflRecord>()
                recs.keys().forEach { tid ->
                    recs.optJSONObject(tid)?.let { r ->
                        map[tid] = NflRecord(r.str("total"), r.str("home"), r.str("road"), r.str("conf"))
                    }
                }
                map.ifEmpty { null }
            },
        )
    }

    return Briefing(
        id = id,
        sport = o.str("sport")?.lowercase() ?: "soccer",
        competition = o.str("competition"),
        round = o.str("round"),
        kickoff = o.dateOrNull("kickoff"),
        started = o.optBoolean("started", false),
        spoilers = o.optBoolean("spoilers", true),
        home = home,
        away = away,
        mine = o.str("mine"),
        venue = o.str("venue"),
        tv = o.optJSONObject("channel")?.str("name"),
        lineupsAt = o.dateOrNull("lineupsAt"),
        story = o.str("story"),
        hooks = o.strings("hooks"),
        stakes = stakes,
        table = table,
        form = form,
        h2h = h2h,
        leaders = leaders,
        lineups = lineups,
        floor = o.str("floor"),
        worth = o.strings("worth"),
        news = news,
        nfl = nfl,
        videos = videos,
        otherGames = otherGames,
        frozenAt = o.dateOrNull("frozenAt"),
    )
}

// MARK: - Highlights Parser

fun highlightsUrl(playlistUrl: String): String = playlistBase(playlistUrl) + "highlights.json"

fun parseHighlightsJson(json: String, playlistUrl: String = ""): List<Highlight> {
    val root = JSONObject(json)
    val base = if (playlistUrl.isBlank()) "" else playlistBase(playlistUrl)
    return root.objs("games").mapNotNull { o ->
        val id = o.str("id") ?: return@mapNotNull null
        val title = o.str("title") ?: return@mapNotNull null
        val kickoff = o.dateOrNull("kickoff") ?: return@mapNotNull null
        val video = o.optJSONObject("video")?.let { vo ->
            val vid = vo.str("id")?.takeIf { Regex("^[A-Za-z0-9_-]{6,20}$").matches(it) } ?: return@let null
            HlVideo(vid, vo.str("channel"))
        }
        val until = o.dateOrNull("until")
        if (video == null && until == null) return@mapNotNull null
        val popcorn = o.optJSONObject("popcorn")?.let { po ->
            val score = po.intOrNull("score")?.takeIf { it in 0..10 } ?: return@let null
            Popcorn(score, po.strings("tags").take(2), po.str("tail"))
        }
        val homeObj = o.optJSONObject("home")
        val awayObj = o.optJSONObject("away")
        Highlight(
            id = id,
            title = title,
            sport = o.str("sport"),
            competition = o.str("competition"),
            mine = o.optBoolean("mine", false),
            kickoff = kickoff,
            home = homeObj?.str("name")?.let { Team(homeObj.str("id"), it) },
            away = awayObj?.str("name")?.let { Team(awayObj.str("id"), it) },
            popcorn = popcorn,
            video = video,
            until = until,
            background = o.optJSONObject("background")?.httpsUrl("url"),
            crest = resolveCrestUrl(o.str("crest"), base),
            homeAbbr = o.str("home_abbr"),
            awayAbbr = o.str("away_abbr"),
            homeCrest = resolveCrestUrl(o.str("home_crest"), base),
            awayCrest = resolveCrestUrl(o.str("away_crest"), base),
        )
    }
}

fun orderHighlights(list: List<Highlight>, watched: Set<String>): List<Highlight> =
    list.filter { it.id !in watched }
        .sortedWith(compareByDescending<Highlight> { it.mine }.thenByDescending { it.popcorn?.score ?: -1 }.thenByDescending { it.kickoff })

fun competitionLogoKeys(slug: String): List<String> = when (slug.lowercase().trim()) {
    "ger.1", "bundesliga", "bl1" -> listOf("bundesliga", "bl1")
    "ger.2", "2-bundesliga", "bl2" -> listOf("2-bundesliga", "bundesliga")
    "ger.dfb_pokal", "dfb-pokal", "dfb" -> listOf("dfb-pokal", "dfb")
    "ger.super_cup", "dfl-supercup" -> listOf("dfl-supercup", "bundesliga")
    "eng.1", "premier-league", "epl" -> listOf("premier-league", "epl")
    "eng.fa", "fa-cup" -> listOf("fa-cup")
    "eng.league_cup", "carabao-cup", "efl" -> listOf("carabao-cup", "efl")
    "ned.1", "eredivisie", "ere" -> listOf("eredivisie", "ere")
    "ned.cup", "knvb-beker" -> listOf("knvb-beker")
    "esp.1", "laliga" -> listOf("laliga")
    "esp.copa_del_rey", "copa-del-rey" -> listOf("copa-del-rey")
    "ita.1", "serie-a", "sa" -> listOf("serie-a", "sa")
    "fra.1", "ligue-1", "l1" -> listOf("ligue-1", "l1")
    "uefa.champions", "champions-league", "ucl" -> listOf("champions-league", "ucl")
    "uefa.europa", "europa-league", "uel" -> listOf("europa-league", "uel")
    "uefa.europa.conf", "conference-league", "uecl" -> listOf("conference-league", "uecl")
    "uefa.nations", "nations-league", "unl" -> listOf("nations-league", "unl")
    "uefa.euro", "uefa.euroq", "euro" -> listOf("euro")
    "fifa.world", "fifa.worldq.uefa", "world-cup" -> listOf("world-cup")
    "nfl" -> listOf("nfl")
    "mlb" -> listOf("mlb")
    "f1" -> listOf("f1")
    "ufc" -> listOf("ufc")
    else -> listOf(slug.lowercase().trim())
}
