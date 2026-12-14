package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.typed.BangParser
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.Flow

/**
 * Engines the user has allowed to receive typed text. Each engine is remembered on its own, because the note names
 * that engine. [WebEngine.None] is never recorded: nothing is sent. A bundled bang is remembered the same way,
 * under its own id, because the note names that site.
 */
interface WebPrivacyAcknowledgements {
    /** Engine and bang ids the user has confirmed. Empty until the first confirmation. */
    val acknowledgedIds: Flow<Set<String>>

    /**
     * Remembers [engineId]. An id that is neither a shipped engine nor a bundled bang, and the none engine, are
     * ignored, so a confirmation cannot turn web search back on.
     */
    suspend fun acknowledge(engineId: String)
}

/** True for a shipped engine other than none, and for a bundled bang. */
fun canAcknowledgeWebTarget(engineId: String): Boolean =
    engineId != WebEngine.None.id && (WebEngine.byId(engineId) != null || BangParser.known(engineId))
