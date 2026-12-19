package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.typed.TypedValue

data class TypedValueResult(val value: TypedValue) : SearchResult {
    override val source: SearchSource get() = SearchSource.TypedValues
    override val id: String get() = value::class.simpleName.orEmpty()
}
