package dev.sebesta.dastlauncher.feature.home.ui

internal object HomeTestTags {
    const val APP_LIST = "home_app_list"
    const val RAIL = "home_rail"
    const val RAIL_BUBBLE = "home_rail_bubble"
    const val HOME_REST_LAYER = "home_rest_layer"
    const val ACTION_BUTTON = "home_action_button"
    const val DAST_CHOOSER = "home_dast_chooser"
    const val REORDER_ADD = "home_reorder_add"
    const val APP_PICKER = "home_app_picker"
    const val REORDER_DONE = "home_reorder_done"
    const val PRIVATE_SETTINGS = "home_private_settings"

    fun appRow(id: String) = "home_app_row_$id"

    fun reorderRemove(id: String) = "home_reorder_remove_$id"

    fun reorderHandle(id: String) = "home_reorder_handle_$id"

    fun folderRow(id: Long) = "home_folder_row_$id"
}
