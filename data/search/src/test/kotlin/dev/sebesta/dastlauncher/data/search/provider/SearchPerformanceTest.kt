package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.rank.EntryIndexer
import dev.sebesta.dastlauncher.data.search.rank.EntryMatcher
import dev.sebesta.dastlauncher.data.search.rank.EntryRanker
import dev.sebesta.dastlauncher.data.search.rank.IndexedEntry
import dev.sebesta.dastlauncher.data.search.support.czech
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.usage.UsageSnapshot
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Collator
import kotlin.random.Random
import kotlin.system.measureNanoTime

class SearchPerformanceTest {
    private val syllables = listOf(
        "Go", "ogle", "Map", "s", "Chro", "me", "Šach", "y", "Zprá", "vy", "Ca", "mera", "Mail", "Pho", "to", "Pet",
        "Nov", "ák", "Eva", "Mal", "á", "Jan", "Dvo", "řák", "Čes", "ká", "Pos", "ta", "Tele", "gram",
    )
    private val indexer = EntryIndexer(withTransliteration, Collator.getInstance(czech)::compare)

    private fun randomName(random: Random) =
        List(random.nextInt(2, 5)) { syllables.random(random) }.joinToString(if (random.nextBoolean()) " " else "")

    private fun entries(random: Random, count: Int, source: SearchSource): List<SearchEntry> = List(count) {
        val name = randomName(random)
        val fields = if (source == SearchSource.Contacts) {
            listOf(SearchField(name.split(' ').reversed().joinToString(" "), FieldRole.Shown))
        } else {
            listOf(SearchField("com.example.${name.lowercase().filter(Char::isLetter)}", FieldRole.Package))
        }
        SearchEntry(source, "$source-$it", name, fields = fields)
    }

    private fun search(text: String, index: List<IndexedEntry>) {
        val query = SearchQuery(text, withTransliteration)
        val matches = index.mapNotNull { entry -> EntryMatcher.match(query.name, entry)?.let { entry to it } }
        EntryRanker.rank(matches, UsageSnapshot.Empty)
    }

    @Test
    fun `a keystroke over 500 apps and 2000 contacts stays fast`() {
        val random = Random(1)
        val apps = indexer.index(entries(random, 500, SearchSource.Apps))
        val contacts = indexer.index(entries(random, 2_000, SearchSource.Contacts))
        val texts = listOf("g", "ch", "map", "novak", "gm", "tgm", "zprav", "camer", "jan d", "777", "gogle", "nvoak")
        repeat(WARM_UP) {
            texts.forEach {
                search(it, apps)
                search(it, contacts)
            }
        }

        val millis = List(RUNS) { run ->
            val text = texts[run % texts.size]
            measureNanoTime {
                search(text, apps)
                search(text, contacts)
            } / NANOS_PER_MILLI
        }.sorted()
        val p95 = millis[(RUNS * 95) / 100]
        println("search p95 over 500 apps and 2000 contacts: $p95 ms")
        assertTrue("p95 of $p95 ms over 500 apps and 2000 contacts", p95 < LIMIT_MILLIS)
    }

    @Test
    fun `a keystroke over 500 apps takes less than two milliseconds`() {
        val apps = indexer.index(entries(Random(3), 500, SearchSource.Apps))
        val texts = listOf("g", "ch", "map", "banka", "gm", "tgm", "zprav", "camer", "bnaka", "nvoak", "telegrma")
        repeat(WARM_UP * RUNS) { search(texts[it % texts.size], apps) }

        val micros = List(RUNS) { run -> measureNanoTime { search(texts[run % texts.size], apps) } / NANOS_PER_MICRO }
            .sorted()
        println("search over 500 apps: median ${micros[RUNS / 2]} us, p95 ${micros[RUNS * 95 / 100]} us")
        assertTrue("median of ${micros[RUNS / 2]} us over 500 apps", micros[RUNS / 2] < APPS_LIMIT_MICROS)
    }

    @Test
    fun `indexing 2500 names is a one-off cost`() {
        val random = Random(2)
        val all = entries(random, 500, SearchSource.Apps) + entries(random, 2_000, SearchSource.Contacts)
        val millis = measureNanoTime { indexer.index(all) } / NANOS_PER_MILLI
        println("indexing 2500 names: $millis ms")
        assertTrue("indexing took $millis ms", millis < INDEX_LIMIT_MILLIS)
    }

    private companion object {
        const val WARM_UP = 5
        const val RUNS = 200
        const val NANOS_PER_MILLI = 1_000_000
        const val NANOS_PER_MICRO = 1_000
        const val APPS_LIMIT_MICROS = 2_000
        const val LIMIT_MILLIS = 100
        const val INDEX_LIMIT_MILLIS = 2_000
    }
}
