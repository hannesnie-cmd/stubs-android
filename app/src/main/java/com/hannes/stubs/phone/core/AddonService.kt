package com.hannes.stubs.phone.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URI
import java.net.URLEncoder
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/**
 * Stremio / Nuvio addon reader (port of iOS `AddonService.swift` / TV `Addons.kt`).
 * Never logs addon URLs (they can contain personal keys).
 */
data class AddonLink(val id: String, val name: String, val url: String)

data class AddonCatalog(val type: String, val id: String)

data class AddonInfo(val name: String, val live: List<AddonCatalog>)

data class AddonEntry(
    val id: String,
    val type: String,
    val name: String,
    val start: Instant? = null,
    val day: LocalDate? = null,
)

object AddonService {
    const val MAX_CATALOGS = 6

    private val liveTypes = setOf("tv", "channel", "events", "event", "live")
    private val liveWords = Regex("\\b(live|tv|events?|sports?)\\b", RegexOption.IGNORE_CASE)
    private val skipCatalogs = Regex("(?:^|[_\\-\\s])(networks?|24/?7|replays?|vod)(?:$|[_\\-\\s])", RegexOption.IGNORE_CASE)
    private val generalLive = Regex("(?:^|[_\\-\\s])(live|events?|now|today)(?:$|[_\\-\\s])", RegexOption.IGNORE_CASE)
    private val upcoming = Regex("(?:^|[_\\-\\s])(upcoming|schedule)(?:$|[_\\-\\s])", RegexOption.IGNORE_CASE)
    private val sportCatalogs = mapOf(
        "soccer" to Regex("(?:^|(?<!american)[_\\-\\s])(football|soccer)(?:$|[_\\-\\s])", RegexOption.IGNORE_CASE),
        "football" to Regex("(?:^|(?<!american)[_\\-\\s])(football|soccer)(?:$|[_\\-\\s])", RegexOption.IGNORE_CASE),
        "nfl" to Regex("(?:^|[_\\-\\s])(american[_\\-\\s]?football|nfl)(?:$|[_\\-\\s])", RegexOption.IGNORE_CASE),
        "cfb" to Regex("(?:^|[_\\-\\s])(college|ncaaf|american[_\\-\\s]?football)(?:$|[_\\-\\s])", RegexOption.IGNORE_CASE),
        "f1" to Regex("(?:^|[_\\-\\s])(motorsport|f1|motor)(?:$|[_\\-\\s])", RegexOption.IGNORE_CASE),
        "mlb" to Regex("(?:^|[_\\-\\s])(baseball|mlb)(?:$|[_\\-\\s])", RegexOption.IGNORE_CASE),
        "ufc" to Regex("(?:^|[_\\-\\s])(mma|ufc|fighting|boxing)(?:$|[_\\-\\s])", RegexOption.IGNORE_CASE),
    )
    private val allowedHeaderName = Regex("^[A-Za-z][A-Za-z0-9-]{0,39}$")
    private val barredHeaders = setOf("host", "content-length", "transfer-encoding", "connection", "upgrade")
    private val noiseWords = setOf("fc", "cf", "afc", "sc", "ac", "as", "sv", "bv", "fk", "the", "vs", "v", "at")

    fun addonsUrl(playlistUrl: String): String? =
        if (playlistUrl.isBlank()) null else playlistBase(playlistUrl) + "addons.json"

    fun addressAllowed(url: String): Boolean {
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return false
        if (uri.scheme != "https" || uri.userInfo != null || uri.port != -1) return false
        val host = uri.host?.lowercase()?.takeIf { it.isNotEmpty() } ?: return false
        if (host == "localhost" || host.endsWith(".local") || host.endsWith(".internal")) return false
        if (host.contains(":") || host.all { it.isDigit() || it == '.' }) return false
        return true
    }

