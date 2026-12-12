package dev.sebesta.dastlauncher.core.datastore

import java.io.File

/** A place where production code creates a persistent store, and the name it creates it under. */
internal data class StoreSite(val file: String, val creation: String, val name: String?)

/** What a scan found: every store creation, and the names that are registered. */
internal class StoreScan(val sites: List<StoreSite>, val registered: Set<String>) {
    /** One line per store that is created but not registered; empty when every store is covered. */
    val problems: List<String> = sites.mapNotNull { site ->
        when {
            site.name == null ->
                "${site.file}: cannot read the name of a store created with ${site.creation}. " +
                    "Create it with a string or a const val name so it can be matched."

            site.name !in registered ->
                "${site.file}: store '${site.name}' (${site.creation}) is not registered. " +
                    "Contribute a ResettableStore to the set; see the ResettableStore KDoc."

            else -> null
        }
    }
}

/**
 * Finds persistent stores in Kotlin sources by text, which is enough because stores are created in a handful of
 * well-known ways, and matches each to a registration of the same name.
 *
 * Names are resolved through `const val NAME = "..."` declarations, in the same file first and then anywhere. A file
 * extension is dropped from both sides so `library.db` and `library` match.
 */
internal object StoreSourceScanner {
    private const val FIRST_ARGUMENT = """\s*\(\s*(?:name\s*=\s*)?([^,)\n]+)"""

    private val creations = mapOf(
        "preferencesDataStore" to Regex("""\bpreferencesDataStore$FIRST_ARGUMENT"""),
        "dataStoreFile" to Regex("""\b(?:preferencesDataStoreFile|dataStoreFile)$FIRST_ARGUMENT"""),
        "Room.databaseBuilder" to
            Regex("""\bdatabaseBuilder\s*(?:<[^>()]*>)?\s*\(\s*[^,]+,\s*(?:name\s*=\s*)?([^,)\n]+)"""),
        "getSharedPreferences" to Regex("""\bgetSharedPreferences$FIRST_ARGUMENT"""),
    )
    private val factoryCreate = Regex("""\b(?:Preference)?DataStoreFactory\s*\.\s*create\b""")
    private val registrations = listOf(
        Regex("""\bResettableStores\s*\.\s*(?:dataStore|database|sharedPreferences)$FIRST_ARGUMENT"""),
        Regex("""\boverride\s+val\s+name\s*(?::\s*String)?\s*=\s*([^\n]+)"""),
    )
    private val constant = Regex("""\bconst\s+val\s+(\w+)\s*(?::\s*String)?\s*=\s*"([^"]*)"""")
    private val template = Regex("""\$\{?(\w+)\}?""")
    private val extension = Regex("""\.(?:preferences_pb|pb|db|json|xml)$""")

    /** Kotlin files under `src/main` of [root], keyed by path relative to it. */
    fun mainSources(root: File): Map<String, String> = root.walkTopDown()
        .onEnter { it.name != "build" && it.name != ".git" && it.name != ".gradle" }
        .filter { it.isFile && it.extension == "kt" && "/src/main/" in it.invariantSeparatorsPath }
        .associate { it.relativeTo(root).invariantSeparatorsPath to it.readText() }

    fun scan(sources: Map<String, String>): StoreScan {
        val code = sources.mapValues { (_, text) -> withoutComments(text) }
        val names = Names(code)
        val registered = code.flatMap { (file, text) ->
            registrations.flatMap { regex -> regex.findAll(text).map { names.resolve(it.groupValues[1], file) } }
        }.filterNotNull().toSet()
        val sites = code.flatMap { (file, text) ->
            val named = creations.flatMap { (kind, regex) ->
                regex.findAll(text).map { StoreSite(file, kind, names.resolve(it.groupValues[1], file)) }
            }
            val unnamedFactory = factoryCreate.containsMatchIn(text) && named.none { it.creation == "dataStoreFile" }
            named + listOfNotNull(StoreSite(file, "DataStoreFactory.create", null).takeIf { unnamedFactory })
        }
        return StoreScan(sites, registered)
    }

    private class Names(code: Map<String, String>) {
        private val byFile = code.mapValues { (_, text) ->
            constant.findAll(text).associate { it.groupValues[1] to it.groupValues[2] }
        }
        private val everywhere = byFile.values.flatMap { it.entries }
            .groupBy({ it.key }, { it.value })
            .mapValues { it.value.toSet() }

        fun resolve(expression: String, file: String): String? {
            val trimmed = expression.trim().removeSuffix(",").trim()
            val value = if (trimmed.startsWith(
                    "\"",
                )
            ) {
                resolveTemplate(trimmed.trim('"'), file)
            } else {
                lookup(trimmed, file)
            }
            return value?.replace(extension, "")
        }

        private fun resolveTemplate(text: String, file: String): String? {
            var unresolved = false
            val value = template.replace(text) { match ->
                lookup(match.groupValues[1], file) ?: "".also { unresolved = true }
            }
            return value.takeUnless { unresolved }
        }

        private fun lookup(identifier: String, file: String): String? =
            byFile[file]?.get(identifier) ?: everywhere[identifier]?.singleOrNull()
    }

    /** Removes comments, so a KDoc that mentions `preferencesDataStore(` is not a store. Literals are kept intact. */
    fun withoutComments(text: String): String {
        val out = StringBuilder()
        var i = 0
        while (i < text.length) {
            i = when {
                text.startsWith("\"\"\"", i) -> copyThrough(text, i, 3, "\"\"\"", out)

                text[i] == '"' -> copyThrough(text, i, 1, "\"", out)

                text[i] == '\'' -> copyThrough(text, i, 1, "'", out)

                text.startsWith("//", i) -> text.indexOf('\n', i).let { if (it < 0) text.length else it }

                text.startsWith("/*", i) -> text.indexOf("*/", i).let { if (it < 0) text.length else it + 2 }

                else -> {
                    out.append(text[i])
                    i + 1
                }
            }
        }
        return out.toString()
    }

    /** Copies a literal that opens at [start] with [openLength] characters and ends at [close], honouring escapes. */
    private fun copyThrough(text: String, start: Int, openLength: Int, close: String, out: StringBuilder): Int {
        var i = start + openLength
        while (i < text.length && !text.startsWith(close, i)) i += if (text[i] == '\\') 2 else 1
        val end = minOf(i + close.length, text.length)
        out.append(text, start, end)
        return end
    }
}
