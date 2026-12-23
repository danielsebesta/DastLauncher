package dev.sebesta.dastlauncher.data.notifications

import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class InMemoryCompanionBatteries @Inject constructor() : CompanionBatteries {
    private val known = MutableStateFlow<List<CompanionBattery>>(emptyList())

    override val levels: StateFlow<List<CompanionBattery>> = known.asStateFlow()

    fun readFrom(active: List<StatusBarNotification>) {
        known.value = active.flatMap { posted ->
            runCatching { GadgetbridgeBatteries.of(posted.packageName, posted.notification) }.getOrDefault(emptyList())
        }
    }

    fun clear() {
        known.value = emptyList()
    }
}
