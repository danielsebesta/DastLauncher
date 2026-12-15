package dev.sebesta.dastlauncher.feature.home.ui

/**
 * Tags for the nodes tests and macrobenchmarks drive. The home surface enables `testTagsAsResourceId`, so UiAutomator
 * finds them by these names as resource IDs.
 */
internal object HomeTestTags {
    const val APP_LIST = "home_app_list"
    const val RAIL = "home_rail"
    const val ACTION_BUTTON = "home_action_button"
    const val CORNER_ACTION_BUTTON = "home_corner_action_button"
    const val PRIVATE_SETTINGS = "home_private_settings"
}
