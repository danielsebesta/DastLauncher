package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.normalize.IndexedName
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

internal class IndexedField(val name: IndexedName, val role: FieldRole)

/** An entry with every searchable text normalised, so a keystroke only compares strings. */
internal class IndexedEntry private constructor(
    val entry: SearchEntry,
    val title: IndexedName,
    val fields: List<IndexedField>,
) {
    constructor(entry: SearchEntry, normalizer: TextNormalizer) : this(
        entry,
        normalizer.index(entry.title),
        entry.fields.map { field ->
            val text = if (field.role == FieldRole.Package) field.text.substringAfterLast('.') else field.text
            IndexedField(normalizer.index(text), field.role)
        },
    )

    /** The same searchable texts as [previous], re-indexed around a newer entry instance. */
    constructor(entry: SearchEntry, previous: IndexedEntry) : this(entry, previous.title, previous.fields)

    val compactTitleLength: Int = title.compact.length
}
