package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue

@Stable
class SavedDraft<T : Any> internal constructor(stored: T, private val onSend: (T) -> Unit) {
    private var stored by mutableStateOf(stored)
    private val onTheirWay = mutableStateListOf<T>()
    private var unfinished by mutableStateOf<((T) -> T)?>(null)
    private val settled: T get() = onTheirWay.lastOrNull() ?: stored

    var touched by mutableStateOf(false)
        private set

    val shown: T get() = unfinished?.invoke(settled) ?: settled

    fun preview(edit: (T) -> T) {
        touched = true
        unfinished = edit
    }

    fun finish(edit: (T) -> T) {
        unfinished = null
        change(edit)
    }

    fun change(edit: (T) -> T) {
        touched = true
        val changed = edit(settled)
        onTheirWay += changed
        onSend(changed)
    }

    internal fun arrived(value: T) {
        if (value == stored) return
        stored = value
        val position = onTheirWay.indexOf(value)
        if (position < 0) onTheirWay.clear() else onTheirWay.removeRange(0, position + 1)
    }
}

@Composable
fun <T : Any> rememberSavedDraft(stored: T, onSend: (T) -> Unit): SavedDraft<T> {
    val send by rememberUpdatedState(onSend)
    val draft = remember { SavedDraft(stored) { send(it) } }
    LaunchedEffect(draft, stored) { draft.arrived(stored) }
    return draft
}
