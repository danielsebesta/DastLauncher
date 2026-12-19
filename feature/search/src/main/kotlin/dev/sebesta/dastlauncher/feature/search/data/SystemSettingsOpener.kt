package dev.sebesta.dastlauncher.feature.search.data

internal interface SystemSettingsOpener {
    fun open(id: String): Boolean
}
