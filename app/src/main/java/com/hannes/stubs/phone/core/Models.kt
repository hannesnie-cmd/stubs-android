package com.hannes.stubs.phone.core

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

enum class FreeKind { PLAY, HANDOFF, INFO }

data class FreeHandoff(
    val app: String,
    val pkg: String? = null,
    val url: String? = null,
    val deepLink: String? = null,
    val needs: String? = null,
    val note: String? = null,
    val account: String? = null,
)

data class FreeOption(
    val channel: String,
    val name: String,
    val label: String,
    val kind: FreeKind,
    val stream: String? = null,
    val handoff: FreeHandoff? = null,
    val login: Boolean = false,
    val lang: String? = null,
) {
    fun asPlay(): Channel? {
        if (kind != FreeKind.PLAY || stream.isNullOrBlank()) return null
        return Channel(name = label, url = stream, free = channel, lang = lang)
    }

    fun asHandoff(): Channel? {
        if (kind != FreeKind.HANDOFF || handoff == null) return null
        return Channel(name = label, url = "", handoff = handoff, free = channel, lang = lang)
    }
}

data class Channel(
    val name: String,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val handoff: FreeHandoff? = null,
    val free: String? = null,
    val lang: String? = null,
    val quality: String? = null,
    val isPublic: Boolean = false,
    val alive: Boolean? = null,
    val source: String? = null,
) {
    val pickerLang: String? get() = if (isPublic) null else lang
}

data class Team(
    val id: String? = null,
    val name: String,
    val logo: String? = null,
    val aliases: List<String> = emptyList(),
)

data class WindowWorth(
    val score: Double,
    val reasons: List<String>,
)

data class RootFor(
    val uid: String?,
    val team: String?,
    val why: String?,
)

data class GameWindow(
    val id: String,
    val competition: String?,
    val label: String,
    val start: Instant?,
    val end: Instant?,
    val children: List<String>,
    val worth: WindowWorth,
    val rootFor: List<RootFor>,
    val copies: List<Channel>,
) {
    fun isOpen(now: Instant): Boolean {
        if (copies.none { it.url.isNotEmpty() }) return false
        if (start != null && now.isBefore(start.minusSeconds(Game.OPENS_BEFORE_SECONDS))) return false
        if (end != null && now.isAfter(end.plusSeconds(Game.CLOSES_AFTER_SECONDS))) return false
        return true
    }

    fun isLive(now: Instant): Boolean =
        start != null && end != null && !now.isBefore(start) && now.isBefore(end)
}

data class TeamFields(
    val home: Long,
    val away: Long,
)

data class Game(
    val tvgId: String,
    val title: String,
    val channel: Channel,
    val backup: Channel? = null,
    val logo: String? = null,
    val mine: Boolean = false,
    val marker: String = "",
    val kickoff: Instant? = null,
    val end: Instant? = null,
    val liveInName: Boolean = false,
    val sport: String? = null,
    val competition: String? = null,
    val tier: String? = null,
    val aim: String? = null,
    val facts: String? = null,
    val home: Team? = null,
    val away: Team? = null,
    val background: String? = null,
    val opens: Instant? = null,
    val closes: Instant? = null,
    val story: String? = null,
    val briefing: Boolean = false,
    val crest: String? = null,
    val homeAbbr: String? = null,
    val awayAbbr: String? = null,
    val homeCrest: String? = null,
    val awayCrest: String? = null,
    val copies: List<Channel> = emptyList(),
    val watchUrl: String? = null,
    val watchAltUrl: String? = null,
    val watchAltLabel: String? = null,
    val window: String? = null,
    val starred: Boolean = false,
    val unconfirmed: Boolean = false,
    val picked: Boolean = false,
    val hero: Boolean = false,
    val fields: TeamFields? = null,
    val sameColour: Boolean = false,
    val circuit: String? = null,
    val free: List<FreeOption> = emptyList(),
    val publicSlug: String? = null,
    val publicPlayers: List<Channel> = emptyList(),
    val competitionShort: String? = null,
    val competitionKey: String? = null,
    val matchday: Int? = null,
    val round: String? = null,
    val season: String? = null,
    val venue: String? = null,
    val broadcaster: String? = null,
    val summary: String? = null,
) {
    companion object {
        const val OPENS_BEFORE_SECONDS: Long = 120 * 60
        const val CLOSES_AFTER_SECONDS: Long = 60 * 60
        val VALID_TIERS = setOf("make_time", "worth_it")
    }

    fun playable(): List<Channel> {
        if (unconfirmed) return emptyList()
        val raw = if (copies.isEmpty()) listOfNotNull(channel, backup) else copies
        return deduplicatedChannels(raw.filter { it.url.isNotEmpty() })
    }

    fun candidates(): List<Channel> {
        if (!unconfirmed) return emptyList()
        return deduplicatedChannels(copies.filter { it.url.isNotEmpty() })
    }

    fun isLive(now: Instant): Boolean {
        if (kickoff != null && end != null) {
            return !now.isBefore(kickoff) && now.isBefore(end)
        }
        return liveInName
    }

    fun opensAt(): Instant? = opens ?: kickoff?.minusSeconds(OPENS_BEFORE_SECONDS)
    fun closesAt(): Instant? = closes ?: end?.plusSeconds(CLOSES_AFTER_SECONDS)

    fun isOpen(now: Instant): Boolean {
        val o = opensAt() ?: return true
        val c = closesAt() ?: return !now.isBefore(o)
        return !now.isBefore(o) && !now.isAfter(c)
    }

    fun hasEnded(now: Instant): Boolean = end != null && !now.isBefore(end)

    fun awayFirst(brand: BrandConfig): Boolean =
        sport?.lowercase() in brand.awayFirstSports

    fun displayMatchup(brand: BrandConfig): Pair<String, String?> {
        val h = home?.name
        val a = away?.name
        if (h == null || a == null) return title to null
        return if (awayFirst(brand)) brand.short(a) to brand.short(h)
        else brand.short(h) to brand.short(a)
    }

    fun matchupSeparator(brand: BrandConfig): String =
        if (awayFirst(brand)) brand.matchupAt else brand.matchupVersus
}

