package com.hannes.stubs.phone.state

import com.hannes.stubs.phone.core.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val draft: OnboardingDraft = OnboardingDraft(),
    val teamQuery: String = "",
    val buildReady: Boolean = false,
)

class OnboardingViewModel {
    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    private val orderedSteps = listOf(
        OnboardingStep.WELCOME,
        OnboardingStep.NAME,
        OnboardingStep.SPORTS,
        OnboardingStep.TEAMS,
        OnboardingStep.COVERAGE,
        OnboardingStep.TV_LANGUAGE,
        OnboardingStep.SPOILERS,
        OnboardingStep.BUILDING,
    )

    fun next() {
        val cur = _state.value.step
        val idx = orderedSteps.indexOf(cur)
        if (idx >= 0 && idx + 1 < orderedSteps.size) {
            var nextStep = orderedSteps[idx + 1]
            // Skip team picker if no selected sport uses teams
            if (nextStep == OnboardingStep.TEAMS &&
                _state.value.draft.selectedSports.none { it == SportOption.SOCCER || it == SportOption.NFL }
            ) {
                nextStep = OnboardingStep.COVERAGE
            }
            _state.update { it.copy(step = nextStep) }
        }
    }

    fun back(): Boolean {
        val cur = _state.value.step
        val idx = orderedSteps.indexOf(cur)
        if (idx <= 0) return false
        var prevStep = orderedSteps[idx - 1]
        if (prevStep == OnboardingStep.TEAMS &&
            _state.value.draft.selectedSports.none { it == SportOption.SOCCER || it == SportOption.NFL }
        ) {
            prevStep = OnboardingStep.SPORTS
        }
        _state.update { it.copy(step = prevStep) }
        return true
    }

    fun setName(name: String) {
        _state.update { it.copy(draft = it.draft.copy(name = name)) }
    }

    fun toggleSport(sport: SportOption) {
        _state.update { st ->
            val current = st.draft.selectedSports
            val next = if (sport in current) current - sport else current + sport
            st.copy(draft = st.draft.copy(selectedSports = next))
        }
    }

    fun setTeamQuery(query: String) {
        _state.update { it.copy(teamQuery = query) }
    }

    fun toggleTeam(team: CatalogTeam) {
        _state.update { st ->
            val list = st.draft.selectedTeams
            val updated = if (list.any { it.id == team.id && it.sport == team.sport }) {
                list.filterNot { it.id == team.id && it.sport == team.sport }
            } else if (list.size < 4) {
                list + team
            } else {
                list
            }
            st.copy(draft = st.draft.copy(selectedTeams = updated))
        }
    }

    fun setBigGamesBar(bar: BigGamesBar) {
        _state.update { it.copy(draft = it.draft.copy(bigGamesBar = bar)) }
    }

    fun setBroadcastMode(local: Boolean) {
        _state.update { it.copy(draft = it.draft.copy(broadcastModeLocal = local)) }
    }

    fun setPrimaryLanguage(lang: String) {
        _state.update { it.copy(draft = it.draft.copy(primaryLanguage = lang)) }
    }

    fun setHideSpoilers(hide: Boolean) {
        _state.update { it.copy(draft = it.draft.copy(hideSpoilers = hide)) }
    }

    fun markBuildReady() {
        _state.update { it.copy(buildReady = true) }
    }
}
