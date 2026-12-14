package dev.sebesta.dastlauncher.data.search

import kotlinx.coroutines.flow.Flow

/**
 * Engines the user has allowed to receive typed text. Each engine is remembered on its own, because the note names
 * that engine. [dev.sebesta.dastlauncher.data.search.typed.WebEngine.None] is never recorded: nothing is sent.
 */
interface WebPrivacyAcknowledgements {
    /** Engine ids the user has confirmed. Empty until the first confirmation. */
    val acknowledgedIds: Flow<Set<String>>

    /**
     * Remembers [engineId]. An unknown id and the none engine are ignored, so a confirmation cannot turn web search
     * back on.
     */
    suspend fun acknowledge(engineId: String)
}
