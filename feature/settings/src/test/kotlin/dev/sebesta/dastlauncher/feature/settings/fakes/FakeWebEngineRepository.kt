package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Holds the chosen engine in memory and ignores an id that is not one of the defaults, like the stored one. */
class FakeWebEngineRepository : WebEngineRepository {
    private val chosen = MutableStateFlow(WebEngine.Default)

    override val engine: Flow<WebEngine> = chosen

    override suspend fun select(engineId: String) {
        WebEngine.byId(engineId)?.let { chosen.value = it }
    }
}
