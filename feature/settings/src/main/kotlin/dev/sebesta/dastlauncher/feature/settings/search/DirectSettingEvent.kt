package dev.sebesta.dastlauncher.feature.settings.search

import dev.sebesta.dastlauncher.feature.settings.SettingsEvent

internal fun SearchableSetting.directEvent(): SettingsEvent? = when (this) {
    SearchableSetting.SetupGuide -> SettingsEvent.GuideRequested
    SearchableSetting.Changelog -> SettingsEvent.WhatsNewRequested
    SearchableSetting.Restart -> SettingsEvent.RestartRequested
    else -> null
}
