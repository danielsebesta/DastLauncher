package dev.sebesta.dastlauncher.core.datastore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DataStoreCorruptionHandlerTest {
    @Test
    fun everyPreferencesDataStoreConfiguresACorruptionHandler() {
        val sources = StoreSourceScanner.mainSources(repositoryRoot())
        val problems = findMissingHandlers(sources)

        assertEquals(emptyList<String>(), problems)
    }

    @Test
    fun aStoreWithoutACorruptionHandlerIsReported() {
        val problems = findMissingHandlers(
            mapOf(
                "a/src/main/Store.kt" to """
                    val Context.store by preferencesDataStore(name = "broken")
                """.trimIndent(),
            ),
        )

        assertEquals(1, problems.size)
        assertTrue(problems.single().contains("a/src/main/Store.kt"))
    }

    @Test
    fun aStoreMentioningTheHandlerInAStringStillFails() {
        val problems = findMissingHandlers(
            mapOf(
                "a/src/main/Store.kt" to """
                    val Context.store by preferencesDataStore(name = "corruptionHandler = ReplaceFileCorruptionHandler")
                """.trimIndent(),
            ),
        )

        assertEquals(1, problems.size)
    }

    @Test
    fun aStoreWithAParenInItsNameAndAHandlerIsAccepted() {
        val problems = findMissingHandlers(
            mapOf(
                "a/src/main/Store.kt" to """
                    val Context.store by preferencesDataStore(
                        name = "safe)name",
                        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
                    )
                """.trimIndent(),
            ),
        )

        assertEquals(emptyList<String>(), problems)
    }

    @Test
    fun aStringExampleIsNotTreatedAsAStore() {
        val problems = findMissingHandlers(
            mapOf(
                "a/src/main/Doc.kt" to """
                    val example = "preferencesDataStore(name = \"not_a_store\")"
                """.trimIndent(),
            ),
        )

        assertEquals(emptyList<String>(), problems)
    }

    @Test
    fun aStoreWithACorruptionHandlerIsAccepted() {
        val problems = findMissingHandlers(
            mapOf(
                "a/src/main/Store.kt" to """
                    val Context.store by preferencesDataStore(
                        name = "safe",
                        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
                    )
                """.trimIndent(),
            ),
        )

        assertEquals(emptyList<String>(), problems)
    }

    private fun findMissingHandlers(sources: Map<String, String>): List<String> = sources.flatMap { (file, raw) ->
        val code = StoreSourceScanner.withoutComments(raw)
        val masked = maskStringLiterals(code)
        callRegex.findAll(masked).mapNotNull { match ->
            val args = balancedArgs(masked, match.range.last)
                ?: return@mapNotNull "$file: unclosed preferencesDataStore("
            if (handlerRegex.containsMatchIn(args)) {
                null
            } else {
                "$file: preferencesDataStore is missing corruptionHandler = ReplaceFileCorruptionHandler { ... }"
            }
        }
    }

    private fun balancedArgs(text: String, openParenIndex: Int): String? {
        var depth = 0
        for (i in openParenIndex until text.length) {
            when (text[i]) {
                '(' -> depth++

                ')' -> {
                    depth--
                    if (depth == 0) return text.substring(openParenIndex + 1, i)
                }
            }
        }
        return null
    }

    private fun maskStringLiterals(text: String): String {
        val out = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            i = when {
                text.startsWith("\"\"\"", i) -> maskLiteral(text, i, 3, "\"\"\"", out)

                text[i] == '"' -> maskLiteral(text, i, 1, "\"", out)

                text[i] == '\'' -> maskLiteral(text, i, 1, "'", out)

                else -> {
                    out.append(text[i])
                    i + 1
                }
            }
        }
        return out.toString()
    }

    private fun maskLiteral(text: String, start: Int, openLen: Int, close: String, out: StringBuilder): Int {
        out.append(close)
        var i = start + openLen
        while (i < text.length) {
            if (close != "\"\"\"" && text[i] == '\\' && i + 1 < text.length) {
                out.append("  ")
                i += 2
            } else if (text.startsWith(close, i)) {
                out.append(close)
                return i + close.length
            } else {
                out.append(if (text[i] == '\n') '\n' else ' ')
                i++
            }
        }
        return text.length
    }

    private fun repositoryRoot(): File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").isFile }

    private companion object {
        val callRegex = Regex("""\bpreferencesDataStore\s*\(""")
        val handlerRegex = Regex("""\bcorruptionHandler\s*=\s*(?:[\w.]+\.)?ReplaceFileCorruptionHandler\s*[{(]""")
    }
}
