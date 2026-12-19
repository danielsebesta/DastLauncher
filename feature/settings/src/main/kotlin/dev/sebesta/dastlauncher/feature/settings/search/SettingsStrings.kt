package dev.sebesta.dastlauncher.feature.settings.search

import androidx.annotation.StringRes

internal fun interface SettingsStrings {
    fun texts(@StringRes id: Int): List<String>
}
