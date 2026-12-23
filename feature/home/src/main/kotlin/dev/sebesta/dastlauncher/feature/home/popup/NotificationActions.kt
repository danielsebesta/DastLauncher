package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification

internal fun List<RowNotification>.opensApp(event: AppPopupEvent.NotificationAction): Boolean =
    firstOrNull { it.key == event.key }?.actions?.firstOrNull { it.id == event.actionId }?.opensApp == true
