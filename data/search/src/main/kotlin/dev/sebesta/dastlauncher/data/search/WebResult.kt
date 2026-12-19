package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.typed.WebEngine

data class WebResult(val engine: WebEngine, val url: String?) : SearchResult {
    override val source: SearchSource get() = SearchSource.Web
    override val id: String get() = engine.id
}
