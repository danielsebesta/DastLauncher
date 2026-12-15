package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.support.TestApp
import dev.sebesta.dastlauncher.data.search.support.czech
import dev.sebesta.dastlauncher.data.search.support.rankApps
import dev.sebesta.dastlauncher.data.search.support.rankEntries
import dev.sebesta.dastlauncher.data.search.support.toEntry
import dev.sebesta.dastlauncher.data.search.support.usageOf
import dev.sebesta.dastlauncher.data.usage.UsageSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Collator
import kotlin.random.Random

/** The invariants I1 to I9 of the spec, checked over generated names, texts and usage levels. */
class InvariantsTest {
    private val pieces = listOf(
        "Google", "Maps", "Chrome", "Šachy", "chat", "App", "Mail", "PDF", "Reader", "3D", "ČT", "sport", "Zprávy",
        "Telegram", "Foto", "aparát", "Open", "Camera", "iDNES", "Music", "You", "Tube", "Ch", "Wa", "ze", "Řidič",
    )
    private val joiners = listOf(" ", " ", "-", ".", "", " ")
    private val collator = Collator.getInstance(czech)

    private fun randomName(random: Random): String {
        val count = random.nextInt(1, 4)
        return (0 until count).joinToString("") { index ->
            (if (index == 0) "" else joiners.random(random)) + pieces.random(random)
        }
    }

    private fun randomApps(random: Random): List<TestApp> {
        val count = random.nextInt(2, 14)
        val names = List(count) { randomName(random) }.distinct()
        return names.map { TestApp(it, level = random.nextInt(0, 6), availability = availability(random)) }
    }

    private fun availability(random: Random) = when (random.nextInt(8)) {
        0 -> Availability.Suspended
        1 -> Availability.Paused
        else -> Availability.Available
    }

    private fun randomText(random: Random, apps: List<TestApp>): String {
        val compact = apps.random(random).title.filter { it.isLetterOrDigit() }.lowercase()
        val length = random.nextInt(1, minOf(compact.length, 5) + 1)
        return when (random.nextInt(4)) {
            0 -> compact.take(length)
            1 -> compact.drop(random.nextInt(compact.length)).take(length)
            2 -> compact.filterIndexed { index, _ -> index == 0 || random.nextBoolean() }.take(length)
            else -> String(CharArray(random.nextInt(1, 4)) { 'a' + random.nextInt(26) })
        }
    }

    private fun forEachRun(block: (text: String, apps: List<TestApp>) -> Unit) {
        val random = Random(20261212)
        repeat(RUNS) {
            val apps = randomApps(random)
            block(randomText(random, apps), apps)
        }
    }

    @Test
    fun `I1 usage changes order only`() = forEachRun { text, apps ->
        val withUsage = rankApps(text, apps).map { it.entry.id }.toSet()
        val without = rankApps(text, apps.map { it.copyWithLevel(0) }).map { it.entry.id }.toSet()
        assertEquals("text '$text'", without, withUsage)
    }

    @Test
    fun `I2 an exact match is first`() = forEachRun { text, apps ->
        val ranked = rankApps(text, apps)
        val exact = ranked.count { it.match.tier == MatchTier.Exact }
        assertTrue(ranked.take(exact).all { it.match.tier == MatchTier.Exact })
    }

    @Test
    fun `I3 a weak match never ranks above a strong one`() = forEachRun { text, apps ->
        val strong = rankApps(text, apps).map { it.isStrong }
        assertEquals("text '$text'", strong.sortedByDescending { it }, strong)
    }

    @Test
    fun `I4 with equal usage levels the better tier ranks first`() = forEachRun { text, apps ->
        val ranked = rankApps(text, apps)
        for (i in ranked.indices) {
            for (j in i + 1 until ranked.size) {
                if (ranked[i].usageLevel == ranked[j].usageLevel) {
                    assertTrue("text '$text'", ranked[i].match.tier <= ranked[j].match.tier)
                }
            }
        }
    }

    @Test
    fun `I8 with no usage data the order is tier then position then shorter name then alphabet`() =
        forEachRun { text, apps ->
            val ranked = rankApps(text, apps.map { it.copyWithLevel(0) })
            ranked.zipWithNext().forEach { (a, b) -> assertTrue("text '$text'", inSpecOrder(a, b)) }
        }

    @Test
    fun `I9 the same input always gives the same order`() {
        val random = Random(7)
        repeat(RUNS) {
            val apps = randomApps(random)
            val text = randomText(random, apps)
            val usage = usageOf(apps)
            val entries = apps.map { it.toEntry() }
            val expected = rankEntries(text, entries, usage).map { it.entry.id }
            assertEquals(expected, rankEntries(text, entries, usage).map { it.entry.id })
            assertEquals(expected, rankEntries(text, entries.shuffled(random), usage).map { it.entry.id })
        }
    }

    @Test
    fun `usage is read once per run so equal levels never reorder by chance`() {
        val ranked = rankApps("a", listOf(TestApp("Ab"), TestApp("Ac"), TestApp("Ad")))
        assertEquals(listOf("Ab", "Ac", "Ad"), ranked.map { it.entry.title })
        assertFalse(ranked.isEmpty())
    }

    private fun inSpecOrder(a: EntryResult, b: EntryResult): Boolean {
        val keys = listOf(
            (b.match.tier == MatchTier.Exact).compareTo(a.match.tier == MatchTier.Exact),
            b.isStrong.compareTo(a.isStrong),
            a.match.tier.compareTo(b.match.tier),
            if (a.match.tier == MatchTier.Typo) a.match.distance.compareTo(b.match.distance) else 0,
            (a.match.role != FieldRole.Shown).compareTo(b.match.role != FieldRole.Shown),
            a.entry.availability.compareTo(b.entry.availability),
            a.match.word.compareTo(b.match.word),
            a.match.character.compareTo(b.match.character),
            compactLength(a).compareTo(compactLength(b)),
            collator.compare(a.entry.title, b.entry.title),
        )
        return keys.firstOrNull { it != 0 }?.let { it < 0 } ?: true
    }

    private fun compactLength(result: EntryResult) = result.entry.title.count { it.isLetterOrDigit() }

    private fun TestApp.copyWithLevel(level: Int) = TestApp(
        title, level, original, packageName, hidden, availability, profile, boosted, id,
    )

    private companion object {
        const val RUNS = 400
    }
}
