package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
import org.junit.Assert.assertEquals
import org.junit.Test

/** The unknown-app icon choice in a backup: exported under `unknown_app_icon_fallback`, imported back from it. */
class UnknownAppIconBackupMappingTest {
    private fun exported(fallback: UnknownAppIconFallback) = BackupSettingsMapping.fromLive(
        appearance = AppearanceSettings(unknownAppIconFallback = fallback),
        home = HomeSettings(),
        gestures = GestureBindings.Defaults,
        iconPacks = emptyList(),
        respectDoNotDisturb = true,
        launchSingleMatch = false,
    )

    @Test
    fun everyLiveChoiceRoundTripsThroughTheBackupSettings() {
        UnknownAppIconFallback.entries.forEach { fallback ->
            val settings = exported(fallback)

            assertEquals(fallback.storageKey, settings.choices[SettingKey.UNKNOWN_APP_ICON_FALLBACK])
            assertEquals(fallback, BackupSettingsMapping.unknownAppIconFallbackOf(settings))
        }
    }

    @Test
    fun aBackupWithoutTheChoiceReadsAsTheAppsOwnIcon() {
        assertEquals(UnknownAppIconFallback.AppIcon, BackupSettingsMapping.unknownAppIconFallbackOf(BackupSettings()))
    }

    @Test
    fun anUnrecognisedChoiceReadsAsTheAppsOwnIcon() {
        val settings = BackupSettings(choices = mapOf(SettingKey.UNKNOWN_APP_ICON_FALLBACK to "sparkles"))

        assertEquals(UnknownAppIconFallback.AppIcon, BackupSettingsMapping.unknownAppIconFallbackOf(settings))
    }

    @Test
    fun theWireValuesMatchTheStorageKeysOfTheEnum() {
        assertEquals(SettingKey.UNKNOWN_APP_ICON_OWN, UnknownAppIconFallback.AppIcon.storageKey)
        assertEquals(SettingKey.UNKNOWN_APP_ICON_MONOGRAM, UnknownAppIconFallback.Monogram.storageKey)
        assertEquals(SettingKey.UNKNOWN_APP_ICON_RING, UnknownAppIconFallback.Ring.storageKey)
    }
}
