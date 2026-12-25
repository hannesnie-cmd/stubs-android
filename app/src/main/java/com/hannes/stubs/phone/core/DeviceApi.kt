package com.hannes.stubs.phone.core

import org.json.JSONArray
import org.json.JSONObject

/**
 * A signed-in device (SPEC v11 "Any signed-in device", iOS DevicesView parity): change teams, connect a TV, let another
 * device in. The app token stands in for the private link's signature on `/me/<id>/<token>/…`.
 */
object DeviceCodes {
    private const val ALPHABET = "ACDEFGHJKMNPQRTUVWXY3479"
    const val TV_LENGTH = 6
    const val PASS_LENGTH = 8

    /** A typed code, tidied: upper case, without spaces or dashes. */
    fun normalize(raw: String): String = raw.uppercase().filter { !it.isWhitespace() && it != '-' }

    private fun valid(code: String, length: Int) = code.length == length && code.all { it in ALPHABET }

    fun validTv(code: String) = valid(code, TV_LENGTH)
    fun validPass(code: String) = valid(code, PASS_LENGTH)

    /** The phone's page for a one-time sign-in code, shown as a QR. */
    fun passPageUrl(origin: String, code: String) = "${origin.trimEnd('/')}/pair/in?c=$code"
}

/** The app's own links, offered on the Worker's /pair pages: stubs://signin?c=<pass> and stubs://pair?c=<tv code>. */
sealed interface DeviceLink {
    data class SignIn(val code: String) : DeviceLink
    data class PairTv(val code: String) : DeviceLink

    companion object {
        fun parse(raw: String): DeviceLink? {
            val uri = runCatching { java.net.URI(raw.trim()) }.getOrNull() ?: return null
            if (!uri.scheme.equals("stubs", ignoreCase = true)) return null
            val value = uri.rawQuery.orEmpty().split("&").firstOrNull { it.startsWith("c=") }?.substring(2) ?: return null
            val code = DeviceCodes.normalize(value)
            return when {
                uri.host.equals("signin", ignoreCase = true) && DeviceCodes.validPass(code) -> SignIn(code)
                uri.host.equals("pair", ignoreCase = true) && DeviceCodes.validTv(code) -> PairTv(code)
                else -> null
            }
        }
    }
}

/** The saved profile as the Change teams screen edits it. */
data class EditChoices(
    val sports: Set<SportOption>,
    val teams: List<CatalogTeam>,
    /** Null: leave each sport's saved "how good" bar as it is. */
    val bar: BigGamesBar? = null,
)

data class EditLoad(val start: JoinStart, val profile: JSONObject) {
    /** What the screen starts with. */
    fun choices(): EditChoices {
        val saved = profile.optJSONObject("sports") ?: JSONObject()
        val sports = SportOption.entries.filter { sp ->
            val c = saved.optJSONObject(sp.key)?.optString("coverage").orEmpty()
            c.isNotBlank() && c != "off"
        }.toSet()
        val arr = profile.optJSONArray("teams") ?: JSONArray()
        val teams = (0 until arr.length()).mapNotNull { i ->
            val t = arr.optJSONObject(i) ?: return@mapNotNull null
            val sport = t.optString("sport")
            val id = t.optString("espn_id")
            if (sport.isBlank() || id.isBlank()) return@mapNotNull null
            val known = start.teams.firstOrNull { it.sport == sport && it.id == id }
            CatalogTeam(id, sport, known?.name ?: t.optString("name", id), known?.league.orEmpty(), known?.abbr.orEmpty(),
                known?.full ?: t.optString("full", t.optString("name", id)))
        }
        return EditChoices(sports, teams)
    }

    /** The bar of the first chosen sport that has one, to show what is saved now. */
    fun savedBar(): BigGamesBar? {
        val saved = profile.optJSONObject("sports") ?: return null
        return choices().sports.firstNotNullOfOrNull { sp ->
            val key = saved.optJSONObject(sp.key)?.optString("bar")
            BigGamesBar.entries.firstOrNull { it.key == key }
        }
    }

