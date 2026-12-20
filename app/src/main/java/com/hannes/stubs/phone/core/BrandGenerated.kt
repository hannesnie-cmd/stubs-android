package com.hannes.stubs.phone.core

/**
 * Brand tokens & default copy ported verbatim from `ios-app/Sources/StubsCore/Generated/BrandGenerated.swift`
 * (origin: `config/brand.yaml`).
 */
object V3Tokens {
    object ColourHex {
        const val BG: Long = 0xFF090909
        const val HERO_BG: Long = 0xFF050505
        const val PANEL: Long = 0xFF111111
        const val CARD_FROM: Long = 0xFF151515
        const val CARD_TO: Long = 0xFF101010
        const val PAPER: Long = 0xFFF3F1ED
        const val MUTED: Long = 0xFF9B9B9B
        const val NAV_INACTIVE: Long = 0xFFA7A7A7
        const val TAB_INACTIVE: Long = 0xFFBDBDBD
        const val EYEBROW_LEAGUE: Long = 0xFFC4C4C4
        const val HAIRLINE: Long = 0xFF383838
        const val CARD_BORDER: Long = 0xFF4A4A4A
        const val DIVIDER: Long = 0xFF3C3C3C
        const val TOPBAR_LINE: Long = 0xFF292929
        const val RED: Long = 0xFFE4121F
    }
}

object PhoneTokens {
    const val SIDE_PADDING = 20f
    const val WORDMARK = 22f
    const val GEAR = 36f
    const val EYEBROW = 12f
    const val TITLE_LINE1 = 62f
    const val TITLE_LINE2 = 62f
    const val TITLE_VS = 30f
    const val TITLE_RULE_HEIGHT = 1.5f
    const val TITLE_SLANT = 11f
    const val TITLE_SCALE_X = 0.9f
    const val TITLE_FLOOR_SCALE_X = 0.62f
    const val TITLE_MIN_SIZE = 36f
    const val META = 13f
    const val ACTION_HEIGHT = 44f
    const val WATCH_WIDTH = 150f
    const val ACTION_TEXT = 15f
    const val SECTION_HEADING = 14f
    const val SECTION_NOTE = 12f
    const val TILE_WIDTH = 86f
    const val TILE_HEIGHT = 82f
    const val TILE_GAP = 8f
    const val TILE_RADIUS = 14f
    const val TILE_CREST = 26f
    const val TILE_TIME = 12f
    const val TILE_CODES = 14f
    const val DOCK_HEIGHT = 64f
    const val DOCK_INSET = 36f
    const val DOCK_BOTTOM = 10f
    const val DOCK_ICON = 22f
    const val DOCK_LABEL = 13f
    const val DOCK_BEAM_WIDTH = 64f
    const val DOCK_BEAM_HEIGHT = 3f
    const val SEGMENT_HEIGHT = 36f
    const val DAY_STRIP_HEIGHT = 50f
    const val DAY_STRIP_RADIUS = 16f
    const val DAY_LABEL = 12f
    const val DAY_NUMBER = 16f
    const val LEAGUE_LOGO = 22f
    const val LEAGUE_NAME = 19f
    const val LEAGUE_NOTE = 13f
    const val CARD_RADIUS = 18f
    const val ROW_EYEBROW = 12f
    const val ROW_CREST = 26f
    const val ROW_TEAM = 18f
    const val ROW_TIME = 17f
    const val ROW_CHANNEL = 12f
    const val GRAIN_OPACITY = 0.24f
    const val LOWER_THIRD_TITLE = 22f
    const val LOWER_THIRD_META = 13f
    const val LOWER_THIRD_RADIUS = 22f
    const val LOWER_THIRD_BOTTOM = 128f
    const val PLAYER_TOP_CLEAR = 64f
    const val PLAYER_BUTTON = 44f
    const val PLAYER_CARD_WIDTH = 340f
    const val SHEET_TITLE = 26f
    const val SHEET_ROW = 60f
    const val SHEET_ROW_RADIUS = 16f
    const val SHEET_ROW_TEXT = 17f
    const val CHIP = 11f
}

