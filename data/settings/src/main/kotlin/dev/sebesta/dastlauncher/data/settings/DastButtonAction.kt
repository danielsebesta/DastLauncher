package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.gestures.GestureAction

/**
 * What the Dast Button in home's bottom corner runs on a tap or a swipe up. Every choice is an action home already
 * carries out somewhere else, or a plain system intent; nothing here needs the network. [Nothing] is only offered
 * for the swipe up: a button whose tap does nothing is turned off instead.
 */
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

    /** The default calculator, found by its app category. */
    data object Calculator : DastButtonAction

    /** The default clock app's alarm list. */
    data object Alarms : DastButtonAction

    /** The default calendar, found by its app category. */
    data object Calendar : DastButtonAction

    /** The voice assistant the system answers a voice command with. */
    data object VoiceAssistant : DastButtonAction

    data object Nothing : DastButtonAction

    /** One installed app, stored the way an "Open an app" gesture is: package, activity, profile kind. */
    data class OpenApp(val target: GestureAction.OpenApp) : DastButtonAction

    /**
     * One shortcut an installed app publishes, such as a browser's "New tab": the app as [OpenApp] stores it, plus
     * the app's own [shortcutId]. When the shortcut is gone the app itself opens.
     */
    data class Shortcut(val app: GestureAction.OpenApp, val shortcutId: String) : DastButtonAction {
        /** A shortcut id is the app's own string; only the app's identity is printed. */
        override fun toString(): String = "Shortcut(package=${app.packageName}, profile=${app.profile})"
    }

    companion object {
        /** The fixed choices in the order the pickers list them; [OpenApp] sits after them and [Nothing] last. */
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
