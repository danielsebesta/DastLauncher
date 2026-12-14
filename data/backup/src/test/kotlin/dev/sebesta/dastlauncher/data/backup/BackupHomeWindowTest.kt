package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.resolved
import org.junit.Assert.assertEquals
import org.junit.Test

/** The hide-status-bar flag and the rotation choice: absent in older files, so they must resolve to defaults. */
class BackupHomeWindowTest {
    @Test
    fun missingValuesResolveToTheDefaults() {
        val settings = BackupSettings().resolved()

        assertEquals(false, settings.flags.getValue(SettingKey.HIDE_STATUS_BAR))
        assertEquals(SettingKey.ROTATION_FOLLOW_SYSTEM, settings.choices.getValue(SettingKey.HOME_ROTATION))
    }

    @Test
    fun anUnknownRotationResolvesToFollowSystem() {
        val settings = BackupSettings(
            choices = mapOf(SettingKey.HOME_ROTATION to "sideways"),
        ).resolved()

        assertEquals(SettingKey.ROTATION_FOLLOW_SYSTEM, settings.choices.getValue(SettingKey.HOME_ROTATION))
    }

    @Test
    fun theStoredChoicesAreKept() {
        val settings = BackupSettings(
            flags = mapOf(SettingKey.HIDE_STATUS_BAR to true),
            choices = mapOf(SettingKey.HOME_ROTATION to SettingKey.ROTATION_PORTRAIT_ONLY),
        ).resolved()

        assertEquals(true, settings.flags.getValue(SettingKey.HIDE_STATUS_BAR))
        assertEquals(SettingKey.ROTATION_PORTRAIT_ONLY, settings.choices.getValue(SettingKey.HOME_ROTATION))
    }
}
