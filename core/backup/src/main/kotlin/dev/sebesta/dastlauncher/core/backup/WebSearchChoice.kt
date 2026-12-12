package dev.sebesta.dastlauncher.core.backup

data class WebSearchChoice(
    val defaultEngineId: String,
    val engines: List<WebSearchEngine>,
)
