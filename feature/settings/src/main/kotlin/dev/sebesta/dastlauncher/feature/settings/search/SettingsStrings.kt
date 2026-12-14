package dev.sebesta.dastlauncher.feature.settings.search

import androidx.annotation.StringRes

/** The texts a setting is found by: each string in the UI language and in English (settings spec rule 31). */
internal fun interface SettingsStrings {
    fun texts(@StringRes id: Int): List<String>
}
