package dev.sebesta.dastlauncher.data.search.alias

import dev.sebesta.dastlauncher.data.search.SearchSource

enum class AliasKind {
    Alias,

    Tag,
}

data class AliasTarget(val source: SearchSource, val id: String)

data class EntryAlias(val target: AliasTarget, val text: String, val kind: AliasKind)
