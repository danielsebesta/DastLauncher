package dev.sebesta.dastlauncher.feature.home.ui

/**
 * Tags for the nodes tests and macrobenchmarks drive. The home surface enables `testTagsAsResourceId`, so UiAutomator
 * finds them by these names as resource IDs.
 */
internal object HomeTestTags {
    const val APP_LIST = "home_app_list"
    const val RAIL = "home_rail"
    const val ACTION_BUTTON = "home_action_button"
    const val DAST_CHOOSER = "home_dast_chooser"
    const val PRIVATE_SETTINGS = "home_private_settings"

    fun appRow(id: String) = "home_app_row_$id"

    fun folderRow(id: Long) = "home_folder_row_$id"
}
