package com.hannes.stubs.phone.state

import android.content.Context
import android.net.Uri
import com.hannes.stubs.phone.core.*
import com.hannes.stubs.phone.debug.DemoHooks
import com.hannes.stubs.phone.widget.NextGameWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

enum class AppTab(val key: String) {
    HOME("home"),
    SCHEDULE("schedule"),
    LEAGUES("leagues"),
}

data class StubsUiState(
    val showSplash: Boolean = true,
    val isConnected: Boolean = false,
    val isFriendSession: Boolean = false,
    val isDemoMode: Boolean = false,
    val showOnboarding: Boolean = false,
    val activeTab: AppTab = AppTab.HOME,
    val brand: BrandConfig = BrandConfig(),
    val heroArt: HeroArtIndex? = null,
    val games: List<Game> = emptyList(),
    val windows: List<GameWindow> = emptyList(),
    val homeBlock: HomeBlock? = null,
    val leagues: LeaguesData? = null,
    val tablesBySlug: Map<String, CompetitionTable> = emptyMap(),
    val briefingsByGameId: Map<String, Briefing> = emptyMap(),
    val loadingBriefingId: String? = null,
    val loadingTableSlug: String? = null,
    val isRefreshing: Boolean = false,
    val isSigningIn: Boolean = false,
    val signInError: String? = null,
    val errorMessage: String? = null,
    val toastMessage: String? = null,
    val activeBriefingGame: Game? = null,
    val showSettingsSheet: Boolean = false,
    val hideSpoilers: Boolean = false,
    val remindedIds: Set<String> = emptySet(),
    val reminderChoices: ReminderChoices = ReminderChoices(),
    val displayName: String = "",
    val playlistUrl: String = "",
    val activePlayerGame: Game? = null,
    val activeAlwaysOnCard: OnCard? = null,
    val gameMenuTarget: Game? = null,
    val pendingInvite: String? = null,
    val updateUrl: String? = null,
    val updateName: String? = null,
    val settingsLink: String? = null,
    val deviceSheet: DeviceSheet? = null,
    val pendingLink: DeviceLink? = null,
    val pendingLinkName: String = "",
    val alwaysOnEnabled: Boolean = false,
    val alwaysOnOfferDismissed: Boolean = false,
    val lineUp: LineUp? = null,
    val highlights: List<Highlight> = emptyList(),
    val watchedHighlights: Set<String> = emptySet(),
    val watchedTvChannels: List<String> = emptyList(),
    val lastTvLang: String? = null,
    val interests: List<OnInterest> = emptyList(),
    val interestsFailed: Boolean = false,
    val addonLinks: List<AddonLink> = emptyList(),
    val liveCountdownGameId: String? = null,
    val showPlayerStats: Boolean = false,
)

enum class DeviceSheet { TEAMS, CONNECT_TV, PASS }