fun deduplicatedChannels(list: List<Channel>): List<Channel> {
    val seen = LinkedHashSet<String>()
    return list.filter { seen.add(it.url) }
}

// MARK: - Home Block & Resolved Views

data class HomeHero(
    val uid: String,
    val candidates: List<String> = emptyList(),
    val tier: Int = 2,
    val marquee: Boolean = false,
    val competitionKey: String? = null,
    val clubs: List<String> = emptyList(),
    val eyebrowLeague: String? = null,
    val tierWord: String? = null,
    val stripLabel: String? = null,
    val date: String? = null,
    val time: String? = null,
    val venue: String? = null,
    val broadcaster: String? = null,
    val summary: String? = null,
)

data class HomeTabBlock(
    val key: String?,
    val label: String,
    val date: String?,
    val uids: List<String>,
)

data class HomeBlock(
    val hero: HomeHero?,
    val heroes: List<HomeHero>,
    val tabs: List<HomeTabBlock>,
)

data class RailDay(
    val key: String?,
    val label: String,
    val date: String?,
    val games: List<Game>,
)

data class HeroViewModel(
    val uid: String,
    val line1: String,
    val line2: String?,
    val separator: String,
    val homeCrest: String?,
    val awayCrest: String?,
    val homeAbbr: String,
    val awayAbbr: String,
    val competitionKey: String?,
    val clubs: List<String>,
    val tier: Int,
    val league: String?,
    val tierWord: String?,
    val stripLabel: String?,
    val date: String?,
    val time: String?,
    val venue: String?,
    val broadcaster: String?,
    val summary: String?,
    val isLive: Boolean,
)

data class LoadedGames(
    val games: List<Game>,
    val fromJson: Boolean,
    val watch: Boolean = true,
    val ready: Boolean = true,
    val windows: List<GameWindow> = emptyList(),
    val publicAsk: Boolean = false,
    val home: HomeBlock? = null,
)

// MARK: - Leagues & Standings Models

data class LgSide(
    val code: String,
    val name: String,
    val short: String,
    val colour: Long?,
    val crest: String?,
)

data class LgGame(
    val id: String,
    val league: String,
    val kickoff: Instant,
    val end: Instant,
    val tbd: Boolean = false,
    val home: LgSide,
    val away: LgSide,
    val round: String? = null,
    val tier: String? = null,
    val why: String? = null,
    val stakes: String? = null,
    val posHome: Int? = null,
    val posAway: Int? = null,
    val channelName: String? = null,
    val play: String = "",
    val inIptv: Boolean = false,
    val starred: Boolean = false,
    val pin: String? = null,
    val window: String? = null,
    val full: Boolean = false,
    val sure: Boolean = false,
    val unconfirmed: Boolean = false,
    val sport: String = "soccer",
    val at: String? = null,
    val publicSlug: String? = null,
    val publicPlayers: List<Channel> = emptyList(),
) {
    val first: LgSide get() = if (at != null) away else home
    val second: LgSide get() = if (at != null) home else away
    val sep: String get() = at ?: BrandDefaults.MATCHUP_VERSUS
}

