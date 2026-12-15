package dev.sebesta.dastlauncher.feature.search.data

/**
 * Opens a device settings screen from a search row; false when this device no longer answers that page, so search
 * stays open and says so instead of closing on nothing.
 */
internal interface SystemSettingsOpener {
    fun open(id: String): Boolean
}
