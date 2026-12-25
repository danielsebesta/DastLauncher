package dev.sebesta.dastlauncher.data.search.alias

import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

class AliasBook private constructor(val aliases: List<EntryAlias>) {
    fun add(alias: EntryAlias): AliasBook? {
        val text = cleaned(alias.text) ?: return null
        if (alias.target.id.isBlank() || aliases.size >= MAX_TOTAL) return null
        val mine = aliases.filter { it.target == alias.target }
        if (mine.size >= MAX_PER_TARGET) return null
        if (mine.any { folded(it.text) == folded(text) }) return null
        return AliasBook(aliases + alias.copy(text = text))
    }

    fun remove(target: AliasTarget, text: String): AliasBook {
        val key = folded(text)
        return AliasBook(aliases.filterNot { it.target == target && folded(it.text) == key })
    }

    fun removeTarget(target: AliasTarget): AliasBook = AliasBook(aliases.filterNot { it.target == target })

    fun forTarget(target: AliasTarget): List<EntryAlias> = aliases.filter { it.target == target }

    fun allTags(): List<String> = aliases.filter { it.kind == AliasKind.Tag }
        .distinctBy { folded(it.text) }
        .sortedBy { folded(it.text) }
        .map { it.text }

    fun targetsWithTag(text: String): List<AliasTarget> {
        val key = folded(text)
        return aliases.filter { it.kind == AliasKind.Tag && folded(it.text) == key }.map { it.target }
    }

    fun fieldsFor(target: AliasTarget): List<SearchField> = forTarget(target).map { alias ->
        SearchField(alias.text, if (alias.kind == AliasKind.Alias) FieldRole.Alias else FieldRole.Tag)
    }

    fun applyTo(entry: SearchEntry): SearchEntry {
        val extra = fieldsFor(AliasTarget(entry.source, entry.id))
            .filterNot { field -> entry.fields.any { folded(it.text) == folded(field.text) } }
        if (extra.isEmpty()) return entry
        return SearchEntry(
            source = entry.source,
            id = entry.id,
            title = entry.title,
            subtitle = entry.subtitle,
            fields = entry.fields + extra,
            usageKey = entry.usageKey,
            profile = entry.profile,
            hidden = entry.hidden,
            availability = entry.availability,
            launchScore = entry.launchScore,
            isFavourite = entry.isFavourite,
            timeOrder = entry.timeOrder,
            photoUri = entry.photoUri,
            photoId = entry.photoId,
        )
    }

    fun encode(): String = aliases.joinToString("\n") { alias ->
        listOf(alias.kind.name, alias.target.source.name, escape(alias.target.id), escape(alias.text))
            .joinToString("\t")
    }

    companion object {
        const val MAX_TEXT_LENGTH = 40
        const val MAX_PER_TARGET = 12
        const val MAX_TOTAL = 2_000
        private const val ENCODED_FIELDS = 4

        val Empty: AliasBook = AliasBook(emptyList())

        private val normalizer = TextNormalizer()
        private val whitespace = Regex("""\s+""")

        fun cleaned(text: String): String? {
            val value = text.trim().replace(whitespace, " ")
            return value.takeIf {
                it.isNotEmpty() && it.length <= MAX_TEXT_LENGTH && !it.startsWith("/") &&
                    it.none { c -> c.isISOControl() } && it.any { c -> c.isLetterOrDigit() }
            }
        }

        fun decode(encoded: String): AliasBook = encoded.lineSequence()
            .mapNotNull(::decodeLine)
            .fold(Empty) { book, alias -> book.add(alias) ?: book }

        private fun decodeLine(line: String): EntryAlias? {
            val parts = line.split("\t")
            if (parts.size != ENCODED_FIELDS) return null
            val (kindName, sourceName, id, text) = parts
            val kind = AliasKind.entries.firstOrNull { it.name == kindName } ?: return null
            val source = SearchSource.entries.firstOrNull { it.name == sourceName } ?: return null
            return EntryAlias(AliasTarget(source, unescape(id)), unescape(text), kind)
        }

        private fun folded(text: String): String = normalizer.index(text).compact

        private fun escape(text: String): String =
            text.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n")

        private fun unescape(text: String): String {
            val result = StringBuilder(text.length)
            var i = 0
            while (i < text.length) {
                if (text[i] == '\\' && i + 1 < text.length) {
                    when (text[i + 1]) {
                        't' -> result.append('\t')
                        'n' -> result.append('\n')
                        '\\' -> result.append('\\')
                        else -> result.append(text[i + 1])
                    }
                    i += 2
                } else {
                    result.append(text[i])
                    i++
                }
            }
            return result.toString()
        }
    }
}
