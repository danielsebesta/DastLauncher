package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.data.search.preferences.SearchOptionPreferences
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSearchOptionPreferences : SearchOptionPreferences {
    override val contacts = MutableStateFlow(true)
    override val calculator = MutableStateFlow(true)
    override val emptyFieldSuggestions = MutableStateFlow(true)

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
