package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.Flow

interface WebEngineRepository {
    val engine: Flow<WebEngine>

    suspend fun select(engineId: String)
}
