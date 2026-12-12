package dev.sebesta.dastlauncher.data.search

/**
 * @property providerTimeoutMillis a source with no answer by then contributes nothing to the run (rule 35)
 * @property bestMatchDeadlineMillis how long the best match may wait for streaming sources (rule 30)
 */
data class SearchConfig(
    val providerTimeoutMillis: Long = 1_500,
    val bestMatchDeadlineMillis: Long = 300,
)
