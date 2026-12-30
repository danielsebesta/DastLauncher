package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.entries
import dev.sebesta.dastlauncher.feature.home.gesture.findBoundApp
import dev.sebesta.dastlauncher.feature.home.gesture.toHomeEvent

internal class BoundHomeAction(val label: String, val icon: ImageVector, val event: HomeEvent)

@Composable
internal fun boundHomeActions(state: HomeUiState.Ready): List<BoundHomeAction> {
    val events = remember(state.gestures) { state.gestures.actions().mapNotNull { it.toHomeEvent() }.distinct() }
    return events.mapNotNull { event ->
        when (event) {
            HomeEvent.NotificationShadeRequested ->
                BoundHomeAction(stringResource(R.string.home_action_notifications), Icons.Outlined.Notifications, event)

            HomeEvent.QuickSettingsRequested ->
                BoundHomeAction(stringResource(R.string.home_action_quick_settings), Icons.Outlined.Tune, event)

            HomeEvent.LockScreenRequested ->
                BoundHomeAction(stringResource(R.string.home_action_lock_screen), Icons.Outlined.Lock, event)

            is HomeEvent.BoundAppRequested ->
                BoundHomeAction(boundAppLabel(state, event.action), Icons.Outlined.Apps, event)

            else -> null
        }
    }
}

@Composable
private fun boundAppLabel(state: HomeUiState.Ready, action: GestureAction.OpenApp): String {
    val name = remember(state.sections, state.favouriteItems, action) {
        findBoundApp(state.favourites, action)?.label
            ?: state.sections.firstNotNullOfOrNull { findBoundApp(it.entries, action)?.label }
            ?: action.packageName
    }
    val label = stringResource(R.string.home_dast_open_app, name)
    return if (action.profile == BoundAppProfile.Work) {
        stringResource(R.string.home_folder_preview_title, label, stringResource(R.string.home_profile_work))
    } else {
        label
    }
}
