package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.resolved
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupGestureSettingsTest {
    @Test
    fun theSevenBindingsResolveToTheSpecDefaults() {
        val resolved = BackupSettings().resolved()

        assertEquals(SettingKey.OPEN_SEARCH, resolved.choices.getValue(SettingKey.GESTURE_SWIPE_UP))
        assertEquals(SettingKey.NOTIFICATION_SHADE, resolved.choices.getValue(SettingKey.GESTURE_SWIPE_DOWN))
        assertEquals(SettingKey.NOTHING, resolved.choices.getValue(SettingKey.GESTURE_DOUBLE_TAP))
        assertEquals(SettingKey.HOME_MENU, resolved.choices.getValue(SettingKey.GESTURE_LONG_PRESS))
        assertEquals(
            SettingKey.OPEN_APP_SHEET,
            resolved.choices.getValue(SettingKey.GESTURE_ROW_SWIPE_TOWARD_THUMB),
        )
        assertEquals(
            SettingKey.OPEN_APP_SHEET,
            resolved.choices.getValue(SettingKey.GESTURE_ROW_SWIPE_TOWARD_OTHER),
        )
        assertEquals(SettingKey.OPEN_SEARCH, resolved.choices.getValue(SettingKey.GESTURE_HOME_WHILE_HOME))
    }

    @Test
    fun legacyOpenAnAppReadsAsUnbound() {
        val resolved = BackupSettings(
            choices = mapOf(SettingKey.GESTURE_SWIPE_UP to SettingKey.OPEN_AN_APP),
        ).resolved()

        assertEquals(SettingKey.NOTHING, resolved.choices.getValue(SettingKey.GESTURE_SWIPE_UP))
    }

    @Test
    fun anAppBindingWithoutItsPayloadReadsAsUnbound() {
        val resolved = BackupSettings(
            choices = mapOf(SettingKey.GESTURE_DOUBLE_TAP to SettingKey.OPEN_APP),
        ).resolved()

        assertEquals(SettingKey.NOTHING, resolved.choices.getValue(SettingKey.GESTURE_DOUBLE_TAP))
    }

    @Test
    fun anAppBindingWithItsPayloadIsKept() {
        val resolved = BackupSettings(
            choices = mapOf(SettingKey.GESTURE_DOUBLE_TAP to SettingKey.OPEN_APP),
            texts = mapOf(
                "gesture_double_tap_app_package" to "com.example.maps",
                "gesture_double_tap_app_activity" to "com.example.maps.Main",
                "gesture_double_tap_app_profile" to "personal",
            ),
        ).resolved()

        assertEquals(SettingKey.OPEN_APP, resolved.choices.getValue(SettingKey.GESTURE_DOUBLE_TAP))
        assertEquals("com.example.maps", resolved.texts.getValue("gesture_double_tap_app_package"))
    }

    @Test
    fun everySealedActionNameIsAllowedOnABinding() {
        val resolved = BackupSettings(
            choices = mapOf(SettingKey.GESTURE_SWIPE_DOWN to SettingKey.LOCK_SCREEN),
        ).resolved()

        assertEquals(SettingKey.LOCK_SCREEN, resolved.choices.getValue(SettingKey.GESTURE_SWIPE_DOWN))
    }
}
