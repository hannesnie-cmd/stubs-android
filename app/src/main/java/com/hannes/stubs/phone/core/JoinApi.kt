package com.hannes.stubs.phone.core

import org.json.JSONArray
import org.json.JSONObject

/**
 * The Worker's friend join API (`POST /join/start`, `POST /join/save`, `POST /me/<id>/<sig>/status`), the same
 * calls the iOS app makes (ios-app Onboarding.swift). Errors are codes ({"error":"bad_code"}), never text; [JoinError]
 * carries the code and [JoinMessages] turns it into a sentence.
 */
class JoinError(val code: String, val max: Int? = null) : Exception(code)

/** One sport the Worker offers (join_options.sports). */
data class JoinSport(
    val key: String,
    val coverage: List<String>,
    val default: String,
    val teams: Boolean,
    val teamSport: String?,
    val maxTeams: Int,
    val comps: Boolean,
    val compSlugs: List<String>,
    val bar: Boolean,
)

/** A team from the Worker's search list (signup_teams: s, i, n, f, l, a). */
data class JoinTeam(val sport: String, val id: String, val name: String, val full: String, val league: String, val abbr: String)

data class JoinStart(val sports: List<JoinSport>, val teams: List<JoinTeam>)

data class JoinSaved(val id: String, val sig: String, val token: String)

data class JoinStatus(val hasCalendar: Boolean, val buildAt: String?)

/** What the invite screen accepted: the Worker origin and the invite code. */
data class InviteInput(val origin: String, val code: String)

/** The three join calls, so tests can swap in a fake. [StubsClient] is the real one. */
interface JoinGateway {
    suspend fun joinStart(origin: String, code: String): JoinStart
    suspend fun joinSave(origin: String, payload: JSONObject): JoinSaved
    suspend fun joinStatus(origin: String, id: String, sig: String): JoinStatus
}

/** The account a finished join made: kept so the app can show their games and open their settings link. */
data class JoinSession(val origin: String, val id: String, val sig: String, val token: String) {
    val settingsLink: String get() = "${origin.trimEnd('/')}/me/$id/$sig"
}

