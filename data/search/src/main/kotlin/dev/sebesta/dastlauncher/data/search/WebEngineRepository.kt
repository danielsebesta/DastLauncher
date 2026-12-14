package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.Flow

/** The web search engine that the browser hand-off uses (rules 58 and 59). */
interface WebEngineRepository {
    /** The chosen engine; [WebEngine.Default] until the user picks another. [WebEngine.None] disables web search. */
    val engine: Flow<WebEngine>

    /** Chooses the engine with [engineId], which must be one of [WebEngine.Defaults]; any other id is ignored. */
    suspend fun select(engineId: String)
}
