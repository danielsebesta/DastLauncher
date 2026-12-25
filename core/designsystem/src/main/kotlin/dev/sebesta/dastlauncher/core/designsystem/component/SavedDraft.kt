package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Stable
class SavedDraft<T : Any> internal constructor(stored: T) {
    private var stored by mutableStateOf(stored)
    private val onTheirWay = mutableStateListOf<T>()

    private var previewed by mutableStateOf<T?>(null)

    val shown: T get() = previewed ?: onTheirWay.lastOrNull() ?: stored

    fun preview(value: T) {
        previewed = value
    }

    fun sent(value: T) {
        previewed = null
        onTheirWay += value
    }

    internal fun arrived(value: T) {
        if (value == stored) return
        stored = value
        val position = onTheirWay.indexOf(value)
        if (position < 0) onTheirWay.clear() else onTheirWay.removeRange(0, position + 1)
    }
}

@Composable
fun <T : Any> rememberSavedDraft(stored: T): SavedDraft<T> {
    val draft = remember { SavedDraft(stored) }
    LaunchedEffect(draft, stored) { draft.arrived(stored) }
    return draft
}
