package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics

internal fun Modifier.describedAs(name: String, actions: List<CustomAccessibilityAction>): Modifier = semantics {
    contentDescription = name
    customActions = actions
}
