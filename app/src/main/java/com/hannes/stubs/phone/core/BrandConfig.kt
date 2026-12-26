package com.hannes.stubs.phone.core

import org.json.JSONObject

data class BrandConfig(
    val splashName: String = BrandDefaults.NAME,
    val splashTagline: String = BrandDefaults.TAGLINE,
    val tiers: Map<String, String> = BrandDefaults.tiers,
    val shortNames: Map<String, String> = BrandDefaults.shortNames,
    val matchupVersus: String = BrandDefaults.MATCHUP_VERSUS,
    val matchupAt: String = BrandDefaults.MATCHUP_AT,
    val awayFirstSports: Set<String> = BrandDefaults.AWAY_FIRST_SPORTS,
    val newsLabel: String = BrandDefaults.NEWS_LABEL,
    val quotes: Map<String, String> = BrandDefaults.quotes,
    val windowLabels: Map<String, String> = BrandDefaults.windowLabels,
    val windowMarkers: Map<String, String> = BrandDefaults.windowMarkers,
    val windowWords: Map<String, String> = BrandDefaults.windowWords,
    val channels: Map<String, String> = BrandDefaults.channels,
    val freetv: Map<String, String> = BrandDefaults.freetv,
    val player: Map<String, String> = BrandDefaults.player,
    val leaguesWords: Map<String, String> = BrandDefaults.leaguesWords,
    val leaguesStakes: Map<String, String> = BrandDefaults.leaguesStakes,
    val leaguesErrors: Map<String, String> = BrandDefaults.leaguesErrors,
    val leaguesSheet: Map<String, String> = BrandDefaults.leaguesSheet,
    val phoneWords: Map<String, String> = BrandDefaults.phoneWords,
    val stubPage: Map<String, String> = BrandDefaults.stubPage,
    val alwaysOn: Map<String, String> = BrandDefaults.alwaysOn,
    val alwaysOnPhone: Map<String, String> = BrandDefaults.alwaysOnPhone,
    val f1ColourHex: Long = BrandDefaults.F1_COLOUR_HEX,
) {
    fun short(name: String): String = shortNames[name] ?: name

    fun tierLabel(tier: String): String = (tiers[tier] ?: tier).uppercase()

    fun teamColour(sport: String, teamId: String): Long? =
        BrandDefaults.teamColoursBySportAndId[sport]?.get(teamId)

    fun phoneWord(key: String): String = phoneWords[key] ?: key

    fun alwaysWord(key: String): String = alwaysOnPhone[key] ?: alwaysOn[key] ?: key

    fun stubWord(key: String): String = stubPage[key] ?: key

    fun playerWord(key: String): String = player[key] ?: key

    fun languageName(code: String): String =
        player["lang_${code.lowercase()}"] ?: code.uppercase()

    fun qualityLabel(q: String): String? = player["quality_${q.lowercase()}"]

    fun fill(template: String, vararg pairs: Pair<String, Any>): String {
        var result = template
        for ((k, v) in pairs) {
            result = result.replace("{$k}", v.toString())
        }
        return result
    }

    fun applying(brandJson: String): BrandConfig {
        val root = runCatching { JSONObject(brandJson) }.getOrNull() ?: return this
        val newName = root.optString("name").takeIf { it.isNotBlank() } ?: splashName
        val newTagline = if (root.has("tagline")) root.optString("tagline", "") else splashTagline

        val newTiers = tiers.toMutableMap()
        root.optJSONObject("tiers")?.let { obj ->
            obj.keys().forEach { k ->
                obj.optJSONObject(k)?.optString("name")?.takeIf { it.isNotBlank() }?.let {
                    newTiers[k] = it
                }
            }
        }

        val newShorts = shortNames.toMutableMap()
        root.optJSONObject("short_names")?.let { obj ->
            obj.keys().forEach { k ->
                obj.optString(k).takeIf { it.isNotBlank() }?.let { newShorts[k] = it }
            }
        }

        var newAt = matchupAt
        var newVs = matchupVersus
        var newAway = awayFirstSports
        root.optJSONObject("matchup")?.let { m ->
            m.optString("at").takeIf { it.isNotBlank() }?.let { newAt = it }
            m.optString("versus").takeIf { it.isNotBlank() }?.let { newVs = it }
            m.optJSONArray("away_first")?.let { arr ->
                val s = mutableSetOf<String>()
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf { it.isNotBlank() }?.let { s.add(it) }
                }
                if (s.isNotEmpty()) newAway = s
            }
        }

        val newPlayer = player.toMutableMap()
        root.optJSONObject("player")?.let { p ->
            p.keys().forEach { k ->
                p.optString(k).takeIf { it.isNotBlank() }?.let { newPlayer[k] = it }
            }
        }

        val newLeagues = leaguesWords.toMutableMap()
        root.optJSONObject("leagues")?.let { lg ->
            lg.keys().forEach { k ->
                val v = lg.opt(k)
                if (v is String && v.isNotBlank()) newLeagues[k] = v
            }
        }

        val newAlways = alwaysOn.toMutableMap()
        root.optJSONObject("always_on")?.let { ao ->
            ao.keys().forEach { k ->
                val v = ao.opt(k)
                if (v is String && v.isNotBlank()) newAlways[k] = v
            }
        }

        val newPhone = phoneWords.toMutableMap()
        root.optJSONObject("phone")?.let { pw ->
            pw.keys().forEach { k ->
                val v = pw.opt(k)
                if (v is String && v.isNotBlank()) newPhone[k] = v
            }
        }

        return copy(
            splashName = newName,
            splashTagline = newTagline,
            tiers = newTiers,
            shortNames = newShorts,
            matchupAt = newAt,
            matchupVersus = newVs,
            awayFirstSports = newAway,
            player = newPlayer,
            leaguesWords = newLeagues,
            alwaysOn = newAlways,
            phoneWords = newPhone,
        )
    }
}

fun brandUrl(playlistUrl: String): String = playlistBase(playlistUrl) + "brand.json"
