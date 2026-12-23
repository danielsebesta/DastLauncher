package dev.sebesta.dastlauncher.core.datastore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class RegexBraceTest {
    @Test
    fun `no pattern has a brace that only the JVM accepts`() {
        assertEquals(emptyList<String>(), RegexBraceScanner.problems(productionSources()))
    }

    @Test
    fun `the scan sees the patterns that exist`() {
        assertTrue(productionSources().values.sumOf { RegexBraceScanner.patternsOf(it).size } > 30)
    }

    @Test
    fun `the pattern that Android refused is reported`() {
        assertTrue(RegexBraceScanner.hasLooseBrace("""ComponentInfo\{[^/{}]+/[^{}]+}"""))
        assertTrue(RegexBraceScanner.hasLooseBrace("""a{b}"""))
    }

    @Test
    fun `escaped braces, quantifiers, classes and named escapes are fine`() {
        listOf(
            """ComponentInfo\{[^{}]+\}""",
            """^\d{4}-\d{1,2}$""",
            """[^\p{L}\p{N}]+""",
            """\p{Nd}{2,}""",
            "\${HOST}x",
        )
            .forEach { assertFalse(it, RegexBraceScanner.hasLooseBrace(it)) }
    }

    @Test
    fun `both kinds of string are read`() {
        val source = """Regex("\\s+") Regex(  'a}') Pattern.compile("b") Regex(name) 'c}'.toRegex()""".replace(
            "'",
            "\"".repeat(3),
        )

        assertEquals(listOf("""\s+""", "a}", "b", "c}"), RegexBraceScanner.patternsOf(source))
    }

    private fun productionSources() = StoreSourceScanner.mainSources(
        generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "settings.gradle.kts").isFile },
    )
}
