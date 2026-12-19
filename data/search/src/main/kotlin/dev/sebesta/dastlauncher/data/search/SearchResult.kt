package dev.sebesta.dastlauncher.data.search

sealed interface SearchResult {
    val source: SearchSource

    val id: String
}
