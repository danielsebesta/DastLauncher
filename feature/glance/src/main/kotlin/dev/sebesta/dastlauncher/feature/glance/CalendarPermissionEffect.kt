package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Composable

@Composable
fun CalendarPermissionEffect(toAsk: Boolean, onEvent: (GlanceEvent) -> Unit) {
    AskedPermissionEffect(CalendarAccess.PERMISSION, toAsk) { granted, _, _ ->
        onEvent(GlanceEvent.CalendarPermissionAnswered(granted))
    }
}
