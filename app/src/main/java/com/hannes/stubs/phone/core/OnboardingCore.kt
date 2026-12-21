package com.hannes.stubs.phone.core

import androidx.annotation.DrawableRes
import com.hannes.stubs.phone.R

enum class OnboardingStep {
    WELCOME,
    INVITE,
    NAME,
    SPORTS,
    TEAMS,
    COVERAGE,
    TV_LANGUAGE,
    SPOILERS,
    BUILDING,
}

enum class SportOption(
    val key: String,
    val title: String,
    val subtitle: String,
    @DrawableRes val heroRes: Int,
) {
    SOCCER("soccer", "Football", "Your clubs, plus the big games across Europe and international nights.", R.drawable.onb_hero_soccer),
    NFL("nfl", "NFL", "One team, plus prime time, playoffs, international and holiday games.", R.drawable.onb_hero_nfl),
    F1("f1", "Formula 1", "Race weekends: the races, qualifying and sprints.", R.drawable.onb_hero_f1),
    CFB("cfb", "College football", "One team, plus AP top-15 clashes, title games and the playoff.", R.drawable.onb_hero_cfb),
    MLB("mlb", "MLB playoffs", "The ALCS, NLCS and World Series.", R.drawable.onb_hero_mlb),
    UFC("ufc", "UFC", "The numbered events, or every card.", R.drawable.onb_hero_ufc),
}

enum class BigGamesBar(val key: String, val label: String, val detail: String, val slashes: Int) {
    MAKE_TIME("make_time", "Only Must watch", "The few you'd make time for.", 3),
    WORTH_IT("worth_it", "Must watch & Good watch", "Plus the ones worth it if you're free.", 2),
    ALL("all", "Every big game", "Even the optional ones.", 1),
}

data class CatalogTeam(
    val id: String,
    val sport: String,
    val name: String,
    val league: String,
    val abbr: String,
    val full: String = "",
)

object OnboardingCatalog {
    val teams: List<CatalogTeam> = listOf(
        CatalogTeam("132", "soccer", "Bayern Munich", "Bundesliga", "FCB"),
        CatalogTeam("124", "soccer", "Borussia Dortmund", "Bundesliga", "BVB"),
        CatalogTeam("598", "soccer", "1. FC Union Berlin", "Bundesliga", "FCU"),
        CatalogTeam("131", "soccer", "Bayer Leverkusen", "Bundesliga", "B04"),
        CatalogTeam("125", "soccer", "Eintracht Frankfurt", "Bundesliga", "SGE"),
        CatalogTeam("359", "soccer", "Arsenal", "Premier League", "ARS"),
        CatalogTeam("364", "soccer", "Liverpool", "Premier League", "LIV"),
        CatalogTeam("382", "soccer", "Manchester City", "Premier League", "MCI"),
        CatalogTeam("363", "soccer", "Chelsea", "Premier League", "CHE"),
        CatalogTeam("367", "soccer", "Tottenham Hotspur", "Premier League", "TOT"),
        CatalogTeam("139", "soccer", "Ajax", "Eredivisie", "AJA"),
        CatalogTeam("148", "soccer", "PSV Eindhoven", "Eredivisie", "PSV"),
        CatalogTeam("142", "soccer", "Feyenoord", "Eredivisie", "FEY"),
        CatalogTeam("86", "soccer", "Real Madrid", "LaLiga", "RMA"),
        CatalogTeam("83", "soccer", "Barcelona", "LaLiga", "BAR"),
        CatalogTeam("15", "nfl", "Miami Dolphins", "AFC East", "MIA"),
        CatalogTeam("2", "nfl", "Buffalo Bills", "AFC East", "BUF"),
        CatalogTeam("12", "nfl", "Kansas City Chiefs", "AFC West", "KC"),
        CatalogTeam("9", "nfl", "Green Bay Packers", "NFC North", "GB"),
        CatalogTeam("25", "nfl", "San Francisco 49ers", "NFC West", "SF"),
        CatalogTeam("8", "nfl", "Detroit Lions", "NFC North", "DET"),
        CatalogTeam("21", "nfl", "Philadelphia Eagles", "NFC East", "PHI"),
        CatalogTeam("33", "nfl", "Baltimore Ravens", "AFC North", "BAL"),
    )
}

data class OnboardingDraft(
    val inviteCode: String = "",
    val name: String = "",
    val selectedSports: Set<SportOption> = setOf(SportOption.SOCCER),
    val selectedTeams: List<CatalogTeam> = emptyList(),
    val bigGamesBar: BigGamesBar = BigGamesBar.WORTH_IT,
    val broadcastModeLocal: Boolean = true,
    val primaryLanguage: String = "en",
    val hideSpoilers: Boolean = false,
) {
    val leadTeamName: String
        get() = selectedTeams.firstOrNull()?.name ?: "your team"
}