data class LgKonferenz(
    val window: String?,
    val label: String,
    val play: String,
    val inIptv: Boolean,
)

data class LgSlot(
    val id: String,
    val league: String,
    val kickoff: Instant,
    val end: Instant,
    val konferenz: LgKonferenz?,
    val games: List<LgGame>,
    val face: Int,
    val more: Int,
)

sealed interface LgItem {
    val id: String
    val kickoff: Instant
    val end: Instant

    data class SingleGame(val game: LgGame) : LgItem {
        override val id: String get() = game.id
        override val kickoff: Instant get() = game.kickoff
        override val end: Instant get() = game.end
    }

    data class Slot(val slot: LgSlot) : LgItem {
        override val id: String get() = slot.id
        override val kickoff: Instant get() = slot.kickoff
        override val end: Instant get() = slot.end
    }
}

data class LgBreak(
    val kind: Kind = Kind.OTHER,
    val last: LocalDate? = null,
    val nextRound: String? = null,
    val first: List<LgGame> = emptyList(),
) {
    enum class Kind(val raw: String) {
        WINTER("winter"),
        ROUNDS("rounds"),
        OTHER("break"),
        ;

        companion object {
            fun from(raw: String?): Kind = entries.firstOrNull { it.raw == raw } ?: OTHER
        }
    }
}

data class LgRow(
    val slug: String,
    val label: String,
    val logo: String?,
    val mine: Boolean,
    val worth: Int,
    val back: LocalDate?,
    val items: List<LgItem>,
    val pause: LgBreak? = null,
) {
    val onBreak: Boolean get() = items.isEmpty()

    val games: List<LgGame>
        get() {
            val seen = mutableSetOf<String>()
            return items.flatMap { item ->
                when (item) {
                    is LgItem.SingleGame -> listOf(item.game)
                    is LgItem.Slot -> item.slot.games
                }
            }.filter { seen.add(it.id) }.sortedBy { it.kickoff }
        }
}

fun breakProgress(last: LocalDate?, back: LocalDate, today: LocalDate): Pair<Int, Double?> {
    val left = maxOf(0, java.time.temporal.ChronoUnit.DAYS.between(today, back).toInt())
    if (last == null) return left to null
    val total = java.time.temporal.ChronoUnit.DAYS.between(last, back).toInt()
    if (total <= 0) return left to null
    return left to (1.0 - left.toDouble() / total.toDouble()).coerceIn(0.0, 1.0)
}

fun leaguesComingBack(rows: List<LgRow>): List<Pair<LgRow, LocalDate>> =
    rows.withIndex()
        .mapNotNull { (i, r) ->
            val b = r.back
            if (r.onBreak && b != null) Triple(i, r, b) else null
        }
        .sortedWith(compareBy({ it.third }, { it.first }))
        .map { it.second to it.third }

fun gamesWhileYouWait(rows: List<LgRow>, now: Instant, limit: Int = 6): List<LgGame> {
    fun rank(g: LgGame): Int = when {
        g.pin == "mine" || g.starred -> 0
        g.tier == "make_time" -> 1
        g.tier == "worth_it" -> 2
        else -> 3
    }
    return rows.flatMap { it.games }
        .filter { it.end.isAfter(now) }
        .sortedWith(compareBy({ rank(it) }, { it.kickoff }))
        .take(limit)
        .sortedBy { it.kickoff }
}

data class Popcorn(
    val score: Int,
    val tags: List<String> = emptyList(),
    val tail: String? = null,
)

data class HlVideo(
    val id: String,
    val channel: String? = null,
)

data class Highlight(
    val id: String,
    val title: String,
    val sport: String? = null,
    val competition: String? = null,
    val mine: Boolean = false,
    val kickoff: Instant,
    val home: Team? = null,
    val away: Team? = null,
    val popcorn: Popcorn? = null,
    val video: HlVideo? = null,
    val until: Instant? = null,
    val background: String? = null,
    val crest: String? = null,
    val homeAbbr: String? = null,
    val awayAbbr: String? = null,
    val homeCrest: String? = null,
    val awayCrest: String? = null,
) {
    val ready: Boolean get() = video != null
}