data class TierSpec(
    val key: String,
    val name: String,
    val slashes: Int,
    val meaning: String,
)

object BrandDefaults {
    const val NAME = "Stubs"
    const val TAGLINE = "Worth the time."
    const val DEFAULT_WORKER_ORIGIN = "https://sports-calendar.hannesniedbala.workers.dev"
    const val PUBLIC_SOURCE_NAME = "EmbedSportex"
    const val MY_TEAM_MARKER = "⭐"
    const val SCORE_DASH = "–"
    const val MATCHUP_VERSUS = "v"
    const val MATCHUP_AT = "@"
    val AWAY_FIRST_SPORTS = setOf("nfl", "cfb", "mlb", "nba", "nhl")
    const val F1_COLOUR_HEX: Long = 0xFFE10600
    const val NEWS_LABEL = "Team news"

    val tiers = mapOf(
        "make_time" to "Must watch",
        "worth_it" to "Good watch",
        "into_it" to "If you're into it",
    )

    val tierSpecs = listOf(
        TierSpec("make_time", "Must watch", 3, "Make time."),
        TierSpec("worth_it", "Good watch", 2, "Worth it."),
        TierSpec("into_it", "If you're into it", 1, "Optional."),
    )

    val shortNames = mapOf(
        "Manchester City" to "Man City",
        "Manchester United" to "Man United",
        "Borussia Dortmund" to "Dortmund",
        "Borussia Mönchengladbach" to "Gladbach",
        "Eintracht Frankfurt" to "Frankfurt",
        "FC Bayern München" to "Bayern",
        "Bayern Munich" to "Bayern",
        "Bayer Leverkusen" to "Leverkusen",
        "Paris Saint-Germain" to "PSG",
        "Wolverhampton Wanderers" to "Wolves",
        "Nottingham Forest" to "Forest",
        "Kaiserslautern" to "Lautern",
        "Buffalo Bills" to "Bills",
        "São Paulo Grand Prix" to "Brazil GP",
        "Brazilian Grand Prix" to "Brazil GP",
        "Mexico City Grand Prix" to "Mexico GP",
    )

    val quotes = mapOf(
        "label" to "From the press conference",
        "credit" to "Press conference",
        "hint" to "Videos and quotes",
        "play" to "Play from here",
        "nav" to "Quotes",
    )

    val player = mapOf(
        "audio" to "Audio",
        "copy" to "Copy",
        "previous_copy" to "Previous stream",
        "next_copy" to "Next stream",
        "only_copy" to "Only copy",
        "briefing" to "Briefing",
        "lineups" to "Line-ups",
        "details" to "Details",
        "original" to "Original",
        "source_iptv" to "IPTV",
        "source_label" to "{source} · {name}",
        "fallback" to "Trying the next source",
        "addon_at_kickoff" to "Addon at kickoff",
        "source_public" to "EmbedSportex",
        "try_public" to "Try {name}",
        "streams" to "Streams",
        "picker_title" to "Streams",
        "picker_count" to "{n} streams",
        "picker_count_one" to "1 stream",
        "picker_languages" to "Language",
        "picker_other" to "Other",
        "picker_playing" to "Playing",
        "picker_pick" to "Pick",
        "picker_close" to "Close",
        "picker_to_languages" to "Languages",
        "picker_public_note" to "Plays in the source's own player.",
        "quality_fhd" to "FHD",
        "quality_hd" to "HD",
        "quality_sd" to "SD",
        "lang_en" to "English",
        "lang_de" to "German",
        "lang_nl" to "Dutch",
        "lang_es" to "Spanish",
        "lang_fr" to "French",
        "lang_it" to "Italian",
        "lang_pt" to "Portuguese",
        "lang_pl" to "Polish",
        "lang_sv" to "Swedish",
        "try_label" to "Your streams didn't start",
        "try_title" to "Try {name}",
        "try_body" to "It plays in its own player, so nothing starts until you tap Play.",
        "try_play" to "Play",
        "try_previous" to "Previous stream",
    )

