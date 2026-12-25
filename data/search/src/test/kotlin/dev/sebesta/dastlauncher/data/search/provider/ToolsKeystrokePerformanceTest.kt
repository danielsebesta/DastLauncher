package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.search.tools.NumberTools
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.system.measureNanoTime

class ToolsKeystrokePerformanceTest {
    private val typedTexts = listOf(
        "sqrt(16) + 2*(3+4)^2 - 20% of 150",
        "(0xF0 | 0x0F) << 2 xor ~0b1010 to hex",
        "5 km to mi",
        "1 GB to MiB",
        "Google Maps",
        "Spotify",
        "2048",
        "15:00 Tokyo",
    )

    private fun keystrokes(): List<String> = typedTexts.flatMap { text -> (1..text.length).map(text::take) }

    @Test
    fun `the tools answer one keystroke quickly`() = runBlocking {
        val numbers = NumberTools(Locale.US)
        val tools = ToolsProvider({ numbers })
        val texts = keystrokes()
        repeat(WARM_UP) { texts.forEach { tools.search(SearchQuery(it, withTransliteration)).first() } }
        val queries = texts.map { SearchQuery(it, withTransliteration) }
        val micros = queries.map { query ->
            measureNanoTime { tools.search(query).first() } / NANOS_PER_MICRO
        }.sorted()
        val p95 = micros[micros.size * P95 / PERCENT]
        println("tools p95 per keystroke over ${micros.size} keystrokes: $p95 µs, max ${micros.last()} µs")
        assertTrue("p95 of $p95 µs per keystroke", p95 < LIMIT_MICROS)
    }

    private companion object {
        const val WARM_UP = 20
        const val NANOS_PER_MICRO = 1_000L
        const val P95 = 95
        const val PERCENT = 100
        const val LIMIT_MICROS = 2_000L
    }
}
