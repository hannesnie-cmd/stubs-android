package com.hannes.stubs.phone.core

import org.json.JSONObject

/**
 * Public source (EmbedSportex) helpers (port of `PublicStreams` in iOS `WatchEngine.swift`).
 * Never auto-played: always asks the user first before opening or resolving.
 */
data class PublicStream(
    val mediaUrl: String,
    val referer: String,
)

object PublicStreams {
    fun parsePlayers(o: JSONObject?): List<Channel> {
        if (o == null) return emptyList()
        val arr = o.optJSONArray("public_players") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val p = arr.optJSONObject(i) ?: continue
                val url = p.optString("url").trim().takeIf { it.startsWith("https://") } ?: continue
                val name = p.optString("name").trim().ifBlank { BrandDefaults.PUBLIC_SOURCE_NAME }
                add(Channel(name = name, url = url, isPublic = true))
            }
        }
    }

    fun isMediaUrl(url: String?): Boolean {
        if (url.isNullOrBlank() || !url.startsWith("https://")) return false
        val path = url.substringBefore('?').lowercase()
        return path.endsWith(".m3u8") || path.endsWith(".mpd") || path.endsWith(".ts")
    }
}
