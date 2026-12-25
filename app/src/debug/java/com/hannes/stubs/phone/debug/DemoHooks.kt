package com.hannes.stubs.phone.debug

import android.content.Context
import com.hannes.stubs.phone.core.*
import java.time.Instant

/**
 * Debug-only Demo Data ported from `ios-app/App/Demo/DemoData.swift`, using bundled `assets/demo_art/`
 * images, league logos, `briefing-ajax.json`, `briefing-nfl.json`, and real Apple/Mux HLS test streams.
 */
object DemoHooks {
    val isAvailable: Boolean = true

    private const val ASSET_BASE = "file:///android_asset/demo_art"
    private const val STREAM_EN = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8"
    private const val STREAM_DE = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    private const val STREAM_GONE = "https://test-streams.mux.dev/stubs-missing/index.m3u8"

    fun loadDemoBundle(context: Context): DemoBundle {
        val now = Instant.now()
        val liveStart = now.minusSeconds(25 * 60)
        val liveEnd = now.plusSeconds(80 * 60)
        val later1 = now.plusSeconds(2 * 3600)
        val later2 = now.plusSeconds(4 * 3600)
        val tomorrow1 = now.plusSeconds(26 * 3600)
        val tomorrow2 = now.plusSeconds(29 * 3600)

        val games = listOf(
            Game(
                tvgId = "espn-704512",
                title = "Bayern Munich v Borussia Dortmund",
                channel = Channel("Sky Sport Bundesliga 1 UHD", STREAM_DE, lang = "de", quality = "fhd"),
                copies = listOf(
                    Channel("Sky Sport Bundesliga 1 UHD", STREAM_DE, lang = "de", quality = "fhd"),
                    Channel("ESPN+ English", STREAM_EN, lang = "en", quality = "hd"),
                    Channel("Backup Feed (404 Test)", STREAM_GONE, lang = "de", quality = "sd"),
                ),
                mine = true,
                marker = BrandDefaults.MY_TEAM_MARKER,
                kickoff = liveStart,
                end = liveEnd,
                liveInName = true,
                sport = "soccer",
                competition = "Bundesliga",
                competitionShort = "BUNDESLIGA",
                competitionKey = "bl1",
                tier = "make_time",
                home = Team(id = "132", name = "Bayern Munich"),
                away = Team(id = "124", name = "Borussia Dortmund"),
                homeAbbr = "FCB",
                awayAbbr = "BVB",
                background = "$ASSET_BASE/bl1-bg.webp",
                venue = "Allianz Arena",
                broadcaster = "Sky Sport",
                summary = "Der Klassiker with top spot on the line. Bayern unbeaten at home; Dortmund riding five straight wins.",
                briefing = true,
                hero = true,
            ),
            Game(
                tvgId = "espn-704889",
                title = "Ajax v Feyenoord",
                channel = Channel("ESPN NL 1", STREAM_EN, lang = "nl", quality = "fhd"),
                copies = listOf(
                    Channel("ESPN NL 1", STREAM_EN, lang = "nl", quality = "fhd"),
                    Channel("Golazo English", STREAM_DE, lang = "en", quality = "hd"),
                ),
                mine = true,
                marker = BrandDefaults.MY_TEAM_MARKER,
                kickoff = later1,
                end = later1.plusSeconds(110 * 60),
                sport = "soccer",
                competition = "Eredivisie",
                competitionShort = "EREDIVISIE",
                competitionKey = "ere",
                tier = "make_time",
                home = Team(id = "139", name = "Ajax"),
                away = Team(id = "142", name = "Feyenoord"),
                homeAbbr = "AJA",
                awayAbbr = "FEY",
                background = "$ASSET_BASE/sa-bg.webp",
                venue = "Johan Cruijff ArenA",
                broadcaster = "ESPN NL",
                summary = "De Klassieker in Amsterdam. Two points separate them in the race for Champions League football.",
                briefing = true,
                hero = true,
            ),
            Game(
                tvgId = "espn-401671820",
                title = "Miami Dolphins @ Buffalo Bills",
                channel = Channel("CBS · NFL Network", STREAM_EN, lang = "en", quality = "fhd"),
                copies = listOf(
                    Channel("CBS · NFL Network", STREAM_EN, lang = "en", quality = "fhd"),
                    Channel("RTL NFL DE", STREAM_DE, lang = "de", quality = "hd"),
                ),
                mine = true,
                marker = BrandDefaults.MY_TEAM_MARKER,
                kickoff = later2,
                end = later2.plusSeconds(3 * 3600),
                sport = "nfl",
                competition = "NFL",
                competitionShort = "NFL",
                competitionKey = "nfl",
                tier = "make_time",
                home = Team(id = "2", name = "Buffalo Bills"),
                away = Team(id = "15", name = "Miami Dolphins"),
                homeAbbr = "BUF",
                awayAbbr = "MIA",
                background = "$ASSET_BASE/efl-bg.webp",
                venue = "Highmark Stadium",
                broadcaster = "CBS",
                summary = "AFC East showdown under the lights in Orchard Park. Division lead and wild-card tiebreakers at stake.",
                briefing = true,
                hero = true,
            ),
            Game(
                tvgId = "espn-705110",
                title = "Arsenal v Liverpool",
                channel = Channel("Sky Sports Premier League", STREAM_EN, lang = "en", quality = "fhd"),
                copies = listOf(Channel("Sky Sports Premier League", STREAM_EN, lang = "en", quality = "fhd")),
                kickoff = tomorrow1,
                end = tomorrow1.plusSeconds(110 * 60),
                sport = "soccer",
                competition = "Premier League",
                competitionShort = "PREMIER LEAGUE",
                competitionKey = "epl",
                tier = "make_time",
                home = Team(id = "359", name = "Arsenal"),
                away = Team(id = "364", name = "Liverpool"),
                homeAbbr = "ARS",
                awayAbbr = "LIV",
                venue = "Emirates Stadium",
                broadcaster = "Sky Sports",
                summary = "Title-race six-pointer in North London.",
                briefing = true,
            ),
            Game(
                tvgId = "espn-705204",
                title = "Real Madrid v Barcelona",
                channel = Channel("DAZN LaLiga", STREAM_DE, lang = "en", quality = "fhd"),
                copies = listOf(Channel("DAZN LaLiga", STREAM_DE, lang = "en", quality = "fhd")),
                kickoff = tomorrow2,
                end = tomorrow2.plusSeconds(110 * 60),
                sport = "soccer",
                competition = "LaLiga",
                competitionShort = "LALIGA",
                competitionKey = "laliga",
                tier = "worth_it",
                home = Team(id = "86", name = "Real Madrid"),
                away = Team(id = "83", name = "Barcelona"),
                homeAbbr = "RMA",
                awayAbbr = "BAR",
                venue = "Santiago Bernabéu",
                broadcaster = "DAZN",
                summary = "El Clásico under the Bernabéu roof.",
                briefing = false,
            ),
        )

        val heroArt = HeroArtIndex(
            origin = ASSET_BASE,
            files = mapOf(
                "bl1-bg.webp" to "1",
                "efl-bg.webp" to "1",
                "sa-bg.webp" to "1",
                "bl1-logo.png" to "1",
                "epl-logo.png" to "1",
                "ere-logo.png" to "1",
                "nfl-logo.png" to "1",
                "laliga-logo.png" to "1",
                "ucl-logo.png" to "1",
                "f1-logo.png" to "1",
                "dfb-logo.png" to "1",
                "euro-logo.png" to "1",
                "unl-logo.png" to "1",
            ),
        )

        val leagues = LeaguesData(
            builtAt = now,
            rows = listOf(
                LgRow(
                    slug = "ger.1",
                    label = "Bundesliga",
                    logo = "$ASSET_BASE/bl1-logo.png",
                    mine = true,
                    worth = 2,
                    back = null,
                    items = listOf(
                        LgItem.SingleGame(
                            LgGame(
                                id = "espn-704512",
                                league = "ger.1",
                                kickoff = liveStart,
                                end = liveEnd,
                                home = LgSide("FCB", "Bayern Munich", "Bayern", 0xFFDC052D, null),
                                away = LgSide("BVB", "Borussia Dortmund", "Dortmund", 0xFFFDE100, null),
                                tier = "make_time",
                                stakes = "title",
                                why = "1st v 2nd — Der Klassiker for top spot.",
                                starred = true,
                            )
                        ),
                        LgItem.SingleGame(
                            LgGame(
                                id = "demo-bl1-2",
                                league = "ger.1",
                                kickoff = tomorrow1,
                                end = tomorrow1.plusSeconds(110 * 60),
                                home = LgSide("B04", "Bayer Leverkusen", "Leverkusen", 0xFFE32221, null),
                                away = LgSide("SGE", "Eintracht Frankfurt", "Frankfurt", 0xFFE1000F, null),
                                tier = "worth_it",
                                stakes = "europe",
                                why = "Champions League spots separated by one point.",
                            )
                        ),
                        LgItem.Slot(
                            LgSlot(
                                id = "demo-bl1-slot",
                                league = "ger.1",
                                kickoff = tomorrow1,
                                end = tomorrow1.plusSeconds(110 * 60),
                                konferenz = LgKonferenz(
                                    window = "bl1-sat-1530",
                                    label = "Bundesliga Konferenz",
                                    play = "",
                                    inIptv = true,
                                ),
                                games = listOf(
                                    LgGame(
                                        id = "demo-slot-1",
                                        league = "ger.1",
                                        kickoff = tomorrow1,
                                        end = tomorrow1.plusSeconds(110 * 60),
                                        home = LgSide("FCU", "1. FC Union Berlin", "Union", 0xFFEB1923, null),
                                        away = LgSide("RBL", "RB Leipzig", "Leipzig", 0xFFDD0741, null),
                                        tier = "worth_it",
                                        stakes = "europe",
                                    ),
                                    LgGame(
                                        id = "demo-slot-2",
                                        league = "ger.1",
                                        kickoff = tomorrow1,
                                        end = tomorrow1.plusSeconds(110 * 60),
                                        home = LgSide("SCF", "SC Freiburg", "Freiburg", 0xFF3C3C3C, null),
                                        away = LgSide("BMG", "Borussia Mönchengladbach", "Gladbach", 0xFF1D9053, null),
                                        tier = "worth_it",
                                    ),
                                    LgGame(
                                        id = "demo-slot-3",
                                        league = "ger.1",
                                        kickoff = tomorrow1,
                                        end = tomorrow1.plusSeconds(110 * 60),
                                        home = LgSide("VFB", "VfB Stuttgart", "Stuttgart", 0xFFE32219, null),
                                        away = LgSide("WOB", "VfL Wolfsburg", "Wolfsburg", 0xFF65B32E, null),
                                    ),
                                ),
                                face = 3,
                                more = 0,
                            )
                        ),
                    ),
                ),
                LgRow(
                    slug = "ita.1",
                    label = "Serie A",
                    logo = "$ASSET_BASE/sa-logo.png",
                    mine = false,
                    worth = 0,
                    back = BerlinTime.localDay(now).plusDays(12),
                    items = emptyList(),
                    pause = LgBreak(
                        kind = LgBreak.Kind.WINTER,
                        last = BerlinTime.localDay(now).minusDays(4),
                        nextRound = "Matchday 19",
                        first = listOf(
                            LgGame(
                                id = "demo-sa-back-1",
                                league = "ita.1",
                                kickoff = now.plusSeconds(12L * 86_400),
                                end = now.plusSeconds(12L * 86_400 + 6600),
                                home = LgSide("INT", "Inter Milan", "Inter", 0xFF0068A8, null),
                                away = LgSide("MIL", "AC Milan", "Milan", 0xFFFB090B, null),
                                round = "Matchday 19",
                                tier = "make_time",
                                stakes = "derby",
                            )
                        ),
                    ),
                ),
                LgRow(
                    slug = "eng.1",
                    label = "Premier League",
                    logo = "$ASSET_BASE/epl-logo.png",
                    mine = false,
                    worth = 1,
                    back = null,
                    items = listOf(
                        LgItem.SingleGame(
                            LgGame(
                                id = "espn-705110",
                                league = "eng.1",
                                kickoff = tomorrow1,
                                end = tomorrow1.plusSeconds(110 * 60),
                                home = LgSide("ARS", "Arsenal", "Arsenal", 0xFFEF0107, null),
                                away = LgSide("LIV", "Liverpool", "Liverpool", 0xFFC8102E, null),
                                tier = "make_time",
                                stakes = "title",
                                why = "Title-race six-pointer in North London.",
                            )
                        ),
                    ),
                ),
                LgRow(
                    slug = "nfl",
                    label = "NFL",
                    logo = "$ASSET_BASE/nfl-logo.png",
                    mine = true,
                    worth = 1,
                    back = null,
                    items = listOf(
                        LgItem.SingleGame(
                            LgGame(
                                id = "espn-401671820",
                                league = "nfl",
                                kickoff = later2,
                                end = later2.plusSeconds(3 * 3600),
                                home = LgSide("BUF", "Buffalo Bills", "Bills", 0xFF00338D, null),
                                away = LgSide("MIA", "Miami Dolphins", "Dolphins", 0xFF008E97, null),
                                tier = "make_time",
                                stakes = "derby",
                                why = "AFC East prime-time showdown.",
                                sport = "nfl",
                                at = "@",
                                starred = true,
                            )
                        ),
                    ),
                ),
            ),
        )

        val tables = mapOf(
            "ger.1" to CompetitionTable(
                slug = "ger.1",
                sport = "soccer",
                name = "Bundesliga",
                groups = listOf(
                    StandingsGroup(
                        id = "bl1-main",
                        name = "League Table",
                        rows = listOf(
                            StandingsRow("132", 1, "Bayern Munich", "FCB", played = 24, won = 18, drawn = 4, lost = 2, gd = 44, points = 58, zoneColor = 0xFF2ECC71),
                            StandingsRow("124", 2, "Borussia Dortmund", "BVB", played = 24, won = 17, drawn = 4, lost = 3, gd = 31, points = 55, zoneColor = 0xFF2ECC71),
                            StandingsRow("131", 3, "Bayer Leverkusen", "B04", played = 24, won = 15, drawn = 6, lost = 3, gd = 26, points = 51, zoneColor = 0xFF2ECC71),
                            StandingsRow("125", 4, "Eintracht Frankfurt", "SGE", played = 24, won = 14, drawn = 5, lost = 5, gd = 18, points = 47, zoneColor = 0xFF2ECC71),
                            StandingsRow("598", 5, "1. FC Union Berlin", "FCU", played = 24, won = 12, drawn = 6, lost = 6, gd = 9, points = 42, zoneColor = 0xFF3498DB),
                        ),
                    )
                ),
            ),
            "eng.1" to CompetitionTable(
                slug = "eng.1",
                sport = "soccer",
                name = "Premier League",
                groups = listOf(
                    StandingsGroup(
                        id = "epl-main",
                        name = "League Table",
                        rows = listOf(
                            StandingsRow("364", 1, "Liverpool", "LIV", played = 28, won = 20, drawn = 6, lost = 2, gd = 39, points = 66, zoneColor = 0xFF2ECC71),
                            StandingsRow("359", 2, "Arsenal", "ARS", played = 28, won = 19, drawn = 6, lost = 3, gd = 36, points = 63, zoneColor = 0xFF2ECC71),
                            StandingsRow("382", 3, "Manchester City", "MCI", played = 28, won = 18, drawn = 5, lost = 5, gd = 31, points = 59, zoneColor = 0xFF2ECC71),
                            StandingsRow("363", 4, "Chelsea", "CHE", played = 28, won = 15, drawn = 7, lost = 6, gd = 19, points = 52, zoneColor = 0xFF2ECC71),
                        ),
                    )
                ),
            ),
            "nfl" to CompetitionTable(
                slug = "nfl",
                sport = "nfl",
                name = "NFL",
                groups = listOf(
                    StandingsGroup(
                        id = "afc-east",
                        name = "AFC East",
                        conference = "AFC",
                        rows = listOf(
                            StandingsRow("2", 1, "Buffalo Bills", "BUF", won = 11, lost = 4, diff = 112, seed = 2, zoneColor = 0xFF2ECC71),
                            StandingsRow("15", 2, "Miami Dolphins", "MIA", won = 10, lost = 5, diff = 68, seed = 5, zoneColor = 0xFF3498DB),
                            StandingsRow("20", 3, "New York Jets", "NYJ", won = 6, lost = 9, diff = -41),
                            StandingsRow("17", 4, "New England Patriots", "NE", won = 4, lost = 11, diff = -89),
                        ),
                    )
                ),
            ),
        )

        val briefings = mutableMapOf<String, Briefing>()
        readAssetText(context, "demo_art/briefing-ajax.json")?.let { json ->
            runCatching { parseBriefingJson(json) }.getOrNull()?.let { b ->
                briefings["espn-704889"] = b
                briefings["espn-704512"] = b
            }
        }
        readAssetText(context, "demo_art/briefing-nfl.json")?.let { json ->
            runCatching { parseBriefingJson(json) }.getOrNull()?.let { b ->
                briefings["espn-401671820"] = b
            }
        }

        val homeBlock = HomeBlock(
            hero = HomeHero(uid = "espn-704512", competitionKey = "bl1", tier = 1),
            heroes = listOf(
                HomeHero(uid = "espn-704512", competitionKey = "bl1", tier = 1),
                HomeHero(uid = "espn-704889", competitionKey = "ere", tier = 1),
                HomeHero(uid = "espn-401671820", competitionKey = "nfl", tier = 1),
            ),
            tabs = emptyList(),
        )

        val demoWindows = listOf(
            GameWindow(
                id = "win-bl1-demo",
                competition = "ger.1",
                label = "Bundesliga Konferenz",
                start = liveStart,
                end = liveEnd,
                children = listOf("espn-704512", "demo-slot-1", "demo-slot-2"),
                worth = WindowWorth(score = 9.0, reasons = listOf("Title race", "3 games")),
                rootFor = emptyList(),
                copies = listOf(Channel("Sky Sport Konferenz HD", STREAM_DE, lang = "de", quality = "fhd")),
            )
        )

        return DemoBundle(
            loaded = LoadedGames(games = games, fromJson = true, windows = demoWindows, home = homeBlock),
            heroArt = heroArt,
            leagues = leagues,
            tables = tables,
            briefings = briefings,
        )
    }

    private fun readAssetText(context: Context, path: String): String? =
        runCatching {
            context.assets.open(path).bufferedReader().use { it.readText() }
        }.getOrNull()
}
