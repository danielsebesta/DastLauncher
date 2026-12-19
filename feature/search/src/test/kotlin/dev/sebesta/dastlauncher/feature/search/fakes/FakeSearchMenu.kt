package dev.sebesta.dastlauncher.feature.search.fakes

import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.WebPrivacyAcknowledgements
import dev.sebesta.dastlauncher.data.search.canAcknowledgeWebTarget
import dev.sebesta.dastlauncher.data.search.preferences.SearchOptionPreferences
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.feature.search.data.SwipeUpSearch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeSearchOptionPreferences(
    contactsOn: Boolean = true,
    calculatorOn: Boolean = true,
    suggestionsOn: Boolean = true,
) : SearchOptionPreferences {
    override val contacts = MutableStateFlow(contactsOn)
    override val calculator = MutableStateFlow(calculatorOn)
    override val emptyFieldSuggestions = MutableStateFlow(suggestionsOn)

    override suspend fun setContacts(enabled: Boolean) {
        contacts.value = enabled
    }

    override suspend fun setCalculator(enabled: Boolean) {
        calculator.value = enabled
    }

    override suspend fun setEmptyFieldSuggestions(enabled: Boolean) {
        emptyFieldSuggestions.value = enabled
    }
}

internal class FakeMenuEngines(initial: WebEngine = WebEngine.Default) : WebEngineRepository {
    val chosen = MutableStateFlow(initial)

    override val engine: Flow<WebEngine> = chosen

    override suspend fun select(engineId: String) {
        WebEngine.byId(engineId)?.let { chosen.value = it }
    }
}

internal class FakeWebPrivacy(
    initial: Set<String> = setOf(WebEngine.Default.id),
) : WebPrivacyAcknowledgements {
    val acknowledged = MutableStateFlow(initial)

    override val acknowledgedIds: Flow<Set<String>> = acknowledged

    override suspend fun acknowledge(engineId: String) {
        if (!canAcknowledgeWebTarget(engineId)) return
        acknowledged.value = acknowledged.value + engineId
    }
}

internal class FakeSwipeUpSearch(initial: Boolean = true) : SwipeUpSearch {
    val opens = MutableStateFlow(initial)

    override val opensSearch: Flow<Boolean> = opens

    override suspend fun setOpensSearch(on: Boolean) {
        opens.value = on
    }
}