    /**
     * The body of the edit save: the saved profile with the edited sports and teams laid over it. Sources, country, VPN
     * and logins are left out, so the Worker keeps them.
     */
    fun payload(choices: EditChoices): JSONObject {
        val body = JSONObject()
        for (k in listOf("name", "follow", "watch", "tv", "no_spoilers", "extras")) if (profile.has(k)) body.put(k, profile.get(k))
        val saved = profile.optJSONObject("sports") ?: JSONObject()
        val before = choices()
        val sports = JSONObject()
        for (entry in start.sports) {
            val old = saved.optJSONObject(entry.key)
            val oldLevel = old?.optString("coverage").orEmpty()
            val wasOn = oldLevel.isNotBlank() && oldLevel != "off"
            val option = SportOption.entries.firstOrNull { it.key == entry.key }
            val on = if (option != null) option in choices.sports else wasOn      // a sport this app doesn't list stays
            if (!on) continue
            val item = old?.let { JSONObject(it.toString()) } ?: JSONObject()
            val teamSport = entry.teamSport ?: entry.key
            val hasTeam = entry.teams && choices.teams.any { it.sport == teamSport }
            val hadTeam = entry.teams && before.teams.any { it.sport == teamSport }
            // keep the saved level, unless the sport is new or it gained its first team / lost its last one
            if (!wasOn || hasTeam != hadTeam) item.put("coverage", JoinApi.coverageFor(entry, hasTeam))
            if (entry.comps && !item.has("comps")) item.put("comps", JSONArray(entry.compSlugs))
            if (entry.bar) {
                if (choices.bar != null) item.put("bar", choices.bar.key)
                else if (!item.has("bar")) item.put("bar", BigGamesBar.WORTH_IT.key)
            }
            sports.put(entry.key, item)
        }
        body.put("sports", sports)
        // a team that stays keeps its saved entry (a club's "games" level)
        val oldTeams = profile.optJSONArray("teams") ?: JSONArray()
        val teams = JSONArray()
        for (t in choices.teams) {
            val old = (0 until oldTeams.length()).mapNotNull { oldTeams.optJSONObject(it) }
                .find { it.optString("sport") == t.sport && it.optString("espn_id") == t.id }
            teams.put(old ?: JSONObject().put("name", t.name).put("full", t.full.ifBlank { t.name }).put("sport", t.sport).put("espn_id", t.id))
        }
        body.put("teams", teams)
        return body
    }
}

/** The signed-in calls. Errors are [JoinError] codes, as in the join flow. */
class DeviceApi(private val client: StubsClient) {
    private suspend fun post(origin: String, path: String, body: JSONObject): Pair<String, JSONObject> {
        val (status, text) = try {
            client.postJsonText(origin.trimEnd('/') + path, body)
        } catch (e: java.io.IOException) {
            throw JoinError("offline")
        }
        val json = runCatching { JSONObject(text) }.getOrNull() ?: throw JoinError("generic")
        val error = json.optString("error")
        if (error.isNotBlank()) throw JoinError(error, json.optInt("max", 0).takeIf { it > 0 })
        if (status !in 200..299) throw JoinError("generic")
        return text to json
    }

    /** Whose Stubs this token is signed in to: (id, name). */
    suspend fun settings(origin: String, token: String): Pair<String, String> {
        val (_, o) = post(origin, "/pair/settings", JSONObject().put("token", token))
        val id = o.optString("id")
        if (id.isBlank()) throw JoinError("generic")
        return id to o.optString("name")
    }

    suspend fun load(origin: String, token: String): Pair<String, EditLoad> {
        val id = settings(origin, token).first
        val (text, o) = post(origin, "/me/$id/$token/load", JSONObject())
        val profile = o.optJSONObject("profile") ?: throw JoinError("generic")
        return id to EditLoad(JoinApi.parseStart(text), profile)
    }

    suspend fun save(origin: String, id: String, token: String, body: JSONObject) {
        post(origin, "/me/$id/$token/save", body)
    }

    suspend fun saveStoryKey(origin: String, token: String, key: String, remove: Boolean) {
        val (id, loaded) = load(origin, token)
        val body = JSONObject(loaded.profile.toString())
            .put("gemini_key", if (remove) "" else key.trim())
            .put("remove_gemini", remove)
        save(origin, id, token, body)
    }

    /** A one-time code that lets another device in (10 minutes). */
    suspend fun pass(origin: String, token: String): String {
        val code = post(origin, "/pair/pass", JSONObject().put("token", token)).second.optString("code")
        if (!DeviceCodes.validPass(code)) throw JoinError("generic")
        return code
    }

    /** This device's own app token for a one-time code. */
    suspend fun redeem(origin: String, code: String): String {
        val token = post(origin, "/pair/redeem", JSONObject().put("code", code)).second.optString("token")
        if (!FriendLinkParser.validAppToken(token)) throw JoinError("generic")
        return token
    }

    /** Connects the TV that shows [code] to this device's Stubs. */
    suspend fun pairTv(origin: String, code: String, token: String) {
        post(origin, "/pair", JSONObject().put("code", code).put("token", token))
    }

    companion object {
        fun message(e: Throwable): String = when ((e as? JoinError)?.code) {
            "not_signed_in" -> "This device isn't signed in to your Stubs any more."
            "pair_code" -> "That code isn't right, or it has expired."
            "pair_used" -> "That code is already used."
            "teams_max" -> "That's too many teams. Remove one to add another."
            "no_sport" -> "Pick at least one sport."
            "offline" -> "Couldn't reach Stubs. Check your connection and try again."
            else -> "Something went wrong. Try again."
        }
    }
}
