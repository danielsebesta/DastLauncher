package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class QuietNotificationsClearing(private val notifications: RowNotificationsSource) {
    private val state = MutableStateFlow<PendingQuietClear?>(null)
    private var lastId = 0L

    val pending: StateFlow<PendingQuietClear?> = state.asStateFlow()

    fun onEvent(event: NotificationSummaryEvent.QuietClear, shown: List<NotificationSummaryGroup>) {
        when (event) {
            NotificationSummaryEvent.QuietClear.Requested -> request(shown)
            is NotificationSummaryEvent.QuietClear.Undone -> if (event.id == state.value?.id) state.value = null
            is NotificationSummaryEvent.QuietClear.Expired -> if (event.id == state.value?.id) commit()
        }
    }

    fun commit() {
        val clear = state.value ?: return
        notifications.clearCollected(clear.keys)
        state.value = null
    }

    private fun request(shown: List<NotificationSummaryGroup>) {
        val keys = shown.flatMap { it.notifications }.filter { it.collected }.mapTo(mutableSetOf()) { it.key }
        if (keys.isEmpty()) return
        commit()
        state.value = PendingQuietClear(id = ++lastId, keys = keys)
    }
}
