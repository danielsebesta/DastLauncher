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
        )
            .forEach { assertFalse(it, RegexBraceScanner.hasLooseBrace(it)) }
    }

    @Test
    fun `every way to write a pattern is read`() {
        assertPatterns("""Regex("\\s+")""", """\s+""")
        assertPatterns("""Regex(  'a}')""", "a}")
        assertPatterns("""Pattern.compile("b")""", "b")
        assertPatterns("""'c}'.toRegex()""", "c}")
        assertPatterns("""Regex("d" + "e}" + 'f')""", "de}f")
        assertPatterns("""Regex("g\"h}")""", """g\"h}""")
        assertPatterns("""Regex("i${'$'}{escape("}")}j")""", "ij")
    }

    @Test
    fun `other strings, characters and comments are left out`() {
        assertEquals(emptyList<String>(), RegexBraceScanner.patternsOf("""val a = "}" // Regex("}")"""))
        assertEquals(emptyList<String>(), RegexBraceScanner.patternsOf("""val a = '}'; Regex(name)"""))
    }

    private fun assertPatterns(source: String, expected: String) {
        val kotlin = source.replace("'", "\"".repeat(3))
        assertEquals(source, listOf(expected), RegexBraceScanner.patternsOf(kotlin))
    }

    private fun productionSources() = StoreSourceScanner.mainSources(
        generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "settings.gradle.kts").isFile },
    )
}
