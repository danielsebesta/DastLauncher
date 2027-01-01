package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.match.GlobPattern
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.support.TestApp
import dev.sebesta.dastlauncher.data.search.support.rankApps
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageSnapshot
import dev.sebesta.dastlauncher.data.usage.UsageStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobMatchingTest {
    private val apps = listOf(
        TestApp("Gmail"),
        TestApp("Google Maps"),
        TestApp("Novák"),
        TestApp("Telegram"),
    )

    private fun titles(text: String) = rankApps(text, apps).map { it.entry.title }

    @Test
    fun `star matches any run, anchored at both ends`() {
        assertEquals(listOf("Gmail"), titles("g*il"))
        assertEquals(listOf("Gmail"), titles("*mail"))
        assertEquals(listOf("Gmail", "Google Maps"), titles("g*"))
        assertEquals(emptyList<String>(), titles("mail*il"))
    }

    @Test
    fun `question mark matches exactly one character`() {
        assertEquals(listOf("Gmail"), titles("g?ail"))
        assertEquals(emptyList<String>(), titles("g??ail"))
    }

    @Test
    fun `glob ignores case accents and separators like names do`() {
        assertEquals(listOf("Novák"), titles("NOV*K"))
        assertEquals(listOf("Google Maps"), titles("google*maps"))
    }

    @Test
    fun `glob ranks as its own strong tier`() {
        val result = rankApps("g*il", apps).single()
        assertEquals(MatchTier.Glob, result.match.tier)
        assertTrue(result.match.tier.isStrong)
    }

    @Test
    fun `arithmetic is not a glob, the calculator keeps it`() {
        assertNull(GlobPattern.parse("2*3", withTransliteration))
        assertNull(GlobPattern.parse("*", withTransliteration))
        assertNull(GlobPattern.parse("gmail", withTransliteration))
    }

    @Test
    fun `escaped star never matches a compact name`() {
        assertEquals(emptyList<String>(), titles("g\\*il"))
    }

    @Test
    fun `a pattern full of stars cannot hang a keystroke`() {
        val pattern = GlobPattern.parse("*a*a*a*a*a*a*b", withTransliteration)!!
        assertNull(pattern.startOfMatch("a".repeat(200)))
    }

    @Test
    fun `one usage snapshot is shared by every provider of a keystroke`() = runBlocking {
        var snapshots = 0
        val store = object : UsageStore {
            override suspend fun snapshot(): UsageSnapshot {
                snapshots++
                return UsageSnapshot.Empty
            }

            override suspend fun recordOpen(key: UsageKey) = Unit
            override suspend fun clear() = Unit
        }
        val query = SearchQuery("gmail", withTransliteration)
        repeat(4) { query.usageSnapshot(store) }
        assertEquals(1, snapshots)
    }
}
