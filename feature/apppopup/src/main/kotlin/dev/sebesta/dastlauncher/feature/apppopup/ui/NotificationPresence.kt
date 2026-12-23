package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification

internal class NotificationPresence {
    class Entry(val notification: RowNotification, val visibility: MutableTransitionState<Boolean>)

    var departures by mutableIntStateOf(0)
        private set

    private var entries: List<Entry> = emptyList()
    private var started = false

    fun update(current: List<RowNotification>): List<Entry> {
        val known = entries.associateBy { it.notification.key }
        val next = current.mapTo(mutableListOf()) { notification ->
            val visibility = known[notification.key]?.visibility ?: MutableTransitionState(initialState = !started)
            Entry(notification, visibility.apply { targetState = true })
        }
        entries.forEachIndexed { index, entry ->
            if (next.any { it.notification.key == entry.notification.key }) return@forEachIndexed
            entry.visibility.targetState = false
            val before = entries.take(index).map { it.notification.key }.toSet()
            next.add(next.indexOfLast { it.notification.key in before } + 1, entry)
        }
        entries = next
        started = true
        return next
    }

    fun forget(key: String) {
        entries = entries.filterNot { it.notification.key == key && !it.visibility.targetState }
        departures++
    }
}
