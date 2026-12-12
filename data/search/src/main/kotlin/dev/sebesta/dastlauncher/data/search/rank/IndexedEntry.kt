package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.normalize.IndexedName
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

internal class IndexedField(val name: IndexedName, val role: FieldRole)

/** An entry with every searchable text normalised, so a keystroke only compares strings. */
internal class IndexedEntry(val entry: SearchEntry, normalizer: TextNormalizer) {
    val title: IndexedName = normalizer.index(entry.title)
    val fields: List<IndexedField> = entry.fields.map { field ->
        val text = if (field.role == FieldRole.Package) field.text.substringAfterLast('.') else field.text
        IndexedField(normalizer.index(text), field.role)
    }
    val compactTitleLength: Int = title.compact.length
}