    fun parseAddonLinks(json: String): List<AddonLink> {
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return emptyList()
        val arr = root.optJSONArray("addons") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val url = o.optString("url").trim().takeIf(::addressAllowed) ?: continue
                val id = o.optString("id").trim().ifBlank { "addon-$i" }
                val name = o.optString("name").trim().ifBlank { "Addon ${i + 1}" }
                add(AddonLink(id = id, name = name, url = url))
            }
        }
    }

    fun parseManifest(json: String): AddonInfo? {
        val m = runCatching { JSONObject(json) }.getOrNull() ?: return null
        val resources = m.optJSONArray("resources") ?: return null
        var hasStream = false
        for (i in 0 until resources.length()) {
            val r = resources.opt(i)
            if (r == "stream" || (r is JSONObject && r.optString("name") == "stream")) {
                hasStream = true
                break
            }
        }
        if (!hasStream) return null

        val live = mutableListOf<AddonCatalog>()
        val cats = m.optJSONArray("catalogs")
        if (cats != null) {
            for (i in 0 until cats.length()) {
                val c = cats.optJSONObject(i) ?: continue
                val id = c.optString("id").trim().takeIf { it.isNotEmpty() } ?: continue
                val type = c.optString("type").trim().takeIf { it.isNotEmpty() } ?: continue
                val extraReq = c.optJSONArray("extraRequired")?.length() ?: 0
                val extra = c.optJSONArray("extra")
                var requiresExtra = extraReq > 0
                if (!requiresExtra && extra != null) {
                    for (j in 0 until extra.length()) {
                        if (extra.optJSONObject(j)?.optBoolean("isRequired", false) == true) {
                            requiresExtra = true
                            break
                        }
                    }
                }
                if (requiresExtra) continue
                if (type.lowercase() in liveTypes || liveWords.containsMatchIn(id) || liveWords.containsMatchIn(c.optString("name"))) {
                    live.add(AddonCatalog(type, id))
                }
            }
        }
        val name = m.optString("name").trim().replace(Regex("\\s+"), " ").take(60)
        return AddonInfo(name = name, live = live)
    }

    fun pickCatalogs(live: List<AddonCatalog>, sport: String? = null): List<AddonCatalog> {
        if (live.size <= MAX_CATALOGS && live.none { skipCatalogs.containsMatchIn(it.id) }) return live
        val events = live.filter { !skipCatalogs.containsMatchIn(it.id) }
        val pool = events.ifEmpty { live }
        val sportRx = sport?.lowercase()?.let { sportCatalogs[it] }
        fun rank(c: AddonCatalog): Int = when {
            generalLive.containsMatchIn(c.id) -> 0
            sportRx != null && sportRx.containsMatchIn(c.id) -> 1
            upcoming.containsMatchIn(c.id) -> 2
            else -> 3
        }
        return pool.withIndex()
            .sortedWith(compareBy({ rank(it.value) }, { it.index }))
            .take(MAX_CATALOGS)
            .map { it.value }
    }

    fun parseCatalog(json: String, type: String): List<AddonEntry> {
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return emptyList()
        val metas = root.optJSONArray("metas") ?: return emptyList()
        return buildList {
            for (i in 0 until metas.length()) {
                val m = metas.optJSONObject(i) ?: continue
                val name = m.optString("name").trim().takeIf { it.isNotEmpty() } ?: continue
                val id = m.optString("id").trim().takeIf { it.isNotEmpty() } ?: continue
                val rel = m.optString("released").trim().takeIf { it.isNotEmpty() }
                val start = rel?.let { BerlinTime.parseIsoInstant(it) }
                val day = if (start == null && rel != null && rel.length >= 10) {
                    BerlinTime.parseIsoDate(rel.take(10))
                } else null
                add(AddonEntry(id, m.optString("type").ifBlank { type }, name, start, day))
                if (size >= 500) break
            }
        }
    }

    private fun tokens(s: String): Set<String> =
        s.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 && it !in noiseWords }
            .toSet()

    fun matchEntry(game: Game, entries: List<AddonEntry>): AddonEntry? {
        val hName = game.home?.name ?: return null
        val aName = game.away?.name ?: return null
        val hTokens = tokens(hName)
        val aTokens = tokens(aName)
        if (hTokens.isEmpty() || aTokens.isEmpty()) return null
        val gameDay = game.kickoff?.let { BerlinTime.tvDay(it) }
        return entries.firstOrNull { e ->
            val eTokens = tokens(e.name)
            val hasHome = hTokens.any { it in eTokens }
            val hasAway = aTokens.any { it in eTokens }
            if (!hasHome || !hasAway) return@firstOrNull false
            if (gameDay != null && e.day != null && e.day != gameDay) return@firstOrNull false
            if (game.kickoff != null && e.start != null) {
                val diff = kotlin.math.abs(e.start.epochSecond - game.kickoff.epochSecond)
                if (diff > 18 * 3600L) return@firstOrNull false
            }
            true
        }
    }

    fun parseStreams(json: String, addonName: String): List<Channel> {
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return emptyList()
        val arr = root.optJSONArray("streams") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                val url = s.optString("url").trim().takeIf { it.startsWith("https://") || it.startsWith("http://") } ?: continue
                val rawTitle = (s.optString("title").ifBlank { s.optString("name") }).replace("\n", " · ").trim()
                val label = cleanLabel(rawTitle, addonName)
                val headersObj = s.optJSONObject("behaviorHints")?.optJSONObject("proxyHeaders")?.optJSONObject("request")
                val headers = buildMap {
                    headersObj?.keys()?.forEach { k ->
                        val v = headersObj.optString(k)
                        if (v.isNotEmpty() && v.length <= 1000 && !v.contains('\r') && !v.contains('\n') &&
                            allowedHeaderName.matches(k) && k.lowercase() !in barredHeaders && size < 12
                        ) {
                            put(k, v)
                        }
                    }
                }
                val quality = when {
                    Regex("\\b(4k|2160p|uhd)\\b", RegexOption.IGNORE_CASE).containsMatchIn(rawTitle) -> "uhd"
                    Regex("\\b(1080p|fhd)\\b", RegexOption.IGNORE_CASE).containsMatchIn(rawTitle) -> "fhd"
                    Regex("\\b(720p|hd)\\b", RegexOption.IGNORE_CASE).containsMatchIn(rawTitle) -> "hd"
                    Regex("\\b(480p|sd)\\b", RegexOption.IGNORE_CASE).containsMatchIn(rawTitle) -> "sd"
                    else -> null
                }
                val lang = when {
                    Regex("\\b(en|eng|english|uk|us)\\b", RegexOption.IGNORE_CASE).containsMatchIn(rawTitle) -> "en"
                    Regex("\\b(de|ger|german)\\b", RegexOption.IGNORE_CASE).containsMatchIn(rawTitle) -> "de"
                    Regex("\\b(nl|dut|dutch)\\b", RegexOption.IGNORE_CASE).containsMatchIn(rawTitle) -> "nl"
                    Regex("\\b(es|spa|spanish)\\b", RegexOption.IGNORE_CASE).containsMatchIn(rawTitle) -> "es"
                    Regex("\\b(fr|fra|french)\\b", RegexOption.IGNORE_CASE).containsMatchIn(rawTitle) -> "fr"
                    else -> null
                }
                add(Channel(name = label, url = url, headers = headers, lang = lang, quality = quality, source = addonName))
                if (size >= 12) break
            }
        }
    }

    private fun cleanLabel(raw: String, fallback: String): String {
        val cleaned = raw
            .replace(Regex("\\[[^\\]]*\\]"), " ")
            .replace(Regex("[^\\p{L}\\p{N}\\s\\-:()/&+.']"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(34)
        return cleaned.ifBlank { fallback.ifBlank { "Addon stream" } }
    }
}

class AddonReader(baseClient: OkHttpClient) {
    private val http = baseClient.newBuilder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val cache = mutableMapOf<String, Pair<Instant, List<Channel>>>()

    private suspend fun get(url: String): String? = withContext(Dispatchers.IO) {
        if (!AddonService.addressAllowed(url)) return@withContext null
        runCatching {
            val req = Request.Builder().url(url).header("User-Agent", StubsClient.USER_AGENT).build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) null else resp.body?.string()
            }
        }.getOrNull()
    }

    suspend fun streamsFor(game: Game, links: List<AddonLink>): List<Channel> {
        if (links.isEmpty() || isAllDay(game)) return emptyList()
        val now = Instant.now()
        cache[game.tvgId]?.let { (at, list) ->
            if (now.epochSecond - at.epochSecond < 120) return list
        }
        val out = mutableListOf<Channel>()
        for (link in links) {
            val manifestUrl = if (link.url.endsWith("manifest.json")) link.url else "${link.url.trimEnd('/')}/manifest.json"
            val base = manifestUrl.removeSuffix("/manifest.json")
            val manifest = get(manifestUrl)?.let(AddonService::parseManifest) ?: continue
            val catalogs = AddonService.pickCatalogs(manifest.live, game.sport)
            for (cat in catalogs) {
                val catUrl = "$base/catalog/${cat.type}/${cat.id}.json"
                val entries = get(catUrl)?.let { AddonService.parseCatalog(it, cat.type) }.orEmpty()
                val match = AddonService.matchEntry(game, entries)
                    ?: get("$base/catalog/${cat.type}/${cat.id}/skip=100.json")
                        ?.let { AddonService.parseCatalog(it, cat.type) }
                        ?.let { AddonService.matchEntry(game, it) }
                    ?: continue
                val encodedId = withContext(Dispatchers.IO) { URLEncoder.encode(match.id, "UTF-8") }
                val streamJson = get("$base/stream/${match.type}/$encodedId.json") ?: continue
                out += AddonService.parseStreams(streamJson, manifest.name.ifBlank { link.name })
                break
            }
        }
        val deduped = deduplicatedChannels(out)
        cache[game.tvgId] = now to deduped
        return deduped
    }
}
