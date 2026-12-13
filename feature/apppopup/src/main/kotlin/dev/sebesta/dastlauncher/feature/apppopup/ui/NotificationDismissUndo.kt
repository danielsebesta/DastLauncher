package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Pending swipe or tap dismissals. [commit] hides the card and reports it; [undo] before that restores it.
 * [hidden] stays set after commit so the card does not flash back before the host drops it from the list.
 */
internal class NotificationDismissUndo(
    private val onCommit: (String) -> Unit,
) {
    var pending by mutableStateOf(emptySet<String>())
        private set

    var hidden by mutableStateOf(emptySet<String>())
        private set

    fun arm(key: String) {
        pending = pending + key
    }

    fun undo(key: String) {
        pending = pending - key
    }

    fun commit(key: String) {
        if (key !in pending) return
        pending = pending - key
        hidden = hidden + key
        onCommit(key)
    }

    fun retain(live: Set<String>) {
        pending = pending.intersect(live)
        hidden = hidden.intersect(live)
    }
}
