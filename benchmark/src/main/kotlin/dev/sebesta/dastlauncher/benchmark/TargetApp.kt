package dev.sebesta.dastlauncher.benchmark

internal object TargetApp {
    const val PACKAGE = "dev.sebesta.dastlauncher"

    const val APP_LIST = "home_app_list"
    const val RAIL = "home_rail"
    const val ACTION_BUTTON = "home_action_button"
    const val APP_ROW_PREFIX = "home_app_row"

    const val SHEET_ACTIONS = "Change icon"
    const val NEXT_TRACK = "Next track"
    const val SEARCH_TEXT = "c"
    const val TYPED_SEARCH_TEXT = "cal"
    const val CALCULATION_TEXT = "12*7"

    const val NOTIFICATION_LISTENER =
        "$PACKAGE/dev.sebesta.dastlauncher.data.notifications.DastNotificationListenerService"

    const val APPEARANCE = "Theme & wallpaper"
    const val HOME = "Home screen"

    const val ITERATIONS = 10

    const val WAIT_TIMEOUT_MILLIS = 15_000L
}
