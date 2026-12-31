package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics

internal fun Modifier.longPressAction(label: String, onLongPress: () -> Unit): Modifier = semantics {
    onLongClick(label) {
        onLongPress()
        true
    }
}