    val windowLabels = mapOf(
        "bl1" to "Bundesliga Konferenz",
        "bl2" to "2. Bundesliga Konferenz",
        "ucl" to "Champions League Konferenz",
        "pokal" to "DFB-Pokal Konferenz",
        "nfl" to "NFL RedZone",
        "epl" to "Premier League Goal Rush",
    )

    val windowMarkers = mapOf(
        "football" to "KONFERENZ",
        "nfl" to "REDZONE",
    )

    val windowWords = mapOf(
        "incl" to "incl.",
        "also_live" to "Also live in",
        "back_to" to "Back to",
        "unavailable" to "unavailable",
        "stake" to "What's at stake",
        "root_for" to "Root for",
        "matchups" to "Matchups",
        "also_in" to "Also in",
    )

    val channels = mapOf(
        "unconfirmed" to "Channel not confirmed",
        "choose" to "Pick the channel",
        "choose_hint" to "Several games kick off together. These channels carry one of them.",
        "not_in_lineup" to "Not on your channels.",
        "wrong_game" to "Wrong game",
        "wrong_thanks" to "Noted. That channel won't be picked for this game again.",
    )

    val freetv = mapOf(
        "free" to "Free · {channel}",
        "joyn" to "Free · {channel} on Joyn",
        "tv_only" to "On {channel} (TV only)",
        "report" to "Wrong channel?",
        "report_thanks" to "Thanks. It stays hidden until it's confirmed again.",
        "report_failed" to "That didn't work. Try again.",
        "handoff" to "Opens {app} · Free account",
        "handoff_open" to "Open {app}",
        "handoff_failed" to "Couldn't open {app}. Check that it is installed.",
        "foreign" to "Free on {service} · needs {country}",
        "foreign_install" to "Install {app}. It may not be in your country's Play Store.",
        "foreign_note_web" to "Turn on your VPN for {where}, then open {app}.",
        "foreign_card_label" to "VPN NEEDED",
        "foreign_card_later" to "Not now",
        "foreign_account" to "Free account needed.",
    )

    val leaguesWords = mapOf(
        "tab" to "Leagues",
        "now_next" to "On now & next 3h",
        "konferenz_line" to "Every {time} game, one feed.",
        "count" to "{n} worth it · {m} games",
        "count_plain" to "{m} games",
        "slot_marker" to "ALL AT ONCE",
        "open_slot" to "Open slot",
        "open_game" to "Open",
        "fold_slot" to "Fold slot",
        "round" to "MATCHDAY {n}",
        "more" to "+{n} more",
        "hold_keep" to "Keep",
        "calendar_marker" to "🎟️",
        "kept_toast" to "In My Games and your calendar.",
        "unkept_toast" to "Removed from My Games.",
        "keep" to "Keep",
        "kept" to "Kept",
        "remove" to "Remove",
        "close" to "Close",
        "watch" to "Watch",
        "results" to "Games · {n} results",
        "search_hint" to "Search a team or code",
        "next_up" to "Nothing on in the next 3 hours. Next kick-off {time}.",
        "back" to "Back {date}",
        "arriving" to "Your leagues arrive with the next update.",
        "starts_in" to "in {n} min",
    )

    val leaguesStakes = mapOf(
        "title" to "TITLE",
        "europe" to "EUROPE",
        "derby" to "DERBY",
        "relegation" to "RELEGATION",
        "promotion" to "PROMOTION",
    )

    val leaguesErrors = mapOf(
        "star_unknown" to "That game isn't on offer any more.",
        "star_started" to "It has started, so it stays as it is.",
        "star_limit" to "You've kept as many as fit for now.",
        "bad_request" to "That didn't work. Try again.",
    )

    val leaguesNotOffered = mapOf(
        "mine" to "Already in your games",
        "started" to "Started",
    )

    val leaguesSheet = mapOf(
        "round" to "Round",
        "table" to "Table",
        "starts" to "Starts",
        "channel" to "Channel",
        "konferenz" to "Konferenz",
        "stakes" to "Stakes",
        "in_konferenz" to "In the {time} Konferenz",
        "not_in_konferenz" to "Not in a Konferenz",
    )

