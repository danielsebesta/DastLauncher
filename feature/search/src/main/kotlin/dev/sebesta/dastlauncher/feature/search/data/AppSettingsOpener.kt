package dev.sebesta.dastlauncher.feature.search.data

/**
 * Opens this app's page in the system settings, which is where a permission the system no longer asks for is granted:
 * the permission card offers it once Android stops showing its own dialog (search spec section 3).
 */
internal interface AppSettingsOpener {
    fun open(): Boolean
}
