package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.HomeEvent

internal fun DastButtonAction.toHomeEvent(): HomeEvent? = when (this) {
    DastButtonAction.Search -> HomeEvent.OpenSearchRequested

    DastButtonAction.Flashlight -> HomeEvent.FlashlightRequested

    DastButtonAction.Camera -> HomeEvent.CameraRequested

    DastButtonAction.NotificationSummary -> HomeEvent.NotificationSummaryRequested

    DastButtonAction.QuickActions -> HomeEvent.CornerActionsRequested

    DastButtonAction.LockScreen -> HomeEvent.LockScreenRequested

    DastButtonAction.NotificationShade -> HomeEvent.NotificationShadeRequested

    DastButtonAction.AddWidget -> HomeEvent.AddWidgetRequested

    DastButtonAction.OpenSettings -> HomeEvent.OpenSettingsRequested

    DastButtonAction.Calculator,
    DastButtonAction.Alarms,
    DastButtonAction.Calendar,
    DastButtonAction.VoiceAssistant,
    -> HomeEvent.SystemAppRequested(this)

    DastButtonAction.Nothing -> null

    is DastButtonAction.OpenApp -> HomeEvent.BoundAppRequested(target)

    is DastButtonAction.Shortcut -> HomeEvent.DastShortcutRequested(this)
}
