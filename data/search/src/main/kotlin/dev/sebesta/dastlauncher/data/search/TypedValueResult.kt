package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.typed.TypedValue

/** Action chips for a typed phone number, email address or URL. */
data class TypedValueResult(val value: TypedValue) : SearchResult {
    override val source: SearchSource get() = SearchSource.TypedValues
    override val id: String get() = value::class.simpleName.orEmpty()
}