    val phoneWords = mapOf(
        "home" to "Home",
        "schedule" to "Schedule",
        "leagues" to "Leagues",
        "mine" to "My Games",
        "all" to "All",
        "today" to "Today",
        "games_count" to "{n} games",
        "matches_count" to "{n} matches",
        "settings" to "Settings",
        "day_empty" to "No games on this day. Pick another day above.",
        "leagues_waiting" to "League tables show here once the build sends them.",
        "refresh" to "Refresh",
        "sign_out" to "Sign out",
        "connect" to "Connect",
        "playlist_hint" to "https://<worker>/<path>/mygames.m3u",
        "briefing_title" to "Match briefing",
        "act_why" to "Why it matters",
        "act_who" to "Who's stepping in",
        "act_watch" to "What to watch",
        "full_table" to "Full table",
        "full_division" to "{group} · full division",
        "channel_check" to "Channel ({name})",
        "lineups_at" to "Line-ups at {time}",
        "injuries_updated" to "Injury report (updated)",
        "kickoff_in" to "Kick-off in",
        "kicked_off" to "Kicked off",
        "lineups_in" to "Line-ups in {time}",
        "lineups_confirmed" to "Line-ups confirmed",
        "lineups_row" to "Line-ups & formation",
        "club" to "Club",
        "points" to "Pts",
        "record" to "Record",
        "if_win" to "If win",
        "last_meetings" to "Last {n} meetings",
        "last_meeting" to "Last meeting",
        "season_so_far" to "Season so far",
        "form" to "Form",
        "team_news" to "Team news",
        "injury_report" to "Injury report",
        "carries" to "Who carries them",
        "goals" to "Goals",
        "in_games" to "in {n} games",
        "also_worth" to "Also worth watching",
        "matchup" to "Matchup",
        "ppg" to "Points per game",
        "ypg" to "Yards per game",
        "rush_ypg" to "Rush yards per game",
        "to_diff" to "Turnover margin",
        "connecting" to "Connecting…",
        "reconnecting" to "Reconnecting… ({n}/3)",
        "failed" to "Couldn't play {name}",
        "not_playable" to "Not playable right now",
        "try_again" to "Try again",
        "next_stream_named" to "Next stream · {name}",
        "back" to "Back",
        "more" to "More",
        "live" to "Live",
        "unavailable_handoff" to "Opens in {app}",
        "leagues_fixtures" to "Fixtures",
        "leagues_table" to "Table",
        "leagues_teams" to "Teams",
        "leagues_empty" to "No fixtures in the next 7 days.",
        "leagues_teams_note" to "Playing this week",
        "leagues_no_teams" to "No teams scheduled this week.",
        "leagues_on_now" to "On now & next 3h",
        "wl" to "W-L",
        "seed" to "Seed",
        "key_duel" to "The key duel",
        "matchup_breakdown" to "Matchup breakdown",
        "points_game" to "Points / Game",
        "yards_game" to "Yards / Game",
        "to_diff_short" to "Turnover Diff.",
        "total_offense" to "Total offense",
        "rush_offense" to "Rush offense",
        "pass_defense" to "Pass defense",
        "rush_defense" to "Rush defense",
        "sacks" to "Sacks",
        "weather_wind" to "Wind {kmh} km/h",
        "out_status" to "OUT",
        "questionable_status" to "Q",
        "doubtful_status" to "D",
    )

    val stubPage = mapOf(
        "title" to "{matchup} · Stubs",
        "back" to "Back",
        "your_time" to "your time",
        "True" to "On",
        "live" to "LIVE",
        "full_time" to "Full time",
        "watch" to "Watch in My Games",
        "watch_live" to "Watch now",
        "watch_short" to "Watch",
        "briefing_short" to "Briefing",
        "coming_up" to "Coming up",
        "all_games" to "All games",
        "coming_up_empty" to "Nothing is coming up yet. Your next games show here as soon as they are on.",
        "add" to "Add to My Games",
        "added" to "Added to My Games",
        "remind" to "Remind me",
        "remind_label" to "Remind me {minutes} minutes before the start",
        "reminder_set" to "Reminder set · {time}",
        "lineups_line" to "Line-ups are announced at {time} and appear here.",
        "grid_line" to "The starting order appears here after qualifying.",
    )

