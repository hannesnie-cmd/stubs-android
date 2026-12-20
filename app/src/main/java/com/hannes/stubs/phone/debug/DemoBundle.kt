package com.hannes.stubs.phone.debug

import com.hannes.stubs.phone.core.Briefing
import com.hannes.stubs.phone.core.CompetitionTable
import com.hannes.stubs.phone.core.HeroArtIndex
import com.hannes.stubs.phone.core.LeaguesData
import com.hannes.stubs.phone.core.LoadedGames

data class DemoBundle(
    val loaded: LoadedGames,
    val heroArt: HeroArtIndex,
    val leagues: LeaguesData,
    val tables: Map<String, CompetitionTable>,
    val briefings: Map<String, Briefing>,
)
