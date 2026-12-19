package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeWebEngineRepository : WebEngineRepository {
    private val chosen = MutableStateFlow(WebEngine.Default)

    override val engine: Flow<WebEngine> = chosen

    override suspend fun select(engineId: String) {
        WebEngine.byId(engineId)?.let { chosen.value = it }
    }
}
