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
    const val PLAYER_POSTER_GAP = 28f
    const val PLAYER_PLAY = 56f
    const val PLAYER_LIST_CARD_WIDTH = 116f
    const val PLAYER_LIST_CARD_HEIGHT = 104f
    const val PLAYER_LIST_CARD_RADIUS = 15f
    const val PLAYER_CREST = 30f
    const val PLAYER_ROW_HEIGHT = 58f
    const val PLAYER_COLUMN = 270f
    const val PLAYER_PANEL_RADIUS = 22f
    const val PLAYER_PICTURE_RADIUS = 14f
    const val PLAYER_SIDE_GAP = 15f
    const val PLAYER_SIDE_TITLE = 40f
    const val PLAYER_UNDER_TITLE = 23f
    const val PLAYER_TROUBLE_TITLE = 50f
    const val PLAYER_STRIP_LABEL = 14f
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
        "memory_warning" to "This device is short on memory: playback may stutter.",
        "stats" to "Stats",
        "stats_fps" to "{n} fps",
        "stats_no_fps" to "— fps",
        "stats_cushion" to "cushion {now}/{cap} s",
        "stats_dropped" to "{n} dropped",
        "stats_reconnects" to "{n} reconnects",
        "quality_uhd" to "4K",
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
        "ui_watch_options" to "Watch options",
        "ui_match_info" to "Match info",
        "ui_games" to "Games",
        "ui_auto_title" to "AUTO — Best available",
        "ui_auto_body" to "Watch with the best stream for your location",
        "ui_now_playing" to "NOW PLAYING",
        "ui_lineups" to "LINE-UPS",
        "ui_table" to "TABLE",
        "ui_substitutes" to "Substitutes",
        "ui_next_game" to "Next game",
        "ui_live" to "LIVE",
        "ui_switched" to "Switched to {name}",
        "ui_reconnecting" to "Reconnecting {name}…",
        "ui_failed_title" to "Stream failed",
        "ui_failed_body" to "The stream from {name} is not available right now.",
        "ui_try_next" to "Try next stream",
        "ui_try_again" to "Try again",
        "ui_change_language" to "Change language",
        "ui_no_other_live" to "No other game is live right now.",
        "ui_next_up" to "Next up",
        "ui_on_now" to "Live games",
        "ui_try_name" to "Try {name}",
        "ui_close" to "Close",
        "ui_play" to "Play",
        "ui_pause" to "Pause",
        "ui_keep" to "Keep",
        "ui_playing" to "Playing",
        "ui_pre_kickoff_title" to "Starting soon",
        "ui_pre_kickoff_line" to "Broadcast starts closer to kick-off · Checking again automatically.",
        "ui_pre_kickoff_in" to "Broadcast starts closer to kick-off · Kick-off in {in}.",
        "ui_span_minutes" to "{n} minutes",
        "ui_span_minute" to "1 minute",
        "ui_span_hours" to "{h} h {m} min",
        "ui_span_hours_even" to "{h} h",
        "ui_getting_picture" to "Getting the picture back",
        "ui_wont_start" to "Won't start",
        "ui_no_picture" to "No picture",
        "ui_next" to "Next",
        "ui_subtitles" to "Subtitles",
        "ui_subtitles_off" to "Off",
        "ui_airplay" to "Cast",
        "ui_pip" to "Picture in picture",
        "ui_full_screen" to "Full screen",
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
        "tv_here" to "Set up on this TV",
        "sign_in_ask" to "Sign in to this Stubs on this device?",
        "connect_tv" to "Connect a TV",
        "connect_tv_help" to "Type the six-character code your TV shows.",
        "connect_tv_ask" to "Connect this TV to {name}'s Stubs?",
        "connect_tv_done" to "Your TV is connecting. Usually a few seconds.",
        "sign_in_device" to "Sign in another device",
        "sign_in_device_help" to "Scan this on the other device, or type the code there. It works once, for 10 minutes.",
        "change_teams" to "Change teams",
        "save_changes" to "Save changes",
        "cancel" to "Cancel",
        "code_bad" to "That code isn't right, or it has expired.",
        "code_used" to "That code is already used.",
        "not_signed_in" to "This device isn't signed in to your Stubs any more.",
        "sign_in_hint" to "Link or 8-character code",
        "notice_remind_body" to "Kick-off in {minutes} minutes",
        "notice_lineups_title" to "Lineups should be out",
        "notice_lineups_body" to "{game}. Tap to check.",
        "notice_lineups_confirmed" to "Lineups are in",
        "action_start_countdown" to "Start countdown",
        "menu_keep" to "Add to my games",
        "menu_unkeep" to "Remove from my games",
        "menu_remind" to "Remind me",
        "menu_remind_cancel" to "Cancel reminder",
        "menu_lineups" to "Ping me when lineups are out",
        "menu_lineups_cancel" to "Cancel lineup ping",
        "menu_countdown" to "Live countdown notification",
        "menu_countdown_stop" to "Stop live countdown",
        "menu_notify_team" to "Notify me about {team}",
        "menu_notify_team_off" to "Stop notifying about {team}",
        "settings_notifications_off" to "Notifications are off for Stubs. Turn them on in Android Settings.",
        "widget_empty" to "Nothing today",
        "widget_name" to "Next game",
        "widget_desc" to "Your next game, counting down.",
        "widget_today" to "Today",
        "countdown_kickoff" to "KICK-OFF",
        "countdown_lineups_in" to "Lineups in",
        "countdown_lineups_at" to "Lineups at {time}",
        "next_game" to "Next game",
        "stats" to "Stats",
        "stats_buffer" to "Buffer",
        "stats_reconnects" to "Reconnects",
        "set_teams" to "Teams and leagues",
        "set_team_one" to "1 team",
        "set_team_many" to "{n} teams",
        "set_league_one" to "1 league",
        "set_league_many" to "{n} leagues",
        "set_notices" to "Notifications",
        "set_next" to "Next: {game}, {time}",
        "set_devices" to "Devices",
        "set_search" to "Add a team, league or sport",
        "set_search_none" to "Nothing found. Try the team's own name.",
        "set_other_games" to "Other big games",
        "set_custom" to "Your own mix",
        "set_leagues_tab" to "Leagues tab",
        "set_in_leagues_tab" to "In your Leagues tab",
        "set_more_sports" to "More sports",
        "set_sport_off" to "Remove {sport}",
        "set_all_options" to "All options, step by step",
        "set_results_teams" to "Teams",
        "set_results_sports" to "Sports",
        "set_role_mine" to "My team",
        "set_role_eye" to "Keep an eye on",
        "set_make_eye" to "Just keep an eye on",
        "set_make_mine" to "Make it my team",
        "set_remove" to "Remove",
        "set_on" to "On",
        "set_done" to "Done",
        "set_save_one" to "Save 1 change",
        "set_save_many" to "Save {n} changes",
        "set_saving" to "Saving",
        "set_saved" to "Saved. Your games update in a few minutes.",
        "set_unsaved_title" to "Save your changes?",
        "set_discard" to "Discard",
        "set_notify_me" to "Notify me",
        "set_which_games" to "Which games",
        "set_kickoff" to "Kick-off",
        "set_lineups" to "Lineups",
        "set_kickoff_help" to "{lead} before",
        "set_lineups_help" to "About an hour before",
        "set_next_up" to "Next up",
        "set_my_teams" to "My teams",
        "set_other" to "Other games",
        "set_kept" to "Games I keep",
        "set_any_team" to "Any team",
        "set_lead" to "Kick-off reminder",
        "set_minutes" to "{n} min",
        "set_hour" to "1 hour",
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
        "refresh_failed" to "Couldn't refresh",
        "load_failed_title" to "Couldn't load your games",
        "load_failed_help" to "Check your connection and try again.",
        "briefing_failed" to "Couldn't load the briefing.",
        "briefing_none" to "No briefing for this game yet.",
        "watch_opens" to "Opens {time}",
        "watch_no_stream" to "No stream found yet",
        "watch_closed" to "Closed",
        "spoilers_hide" to "Hide scores & results",
        "spoilers_hint" to "No scores in your calendar or app",
        "spoilers_failed" to "Couldn't save. Try again.",
        "xi_today" to "Today's line-up",
        "xi_last" to "Last line-up",
        "xi_lineup" to "Line-up",
        "xi_last_v" to "v {team}",
        "xi_lands" to "{versus}. Today's at {time}",
        "xi_change" to "1 change",
        "xi_changes" to "{n} changes",
        "xi_no_changes" to "No changes",
        "xi_since" to "Changes since {team}",
        "xi_changes_title" to "Changes",
        "xi_in" to "In",
        "xi_out" to "Out",
        "xi_bench" to "Bench",
        "xi_none" to "No line-up for {team} yet.",
        "stories_title" to "Story lines",
        "stories_help" to "Add your own free Gemini API key to write short pre-match story lines for your games.",
        "stories_saved" to "A key is saved on your account.",
        "stories_field" to "Gemini API key",
        "stories_note" to "Stored encrypted on your Stubs account. Never shown again or shared.",
        "stories_link" to "https://aistudio.google.com/apikey",
        "stories_link_text" to "Get a free Gemini key in Google AI Studio",
        "stories_remove" to "Remove saved key",
        "stories_steps_1" to "Open Google AI Studio and sign in.",
        "stories_steps_2" to "Tap Create API key and copy it.",
        "stories_steps_3" to "Paste it below and save.",
        "sign_out" to "Sign out",
        "connect" to "Connect",
        "playlist_hint" to "https://<worker>/<path>/mygames.m3u",
        "briefing_title" to "Match briefing",
        "act_why" to "Why it matters",
        "act_who" to "Who's stepping in",
        "act_watch" to "What to watch",
        "build_up" to "Build-up",
        "playoff_picture" to "{conference} playoff picture",
        "in_the_hunt" to "In the hunt",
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
        "leagues_empty" to "The next games aren't scheduled yet.",
        "break_winter" to "Winter break",
        "break_rounds" to "Between rounds",
        "break_break" to "On a break",
        "break_days" to "days until it's back",
        "break_day" to "day until it's back",
        "break_today" to "Back today",
        "break_last" to "Last game {date}",
        "break_remind_set" to "Reminder set",
        "break_remind_note" to "You get it 15 minutes before the first game.",
        "break_next_round" to "Next up: {round}",
        "break_no_dates" to "The fixtures aren't out yet. They show up here as soon as they are.",
        "break_tbc" to "TBC",
        "break_now" to "Now",
        "break_first_games" to "First games back",
        "break_meanwhile" to "On while you wait",
        "break_calendar" to "Who's back when",
        "break_days_short" to "{n} days",
        "break_day_short" to "1 day",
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

    val alwaysOn = mapOf(
        "tab" to "On now",
        "heading" to "On now",
        "live" to "live",
        "now_on" to "on now",
        "until" to "Until {time}",
        "all_of" to "All {name}",
        "all_any" to "See all",
        "also" to "Also on now: {name}.",
        "page_now" to "On now",
        "page_channels" to "All day",
        "page_videos" to "Videos",
        "in_any" to "For you",
        "short_darts" to "Darts",
        "event" to "Event",
        "put_on" to "PUT IT ON",
        "open_app" to "OPEN YOUTUBE",
        "opens" to "Opens YouTube",
        "about" to "About {time}",
        "tv_league" to "TV channel",
        "tv_by" to "Your watch sources",
        "tv_player_tab" to "Channels",
        "tv_scores" to "shows scores",
        "tv_chip" to "24/7",
        "tv_meta" to "On now, all day",
        "tv_until" to "Until {day}",
        "tv_live" to "Live now",
        "tv_next" to "Next live: {time}",
        "tv_event_why" to "Live on {name} when play is on.",
        "tv_kicked_off" to "{name} just kicked off.",
        "fits" to "Done by kick-off",
        "count" to "{n} videos in a row",
        "count_one" to "1 video",
        "count_games" to "{n} games",
        "count_games_one" to "1 game",
        "from" to "From {name} on YouTube",
        "keep" to "KEEP WATCHING",
        "skip" to "SKIP TO THE NEXT",
        "next" to "NEXT",
        "kick_off_in" to "KICK-OFF IN {time}",
        "on_now" to "ON NOW",
        "kicked_off" to "It just kicked off.",
        "kicked_off_on" to "It just kicked off on {name}.",
        "watch_game" to "WATCH THE GAME",
        "keep_this" to "KEEP THIS ON",
        "back" to "BACK",
        "to_stubs" to "TO STUBS",
        "loading" to "Loading",
        "app_note" to "Plays in the YouTube app. Back brings you here for the next one.",
        "play_next" to "PLAY THE NEXT ONE",
        "refused" to "This can't play here. You can watch it in YouTube.",
        "no_app" to "This needs the YouTube app.",
        "hint" to "Nothing on? Stubs can put something on.",
        "hint_on" to "SWITCH IT ON",
        "hint_later" to "You can also find it in Settings.",
        "v_new" to "New from {name}",
        "darts_a" to "Ally Pally",
        "darts_b" to "all night",
        "darts_league" to "Darts",
        "darts_by" to "Official PDC",
        "darts_why" to "Walk-ons, tension and three thousand people in costume.",
        "week_a" to "The week",
        "week_b" to "rewound",
        "week_league" to "Highlights",
        "week_by" to "Official highlights",
        "week_why" to "Every big game you missed, best one first. No scores.",
        "clubs_a" to "My clubs",
        "clubs_b" to "the mix",
        "clubs_league" to "My clubs",
        "clubs_by" to "Their own channels",
        "clubs_why" to "Only your teams, from their own channels, one after the other.",
        "added_a" to "Added",
        "added_b" to "time",
        "added_league" to "Premier League",
        "added_by" to "Premier League",
        "added_why" to "An hour and a half of late winners. Nobody sits down.",
        "surf_a" to "Pipeline",
        "surf_b" to "on loop",
        "surf_league" to "Surfing",
        "surf_by" to "World Surf League",
        "surf_why" to "Big blue walls of water. The best thing to talk over.",
        "nfl_a" to "NFL",
        "nfl_b" to "any day",
        "nfl_league" to "NFL",
        "nfl_by" to "ESPN",
        "nfl_why" to "Films, legends and big arguments until the next kick-off.",
        "race_a" to "Night",
        "race_b" to "shift",
        "race_league" to "Motorsport",
        "race_by" to "Red Bull Motorsports",
        "race_why" to "Rally cars, desert trucks and very bad ideas at speed.",
        "hoops_a" to "Hoops",
        "hoops_b" to "overnight",
        "hoops_league" to "NBA",
        "hoops_by" to "NBA",
        "hoops_why" to "Last night in the NBA, then the best plays of all time.",
        "talk_a" to "Fussball",
        "talk_b" to "Stammtisch",
        "talk_league" to "German talk",
        "talk_by" to "11FREUNDE",
        "talk_why" to "Old rows, long talks and strong opinions on the Bundesliga.",
        "climb_a" to "Uphill",
        "climb_b" to "only",
        "climb_league" to "Cycling",
        "climb_by" to "Global Cycling Network",
        "climb_why" to "Mountains, suffering and somebody else's legs.",
        "classic_a" to "Before",
        "classic_b" to "kick-off",
        "classic_league" to "Classic match",
        "classic_by" to "Official full games",
        "classic_why" to "To warm up for {name}.",
        "v_walk_ons" to "The best walk-ons",
        "v_nine_darters" to "Every nine-darter at Ally Pally",
        "v_walk_ons_last" to "Last year's walk-ons",
        "v_walk_ons_ever" to "The best walk-ons of all time",
        "v_added_90" to "Ninety minutes of added time",
        "v_last_minute" to "The last-minute drama",
        "v_every_minute" to "One for every minute on the clock",
        "v_unforgettable" to "The unforgettable ones",
        "v_pipe_film" to "A week at Pipeline",
        "v_best_waves" to "The 25 best waves of the tour",
        "v_pipe_waves" to "Every excellent wave at Pipe",
        "v_perfect_tens" to "The perfect tens",
        "v_tillman" to "Pat Tillman, the film",
        "v_qb_tiers" to "Where the great quarterbacks belong",
        "v_cooper" to "Cooper Manning on his brothers",
        "v_bad" to "Bryan Cranston visits the Mannings",
        "v_madden" to "The Madden film, defended",
        "v_hardest_race" to "The hardest race on earth",
        "v_rally_hour" to "An hour of rally, raw sound",
        "v_off_road" to "An F1 car goes off-road",
        "v_fastest" to "Rally, motocross or Dakar",
        "v_rally_stages" to "The 20 greatest rally stages",
        "v_plays_25" to "The best plays of 25 years",
        "v_plays_decade" to "The plays of the decade",
        "v_dunks" to "The dunks of the decade",
        "v_crossovers" to "The crossovers of the decade",
        "v_doppelpass_rows" to "When Doppelpass boils over",
        "v_doppelpass_cult" to "Doppelpass, the cult moments",
        "v_gerland" to "Hermann Gerland talks",
        "v_mattuschka" to "Torsten Mattuschka talks",
        "v_addo" to "Otto Addo talks",
        "v_como" to "How romantic is Como, really?",
        "v_ride_300" to "300 km across Flanders",
        "v_andes" to "Beyond Death Road in the Andes",
        "v_extreme_race" to "The most extreme bike race",
        "v_epic_rides" to "The very best epic rides",
        "picks_a" to "Picked",
        "picks_b" to "for you",
        "picks_league" to "Your interests",
        "picks_by" to "From everything you like",
        "picks_why" to "A bit of everything you're into. New picks every day.",
        "snow_a" to "Deep",
        "snow_b" to "powder",
        "snow_league" to "Snow",
        "snow_by" to "Red Bull Snow",
        "snow_why" to "Ski and snowboard films. Steep faces, no lift queue.",
        "wild_a" to "Bad ideas",
        "wild_b" to "done well",
        "wild_league" to "Adventure",
        "wild_by" to "Red Bull",
        "wild_why" to "Wingsuits, icebergs and homemade flying machines.",
        "tennis_a" to "Advantage",
        "tennis_b" to "you",
        "tennis_league" to "Tennis",
        "tennis_by" to "Tennis TV",
        "tennis_why" to "The best shots of the season, and the silliest moments.",
        "golf_a" to "Quiet,",
        "golf_b" to "please",
        "golf_league" to "Golf",
        "golf_by" to "DP World Tour",
        "golf_why" to "An hour of great shots, then the ones that went badly wrong.",
        "ice_a" to "On thin",
        "ice_b" to "ice",
        "ice_league" to "Ice hockey",
        "ice_by" to "The NHL and its clubs",
        "ice_why" to "Big hits, long bus rides and life inside the NHL.",
        "v_snow_paved" to "Paved, the snowboard film",
        "v_snow_cant_not" to "We Can't Not, told by Sean Bean",
        "v_snow_chamonix" to "Freeriding above Chamonix",
        "v_snow_ultimate" to "The ultimate ski run",
        "v_snow_roots" to "Roots, where freeskiing began",
        "v_snow_crow" to "As the Crow Flies, the snowboard film",
        "v_wild_iceberg" to "Climbing an iceberg to dive off it",
        "v_wild_wingsuit" to "The wingsuit obstacle course",
        "v_wild_flugtag" to "A hundred Flugtag crashes",
        "v_wild_monkey" to "The longest monkey bars ever built",
        "v_wild_skate" to "How fast can a skateboard go?",
        "v_wild_soapbox" to "A hundred soapbox crashes",
        "v_tennis_shots" to "The 100 best shots of 2026",
        "v_tennis_funny" to "The players at their funniest",
        "v_tennis_iq" to "The cleverest points of 2026",
        "v_tennis_laughs" to "A year of laughs on court",
        "v_golf_hour" to "An hour of the best shots of 2026",
        "v_golf_crazy" to "The craziest moments of December",
        "v_golf_drive" to "The longest driver in the world",
        "v_golf_unlucky" to "The unluckiest shots of 2026",
        "v_golf_lucky" to "The luckiest shots of 2026",
        "v_ice_draft" to "Inside the 2026 draft",
        "v_ice_road" to "Life on the road in the NHL",
        "v_ice_bonds" to "Built on bonds, with the Jets",
        "in_soccer" to "Football",
        "in_nfl" to "NFL",
        "in_motorsport" to "Motorsport",
        "in_nba" to "Basketball",
        "in_mlb" to "Baseball",
        "in_nhl" to "Ice hockey",
        "in_tennis" to "Tennis",
        "in_golf" to "Golf",
        "in_darts" to "Darts and snooker",
        "in_cycling" to "Cycling",
        "in_surfing" to "Surfing",
        "in_snow" to "Snow",
        "in_adventure" to "Adventure",
        "in_racing" to "Horse racing",
        "in_fav" to "Lots",
        "in_some" to "Some",
        "in_off" to "Off",
        "v_ajax_twente" to "Ajax v Twente, May 2011",
        "v_az_ajax" to "AZ v Ajax, the 2007 cup",
        "v_bayern_city" to "Bayern v Man City, the full game",
        "v_arsenal_united" to "Arsenal v Man United",
        "v_liverpool_arsenal" to "Liverpool v Arsenal, 2018",
        "v_chelsea_spurs" to "Chelsea v Spurs, 2016",
    )

    val alwaysOnPhone = mapOf(
        "put_on" to "Put it on",
        "open_app" to "Open YouTube",
        "offer" to "Nothing on?",
        "offer_help" to "Stubs can put something on.",
        "offer_on" to "Switch it on",
        "offer_no" to "No thanks",
        "set_help" to "Big events, your channels and videos, beside your games",
        "skip" to "Next video",
        "close" to "Close",
        "kick_off_in" to "Kick-off in",
        "watch_game" to "Watch the game",
        "keep_this" to "Keep this on",
        "interests" to "Your interests",
        "interests_intro" to "The sports you follow come first. Say what else you want more of, or not at all. It counts on your TV too.",
        "interests_auto" to "Back to automatic",
        "interests_auto_help" to "Goes by the sports you follow in Stubs",
        "interests_failed" to "Couldn't save that. Try again.",
        "interests_none" to "Your interests show up here once Stubs has loaded them.",
        "refused" to "This won't play here. You can watch it in YouTube.",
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
