package dev.sebesta.dastlauncher.core.gestures

/** An action a configurable gesture may run. Row swipes accept only [Nothing], [OpenAppSheet] and [OpenAppInfo]. */
sealed interface GestureAction {
    data object Nothing : GestureAction

    data object OpenSearch : GestureAction

    data object OpenAppList : GestureAction

    data object OpenWidgetPage : GestureAction

    data object OpenHomeMenu : GestureAction

    data object NotificationShade : GestureAction

    data object QuickSettings : GestureAction

    data object LockScreen : GestureAction

    data object OpenSettings : GestureAction

    data object OpenAppSheet : GestureAction

    data object OpenAppInfo : GestureAction

    data class OpenApp(
        val packageName: String,
        val activityName: String,
        val profile: BoundAppProfile,
    ) : GestureAction
}