fun LgGame.toGame(brand: BrandConfig): Game {
    val title = "${brand.short(first.name)} $sep ${brand.short(second.name)}"
    return Game(
        tvgId = id,
        title = title,
        channel = Channel(name = channelName.orEmpty(), url = play),
        mine = pin == "mine",
        kickoff = kickoff,
        end = end,
        sport = sport,
        competition = league,
        competitionKey = competitionLogoKeys(league).firstOrNull(),
        tier = tier,
        aim = why,
        home = Team(id = home.code, name = home.name),
        away = Team(id = away.code, name = away.name),
        homeAbbr = home.code,
        awayAbbr = away.code,
        homeCrest = home.crest,
        awayCrest = away.crest,
        copies = if (play.isNotEmpty()) listOf(Channel(name = channelName.orEmpty(), url = play)) else emptyList(),
        briefing = full || id.startsWith("espn-"),
        starred = starred,
        unconfirmed = unconfirmed,
        round = round,
        publicSlug = publicSlug,
        publicPlayers = publicPlayers,
    )
}

data class LeaguesData(
    val builtAt: Instant?,
    val playBeforeMinutes: Int = 120,
    val nowNext: List<LgItem> = emptyList(),
    val nextKickoff: Instant? = null,
    val rows: List<LgRow> = emptyList(),
)

data class StandingsRow(
    val id: String,
    val rank: Int,
    val name: String,
    val abbr: String? = null,
    val crest: String? = null,
    val played: Int = 0,
    val won: Int = 0,
    val drawn: Int = 0,
    val lost: Int = 0,
    val gf: Int = 0,
    val ga: Int = 0,
    val gd: Int = 0,
    val points: Int = 0,
    val zone: String? = null,
    val zoneColor: Long? = null,
    val form: String? = null,
    val tied: Int = 0,
    val pct: Double? = null,
    val pf: Int = 0,
    val pa: Int = 0,
    val diff: Int = 0,
    val seed: Int? = null,
    val clincher: String? = null,
    val streak: String? = null,
) {
    val code: String
        get() = abbr?.takeIf { it.isNotBlank() }
            ?: name.uppercase().filter { it.isLetter() }.take(3).ifEmpty { "?" }

    val nflRecord: String get() = if (tied > 0) "$won-$lost-$tied" else "$won-$lost"
}

data class StandingsGroup(
    val id: String,
    val name: String? = null,
    val conference: String? = null,
    val rows: List<StandingsRow>,
)

data class CompetitionTable(
    val slug: String,
    val sport: String,
    val name: String,
    val season: String? = null,
    val logo: String? = null,
    val groups: List<StandingsGroup>,
    val fetchedAt: Instant? = null,
) {
    val isNfl: Boolean get() = sport.equals("nfl", ignoreCase = true)
}

// MARK: - Briefing Models

data class BriefTeam(
    val id: String,
    val name: String,
    val abbr: String? = null,
    val colour: Long? = null,
)

data class BriefTableRow(
    val id: String,
    val rank: Int,
    val name: String,
    val points: Int,
    val ifWin: Int? = null,
    val mine: Boolean = false,
    val opponent: Boolean = false,
    val gapBefore: Boolean = false,
    val playing: Boolean = false,
)

data class FormGame(
    val result: String,
    val opponent: String? = null,
    val home: Boolean? = null,
    val score: String? = null,
)

data class TeamForm(
    val team: String,
    val name: String,
    val games: List<FormGame>,
)

data class Meeting(
    val date: Instant?,
    val home: String,
    val away: String,
    val homeScore: Int?,
    val awayScore: Int?,
    val result: String?,
)

data class HeadToHead(
    val team: String,
    val games: List<Meeting>,
    val wins: Int,
    val draws: Int,
    val losses: Int,
)

data class BriefLeader(
    val kind: String,
    val name: String,
    val value: Int,
    val teamId: String?,
    val teamName: String?,
    val matches: Int?,
)

data class SquadPlayer(
    val number: Int?,
    val name: String,
    val position: String?,
    val formationPlace: Int?,
    val captain: Boolean,
)

data class Squad(
    val team: String,
    val formation: String?,
    val starters: List<SquadPlayer>,
    val bench: List<SquadPlayer>,
)

data class LastXi(
    val opponent: String,
    val date: Instant? = null,
    val competition: String? = null,
    val squad: Squad,
)

data class XiChanges(
    val ins: List<String> = emptyList(),
    val outs: List<String> = emptyList(),
)

