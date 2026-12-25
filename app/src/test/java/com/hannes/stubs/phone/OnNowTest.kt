package com.hannes.stubs.phone

import com.hannes.stubs.phone.core.AlwaysWords
import com.hannes.stubs.phone.core.BerlinTime
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.onCards
import com.hannes.stubs.phone.core.onOne
import com.hannes.stubs.phone.core.onSports
import com.hannes.stubs.phone.core.onState
import com.hannes.stubs.phone.core.parseLineUp
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Runs every shared cross-app case from `tests/fixtures/on_now.json` (RULEBOOK 7i & 7j).
 */
class OnNowTest {
    @Test
    fun sharedOnNowFixture_matchesAllCases() {
        val stream = javaClass.classLoader?.getResourceAsStream("on_now.json")
        assertNotNull("Expected src/test/resources/on_now.json on classpath", stream)
        val root = JSONObject(stream!!.bufferedReader().use { it.readText() })
        val now = BerlinTime.parseIsoInstant(root.getString("now"))!!
        val cases = root.getJSONArray("cases")
        val brand = BrandConfig()
        val words = AlwaysWords(brand.alwaysOn)
        val base = "https://example.workers.dev/p/tok/mygames.m3u"

        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val name = c.getString("name")
            val lineUpJson = JSONObject()
                .put("channels", c.getJSONArray("channels"))
                .put("interests", c.optJSONArray("interests") ?: JSONArray())
                .toString()
            val lineUp = parseLineUp(lineUpJson, base = base)
            val cards = onCards(
                lineUp = lineUp,
                words = words,
                games = emptyList(),
                highlights = emptyList(),
                watchedHighlights = emptySet(),
                brand = brand,
                now = now,
            )
            val sports = onSports(cards, lineUp.interests, words)
            val expect = c.getJSONArray("expect")
            assertEquals("[$name] sport count", expect.length(), sports.size)
            for (j in 0 until expect.length()) {
                val e = expect.getJSONObject(j)
                val s = sports[j]
                assertEquals("[$name] sport[$j].id", e.getString("id"), s.sport)
                assertEquals("[$name] sport[$j].best", e.getString("best"), s.best.channel)
                if (!e.isNull("title")) {
                    val t = e.getJSONArray("title")
                    assertEquals("[$name] sport[$j].title.a", t.getString(0), s.best.a)
                    assertEquals("[$name] sport[$j].title.b", t.getString(1), s.best.b)
                }
                if (!e.isNull("top")) {
                    assertEquals("[$name] sport[$j].top", e.getString("top"), onState(s.best, words))
                }
                val expNow = e.getJSONArray("now").let { a -> (0 until a.length()).map { a.getString(it) } }
                assertEquals("[$name] sport[$j].now", expNow, s.now.map { it.channel })
                val expCh = e.getJSONArray("channels").let { a -> (0 until a.length()).map { a.getString(it) } }
                assertEquals("[$name] sport[$j].channels", expCh, s.channels.map { it.channel })
                val expVid = e.getJSONArray("videos").let { a -> (0 until a.length()).map { a.getString(it) } }
                assertEquals("[$name] sport[$j].videos", expVid, s.videos.map { it.channel })
                assertEquals("[$name] sport[$j].more", e.getBoolean("more"), s.more)
            }
            if (c.has("one") && !c.isNull("one")) {
                assertEquals("[$name] one", c.getString("one"), onOne(sports)?.sport)
            }
        }
    }
}
