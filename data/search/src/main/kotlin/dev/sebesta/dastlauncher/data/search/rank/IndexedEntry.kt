package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.normalize.IndexedName
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

internal class IndexedField(val name: IndexedName, val role: FieldRole)

internal class IndexedEntry private constructor(
    val entry: SearchEntry,
    val title: IndexedName,
    val fields: List<IndexedField>,
    val alphabetical: Int,
) {
    constructor(entry: SearchEntry, normalizer: TextNormalizer) : this(
        entry,
        normalizer.index(entry.title),
        entry.fields.map { field ->
            val text = if (field.role == FieldRole.Package) field.text.substringAfterLast('.') else field.text
            IndexedField(normalizer.index(text), field.role)
        },
        alphabetical = 0,
    )

    fun of(next: SearchEntry): IndexedEntry = IndexedEntry(next, title, fields, alphabetical)

    fun at(position: Int): IndexedEntry =
        if (position == alphabetical) this else IndexedEntry(entry, title, fields, position)
}