object JoinApi {
    /** A bare code, or a link such as `https://<worker>/join?code=…`. Null when it is neither. */
    fun parseInviteInput(raw: String, defaultOrigin: String = BrandDefaults.DEFAULT_WORKER_ORIGIN): InviteInput? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("https://")) {
            val origin = FriendLinkParser.workerOrigin(trimmed) ?: return null
            val query = trimmed.substringAfter('?', "").substringBefore('#')
            val code = query.split("&").mapNotNull {
                val eq = it.indexOf('=')
                if (eq > 0 && it.substring(0, eq) == "code") java.net.URLDecoder.decode(it.substring(eq + 1), "UTF-8").trim() else null
            }.firstOrNull()
            return if (code.isNullOrEmpty()) null else InviteInput(origin, code)
        }
        if (trimmed.contains(' ') || trimmed.contains('/')) return null
        val origin = FriendLinkParser.workerOrigin(defaultOrigin) ?: return null
        return InviteInput(origin, trimmed)
    }

    fun parseStart(text: String): JoinStart {
        val root = runCatching { JSONObject(text) }.getOrNull() ?: throw JoinError("generic")
        errorOf(root)?.let { throw it }
        val opts = root.optJSONObject("options") ?: throw JoinError("generic")
        val sports = mutableListOf<JoinSport>()
        val arr = opts.optJSONArray("sports") ?: JSONArray()
        for (i in 0 until arr.length()) {
            val e = arr.optJSONObject(i) ?: continue
            val key = e.optString("key")
            if (key.isBlank()) continue
            val cov = strings(e.optJSONArray("coverage"))
            val groups = e.optJSONObject("groups")
            val slugs = mutableListOf<String>()
            groups?.keys()?.forEach { g -> slugs += strings(groups.optJSONArray(g)) }
            sports += JoinSport(
                key = key,
                coverage = cov,
                default = e.optString("default").ifBlank { cov.firstOrNull { it != "off" } ?: "off" },
                teams = e.optBoolean("teams"),
                teamSport = e.optString("team_sport").ifBlank { null },
                maxTeams = e.optInt("max_teams", 0),
                comps = e.optBoolean("comps"),
                compSlugs = slugs,
                bar = e.optBoolean("bar"),
            )
        }
        val teams = mutableListOf<JoinTeam>()
        val ta = root.optJSONArray("teams") ?: JSONArray()
        for (i in 0 until ta.length()) {
            val t = ta.optJSONObject(i) ?: continue
            val s = t.optString("s")
            val n = t.optString("n")
            val id = t.opt("i")?.toString()?.takeIf { it.matches(Regex("\\d{1,8}")) }
            if (s.isBlank() || n.isBlank() || id == null) continue
            teams += JoinTeam(s, id, n, t.optString("f").ifBlank { n }, t.optString("l"), t.optString("a"))
        }
        return JoinStart(sports, teams)
    }

    fun parseSaved(text: String): JoinSaved {
        val root = runCatching { JSONObject(text) }.getOrNull() ?: throw JoinError("generic")
        errorOf(root)?.let { throw it }
        val id = root.optString("id")
        val sig = root.optString("sig")
        val token = root.optString("token")
        if (id.isBlank() || sig.isBlank() || !FriendLinkParser.validAppToken(token)) throw JoinError("generic")
        return JoinSaved(id, sig, token)
    }

    fun parseStatus(text: String): JoinStatus {
        val root = runCatching { JSONObject(text) }.getOrNull() ?: throw JoinError("generic")
        errorOf(root)?.let { throw it }
        return JoinStatus(root.optBoolean("has_calendar"), root.optString("build_at").ifBlank { null })
    }

    /** The profile the Worker's `/join/save` checks (src/friends.py parse_profile). Never holds a login or a key. */
    fun buildPayload(code: String, draft: OnboardingDraft, catalogue: List<JoinSport>): JSONObject {
        val chosen = draft.selectedSports.mapNotNull { sp -> catalogue.firstOrNull { it.key == sp.key } }
        val teams = JSONArray()
        draft.selectedTeams.forEach { t ->
            teams.put(JSONObject().put("name", t.name).put("full", t.full.ifBlank { t.name }).put("sport", t.sport).put("espn_id", t.id))
        }
        val sports = JSONObject()
        for (entry in chosen) {
            val hasTeam = entry.teams && draft.selectedTeams.any { it.sport == (entry.teamSport ?: entry.key) }
            val item = JSONObject().put("coverage", coverageFor(entry, hasTeam))
            if (entry.comps) item.put("comps", JSONArray(entry.compSlugs))
            if (entry.bar) item.put("bar", draft.bigGamesBar.key)
            sports.put(entry.key, item)
        }
        return JSONObject()
            .put("code", code)
            .put("name", draft.name.trim())
            .put("teams", teams)
            .put("sports", sports)
            .put("no_spoilers", draft.hideSpoilers)
            .put("watch", JSONObject()
                .put("mode", if (draft.broadcastModeLocal) "local" else "language")
                .put("lang", draft.primaryLanguage))
            .put("defer_build", false)
    }

    /** With a team of this sport: the "teams plus big games" level; without one: all big games. Others: the default. */
    fun coverageFor(entry: JoinSport, hasTeam: Boolean): String {
        val levels = entry.coverage.filter { it != "off" }
        if (entry.teams) {
            if (hasTeam) {
                levels.firstOrNull { it.endsWith("_plus") }?.let { return it }
                levels.firstOrNull { it.endsWith("_only") }?.let { return it }
            } else {
                levels.firstOrNull { it == "big" }?.let { return it }
            }
        } else if (entry.key == "f1") {
            levels.firstOrNull { it == "quali" }?.let { return it }
        }
        return if (entry.default in levels) entry.default else levels.firstOrNull() ?: "off"
    }

    private fun strings(a: JSONArray?): List<String> =
        if (a == null) emptyList() else (0 until a.length()).mapNotNull { a.optString(it).takeIf { s -> s.isNotBlank() } }

    private fun errorOf(root: JSONObject): JoinError? {
        val err = root.optString("error")
        return if (err.isBlank()) null else JoinError(err, root.optInt("max", 0).takeIf { it > 0 })
    }
}

object JoinMessages {
    fun text(e: Throwable): String = when ((e as? JoinError)?.code) {
        "bad_code" -> "That invite code didn't work. Check the message you were sent."
        "closed" -> "Sign-ups are closed right now."
        "full" -> "Stubs is full at the moment."
        "not_ready" -> "Stubs isn't ready yet. Try again in a few minutes."
        "name" -> "Add a first name so I know what to call you."
        "no_sport" -> "Pick at least one sport."
        "teams_max" -> "That's too many teams. Remove one to add another."
        "offline", null -> "Couldn't reach Stubs. Check your connection and try again."
        else -> "Something went wrong. Try again."
    }
}