data class BriefLineups(
    val home: Squad?,
    val away: Squad?,
    val homeLast: LastXi? = null,
    val awayLast: LastXi? = null,
    val homeChanges: XiChanges? = null,
    val awayChanges: XiChanges? = null,
)

data class BriefQuote(
    val text: String,
    val speaker: String? = null,
    val t: Int = 0,
    val lang: String = "en",
)

data class BriefVideo(
    val title: String,
    val channel: String? = null,
    val published: Instant? = null,
    val videoId: String,
    val quotes: List<BriefQuote> = emptyList(),
)

data class OtherGame(
    val start: Instant? = null,
    val state: String? = null,
    val home: String,
    val away: String,
    val score: String? = null,
)

data class NflMeetingSide(
    val id: String? = null,
    val name: String,
    val score: Int? = null,
)

data class NflLastMeeting(
    val date: String? = null,
    val season: Int? = null,
    val week: Int? = null,
    val home: NflMeetingSide,
    val away: NflMeetingSide,
)

data class NflRecord(
    val total: String? = null,
    val home: String? = null,
    val road: String? = null,
    val conf: String? = null,
)

data class BriefStake(
    val forTeam: String,
    val text: String,
)

data class BriefNewsArticle(
    val headline: String,
    val source: String,
    val published: Instant?,
    val url: String?,
)

data class BriefNews(
    val summary: String,
    val articles: List<BriefNewsArticle>,
)

data class NflDivisionRow(
    val group: String,
    val rank: Int,
    val id: String,
    val name: String,
    val record: String?,
    val seed: Int?,
    val clincher: String?,
    val playing: Boolean,
)

data class NflLeader(
    val team: String,
    val kind: String,
    val name: String,
    val short: String?,
    val pos: String?,
    val value: String,
    val unit: String?,
    val line: String?,
)

data class NflInjury(
    val team: String,
    val name: String,
    val pos: String?,
    val status: String,
    val detail: String?,
)

data class NflWeather(
    val tempC: Double?,
    val gustKmh: Double?,
    val precip: Double?,
    val outdoor: Boolean?,
)

data class NflBlock(
    val week: Int? = null,
    val kicker: String? = null,
    val tag: String? = null,
    val division: List<NflDivisionRow> = emptyList(),
    val leaders: List<NflLeader> = emptyList(),
    val injuries: List<NflInjury>? = null,
    val units: Map<String, Map<String, Double>>? = null,
    val extra: Map<String, Map<String, Double>>? = null,
    val weather: NflWeather? = null,
    val lastMeeting: NflLastMeeting? = null,
    val records: Map<String, NflRecord>? = null,
)

data class Briefing(
    val id: String,
    val sport: String,
    val competition: String?,
    val round: String?,
    val kickoff: Instant?,
    val started: Boolean,
    val spoilers: Boolean,
    val home: BriefTeam,
    val away: BriefTeam,
    val mine: String?,
    val venue: String?,
    val tv: String?,
    val lineupsAt: Instant?,
    val story: String?,
    val hooks: List<String>,
    val stakes: List<BriefStake>,
    val table: List<BriefTableRow>,
    val form: List<TeamForm>,
    val h2h: HeadToHead?,
    val leaders: List<BriefLeader>,
    val lineups: BriefLineups?,
    val floor: String?,
    val worth: List<String>,
    val news: BriefNews?,
    val nfl: NflBlock?,
    val videos: List<BriefVideo> = emptyList(),
    val otherGames: List<OtherGame> = emptyList(),
    val frozenAt: Instant? = null,
) {
    val lineupsIn: Boolean get() = lineups?.home != null || lineups?.away != null
    val myTeam: BriefTeam get() = if (mine == away.id) away else home
}

enum class BriefingAct(val title: String) {
    WHY("Why it matters"),
    WHO("Who's stepping in"),
    WATCH("What to watch"),
}

fun countdownText(kickoff: Instant?, now: Instant = Instant.now()): String? {
    if (kickoff == null || !now.isBefore(kickoff)) return null
    val mins = Duration.between(now, kickoff).toMinutes()
    return when {
        mins < 1 -> "UNDER 1 MIN"
        mins < 60 -> "$mins MIN"
        mins < 24 * 60 -> String.format("%d H %02d MIN", mins / 60, mins % 60)
        else -> {
            val days = mins / (24 * 60)
            "$days DAY${if (days == 1L) "" else "S"}"
        }
    }
}
