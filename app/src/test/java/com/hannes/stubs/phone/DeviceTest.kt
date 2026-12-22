package com.hannes.stubs.phone

import com.hannes.stubs.phone.core.DeviceLink
import com.hannes.stubs.phone.core.EditLoad
import com.hannes.stubs.phone.core.FriendLinkParser
import com.hannes.stubs.phone.core.JoinSport
import com.hannes.stubs.phone.core.JoinStart
import com.hannes.stubs.phone.core.SportOption
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class DeviceTest {
    private val start = JoinStart(
        sports = listOf(
            JoinSport("soccer", listOf("off", "teams_plus", "big"), "teams_plus", true, "soccer", 5, true, listOf("eng.1"), true),
            JoinSport("nfl", listOf("off", "teams_plus", "big"), "teams_plus", true, "nfl", 3, false, emptyList(), false),
        ),
        teams = emptyList(),
    )
    private val load = EditLoad(start, JSONObject(
        """{"name":"Sam","tv":["DE"],"iptv":{"mode":"hosted"},"sources":[{"type":"freetv"}],
        "sports":{"soccer":{"coverage":"teams_plus","bar":"make_time","app_leagues":["ger.1"]},"nfl":{"coverage":"off"}},
        "teams":[{"name":"Arsenal","sport":"soccer","espn_id":"359","games":"big"}]}""",
    ))

    @Test
    fun editKeepsWhatTheScreenDoesNotShow() {
        val c = load.choices()
        assertEquals(setOf(SportOption.SOCCER), c.sports)
        val body = load.payload(c.copy(sports = setOf(SportOption.SOCCER, SportOption.NFL)))
        val soccer = body.getJSONObject("sports").getJSONObject("soccer")
        assertEquals("make_time", soccer.getString("bar"))
        assertEquals("ger.1", soccer.getJSONArray("app_leagues").getString(0))
        assertEquals("big", body.getJSONArray("teams").getJSONObject(0).getString("games"))
        assertEquals("big", body.getJSONObject("sports").getJSONObject("nfl").getString("coverage"))
        assertFalse(body.has("sources"))
        assertFalse(body.has("iptv"))
    }

    @Test
    fun removingTheLastTeamChangesTheLevel() {
        val body = load.payload(load.choices().copy(teams = emptyList()))
        assertEquals("big", body.getJSONObject("sports").getJSONObject("soccer").getString("coverage"))
    }

    @Test
    fun codesAndLinks() {
        assertEquals(DeviceLink.SignIn("ACDEFGHJ"), DeviceLink.parse("stubs://signin?c=acde-fghj"))
        assertEquals(DeviceLink.PairTv("ACDEFG"), DeviceLink.parse("stubs://pair?c=ACDEFG"))
        assertNull(DeviceLink.parse("stubs://open?t=x"))
        assertEquals(FriendLinkParser.ExistingSignIn.PassCode("ACDEFGHJ"), FriendLinkParser.parseExistingSignIn("ACDE FGHJ"))
        assertEquals(
            FriendLinkParser.ExistingSignIn.PassCode("ACDEFGHJ"),
            FriendLinkParser.parseExistingSignIn("https://w.example.dev/pair/in?c=ACDEFGHJ"),
        )
    }
}
