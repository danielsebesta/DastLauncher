package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.feature.search.data.AppActivitySource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first

internal class HeldAppActivity(private val source: AppActivitySource) {
    private val held = MutableStateFlow<AppActivity?>(null)

    val current: StateFlow<AppActivity?> = held

    suspend fun followWhileClosed(isOpen: Flow<Boolean>) = isOpen.collectLatest { open ->
        val updates = source.activity()
        when {
            !open -> updates.collect { held.value = it }
            held.value == null -> held.value = updates.first()
        }
    }
}
