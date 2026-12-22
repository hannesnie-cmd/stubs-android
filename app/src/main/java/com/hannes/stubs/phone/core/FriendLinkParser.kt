package com.hannes.stubs.phone.core

import java.net.URI
import java.net.URLDecoder

/**
 * Friend app-link & pairing token parser (1:1 parity with iOS `Pairing.swift` & `OnboardingFlow.parseExistingSignIn`).
 *
 * Accepts:
 * - Friend app link:      `https://<worker>/app/#t=<token>` (or `?t=<token>`)
 * - Friend portal/m3u:    `https://<worker>/p/<token>` or `https://<worker>/p/<token>/mygames.m3u`
 * - Custom scheme link:   `stubs://open?t=<token>` or `stubs://open?url=<encoded>`
 * - Personal playlist:    `https://<worker>/<path>/mygames.m3u`
 * - Bare 32–64 char token (resolved against [BrandDefaults.DEFAULT_WORKER_ORIGIN])
 */
object FriendLinkParser {
    private val TOKEN_REGEX = Regex("^[A-Za-z0-9]{32,64}$")

    sealed interface ExistingSignIn {
        data class FriendToken(val origin: String, val token: String) : ExistingSignIn {
            val playlistUrl: String get() = friendPlaylistUrl(origin, token)
        }

        data class PersonalPlaylist(val url: String) : ExistingSignIn

        /** A one-time code from another signed-in device. */
        data class PassCode(val code: String) : ExistingSignIn
    }

    fun validAppToken(token: String?): Boolean =
        token != null && TOKEN_REGEX.matches(token.trim())

    fun friendPlaylistUrl(origin: String, token: String): String =
        "${origin.trimEnd('/')}/p/$token/$PLAYLIST_FILE"

    fun workerOrigin(url: String): String? {
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return null
        if (uri.scheme != "https" || uri.host.isNullOrBlank() || uri.userInfo != null) return null
        return if (uri.port > 0) "https://${uri.host}:${uri.port}" else "https://${uri.host}"
    }

    fun parseExistingSignIn(
        raw: String,
        defaultOrigin: String = BrandDefaults.DEFAULT_WORKER_ORIGIN,
    ): ExistingSignIn? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null

        // 0. A typed one-time code (8 characters)
        val typed = DeviceCodes.normalize(trimmed)
        if (DeviceCodes.validPass(typed)) return ExistingSignIn.PassCode(typed)

        // 1. Bare app token
        if (validAppToken(trimmed)) {
            val origin = workerOrigin(defaultOrigin) ?: return null
            return ExistingSignIn.FriendToken(origin = origin, token = trimmed)
        }

        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null

        // 2. Custom stubs:// deep link
        if (uri.scheme.equals("stubs", ignoreCase = true)) {
            val params = parseParams(uri.rawQuery) + parseParams(uri.rawFragment)
            params["url"]?.let { nested ->
                return parseExistingSignIn(nested, defaultOrigin)
            }
            val tok = params["t"] ?: params["token"]
            if (validAppToken(tok)) {
                val origin = params["origin"]?.let(::workerOrigin) ?: workerOrigin(defaultOrigin) ?: return null
                return ExistingSignIn.FriendToken(origin = origin, token = tok!!.trim())
            }
            return null
        }

        // 3. HTTPS Worker links
        val origin = workerOrigin(trimmed) ?: return null

        // The phone page of a one-time code: https://<worker>/pair/in?c=<code>
        if (uri.path == "/pair/in") {
            val code = DeviceCodes.normalize(parseParams(uri.rawQuery)["c"].orEmpty())
            return if (DeviceCodes.validPass(code)) ExistingSignIn.PassCode(code) else null
        }

        // 3a. Friend app link: https://<worker>/app/#t=<token> or ?t=<token>
        val fragParams = parseParams(uri.rawFragment)
        val queryParams = parseParams(uri.rawQuery)
        val paramToken = fragParams["t"] ?: queryParams["t"] ?: fragParams["token"] ?: queryParams["token"]
        if (validAppToken(paramToken)) {
            return ExistingSignIn.FriendToken(origin = origin, token = paramToken!!.trim())
        }

        // 3b. Friend playlist/portal link: https://<worker>/p/<token>/...
        val segs = uri.path.orEmpty().split("/").filter { it.isNotEmpty() }
        if (segs.size >= 2 && segs[0] == "p" && validAppToken(segs[1])) {
            return ExistingSignIn.FriendToken(origin = origin, token = segs[1])
        }

        // 3c. Personal Worker playlist URL (must have a path, e.g. /<secret>/mygames.m3u)
        if (segs.isNotEmpty() && (trimmed.endsWith(PLAYLIST_FILE) || trimmed.endsWith("mygames.json"))) {
            return ExistingSignIn.PersonalPlaylist(trimmed)
        }

        return null
    }

    private fun parseParams(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        val out = LinkedHashMap<String, String>()
        for (part in raw.split("&")) {
            val eq = part.indexOf('=')
            if (eq <= 0) continue
            val k = decode(part.substring(0, eq))
            val v = decode(part.substring(eq + 1))
            if (k.isNotEmpty() && v.isNotEmpty()) out[k] = v
        }
        return out
    }

    private fun decode(s: String): String =
        runCatching { URLDecoder.decode(s, "UTF-8") }.getOrDefault(s)
}