    val teamColoursBySportAndId: Map<String, Map<String, Long>> = mapOf(
        "soccer" to mapOf(
            "9707" to 0xFFE30613, "6418" to 0xFFE30613, "269" to 0xFFAA1124, "598" to 0xFFEB1923,
            "103" to 0xFFFB090B, "104" to 0xFF8E1F2F, "140" to 0xFFDB0021, "139" to 0xFFD2122E,
            "359" to 0xFFEF0107, "362" to 0xFF670E36, "1068" to 0xFFCB3524, "83" to 0xFFA50044,
            "131" to 0xFFE32221, "132" to 0xFFDC052D, "1929" to 0xFFE20E0E, "124" to 0xFFFDE100,
            "268" to 0xFF1D9053, "256" to 0xFF018749, "363" to 0xFF034694, "570" to 0xFF0066B3,
            "125" to 0xFFE1000F, "122" to 0xFFED1C24, "3841" to 0xFFBA3733, "572" to 0xFFB5121B,
            "437" to 0xFF00428C, "152" to 0xFFE30613, "153" to 0xFFE30613, "142" to 0xFFE30613,
            "432" to 0xFFA90432, "481" to 0xFF3C3C3C, "127" to 0xFF0A3F86, "2428" to 0xFF009A44,
            "146" to 0xFF0055A4, "129" to 0xFF005CA9, "110" to 0xFF0068A8, "111" to 0xFF3C3C3C,
            "130" to 0xFFC8102E, "4471" to 0xFF00559E, "364" to 0xFFC8102E, "2950" to 0xFFC3141E,
            "382" to 0xFF6CABDD, "360" to 0xFFDA291C, "147" to 0xFF1E7B3A, "114" to 0xFF12A0D7,
            "449" to 0xFFF36C21, "361" to 0xFF241F20, "148" to 0xFFED1C24, "160" to 0xFF004170,
            "11420" to 0xFFDD0741, "2790" to 0xFFD6001C, "257" to 0xFF1B458F, "86" to 0xFFFEBE10,
            "126" to 0xFFE2001A, "133" to 0xFF004D9D, "151" to 0xFFE30613, "2250" to 0xFF008057,
            "270" to 0xFF6F4E37, "7911" to 0xFF1961B5, "367" to 0xFF132257, "134" to 0xFFE32219,
            "138" to 0xFF65B32E, "137" to 0xFF1D9053,
        ),
        "nfl" to mapOf(
            "22" to 0xFF97233F, "1" to 0xFFA71930, "33" to 0xFF241773, "2" to 0xFF00338D,
            "29" to 0xFF0085CA, "3" to 0xFF0B162A, "4" to 0xFFFB4F14, "5" to 0xFF311D00,
            "6" to 0xFF003594, "7" to 0xFFFB4F14, "8" to 0xFF0076B6, "9" to 0xFF203731,
            "34" to 0xFF03202F, "11" to 0xFF002C5F, "30" to 0xFF006778, "12" to 0xFFE31837,
            "13" to 0xFFA5ACAF, "24" to 0xFF0080C6, "14" to 0xFF003594, "15" to 0xFF008E97,
            "16" to 0xFF4F2683, "17" to 0xFF002244, "18" to 0xFFD3BC8D, "19" to 0xFF0B2265,
            "20" to 0xFF125740, "21" to 0xFF004C54, "23" to 0xFFFFB612, "25" to 0xFFAA0000,
            "26" to 0xFF69BE28, "27" to 0xFFD50A0A, "10" to 0xFF4B92DB, "28" to 0xFF5A1414,
        ),
        "mlb" to mapOf(
            "1" to 0xFFDF4601, "2" to 0xFFBD3039, "18" to 0xFFEB6E1F, "19" to 0xFF005A9C,
            "21" to 0xFF002D72, "10" to 0xFF0C2340, "30" to 0xFF092C5C, "14" to 0xFF134A8E,
        ),
    )
}
