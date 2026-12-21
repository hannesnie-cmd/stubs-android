package com.hannes.stubs.phone.state

import com.hannes.stubs.phone.core.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val draft: OnboardingDraft = OnboardingDraft(),
    val teamQuery: String = "",
    val buildReady: Boolean = false,
    // invite / join (only used when a gateway is present)
    val inviteText: String = "",
    val checkingInvite: Boolean = false,
    val inviteError: String? = null,
    val serverTeams: List<JoinTeam> = emptyList(),
    val saving: Boolean = false,
    val saveError: String? = null,
    val session: JoinSession? = null,
)

/**
 * The onboarding wizard. With a [gateway] the first step asks for the invite code and the last step really saves the
 * profile on the Worker and waits for the calendar; with none (previews, tests) it runs offline as before.
 */
class OnboardingViewModel(
    private val gateway: JoinGateway? = null,
    private val onJoined: (JoinSession) -> Unit = {},
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
    private val pollMillis: Long = 4_000,
    private val maxPolls: Int = 45,
    initialInvite: String? = null,
) {
    private val _state = MutableStateFlow(OnboardingUiState(inviteText = initialInvite.orEmpty()))
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    private var origin: String? = null
    private var code: String? = null
    private var catalogue: List<JoinSport> = emptyList()
    private var saveJob: Job? = null

    private val orderedSteps: List<OnboardingStep> = buildList {
        add(OnboardingStep.WELCOME)
        if (gateway != null) add(OnboardingStep.INVITE)
        add(OnboardingStep.NAME)
        add(OnboardingStep.SPORTS)
        add(OnboardingStep.TEAMS)
        add(OnboardingStep.COVERAGE)
        add(OnboardingStep.TV_LANGUAGE)
        add(OnboardingStep.SPOILERS)
        add(OnboardingStep.BUILDING)
    }

    val usesInvite: Boolean get() = gateway != null

    fun next() {
        val cur = _state.value.step
        if (cur == OnboardingStep.INVITE) {
            submitInvite()
            return
        }
        val idx = orderedSteps.indexOf(cur)
        if (idx >= 0 && idx + 1 < orderedSteps.size) {
            var nextStep = orderedSteps[idx + 1]
            if (nextStep == OnboardingStep.TEAMS && !needsTeams()) nextStep = OnboardingStep.COVERAGE
            _state.update { it.copy(step = nextStep) }
            if (nextStep == OnboardingStep.BUILDING) startBuild()
        }
    }

    fun back(): Boolean {
        val cur = _state.value.step
        val idx = orderedSteps.indexOf(cur)
        if (idx <= 0) return false
        if (cur == OnboardingStep.BUILDING && _state.value.session != null) return false // already saved: no going back
        saveJob?.cancel()
        var prevStep = orderedSteps[idx - 1]
        if (prevStep == OnboardingStep.TEAMS && !needsTeams()) prevStep = OnboardingStep.SPORTS
        _state.update { it.copy(step = prevStep, saving = false, saveError = null) }
        return true
    }

    private fun needsTeams(): Boolean =
        _state.value.draft.selectedSports.any { teamSportOf(it) != null }

    /** The team list key for a sport the wizard offers, from the Worker's catalogue (or the built-in guess offline). */
    private fun teamSportOf(sp: SportOption): String? {
        val entry = catalogue.firstOrNull { it.key == sp.key }
        if (entry != null) return if (entry.teams) (entry.teamSport ?: entry.key) else null
        return if (sp == SportOption.SOCCER || sp == SportOption.NFL) sp.key else null
    }

    fun teamSports(): Set<String> = _state.value.draft.selectedSports.mapNotNull(::teamSportOf).toSet()

    /** Teams to show: the Worker's search list (min 2 letters), else the built-in popular clubs checked against it. */
    fun visibleTeams(): List<CatalogTeam> {
        val st = _state.value
        val sports = teamSports()
        val q = st.teamQuery.trim()
        val server = st.serverTeams
        fun JoinTeam.toCatalog() = CatalogTeam(id, sport, name, league, abbr, full)
        if (server.isEmpty()) {
            return OnboardingCatalog.teams.filter { t ->
                t.sport in sports && (q.isBlank() || t.name.contains(q, true) || t.league.contains(q, true))
            }
        }
        if (q.length < 2) {
            val known = server.map { it.sport to it.id }.toSet()
            return OnboardingCatalog.teams.filter { it.sport in sports && (it.sport to it.id) in known }
                .map { t -> server.first { it.sport == t.sport && it.id == t.id }.toCatalog() }
        }
        return server.asSequence()
            .filter { it.sport in sports && (it.name.contains(q, true) || it.full.contains(q, true) || it.abbr.equals(q, true)) }
            .take(40).map { it.toCatalog() }.toList()
    }

    // --- invite ---------------------------------------------------------------------------------------------

    fun setInviteText(text: String) {
        _state.update { it.copy(inviteText = text, inviteError = null) }
    }

    fun submitInvite() {
        val gw = gateway ?: return
        val parsed = JoinApi.parseInviteInput(_state.value.inviteText)
        if (parsed == null) {
            _state.update { it.copy(inviteError = "Paste the invite code, or the invite link you were sent.") }
            return
        }
        if (_state.value.checkingInvite) return
        _state.update { it.copy(checkingInvite = true, inviteError = null) }
        scope.launch {
            try {
                val start = gw.joinStart(parsed.origin, parsed.code)
                origin = parsed.origin
                code = parsed.code
                catalogue = start.sports
                _state.update {
                    it.copy(checkingInvite = false, serverTeams = start.teams, draft = it.draft.copy(inviteCode = parsed.code),
                        step = OnboardingStep.NAME)
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _state.update { it.copy(checkingInvite = false, inviteError = JoinMessages.text(e)) }
            }
        }
    }

    // --- the build: save the profile, then wait for the calendar ---------------------------------------------

    fun startBuild() {
        val gw = gateway
        if (gw == null) {
            saveJob = scope.launch { delay(3_600); markBuildReady() }
            return
        }
        retrySave()
    }

    fun retrySave() {
        val gw = gateway ?: return
        val o = origin ?: return
        val c = code ?: return
        if (_state.value.session != null) { pollStatus(gw, _state.value.session!!); return }
        saveJob?.cancel()
        _state.update { it.copy(saving = true, saveError = null, buildReady = false) }
        saveJob = scope.launch {
            try {
                val payload = JoinApi.buildPayload(c, _state.value.draft, catalogue)
                val saved = gw.joinSave(o, payload)
                val session = JoinSession(o, saved.id, saved.sig, saved.token)
                onJoined(session)
                _state.update { it.copy(session = session, saving = false) }
                pollStatus(gw, session)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _state.update { it.copy(saving = false, saveError = JoinMessages.text(e)) }
            }
        }
    }

    private fun pollStatus(gw: JoinGateway, s: JoinSession) {
        saveJob?.cancel()
        saveJob = scope.launch {
            var polls = 0
            while (polls < maxPolls && !_state.value.buildReady) {
                val ready = try { gw.joinStatus(s.origin, s.id, s.sig).hasCalendar } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    false
                }
                if (ready) { markBuildReady(); return@launch }
                polls++
                delay(pollMillis)
            }
            // Still building after ~3 minutes: let them in; the games arrive by themselves.
            markBuildReady()
        }
    }

    fun close() {
        scope.cancel()
    }

    // --- draft edits ----------------------------------------------------------------------------------------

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
