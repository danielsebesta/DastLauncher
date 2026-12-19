package dev.sebesta.dastlauncher.data.search

data class SearchConfig(
    val providerTimeoutMillis: Long = 1_500,
    val bestMatchDeadlineMillis: Long = 300,
)
