package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.gestures.GestureAction

sealed interface DastButtonAction {
    data object Search : DastButtonAction

    data object Flashlight : DastButtonAction

    data object Camera : DastButtonAction

    data object NotificationSummary : DastButtonAction

    data object QuickActions : DastButtonAction

    data object LockScreen : DastButtonAction

    data object NotificationShade : DastButtonAction

    data object AddWidget : DastButtonAction

    data object OpenSettings : DastButtonAction

    data object Calculator : DastButtonAction

    data object Alarms : DastButtonAction

    data object Calendar : DastButtonAction

    data object VoiceAssistant : DastButtonAction

    data object Nothing : DastButtonAction

    data class OpenApp(val target: GestureAction.OpenApp) : DastButtonAction

    data class Shortcut(val app: GestureAction.OpenApp, val shortcutId: String) : DastButtonAction {
        override fun toString(): String = "Shortcut(package=${app.packageName}, profile=${app.profile})"
    }

    companion object {
        val Fixed: List<DastButtonAction> = listOf(
            Search,
            Flashlight,
            Camera,
            NotificationSummary,
            QuickActions,
            LockScreen,
            NotificationShade,
            AddWidget,
            OpenSettings,
            Calculator,
            Alarms,
            Calendar,
            VoiceAssistant,
        )
    }
}
