package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.data.library.AppKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeSuggestionDismissalSource : SuggestionDismissalSource {
    private val stored = MutableStateFlow<Set<AppKey>>(emptySet())

    override val dismissed: StateFlow<Set<AppKey>> = stored

    override suspend fun dismiss(key: AppKey) {
        stored.value += key
    }

    override suspend fun restore(key: AppKey) {
        stored.value -= key
    }
}