class StubsAppViewModel(
    private val appContext: Context,
    val store: StubsStore,
    val client: StubsClient,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var interestsSaveJob: Job? = null
    private val pendingInterestChanges = mutableMapOf<String, String>()

    private val _state = MutableStateFlow(
        StubsUiState(
            hideSpoilers = store.hideSpoilers,
            remindedIds = store.remindedIds,
            reminderChoices = store.reminderChoices,
            displayName = store.displayName.orEmpty(),
            playlistUrl = store.activePlaylistUrl.orEmpty(),
            isFriendSession = store.isFriendSession,
            settingsLink = store.settingsLink,
            alwaysOnEnabled = store.alwaysOnEnabled,
            alwaysOnOfferDismissed = store.alwaysOnOfferDismissed,
            watchedTvChannels = store.watchedTvChannels,
            lastTvLang = store.lastTvLang,
            watchedHighlights = store.watchedHighlightIds,
            showPlayerStats = store.playerShowStats,
            addonLinks = store.addonLinksJson?.let(AddonService::parseAddonLinks).orEmpty(),
        )
    )
    val state: StateFlow<StubsUiState> = _state.asStateFlow()

    init {
        bootstrap()
    }

    private fun bootstrap() {
        val savedUrl = store.activePlaylistUrl
        if (!savedUrl.isNullOrBlank()) {
            checkForUpdate(com.hannes.stubs.phone.BuildConfig.VERSION_CODE)
            _state.update {
                it.copy(
                    isConnected = true,
                    isFriendSession = store.isFriendSession,
                    playlistUrl = savedUrl,
                    showOnboarding = false,
                )
            }
            refreshAll()
        } else if (DemoHooks.isAvailable) {
            loadDemoMode()
        } else {
            _state.update { it.copy(isConnected = false, showOnboarding = true) }
        }
    }

    /** The real join calls, for the invite step. */
    val joinGateway: JoinGateway get() = client

    /** The Worker accepted the profile: keep the account now, so closing the app mid-build loses nothing. */
    fun onJoined(session: JoinSession) {
        store.saveFriendSignIn(session.origin, session.token)
        store.saveFriendIdentity(session.id, session.sig)
        _state.update {
            it.copy(
                playlistUrl = store.activePlaylistUrl.orEmpty(),
                isFriendSession = true,
                settingsLink = store.settingsLink,
                pendingInvite = null,
            )
        }
    }

    fun clearPendingInvite() {
        _state.update { it.copy(pendingInvite = null) }
    }

    fun dismissSplash() {
        _state.update { it.copy(showSplash = false) }
    }

    fun replaySplash() {
        _state.update { it.copy(showSettingsSheet = false, showSplash = true) }
    }

    fun selectTab(tab: AppTab) {
        _state.update { it.copy(activeTab = tab) }
    }

    fun openSettings() {
        _state.update { it.copy(showSettingsSheet = true, signInError = null) }
    }

    fun closeSettings() {
        _state.update { it.copy(showSettingsSheet = false, signInError = null) }
    }

    fun openOnboarding() {
        _state.update { it.copy(showSettingsSheet = false, showOnboarding = true, signInError = null) }
    }

    fun clearSignInError() {
        _state.update { it.copy(signInError = null) }
    }

    fun completeOnboarding(draft: OnboardingDraft) {
        store.displayName = draft.name.trim()
        store.hideSpoilers = draft.hideSpoilers
        store.hasCompletedOnboarding = true
        _state.update {
            it.copy(
                displayName = draft.name.trim(),
                hideSpoilers = draft.hideSpoilers,
                showOnboarding = false,
                isConnected = true,
            )
        }
        if (store.activePlaylistUrl.isNullOrBlank() && DemoHooks.isAvailable) {
            loadDemoMode()
        } else {
            _state.update { it.copy(playlistUrl = store.activePlaylistUrl.orEmpty(), isFriendSession = store.isFriendSession, settingsLink = store.settingsLink) }
            refreshAll()
        }
    }

    /**
     * Signs in an already-onboarded friend using their Stubs app link (`https://<worker>/app/#t=<token>`),
     * friend playlist link (`https://<worker>/p/<token>/mygames.m3u`), personal playlist URL, or bare token.
     */
    fun signInWithLink(rawInput: String, onSuccess: (() -> Unit)? = null) {
        val parsed = FriendLinkParser.parseExistingSignIn(rawInput)
        if (parsed == null) {
            _state.update {
                it.copy(
                    isSigningIn = false,
                    signInError = "That doesn't look like a Stubs app link. Paste the link from your invite or Settings.",
                )
            }
            return
        }

        if (parsed is FriendLinkParser.ExistingSignIn.PassCode) {
            signInWithPass(parsed.code, onSuccess)
            return
        }

        val targetUrl = when (parsed) {
            is FriendLinkParser.ExistingSignIn.FriendToken -> parsed.playlistUrl
            is FriendLinkParser.ExistingSignIn.PersonalPlaylist -> parsed.url
            is FriendLinkParser.ExistingSignIn.PassCode -> return
        }

        scope.launch {
            _state.update { it.copy(isSigningIn = true, signInError = null) }
            runCatching {
                val loaded = client.loadGames(targetUrl)
                val brand = client.loadBrand(targetUrl, _state.value.brand)
                val art = client.loadHeroArt(targetUrl)?.copy(myClubs = MyTeams.derive(loaded.games).mapNotNull { it.id }.toSet())
                val leagues = runCatching { client.loadLeagues(targetUrl) }.getOrNull()
                val highlights = runCatching { client.loadHighlights(targetUrl) }.getOrDefault(emptyList())
                val addons = runCatching { client.loadAddonLinks(targetUrl) }.getOrDefault(emptyList())
                val lineUp = if (_state.value.alwaysOnEnabled) {
                    runCatching { client.loadLineUp(targetUrl) }.getOrNull() ?: loadPackedLineUp()
                } else _state.value.lineUp

                when (parsed) {
                    is FriendLinkParser.ExistingSignIn.FriendToken ->
                        store.saveFriendSignIn(parsed.origin, parsed.token)
                    is FriendLinkParser.ExistingSignIn.PersonalPlaylist ->
                        store.savePersonalPlaylist(parsed.url)
                    is FriendLinkParser.ExistingSignIn.PassCode -> Unit
                }

                _state.update {
                    it.copy(
                        playlistUrl = targetUrl,
                        isConnected = true,
                        isFriendSession = parsed is FriendLinkParser.ExistingSignIn.FriendToken,
                        isDemoMode = false,
                        showOnboarding = false,
                        showSettingsSheet = false,
                        isSigningIn = false,
                        signInError = null,
                        games = loaded.games,
                        windows = loaded.windows,
                        homeBlock = loaded.home,
                        brand = brand,
                        heroArt = art ?: it.heroArt,
                        leagues = leagues ?: it.leagues,
                        highlights = highlights.ifEmpty { it.highlights },
                        addonLinks = addons,
                        lineUp = lineUp,
                        interests = lineUp?.interests ?: it.interests,
                        errorMessage = null,
                        settingsLink = store.settingsLink,
                    )
                }
                showToast("Signed in to your Stubs")
                onSuccess?.invoke()
            }.onFailure { err ->
                val msg = when (err) {
                    is StubsLoadException -> when (err.statusCode) {
                        401, 403, 404 -> "That Stubs link isn't active anymore. Check the link and try again."
                        else -> "Stubs answered HTTP ${err.statusCode}. Try again in a moment."
                    }
                    else -> "Couldn't reach Stubs. Check your internet connection and try again."
                }
                _state.update { it.copy(isSigningIn = false, signInError = msg) }
            }
        }
    }

    // --- a signed-in device (SPEC v11 "Any signed-in device") ------------------------------------------------------

    val devices = DeviceApi(client)

    /** (origin, app token) when this phone is signed in to a friend's Stubs. */
    fun signedIn(): Pair<String, String>? {
        val origin = store.friendOrigin ?: return null
        val token = store.friendToken ?: return null
        return origin to token
    }

    private fun signInWithPass(code: String, onSuccess: (() -> Unit)?) {
        val origin = FriendLinkParser.workerOrigin(BrandDefaults.DEFAULT_WORKER_ORIGIN) ?: return
        scope.launch {
            _state.update { it.copy(isSigningIn = true, signInError = null) }
            runCatching { devices.redeem(origin, code) }
                .onSuccess { token ->
                    // saved at once, as on iPhone: the code is used up, and a brand-new token can take a moment to work
                    store.saveFriendSignIn(origin, token)
                    _state.update {
                        it.copy(
                            playlistUrl = store.activePlaylistUrl.orEmpty(), isConnected = true, isFriendSession = true,
                            isDemoMode = false, showOnboarding = false, showSettingsSheet = false, isSigningIn = false,
                            signInError = null, settingsLink = null, games = emptyList(), leagues = null,
                        )
                    }
                    showToast("Signed in to your Stubs")
                    refreshAll()
                    onSuccess?.invoke()
                }
                .onFailure { e ->
                    _state.update { it.copy(isSigningIn = false, signInError = DeviceApi.message(e)) }
                    showToast(DeviceApi.message(e))
                }
        }
    }

    fun openDeviceSheet(sheet: DeviceSheet) {
        _state.update { it.copy(deviceSheet = sheet, showSettingsSheet = false) }
    }

    fun closeDeviceSheet() {
        _state.update { it.copy(deviceSheet = null) }
    }

    fun teamsSaved() {
        closeDeviceSheet()
        showToast("Saved. Your games update in a minute or two.")
        refreshAll()
    }

    fun dismissPendingLink() {
        _state.update { it.copy(pendingLink = null, pendingLinkName = "") }
    }

    /** The yes behind a stubs:// link. */
    fun confirmPendingLink() {
        val link = _state.value.pendingLink ?: return
        dismissPendingLink()
        when (link) {
            is DeviceLink.SignIn -> signInWithPass(link.code, null)
            is DeviceLink.PairTv -> {
                val (origin, token) = signedIn() ?: return
                scope.launch {
                    runCatching { devices.pairTv(origin, link.code, token) }
                        .onSuccess { showToast("Your TV is connecting. Usually a few seconds.") }
                        .onFailure { showToast(DeviceApi.message(it)) }
                }
            }
        }
    }

    private fun askAbout(link: DeviceLink) {
        if (link is DeviceLink.SignIn) {
            _state.update { it.copy(pendingLink = link, showSettingsSheet = false) }
            return
        }
        val (origin, token) = signedIn() ?: run {
            showToast("Sign in to your Stubs first, then scan the TV again.")
            return
        }
        scope.launch {
            runCatching { devices.settings(origin, token).second }
                .onSuccess { name -> _state.update { it.copy(pendingLink = link, pendingLinkName = name, showSettingsSheet = false) } }
                .onFailure { showToast(DeviceApi.message(it)) }
        }
    }

    fun loadDemoMode() {
        val demo = DemoHooks.loadDemoBundle(appContext) ?: return
        val myClubs = MyTeams.derive(demo.loaded.games).mapNotNull { it.id }.toSet()
        val artWithClubs = demo.heroArt.copy(myClubs = myClubs)
        val demoLineUp = loadPackedLineUp()
        _state.update {
            it.copy(
                isConnected = true,
                isFriendSession = false,
                isDemoMode = true,
                showOnboarding = false,
                showSettingsSheet = false,
                showSplash = false,
                signInError = null,
                games = demo.loaded.games,
                windows = demo.loaded.windows,
                homeBlock = demo.loaded.home,
                heroArt = artWithClubs,
                leagues = demo.leagues,
                tablesBySlug = demo.tables,
                briefingsByGameId = demo.briefings,
                lineUp = it.lineUp ?: demoLineUp,
                interests = demoLineUp?.interests.orEmpty().ifEmpty { defaultDemoInterests() },
                alwaysOnEnabled = true,
                errorMessage = null,
            )
        }
        syncWidgetAndReminders()
    }

    private fun loadPackedLineUp(): LineUp? = runCatching {
        val json = appContext.assets.open("always_on.json").bufferedReader().use { it.readText() }
        parseLineUp(json)
    }.getOrNull()

    private fun defaultDemoInterests(): List<OnInterest> = listOf(
        OnInterest("soccer", listOf("soccer"), OnInterest.State.FAV, false),
        OnInterest("nfl", listOf("nfl"), OnInterest.State.FAV, false),
        OnInterest("motorsport", listOf("f1", "motorsport"), OnInterest.State.SOME, false),
        OnInterest("darts", listOf("darts", "snooker"), OnInterest.State.SOME, false),
        OnInterest("cycling", listOf("cycling"), OnInterest.State.SOME, false),
        OnInterest("surfing", listOf("surfing"), OnInterest.State.SOME, false),
        OnInterest("nba", listOf("nba"), OnInterest.State.SOME, false),
        OnInterest("nhl", listOf("nhl"), OnInterest.State.SOME, false),
        OnInterest("tennis", listOf("tennis"), OnInterest.State.SOME, false),
        OnInterest("golf", listOf("golf"), OnInterest.State.SOME, false),
    )

    private fun syncWidgetAndReminders() {
        val st = _state.value
        val snap = WidgetSnapshot.from(st.games, st.brand)
        WidgetSnapshot.save(appContext, snap)
        runCatching { NextGameWidgetProvider.refreshAll(appContext) }
        runCatching { ReminderScheduler.syncPlanned(appContext, st.games, st.reminderChoices, st.brand) }
    }

    fun signOut() {
        store.clearSession()
        _state.update {
            it.copy(
                isConnected = false,
                isFriendSession = false,
                isDemoMode = false,
                playlistUrl = "",
                games = emptyList(),
                leagues = null,
                showSettingsSheet = false,
                showOnboarding = true,
                signInError = null,
            )
        }
    }

    fun toggleSpoilers(hide: Boolean) {
        store.hideSpoilers = hide
        _state.update { it.copy(hideSpoilers = hide) }
        val url = _state.value.playlistUrl
        if (url.isNotBlank() && !_state.value.isDemoMode) {
            scope.launch {
                val ok = client.postNoSpoilers(url, hide)
                if (!ok) showToast(_state.value.brand.phoneWord("spoilers_failed"))
            }
        }
    }

    fun toggleAlwaysOn(on: Boolean) {
        store.alwaysOnEnabled = on
        if (on) store.alwaysOnOfferDismissed = true
        _state.update { it.copy(alwaysOnEnabled = on, alwaysOnOfferDismissed = if (on) true else it.alwaysOnOfferDismissed) }
        if (on && _state.value.lineUp == null) {
            val url = _state.value.playlistUrl
            if (_state.value.isDemoMode || url.isBlank()) {
                val packed = loadPackedLineUp()
                _state.update { it.copy(lineUp = packed, interests = packed?.interests.orEmpty().ifEmpty { defaultDemoInterests() }) }
            } else {
                scope.launch {
                    val lu = client.loadLineUp(url) ?: loadPackedLineUp()
                    _state.update { it.copy(lineUp = lu, interests = lu?.interests.orEmpty()) }
                }
            }
        }
    }

    fun dismissAlwaysOnOffer() {
        store.alwaysOnOfferDismissed = true
        _state.update { it.copy(alwaysOnOfferDismissed = true) }
    }

    fun refreshInterests() {
        val url = _state.value.playlistUrl
        if (url.isBlank() || _state.value.isDemoMode) return
        scope.launch {
            val lu = client.loadLineUp(url) ?: return@launch
            _state.update { it.copy(lineUp = lu, interests = lu.interests, interestsFailed = false) }
        }
    }

    fun setInterest(id: String?, state: OnInterest.State? = null) {
        if (id == null) {
            // Reset to automatic
            pendingInterestChanges.clear()
            interestsSaveJob?.cancel()
            _state.update { st ->
                st.copy(
                    interests = st.interests.map { it.copy(chosen = false) },
                    interestsFailed = false,
                )
            }
            val url = _state.value.playlistUrl
            if (url.isNotBlank() && !_state.value.isDemoMode) {
                scope.launch {
                    val lu = client.postInterests(url, emptyMap())
                    if (lu != null) _state.update { it.copy(lineUp = lu, interests = lu.interests, interestsFailed = false) }
                    else _state.update { it.copy(interestsFailed = true) }
                }
            }
            return
        }
        val next = state ?: return
        _state.update { st ->
            val updated = st.interests.map { if (it.id == id) it.copy(state = next, chosen = true) else it }
            st.copy(
                interests = updated,
                lineUp = st.lineUp?.copy(interests = updated),
                interestsFailed = false,
            )
        }
        pendingInterestChanges[id] = next.raw
        interestsSaveJob?.cancel()
        interestsSaveJob = scope.launch {
            delay(500)
            val batch = pendingInterestChanges.toMap()
            pendingInterestChanges.clear()
            val url = _state.value.playlistUrl
            if (url.isNotBlank() && !_state.value.isDemoMode) {
                val lu = client.postInterests(url, batch)
                if (lu != null) _state.update { it.copy(lineUp = lu, interests = lu.interests, interestsFailed = false) }
                else _state.update { it.copy(interestsFailed = true) }
            }
        }
    }

    fun recordWatchedTvChannel(channelId: String, lang: String? = null) {
        val updated = onWatched(_state.value.watchedTvChannels, channelId)
        store.watchedTvChannels = updated
        if (!lang.isNullOrBlank()) store.lastTvLang = lang
        _state.update { it.copy(watchedTvChannels = updated, lastTvLang = lang ?: it.lastTvLang) }
    }

    fun markHighlightWatched(highlightId: String) {
        val updated = _state.value.watchedHighlights + highlightId
        store.watchedHighlightIds = updated
        _state.update { it.copy(watchedHighlights = updated) }
    }

    fun setPlayerShowStats(on: Boolean) {
        store.playerShowStats = on
        _state.update { it.copy(showPlayerStats = on) }
    }

    fun onSports(now: Instant = Instant.now()): List<OnSport> {
        val st = _state.value
        val cards = onCards(
            lineUp = st.lineUp,
            words = AlwaysWords(st.brand.alwaysOn),
            games = st.games,
            highlights = st.highlights,
            watchedHighlights = st.watchedHighlights,
            brand = st.brand,
            now = now,
            tvWatched = st.watchedTvChannels,
            lang = st.lastTvLang,
        )
        return onSports(cards, st.interests.ifEmpty { st.lineUp?.interests.orEmpty() }, AlwaysWords(st.brand.alwaysOn))
    }

    fun onTvChannels(now: Instant = Instant.now()): List<OnCard> {
        val st = _state.value
        val cards = onCards(
            lineUp = st.lineUp,
            words = AlwaysWords(st.brand.alwaysOn),
            games = st.games,
            highlights = st.highlights,
            watchedHighlights = st.watchedHighlights,
            brand = st.brand,
            now = now,
            tvWatched = st.watchedTvChannels,
            lang = st.lastTvLang,
        )
        return cards.filter { it.tv }
    }

    fun launchAlwaysOn(card: OnCard) {
        if (card.tv) {
            recordWatchedTvChannel(card.channel, card.copies.firstOrNull()?.lang)
            onGameOf(card)?.let(::launchPlayer)
        } else if (card.items.isNotEmpty()) {
            _state.update { it.copy(activeAlwaysOnCard = card) }
        }
    }

    fun clearActiveAlwaysOn() {
        _state.update { it.copy(activeAlwaysOnCard = null) }
    }

    fun openGameMenu(game: Game) {
        _state.update { it.copy(gameMenuTarget = game) }
    }

    fun closeGameMenu() {
        _state.update { it.copy(gameMenuTarget = null) }
    }

    fun updateReminderChoices(choices: ReminderChoices) {
        store.reminderChoices = choices
        store.remindedIds = choices.remindGames
        _state.update { it.copy(reminderChoices = choices, remindedIds = choices.remindGames) }
        syncWidgetAndReminders()
    }

    fun toggleLineupPing(game: Game) {
        val c = _state.value.reminderChoices
        val next = if (game.tvgId in c.lineupGames) c.copy(lineupGames = c.lineupGames - game.tvgId)
        else c.copy(lineupGames = c.lineupGames + game.tvgId)
        updateReminderChoices(next)
        showToast(if (game.tvgId in next.lineupGames) "Line-ups alert set" else "Line-ups alert removed")
    }

    fun toggleLiveCountdown(game: Game) {
        if (_state.value.liveCountdownGameId == game.tvgId) {
            LiveCountdownManager.stop(appContext)
            _state.update { it.copy(liveCountdownGameId = null) }
            showToast("Live countdown stopped")
        } else {
            LiveCountdownManager.start(appContext, game, _state.value.brand)
            _state.update { it.copy(liveCountdownGameId = game.tvgId) }
            showToast("Live countdown started")
        }
    }

    fun handleIncomingUri(uri: Uri) {
        val raw = uri.toString()
        DeviceLink.parse(raw)?.let { askAbout(it); return }
        // An invite link (https://<worker>/join?code=…) opens the join flow with the code filled in.
        if (uri.path.orEmpty().trimEnd('/') == "/join" && JoinApi.parseInviteInput(raw) != null && !store.isFriendSession) {
            _state.update { it.copy(pendingInvite = raw, showOnboarding = true, showSettingsSheet = false) }
            return
        }
        if (FriendLinkParser.parseExistingSignIn(raw) != null) {
            signInWithLink(raw)
        }
    }

    /** Checks the Worker once for a newer APK (friends only; debug and demo builds skip it). */
    fun checkForUpdate(installedCode: Int) {
        val origin = store.friendOrigin ?: return
        scope.launch {
            val v = client.latestVersion(origin) ?: return@launch
            if (v.isNewerThan(installedCode)) _state.update { it.copy(updateUrl = v.apkUrl, updateName = v.name) }
        }
    }

    fun refreshAll() {
        val url = _state.value.playlistUrl
        if (_state.value.isDemoMode || url.isBlank()) {
            if (_state.value.isDemoMode) {
                loadDemoMode()
                showToast("Demo data refreshed")
            }
            return
        }
        scope.launch {
            _state.update { it.copy(isRefreshing = true, errorMessage = null) }
            runCatching {
                val loaded = client.loadGames(url)
                val brand = client.loadBrand(url, _state.value.brand)
                val art = client.loadHeroArt(url)?.copy(myClubs = MyTeams.derive(loaded.games).mapNotNull { it.id }.toSet())
                val leagues = runCatching { client.loadLeagues(url) }.getOrNull()
                val highlights = client.loadHighlights(url)
                val addons = client.loadAddonLinks(url)
                val lineUp = if (_state.value.alwaysOnEnabled) client.loadLineUp(url) ?: loadPackedLineUp() else _state.value.lineUp
                val serverSpoilers = client.loadNoSpoilers(url)
                if (serverSpoilers != null) store.hideSpoilers = serverSpoilers
                _state.update {
                    it.copy(
                        games = loaded.games,
                        windows = loaded.windows,
                        homeBlock = loaded.home,
                        brand = brand,
                        heroArt = art ?: it.heroArt,
                        leagues = leagues ?: it.leagues,
                        highlights = highlights.ifEmpty { it.highlights },
                        addonLinks = addons,
                        lineUp = lineUp,
                        interests = lineUp?.interests ?: it.interests,
                        hideSpoilers = serverSpoilers ?: it.hideSpoilers,
                        isRefreshing = false,
                    )
                }
                syncWidgetAndReminders()
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isRefreshing = false,
                        errorMessage = err.message ?: "Couldn't refresh games",
                    )
                }
            }
        }
    }

    /** Silently fetches line-ups/injuries for the active Home hero game (matching iOS `followLineups`). */
    fun preloadBriefing(game: Game) {
        if (!game.briefing) return
        if (_state.value.briefingsByGameId.containsKey(game.tvgId)) return
        val url = _state.value.playlistUrl
        if (url.isBlank() || _state.value.isDemoMode) return
        scope.launch {
            val b = runCatching { client.loadBriefing(url, game) }.getOrNull() ?: return@launch
            _state.update { it.copy(briefingsByGameId = it.briefingsByGameId + (game.tvgId to b)) }
        }
    }

    fun openBriefing(game: Game) {
        _state.update { it.copy(activeBriefingGame = game) }
        if (_state.value.briefingsByGameId.containsKey(game.tvgId)) return
        val url = _state.value.playlistUrl
        if (url.isBlank() || _state.value.isDemoMode) return
        scope.launch {
            _state.update { it.copy(loadingBriefingId = game.tvgId) }
            val fetched = runCatching { client.loadBriefing(url, game) }.getOrNull()
            _state.update {
                it.copy(
                    loadingBriefingId = null,
                    briefingsByGameId = if (fetched != null) it.briefingsByGameId + (game.tvgId to fetched) else it.briefingsByGameId,
                )
            }
        }
    }

    fun closeBriefing() {
        _state.update { it.copy(activeBriefingGame = null) }
    }

    fun ensureTableLoaded(slug: String) {
        if (_state.value.tablesBySlug.containsKey(slug)) return
        val url = _state.value.playlistUrl
        if (url.isBlank() || _state.value.isDemoMode) return
        scope.launch {
            _state.update { it.copy(loadingTableSlug = slug) }
            val table = runCatching { client.loadTable(url, slug) }.getOrNull()
            _state.update {
                it.copy(
                    loadingTableSlug = null,
                    tablesBySlug = if (table != null) it.tablesBySlug + (slug to table) else it.tablesBySlug,
                )
            }
        }
    }

    fun toggleKeepGame(gameId: String) {
        val currentGames = _state.value.games
        val target = currentGames.find { it.tvgId == gameId }
        val nextStarred = !(target?.starred ?: false)
        _state.update { st ->
            st.copy(
                games = st.games.map { if (it.tvgId == gameId) it.copy(starred = nextStarred) else it },
                leagues = st.leagues?.let { lg ->
                    lg.copy(
                        rows = lg.rows.map { row ->
                            row.copy(
                                items = row.items.map { item ->
                                    when (item) {
                                        is LgItem.SingleGame -> if (item.game.id == gameId) LgItem.SingleGame(item.game.copy(starred = nextStarred)) else item
                                        is LgItem.Slot -> LgItem.Slot(
                                            item.slot.copy(
                                                games = item.slot.games.map { g ->
                                                    if (g.id == gameId) g.copy(starred = nextStarred) else g
                                                }
                                            )
                                        )
                                    }
                                }
                            )
                        }
                    )
                },
            )
        }
        val msg = if (nextStarred) _state.value.brand.leaguesWords["kept_toast"] ?: "In My Games."
        else _state.value.brand.leaguesWords["unkept_toast"] ?: "Removed from My Games."
        showToast(msg)

        val url = _state.value.playlistUrl
        if (url.isNotBlank() && !_state.value.isDemoMode) {
            scope.launch { client.toggleStar(url, gameId, nextStarred) }
        }
    }

    fun toggleReminder(game: Game) {
        val current = _state.value.remindedIds
        val choices = _state.value.reminderChoices
        val updated = if (game.tvgId in current) {
            ReminderScheduler.cancelReminder(appContext, game.tvgId)
            showToast("Reminder removed")
            current - game.tvgId
        } else {
            val lead = choices.leadMinutes.toLong()
            ReminderScheduler.scheduleReminder(appContext, game, lead)
            val timeStr = game.kickoff?.minusSeconds(lead * 60)?.let { BerlinTime.clock(it) } ?: "before kick-off"
            showToast("Reminder set · $timeStr")
            current + game.tvgId
        }
        val nextChoices = choices.copy(remindGames = updated)
        store.remindedIds = updated
        store.reminderChoices = nextChoices
        _state.update { it.copy(remindedIds = updated, reminderChoices = nextChoices) }
    }

    fun openGameById(gameId: String) {
        val game = _state.value.games.firstOrNull { it.tvgId == gameId } ?: return
        openBriefing(game)
    }

    fun launchPlayer(game: Game) {
        _state.update { it.copy(activePlayerGame = game) }
    }

    fun clearActivePlayer() {
        _state.update { it.copy(activePlayerGame = null) }
    }

    fun showToast(message: String) {
        _state.update { it.copy(toastMessage = message) }
        scope.launch {
            delay(2_800)
            _state.update { if (it.toastMessage == message) it.copy(toastMessage = null) else it }
        }
    }

    fun heroList(now: Instant = Instant.now()): List<Pair<Game, HomeHero?>> =
        pickHeroes(_state.value.homeBlock, _state.value.games, now)
}
