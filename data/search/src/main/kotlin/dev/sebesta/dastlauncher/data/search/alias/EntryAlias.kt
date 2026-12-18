package dev.sebesta.dastlauncher.data.search.alias

import dev.sebesta.dastlauncher.data.search.SearchSource

/** What a user-written text attached to an entry is. */
enum class AliasKind {
    /** Another name for one entry: "banka" finds the banking app. */
    Alias,

    /** A label shared by entries: "práce" finds everything tagged with it. */
    Tag,
}

/** The entry an alias or tag belongs to: [SearchEntry.id] is unique within its source, not across sources. */
data class AliasTarget(val source: SearchSource, val id: String)

/**
 * One user-written alias or tag. The text is stored as written (trimmed, whitespace collapsed); matching folds
 * case and accents the same way it does for every other searchable text, so no folded copy is kept here.
 */
data class EntryAlias(val target: AliasTarget, val text: String, val kind: AliasKind)
