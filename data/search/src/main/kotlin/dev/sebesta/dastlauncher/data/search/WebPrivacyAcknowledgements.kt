package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.typed.BangParser
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.Flow

interface WebPrivacyAcknowledgements {
    val acknowledgedIds: Flow<Set<String>>

    suspend fun acknowledge(engineId: String)
}

fun canAcknowledgeWebTarget(engineId: String): Boolean =
    engineId != WebEngine.None.id && (WebEngine.byId(engineId) != null || BangParser.known(engineId))
