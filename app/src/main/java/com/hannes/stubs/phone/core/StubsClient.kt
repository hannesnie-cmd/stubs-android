package com.hannes.stubs.phone.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class StubsLoadException(val statusCode: Int, message: String) : IOException(message)

class StubsClient(
    private val http: OkHttpClient,
) : JoinGateway {
    companion object {
        const val USER_AGENT = "StubsAndroid/1"
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    }

    private suspend fun getText(url: String): String = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .get()
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw StubsLoadException(resp.code, "HTTP ${resp.code}")
            }
            resp.body?.string().orEmpty()
        }
    }

    private suspend fun postJson(url: String, body: JSONObject): Int = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .post(body.toString().toRequestBody(JSON_MEDIA))
            .build()
        http.newCall(req).execute().use { it.code }
    }

    /** POST a JSON body and return (status, body text). Join calls report errors as codes in the body, so no throw on 4xx. */
    suspend fun postJsonText(url: String, body: JSONObject): Pair<Int, String> = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .post(body.toString().toRequestBody(JSON_MEDIA))
            .build()
        http.newCall(req).execute().use { it.code to it.body?.string().orEmpty() }
    }

    override suspend fun joinStart(origin: String, code: String): JoinStart = joinCall("$origin/join/start", JSONObject().put("code", code), JoinApi::parseStart)

    override suspend fun joinSave(origin: String, payload: JSONObject): JoinSaved = joinCall("$origin/join/save", payload, JoinApi::parseSaved)

    override suspend fun joinStatus(origin: String, id: String, sig: String): JoinStatus =
        joinCall("$origin/me/$id/$sig/status", JSONObject(), JoinApi::parseStatus)

    private suspend fun <T> joinCall(url: String, body: JSONObject, parse: (String) -> T): T {
        val (_, text) = try {
            postJsonText(url, body)
        } catch (e: java.io.IOException) {
            throw JoinError("offline")
        }
        return parse(text)
    }

    /** `<origin>/phone/version.json` -> the newest published version, or null (none yet / offline). */
    suspend fun latestVersion(origin: String): PhoneVersion? = runCatching {
        PhoneVersion.parse(getText("${origin.trimEnd('/')}/phone/version.json"), origin)
    }.getOrNull()

    suspend fun loadGames(playlistUrl: String): LoadedGames {
        return try {
            val json = getText(myGamesJsonUrl(playlistUrl))
            parseMyGamesList(json, playlistUrl)
        } catch (_: Exception) {
            val m3u = getText(playlistUrl)
            val guide = runCatching { parseGuideXml(getText(guideUrl(playlistUrl))) }.getOrDefault(emptyMap())
            LoadedGames(games = parsePlaylistM3u(m3u, guide), fromJson = false)
        }
    }

    suspend fun loadBrand(playlistUrl: String, current: BrandConfig = BrandConfig()): BrandConfig {
        val json = runCatching { getText(brandUrl(playlistUrl)) }.getOrNull() ?: return current
        return current.applying(json)
    }

    suspend fun loadHeroArt(playlistUrl: String): HeroArtIndex? {
        val origin = workerOrigin(playlistUrl) ?: return null
        val json = runCatching { getText("$origin/hero-art/index.json") }.getOrNull() ?: return null
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return null
        val arr = root.optJSONArray("files") ?: return null
        val versions = root.optJSONObject("v")
        val files = mutableMapOf<String, String>()
        for (i in 0 until arr.length()) {
            val name = arr.optString(i).takeIf { it.isNotBlank() } ?: continue
            files[name] = versions?.optString(name).orEmpty()
        }
        return if (files.isEmpty()) null else HeroArtIndex(origin = origin, files = files)
    }

    suspend fun loadLeagues(playlistUrl: String): LeaguesData {
        val json = getText(leaguesUrl(playlistUrl))
        return parseLeaguesJson(json, playlistUrl)
    }

    suspend fun loadTable(playlistUrl: String, slug: String): CompetitionTable {
        val url = tableUrl(playlistUrl, slug) ?: throw StubsLoadException(404, "No table available")
        val json = getText(url)
        return parseCompetitionTableJson(json, playlistUrl)
    }

    suspend fun loadBriefing(playlistUrl: String, game: Game): Briefing? {
        val url = briefingUrl(playlistUrl, game) ?: return null
        val json = getText(url)
        return parseBriefingJson(json)
    }

    suspend fun toggleStar(playlistUrl: String, gameId: String, star: Boolean): Boolean {
        val url = playlistBase(playlistUrl) + "star"
        val payload = JSONObject().put("id", gameId).put("star", star)
        val code = runCatching { postJson(url, payload) }.getOrDefault(0)
        return code in 200..299
    }
}
