package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The glance tap actions in a backup (glance spec section 4): each target travels as one choice, an app binding
 * adds its package and activity texts, and a file without them reads as the spec defaults.
 */
class GlanceTapBackupMappingTest {
    @Test
    fun everyNamedActionRoundTrips() {
        val named = listOf(
            GlanceTapAction.Nothing,
            GlanceTapAction.OpenClockApp,
            GlanceTapAction.OpenCalendar,
            GlanceTapAction.OpenSearch,
            GlanceTapAction.LockScreen,
        )
        named.forEach { action ->
            val settings = BackupSettings(
                choices = mapOf(SettingKey.CLOCK_TAP_ACTION to GlanceTapBackupMapping.toWire(action)),
            )

            assertEquals(action, GlanceTapBackupMapping.clockTapActionOf(settings))
        }
    }

    @Test
    fun anAppBindingRoundTripsThroughItsPayloadTexts() {
        val settings = BackupSettings(
            choices = mapOf(SettingKey.DATE_TAP_ACTION to SettingKey.OPEN_APP),
            texts = mapOf(
                SettingKey.DATE_TAP_PACKAGE to "com.example.maps",
                SettingKey.DATE_TAP_ACTIVITY to ".Main",
            ),
        )

        assertEquals(
            GlanceTapAction.OpenApp("com.example.maps", ".Main"),
            GlanceTapBackupMapping.dateTapActionOf(settings),
        )
    }

    @Test
    fun anAppBindingWithoutItsPackageReadsAsTheTargetDefault() {
        val settings = BackupSettings(
            choices = mapOf(SettingKey.CLOCK_TAP_ACTION to SettingKey.OPEN_APP),
            texts = mapOf(SettingKey.CLOCK_TAP_ACTIVITY to ".Main"),
        )

        assertEquals(GlanceTapAction.ClockDefault, GlanceTapBackupMapping.clockTapActionOf(settings))
    }

    @Test
    fun aFileWithoutTheChoicesReadsAsTheSpecDefaults() {
        val settings = BackupSettings()

        assertEquals(GlanceTapAction.ClockDefault, GlanceTapBackupMapping.clockTapActionOf(settings))
        assertEquals(GlanceTapAction.DateDefault, GlanceTapBackupMapping.dateTapActionOf(settings))
    }

    @Test
    fun anUnknownChoiceReadsAsTheTargetDefault() {
        val settings = BackupSettings(choices = mapOf(SettingKey.DATE_TAP_ACTION to "teleport"))

        assertEquals(GlanceTapAction.DateDefault, GlanceTapBackupMapping.dateTapActionOf(settings))
    }

    @Test
    fun theLiveActionsAreExportedUnderTheirKeys() {
        val exported = BackupSettingsMapping.fromLive(
            appearance = AppearanceSettings(),
            home = HomeSettings(),
            gestures = GestureBindings.Defaults,
            iconPacks = emptyList(),
            respectDoNotDisturb = true,
            launchSingleMatch = false,
            clockTapAction = GlanceTapAction.OpenApp("com.example.maps", null),
            dateTapAction = GlanceTapAction.Nothing,
        )

        assertEquals(SettingKey.OPEN_APP, exported.choices[SettingKey.CLOCK_TAP_ACTION])
        assertEquals("com.example.maps", exported.texts[SettingKey.CLOCK_TAP_PACKAGE])
        assertEquals("", exported.texts[SettingKey.CLOCK_TAP_ACTIVITY])
        assertEquals(SettingKey.NOTHING, exported.choices[SettingKey.DATE_TAP_ACTION])
        assertEquals(
            GlanceTapAction.OpenApp("com.example.maps", null),
            GlanceTapBackupMapping.clockTapActionOf(exported),
        )
        assertEquals(GlanceTapAction.Nothing, GlanceTapBackupMapping.dateTapActionOf(exported))
    }
}
