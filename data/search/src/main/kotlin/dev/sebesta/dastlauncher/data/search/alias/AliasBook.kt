package dev.sebesta.dastlauncher.data.search.alias

import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

/**
 * Every alias and tag the user wrote, as a pure immutable value: each change answers a new book, so the store
 * that persists it (DataStore, later) only ever writes [encode] of a whole book and never edits in place.
 *
 * Matching needs no new engine code: [fieldsFor] turns a target's texts into [SearchField]s with the
 * [FieldRole.Alias] / [FieldRole.Tag] roles and [applyTo] appends them to an entry, after which the existing
 * matcher and ranker treat an alias exactly like a synonym the provider shipped. A tag is the same field on
 * several entries, so one query finds all of them.
 *
 * Texts are validated here, once, so nothing downstream re-checks: blank, overlong, control characters and a
 * leading `/` (that space belongs to slash commands) are refused, and a folded duplicate on the same target
 * ("Práce" after "prace") is refused whatever its kind.
 */
class AliasBook private constructor(val aliases: List<EntryAlias>) {

    /** The book with [alias] added, or null when the text is invalid, a duplicate, or a cap is reached. */
    fun add(alias: EntryAlias): AliasBook? {
        val text = cleaned(alias.text) ?: return null
        if (alias.target.id.isBlank() || aliases.size >= MAX_TOTAL) return null
        val mine = aliases.filter { it.target == alias.target }
        if (mine.size >= MAX_PER_TARGET) return null
        if (mine.any { folded(it.text) == folded(text) }) return null
        return AliasBook(aliases + alias.copy(text = text))
    }

    /** The book without the alias or tag [text] on [target] (folded comparison); unchanged when absent. */
    fun remove(target: AliasTarget, text: String): AliasBook {
        val key = folded(text)
        return AliasBook(aliases.filterNot { it.target == target && folded(it.text) == key })
    }

    /** The book without anything on [target]: the entry was uninstalled or the user cleared it. */
    fun removeTarget(target: AliasTarget): AliasBook = AliasBook(aliases.filterNot { it.target == target })

    fun forTarget(target: AliasTarget): List<EntryAlias> = aliases.filter { it.target == target }

    /** Every distinct tag text as first written, folded-sorted, for a tag picker. */
    fun allTags(): List<String> = aliases.filter { it.kind == AliasKind.Tag }
        .distinctBy { folded(it.text) }
        .sortedBy { folded(it.text) }
        .map { it.text }

    /** The targets carrying tag [text] (folded comparison). */
    fun targetsWithTag(text: String): List<AliasTarget> {
        val key = folded(text)
        return aliases.filter { it.kind == AliasKind.Tag && folded(it.text) == key }.map { it.target }
    }

    /** The searchable fields [target]'s aliases and tags add to its entry. */
    fun fieldsFor(target: AliasTarget): List<SearchField> = forTarget(target).map { alias ->
        SearchField(alias.text, if (alias.kind == AliasKind.Alias) FieldRole.Alias else FieldRole.Tag)
    }

    /**
     * [entry] with its alias/tag fields appended, skipping a text the entry already carries (a provider
     * synonym the user repeated). The entry itself when it has no aliases, so providers pay nothing for the
     * common case.
     */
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
            boosted = entry.boosted,
            timeOrder = entry.timeOrder,
            photoUri = entry.photoUri,
            photoId = entry.photoId,
        )
    }

    /**
     * One line per alias: kind, source, id and text, tab-separated with `\`, tab and newline escaped. A plain
     * text form keeps the future store and the backup format free of a serialisation dependency.
     */
    fun encode(): String = aliases.joinToString("\n") { alias ->
        listOf(alias.kind.name, alias.target.source.name, escape(alias.target.id), escape(alias.text))
            .joinToString("\t")
    }

    companion object {
        const val MAX_TEXT_LENGTH = 40
        const val MAX_PER_TARGET = 12
        const val MAX_TOTAL = 2_000

        val Empty: AliasBook = AliasBook(emptyList())

        private val normalizer = TextNormalizer()
        private val whitespace = Regex("""\s+""")

        /** The cleaned text, or null when it cannot be an alias or tag. */
        fun cleaned(text: String): String? {
            val value = text.trim().replace(whitespace, " ")
            return value.takeIf {
                it.isNotEmpty() && it.length <= MAX_TEXT_LENGTH && !it.startsWith("/") &&
                    it.none { c -> c.isISOControl() } && it.any { c -> c.isLetterOrDigit() }
            }
        }

        /** Reads [encode] output; a damaged line is skipped, never fatal, and caps are re-applied. */
        fun decode(encoded: String): AliasBook {
            var book = Empty
            for (line in encoded.lineSequence()) {
                if (line.isBlank()) continue
                val parts = line.split("\t")
                if (parts.size != 4) continue
                val kind = AliasKind.entries.firstOrNull { it.name == parts[0] } ?: continue
                val source = SearchSource.entries.firstOrNull { it.name == parts[1] } ?: continue
                val alias = EntryAlias(AliasTarget(source, unescape(parts[2])), unescape(parts[3]), kind)
                book = book.add(alias) ?: book
            }
            return book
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
