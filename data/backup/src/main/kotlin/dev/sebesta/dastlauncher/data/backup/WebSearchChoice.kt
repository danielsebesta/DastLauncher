package dev.sebesta.dastlauncher.data.backup

data class WebSearchChoice(
    val defaultEngineId: String,
    val engines: List<WebSearchEngine>,
)
