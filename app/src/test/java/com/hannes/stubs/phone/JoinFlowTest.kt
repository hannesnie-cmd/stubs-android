package com.hannes.stubs.phone

import com.hannes.stubs.phone.core.*
import com.hannes.stubs.phone.state.OnboardingViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class JoinFlowTest {
    private val startJson = """
    {"options":{"sports":[
      {"key":"soccer","coverage":["off","teams_only","teams_plus","big"],"default":"teams_plus","teams":true,"team_sport":"soccer","max_teams":4,"comps":true,
       "groups":{"domestic":["ger.1","eng.1"],"european":["uefa.champions"]},"bar":true},
      {"key":"f1","coverage":["off","race","quali","all"],"default":"race","teams":false},
      {"key":"cfb","coverage":["off","team_only","big"],"default":"team_only","teams":true,"team_sport":"cfb","max_teams":2}]},
     "teams":[{"s":"soccer","i":"132","n":"Bayern","f":"Bayern Munich","l":"Bundesliga","a":"FCB"},
              {"s":"soccer","i":359,"n":"Arsenal"},{"s":"soccer","i":"x","n":"Bad id"}]}"""

    @Test
    fun parsesInviteCodeAndLinks() {
        assertEquals(InviteInput("https://w.example.dev", "abc"), JoinApi.parseInviteInput("https://w.example.dev/join?code=abc"))
        assertNull(JoinApi.parseInviteInput("https://w.example.dev/join"))
        assertNull(JoinApi.parseInviteInput("two words"))
        assertNull(JoinApi.parseInviteInput("   "))
        assertEquals("secret-1", JoinApi.parseInviteInput("  secret-1 ")?.code)
    }

    @Test
    fun parsesStartAndDropsBadTeams() {
        val start = JoinApi.parseStart(startJson)
        assertEquals(listOf("soccer", "f1", "cfb"), start.sports.map { it.key })
        assertEquals(listOf("ger.1", "eng.1", "uefa.champions"), start.sports[0].compSlugs)
        assertEquals(listOf("132", "359"), start.teams.map { it.id })
        assertEquals("Arsenal", start.teams[1].full)
    }

    @Test
    fun errorCodesBecomeSentences() {
        val e = assertThrows(JoinError::class.java) { JoinApi.parseStart("""{"error":"bad_code"}""") }
        assertEquals("bad_code", e.code)
        assertTrue(JoinMessages.text(e).contains("invite code"))
        assertTrue(JoinMessages.text(JoinError("offline")).contains("connection"))
    }

    @Test
    fun payloadHasNoSecretsAndMatchesTheWorkersShape() {
        val start = JoinApi.parseStart(startJson)
        val draft = OnboardingDraft(
            name = " Hannes ", selectedSports = setOf(SportOption.SOCCER, SportOption.F1),
            selectedTeams = listOf(CatalogTeam("132", "soccer", "Bayern", "Bundesliga", "FCB", "Bayern Munich")),
            bigGamesBar = BigGamesBar.MAKE_TIME, hideSpoilers = true,
        )
        val p = JoinApi.buildPayload("code1", draft, start.sports)
        assertEquals("code1", p.getString("code"))
        assertEquals("Hannes", p.getString("name"))
        assertEquals("teams_plus", p.getJSONObject("sports").getJSONObject("soccer").getString("coverage"))
        assertEquals("make_time", p.getJSONObject("sports").getJSONObject("soccer").getString("bar"))
        assertEquals(3, p.getJSONObject("sports").getJSONObject("soccer").getJSONArray("comps").length())
        assertEquals("quali", p.getJSONObject("sports").getJSONObject("f1").getString("coverage"))
        assertFalse(p.has("iptv")); assertFalse(p.has("gemini"))
        assertEquals("132", p.getJSONArray("teams").getJSONObject(0).getString("espn_id"))
        assertTrue(p.getBoolean("no_spoilers"))
    }

    @Test
    fun coverageWithoutATeamIsBig() {
        val soccer = JoinApi.parseStart(startJson).sports[0]
        assertEquals("big", JoinApi.coverageFor(soccer, hasTeam = false))
        assertEquals("teams_plus", JoinApi.coverageFor(soccer, hasTeam = true))
    }

    private class Fake(var saveError: JoinError? = null, var ready: Boolean = true) : JoinGateway {
        var saved: JSONObject? = null
        override suspend fun joinStart(origin: String, code: String): JoinStart {
            if (code != "good") throw JoinError("bad_code")
            return JoinApi.parseStart(JoinFlowTest().startJson)
        }
        override suspend fun joinSave(origin: String, payload: JSONObject): JoinSaved {
            saveError?.let { throw it }
            saved = payload
            return JoinSaved("a".repeat(32), "s".repeat(22), "t".repeat(40))
        }
        override suspend fun joinStatus(origin: String, id: String, sig: String) = JoinStatus(ready, null)
    }

    private fun vm(f: Fake, joined: MutableList<JoinSession>) = OnboardingViewModel(
        gateway = f, onJoined = { joined += it }, scope = CoroutineScope(Dispatchers.Unconfined), pollMillis = 0, maxPolls = 2,
    )

    @Test
    fun badInviteStaysOnTheInviteStepWithAMessage() {
        val v = vm(Fake(), mutableListOf())
        v.next() // welcome -> invite
        v.setInviteText("nope"); v.next()
        assertEquals(OnboardingStep.INVITE, v.state.value.step)
        assertTrue(v.state.value.inviteError!!.contains("invite code"))
    }

    @Test
    fun goodInviteThroughToAReadyCalendar() {
        val f = Fake(); val joined = mutableListOf<JoinSession>()
        val v = vm(f, joined)
        v.next(); v.setInviteText("good"); v.next()
        assertEquals(OnboardingStep.NAME, v.state.value.step)
        v.setName("Hannes"); v.next()
        v.toggleSport(SportOption.F1); v.next()          // sports (soccer + f1) -> teams
        assertEquals(OnboardingStep.TEAMS, v.state.value.step)
        assertTrue(v.visibleTeams().any { it.id == "132" })
        v.next(); v.next(); v.next(); v.next()           // coverage, tv, spoilers, building
        assertEquals(OnboardingStep.BUILDING, v.state.value.step)
        assertEquals(1, joined.size)
        assertEquals("a".repeat(32), joined[0].id)
        assertTrue(joined[0].settingsLink.endsWith("/me/${"a".repeat(32)}/${"s".repeat(22)}"))
        assertTrue(v.state.value.buildReady)
        assertEquals("good", f.saved!!.getString("code"))
    }

    @Test
    fun saveErrorCanBeRetried() {
        val f = Fake(saveError = JoinError("full"))
        val v = vm(f, mutableListOf())
        v.next(); v.setInviteText("good"); v.next(); v.setName("H"); v.next(); v.next(); v.next(); v.next(); v.next(); v.next()
        assertEquals(OnboardingStep.BUILDING, v.state.value.step)
        assertNotNull(v.state.value.saveError)
        assertNull(v.state.value.session)
        f.saveError = null; v.retrySave()
        assertNull(v.state.value.saveError)
        assertNotNull(v.state.value.session)
    }
}

class PhoneVersionTest {
    @Test
    fun readsVersionAndKeepsTheApkOnTheSameWorker() {
        val v = PhoneVersion.parse("""{"version_code":7,"version_name":"1.0.7","apk":"/phone/stubs.apk"}""", "https://w.example.dev/")
        assertEquals("https://w.example.dev/phone/stubs.apk", v!!.apkUrl)
        assertTrue(v.isNewerThan(6)); assertFalse(v.isNewerThan(7))
        assertNull(PhoneVersion.parse("""{"version_code":7,"apk":"https://evil.example/x.apk"}""", "https://w.example.dev"))
        assertNull(PhoneVersion.parse("not json", "https://w.example.dev"))
    }
}
