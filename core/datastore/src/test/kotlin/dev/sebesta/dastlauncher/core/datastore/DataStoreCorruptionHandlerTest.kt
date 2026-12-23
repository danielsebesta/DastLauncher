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
        callRegex.findAll(code).mapNotNull { match ->
            val args = balancedArgs(code, match.range.last) ?: return@mapNotNull "$file: unclosed preferencesDataStore("
            if ("corruptionHandler" in args && "ReplaceFileCorruptionHandler" in args) {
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

    private fun repositoryRoot(): File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").isFile }

    private companion object {
        val callRegex = Regex("""\bpreferencesDataStore\s*\(""")
    }
}
