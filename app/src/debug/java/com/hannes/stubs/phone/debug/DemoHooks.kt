package com.hannes.stubs.phone.debug

import android.content.Context
import com.hannes.stubs.phone.core.*
import java.time.Instant

/**
 * Debug-only Demo Data using bundled `assets/demo_art/` hero cutouts, club crest backgrounds,
 * competition portrait art, white broadcaster & league logos, real team crests, authentic briefings,
 * and real Apple/Mux HLS test streams. (0 bytes in release APK.)
 */
object DemoHooks {
    val isAvailable: Boolean = true

    private const val ASSET_BASE = "file:///android_asset/demo_art"
    private const val STREAM_EN = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8"
    private const val STREAM_DE = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    private const val STREAM_GONE = "https://test-streams.mux.dev/stubs-missing/index.m3u8"

    private fun crest(id: String): String = "$ASSET_BASE/crest-$id.png"
    private fun nflCrest(abbr: String): String = "$ASSET_BASE/crest-nfl-${abbr.lowercase()}.png"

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
                round = "Matchday 15",
                tier = "make_time",
                home = Team(id = "132", name = "Bayern Munich"),
                away = Team(id = "124", name = "Borussia Dortmund"),
                homeAbbr = "FCB",
                awayAbbr = "BVB",
                homeCrest = crest("132"),
                awayCrest = crest("124"),
                background = "$ASSET_BASE/bayern-crest-bg.webp",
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
                round = "Round 11",
                tier = "make_time",
                home = Team(id = "139", name = "Ajax"),
                away = Team(id = "142", name = "Feyenoord"),
                homeAbbr = "AJA",
                awayAbbr = "FEY",
                homeCrest = crest("139"),
                awayCrest = crest("142"),
                background = "$ASSET_BASE/ajax-crest-bg.webp",
                venue = "Johan Cruijff ArenA",
                broadcaster = "ESPN NL",
                summary = "De Klassieker in Amsterdam. Two points separate them in the race for Champions League football.",
                briefing = true,
                hero = true,
            ),
            Game(
                tvgId = "espn-401671820",
                title = "Patriots @ Buffalo Bills",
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
                round = "Week 16",
                tier = "make_time",
                home = Team(id = "2", name = "Buffalo Bills"),
                away = Team(id = "17", name = "Patriots"),
                homeAbbr = "BUF",
                awayAbbr = "NE",
                homeCrest = nflCrest("buf"),
                awayCrest = nflCrest("ne"),
                background = "$ASSET_BASE/patriots-crest-bg.webp",
                venue = "Highmark Stadium",
                broadcaster = "CBS",
                summary = "AFC East showdown under the lights in Orchard Park. Division rivals meet with playoff seeding on the line.",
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
                round = "Matchweek 28",
                tier = "make_time",
                home = Team(id = "359", name = "Arsenal"),
                away = Team(id = "364", name = "Liverpool"),
                homeAbbr = "ARS",
                awayAbbr = "LIV",
                homeCrest = crest("359"),
                awayCrest = crest("364"),
                background = "$ASSET_BASE/premier-league-bg-portrait.webp",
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
                round = "Matchday 26",
                tier = "worth_it",
                home = Team(id = "86", name = "Real Madrid"),
                away = Team(id = "83", name = "Barcelona"),
                homeAbbr = "RMA",
                awayAbbr = "BAR",
                homeCrest = crest("86"),
                awayCrest = crest("83"),
                venue = "Santiago Bernabéu",
                broadcaster = "DAZN",
                summary = "El Clásico under the Bernabéu roof.",
                briefing = false,
            ),
        )

        val assetFiles = listOf(
            "kane-2526-home.webp", "olise-2526-home.webp", "bayern-crest-bg.webp",
            "brandt-2627-home.webp", "gaaei-2526-home.webp", "ajax-crest-bg.webp",
            "maye-2627-home.webp", "patriots-crest-bg.webp",
            "bruno-fernandes-2526-home.webp", "man-united-crest-bg.webp",
            "bundesliga-bg-portrait.webp", "eredivisie-bg-portrait.webp",
            "premier-league-bg-portrait.webp", "nfl-bg-portrait.webp",
            "on-added-bg-portrait.webp", "on-nfl-bg-portrait.webp", "on-darts-bg-portrait.webp",
            "bl1-bg.webp", "efl-bg.webp", "sa-bg.webp",
            "bc-sky.png", "bc-dazn.png", "bc-espn.png", "bc-cbs.png", "bc-rtl.png",
            "bundesliga-logo.png", "serie-a-logo.png", "premier-league-logo.png",
            "eredivisie-logo.png", "nfl-logo.png", "laliga-logo.png",
            "bl1-logo.png", "epl-logo.png", "ere-logo.png", "ucl-logo.png",
            "f1-logo.png", "dfb-logo.png", "euro-logo.png", "unl-logo.png",
        ).associateWith { "1" }

        val heroArt = HeroArtIndex(
            origin = ASSET_BASE,
            files = assetFiles,
            heroes = listOf(
                HeroEntry(id = "kane-2526-home", club = "132", file = "kane-2526-home.webp", facing = "L", eyeY = 0.28, kitSeason = "2025/26", crestBg = "bayern-crest-bg.webp", sport = "soccer"),
                HeroEntry(id = "olise-2526-home", club = "132", file = "olise-2526-home.webp", facing = "L", eyeY = 0.28, kitSeason = "2025/26", crestBg = "bayern-crest-bg.webp", sport = "soccer"),
                HeroEntry(id = "brandt-2627-home", club = "139", file = "brandt-2627-home.webp", facing = "L", eyeY = 0.28, kitSeason = "2026/27", crestBg = "ajax-crest-bg.webp", sport = "soccer"),
                HeroEntry(id = "gaaei-2526-home", club = "139", file = "gaaei-2526-home.webp", facing = "L", eyeY = 0.28, kitSeason = "2025/26", crestBg = "ajax-crest-bg.webp", sport = "soccer"),
                HeroEntry(id = "maye-2627-home", club = "17", file = "maye-2627-home.webp", facing = "L", eyeY = 0.265, kitSeason = "2026/27", crestBg = "patriots-crest-bg.webp", sport = "nfl"),
                HeroEntry(id = "bruno-fernandes-2526-home", club = "360", file = "bruno-fernandes-2526-home.webp", facing = "L", eyeY = 0.28, kitSeason = "2025/26", crestBg = "man-united-crest-bg.webp", sport = "soccer"),
            ),
            clubBackgrounds = mapOf(
                "17" to "patriots-crest-bg.webp",
                "132" to "bayern-crest-bg.webp",
                "139" to "ajax-crest-bg.webp",
                "360" to "man-united-crest-bg.webp",
            ),
            sportBackgrounds = mapOf(
                "nfl:17" to "patriots-crest-bg.webp",
                "soccer:132" to "bayern-crest-bg.webp",
                "soccer:139" to "ajax-crest-bg.webp",
                "soccer:360" to "man-united-crest-bg.webp",
            ),
        )

        val leagues = LeaguesData(
            builtAt = now,
            rows = listOf(
                LgRow(
                    slug = "ger.1",
                    label = "Bundesliga",
                    logo = "$ASSET_BASE/bundesliga-logo.png",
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
                                home = LgSide("FCB", "Bayern Munich", "Bayern", 0xFFDC052D, crest("132")),
                                away = LgSide("BVB", "Borussia Dortmund", "Dortmund", 0xFFFDE100, crest("124")),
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
                                home = LgSide("B04", "Bayer Leverkusen", "Leverkusen", 0xFFE32221, crest("131")),
                                away = LgSide("SGE", "Eintracht Frankfurt", "Frankfurt", 0xFFE1000F, crest("125")),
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
                                        home = LgSide("FCU", "1. FC Union Berlin", "Union", 0xFFEB1923, crest("598")),
                                        away = LgSide("RBL", "RB Leipzig", "Leipzig", 0xFFDD0741, crest("11420")),
                                        tier = "worth_it",
                                        stakes = "europe",
                                    ),
                                    LgGame(
                                        id = "demo-slot-2",
                                        league = "ger.1",
                                        kickoff = tomorrow1,
                                        end = tomorrow1.plusSeconds(110 * 60),
                                        home = LgSide("SCF", "SC Freiburg", "Freiburg", 0xFF3C3C3C, crest("126")),
                                        away = LgSide("BMG", "Borussia Mönchengladbach", "Gladbach", 0xFF1D9053, crest("268")),
                                        tier = "worth_it",
                                    ),
                                    LgGame(
                                        id = "demo-slot-3",
                                        league = "ger.1",
                                        kickoff = tomorrow1,
                                        end = tomorrow1.plusSeconds(110 * 60),
                                        home = LgSide("VFB", "VfB Stuttgart", "Stuttgart", 0xFFE32219, crest("134")),
                                        away = LgSide("WOB", "VfL Wolfsburg", "Wolfsburg", 0xFF65B32E, crest("138")),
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
                    logo = "$ASSET_BASE/serie-a-logo.png",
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
                                home = LgSide("INT", "Inter Milan", "Inter", 0xFF0068A8, crest("110")),
                                away = LgSide("MIL", "AC Milan", "Milan", 0xFFFB090B, crest("103")),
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
                    logo = "$ASSET_BASE/premier-league-logo.png",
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
                                home = LgSide("ARS", "Arsenal", "Arsenal", 0xFFEF0107, crest("359")),
                                away = LgSide("LIV", "Liverpool", "Liverpool", 0xFFC8102E, crest("364")),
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
                                home = LgSide("BUF", "Buffalo Bills", "Bills", 0xFF00338D, nflCrest("buf")),
                                away = LgSide("NE", "New England Patriots", "Patriots", 0xFF002244, nflCrest("ne")),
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
                            StandingsRow("132", 1, "Bayern Munich", "FCB", crest = crest("132"), played = 24, won = 18, drawn = 4, lost = 2, gd = 44, points = 58, zoneColor = 0xFF2ECC71),
                            StandingsRow("124", 2, "Borussia Dortmund", "BVB", crest = crest("124"), played = 24, won = 17, drawn = 4, lost = 3, gd = 31, points = 55, zoneColor = 0xFF2ECC71),
                            StandingsRow("131", 3, "Bayer Leverkusen", "B04", crest = crest("131"), played = 24, won = 15, drawn = 6, lost = 3, gd = 26, points = 51, zoneColor = 0xFF2ECC71),
                            StandingsRow("125", 4, "Eintracht Frankfurt", "SGE", crest = crest("125"), played = 24, won = 14, drawn = 5, lost = 5, gd = 18, points = 47, zoneColor = 0xFF2ECC71),
                            StandingsRow("598", 5, "1. FC Union Berlin", "FCU", crest = crest("598"), played = 24, won = 12, drawn = 6, lost = 6, gd = 9, points = 42, zoneColor = 0xFF3498DB),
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
                            StandingsRow("364", 1, "Liverpool", "LIV", crest = crest("364"), played = 28, won = 20, drawn = 6, lost = 2, gd = 39, points = 66, zoneColor = 0xFF2ECC71),
                            StandingsRow("359", 2, "Arsenal", "ARS", crest = crest("359"), played = 28, won = 19, drawn = 6, lost = 3, gd = 36, points = 63, zoneColor = 0xFF2ECC71),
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
                            StandingsRow("2", 1, "Buffalo Bills", "BUF", crest = nflCrest("buf"), won = 11, lost = 4, diff = 112, seed = 2, zoneColor = 0xFF2ECC71),
                            StandingsRow("15", 2, "Miami Dolphins", "MIA", crest = nflCrest("mia"), won = 10, lost = 5, diff = 68, seed = 5, zoneColor = 0xFF3498DB),
                            StandingsRow("20", 3, "New York Jets", "NYJ", won = 6, lost = 9, diff = -41),
                            StandingsRow("17", 4, "New England Patriots", "NE", crest = nflCrest("ne"), won = 4, lost = 11, diff = -89),
                        ),
                    )
                ),
            ),
        )

        val briefings = mutableMapOf<String, Briefing>()
        readAssetText(context, "demo_art/briefing-ajax.json")?.let { json ->
            runCatching { parseBriefingJson(json) }.getOrNull()?.let { b ->
                briefings["espn-704889"] = b
            }
        }
        readAssetText(context, "demo_art/briefing-nfl.json")?.let { json ->
            runCatching { parseBriefingJson(json) }.getOrNull()?.let { b ->
                briefings["espn-401671820"] = b
            }
        }
        // Authentic Bundesliga briefing for Bayern Munich v Borussia Dortmund
        briefings["espn-704512"] = Briefing(
            id = "704512",
            sport = "soccer",
            competition = "Bundesliga",
            round = "Matchday 15",
            kickoff = liveStart,
            started = true,
            spoilers = false,
            home = BriefTeam("132", "Bayern Munich", "FCB", 0xFFDC052D),
            away = BriefTeam("124", "Borussia Dortmund", "BVB", 0xFFFDE100),
            mine = "132",
            venue = "Allianz Arena, Munich",
            tv = "Sky Sport",
            lineupsAt = liveStart.minusSeconds(3600),
            story = "Der Klassiker with top spot on the line. Bayern are unbeaten at the Allianz Arena; Dortmund bring five straight league wins into Munich.",
            hooks = listOf(
                "A Bayern win stretches their lead over Dortmund to six points.",
                "Dortmund would draw level at the top with a first win in Munich since 2014.",
            ),
            stakes = emptyList(),
            table = listOf(
                BriefTableRow("132", 1, "Bayern Munich", 58, 61, mine = true, playing = true),
                BriefTableRow("124", 2, "Borussia Dortmund", 55, 58, opponent = true, playing = true),
                BriefTableRow("131", 3, "Bayer Leverkusen", 51),
                BriefTableRow("125", 4, "Eintracht Frankfurt", 47),
            ),
            form = emptyList(),
            h2h = null,
            leaders = emptyList(),
            lineups = BriefLineups(
                home = Squad(
                    team = "132",
                    formation = "4-2-3-1",
                    starters = listOf(
                        SquadPlayer(1, "Manuel Neuer", "GK", 1, true),
                        SquadPlayer(27, "Konrad Laimer", "RB", 2, false),
                        SquadPlayer(2, "Dayot Upamecano", "CB", 5, false),
                        SquadPlayer(3, "Kim Min-jae", "CB", 6, false),
                        SquadPlayer(19, "Alphonso Davies", "LB", 3, false),
                        SquadPlayer(6, "Joshua Kimmich", "CDM", 4, false),
                        SquadPlayer(45, "Aleksandar Pavlovic", "CDM", 8, false),
                        SquadPlayer(17, "Michael Olise", "RW", 7, false),
                        SquadPlayer(42, "Jamal Musiala", "CAM", 10, false),
                        SquadPlayer(7, "Serge Gnabry", "LW", 11, false),
                        SquadPlayer(9, "Harry Kane", "ST", 9, false),
                    ),
                    bench = listOf(
                        SquadPlayer(25, "Thomas Müller", "FW", null, false),
                        SquadPlayer(10, "Leroy Sané", "FW", null, false),
                    ),
                ),
                away = null,
                homeChanges = XiChanges(ins = listOf("Michael Olise"), outs = listOf("Leroy Sané")),
            ),
            floor = null,
            worth = emptyList(),
            news = null,
            nfl = null,
        )

        val homeBlock = HomeBlock(
            hero = HomeHero(uid = "espn-704512", competitionKey = "bl1", tier = 1, clubs = listOf("132", "124")),
            heroes = listOf(
                HomeHero(uid = "espn-704512", competitionKey = "bl1", tier = 1, clubs = listOf("132", "124")),
                HomeHero(uid = "espn-704889", competitionKey = "ere", tier = 1, clubs = listOf("139", "142")),
                HomeHero(uid = "espn-401671820", competitionKey = "nfl", tier = 1, clubs = listOf("2", "17")),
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
