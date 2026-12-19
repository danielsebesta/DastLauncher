package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction

@Composable
internal fun tapActionLabel(action: GlanceTapAction): String? = when (action) {
    GlanceTapAction.Nothing -> null
    GlanceTapAction.OpenClockApp -> stringResource(R.string.glance_action_open_clock)
    GlanceTapAction.OpenCalendar -> stringResource(R.string.glance_action_open_calendar)
    GlanceTapAction.OpenSearch -> stringResource(R.string.glance_action_open_search)
    GlanceTapAction.LockScreen -> stringResource(R.string.glance_action_lock_screen)
    is GlanceTapAction.OpenApp -> stringResource(R.string.glance_action_open_app)
}

internal fun menuActions(menuLabel: String, onLongClick: () -> Unit) = listOf(
    CustomAccessibilityAction(menuLabel) {
        onLongClick()
        true
    },
)
