package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics

@Composable
internal fun ClockReplacementBox(onLongPress: () -> Unit, content: @Composable () -> Unit) {
    val menuLabel = stringResource(R.string.glance_action_open_menu)
    Box(
        Modifier.semantics(mergeDescendants = true) {
            customActions = menuActions(menuLabel, onLongPress)
        },
    ) {
        content()
    }
}
