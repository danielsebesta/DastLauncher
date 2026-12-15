package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.resolved
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** The Dast Button's three values (parity L7, X5) and the corner quick-action switch it replaced. */
class BackupDastButtonTest {
    @Test
    fun anOlderFileResolvesToTheDefaults() {
        val settings = BackupSettings().resolved()

        assertEquals(true, settings.flags.getValue(SettingKey.DAST_BUTTON_ENABLED))
        assertEquals(SettingKey.DAST_ACTION_SEARCH, settings.choices.getValue(SettingKey.DAST_BUTTON_TAP))
        assertEquals(SettingKey.DAST_ACTION_CAMERA, settings.choices.getValue(SettingKey.DAST_BUTTON_SWIPE_UP))
        assertEquals(false, settings.flags.getValue(SettingKey.DAST_BUTTON_USE_LOGO))
    }

    @Test
    fun theCornerQuickActionsSwitchOnBecomesTheQuickActionsTap() {
        val settings = BackupSettings(flags = mapOf(SettingKey.CORNER_ACTION_ENABLED to true)).resolved()

        assertEquals(SettingKey.DAST_ACTION_QUICK_ACTIONS, settings.choices.getValue(SettingKey.DAST_BUTTON_TAP))
        assertFalse(SettingKey.CORNER_ACTION_ENABLED in settings.flags)
    }

    @Test
    fun aStoredTapWinsOverTheLegacySwitch() {
        val settings = BackupSettings(
            flags = mapOf(SettingKey.CORNER_ACTION_ENABLED to true),
            choices = mapOf(SettingKey.DAST_BUTTON_TAP to SettingKey.DAST_ACTION_FLASHLIGHT),
        ).resolved()

        assertEquals(SettingKey.DAST_ACTION_FLASHLIGHT, settings.choices.getValue(SettingKey.DAST_BUTTON_TAP))
    }

    @Test
    fun anUnknownActionFromANewerVersionFallsBackToTheDefault() {
        val settings = BackupSettings(
            choices = mapOf(
                SettingKey.DAST_BUTTON_TAP to "teleport",
                SettingKey.DAST_BUTTON_SWIPE_UP to "teleport",
            ),
        ).resolved()

        assertEquals(SettingKey.DAST_ACTION_SEARCH, settings.choices.getValue(SettingKey.DAST_BUTTON_TAP))
        assertEquals(SettingKey.DAST_ACTION_CAMERA, settings.choices.getValue(SettingKey.DAST_BUTTON_SWIPE_UP))
    }

    @Test
    fun theTapNeverResolvesToNothing() {
        val settings = BackupSettings(
            choices = mapOf(SettingKey.DAST_BUTTON_TAP to SettingKey.DAST_ACTION_NOTHING),
        ).resolved()

        assertEquals(SettingKey.DAST_ACTION_SEARCH, settings.choices.getValue(SettingKey.DAST_BUTTON_TAP))
    }

    @Test
    fun anAppActionWithoutItsPayloadFallsBack() {
        val settings = BackupSettings(
            choices = mapOf(
                SettingKey.DAST_BUTTON_TAP to SettingKey.DAST_ACTION_OPEN_APP,
                SettingKey.DAST_BUTTON_SWIPE_UP to SettingKey.DAST_ACTION_OPEN_APP,
            ),
        ).resolved()

        assertEquals(SettingKey.DAST_ACTION_SEARCH, settings.choices.getValue(SettingKey.DAST_BUTTON_TAP))
        assertEquals(SettingKey.DAST_ACTION_NOTHING, settings.choices.getValue(SettingKey.DAST_BUTTON_SWIPE_UP))
    }

    @Test
    fun aShortcutKeepsItsPayloadAndFallsBackWithoutItsId() {
        val app = mapOf(
            "dast_button_swipe_up_app_package" to "com.example.browser",
            "dast_button_swipe_up_app_activity" to "com.example.browser.Main",
            "dast_button_swipe_up_app_profile" to "personal",
        )
        val choices = mapOf(SettingKey.DAST_BUTTON_SWIPE_UP to SettingKey.DAST_ACTION_SHORTCUT)

        val complete = BackupSettings(
            choices = choices,
            texts = app + ("dast_button_swipe_up_shortcut_id" to "new_tab"),
        ).resolved()
        val withoutId = BackupSettings(choices = choices, texts = app).resolved()

        assertEquals(SettingKey.DAST_ACTION_SHORTCUT, complete.choices.getValue(SettingKey.DAST_BUTTON_SWIPE_UP))
        assertEquals("new_tab", complete.texts.getValue("dast_button_swipe_up_shortcut_id"))
        assertEquals(SettingKey.DAST_ACTION_NOTHING, withoutId.choices.getValue(SettingKey.DAST_BUTTON_SWIPE_UP))
    }

    @Test
    fun theButtonAndItsAppPayloadTravelThroughTheFile() {
        val settings = BackupSettings(
            flags = mapOf(SettingKey.DAST_BUTTON_ENABLED to false, SettingKey.DAST_BUTTON_USE_LOGO to true),
            choices = mapOf(
                SettingKey.DAST_BUTTON_TAP to SettingKey.DAST_ACTION_OPEN_APP,
                SettingKey.DAST_BUTTON_SWIPE_UP to SettingKey.DAST_ACTION_NOTHING,
            ),
            texts = mapOf(
                "dast_button_tap_app_package" to "com.example.notes",
                "dast_button_tap_app_activity" to "com.example.notes.Main",
                "dast_button_tap_app_profile" to "work",
            ),
        )
        val exported = BackupCodec.export(
            ExportRequest(
                appVersion = "1.0.0",
                writtenOn = LocalDate.of(YEAR, MONTH, DAY),
                includeUsageHistory = false,
                settings = settings,
                webSearch = WebSearchChoice(WebSearchId.DUCKDUCKGO, emptyList()),
                stored = StoredLauncherData(),
            ),
        )

        val parsed = BackupCodec.parse(BackupCodec.serialise(exported).encodeToByteArray()) as BackupReady
        val read = parsed.document.settings

        assertEquals(false, read.flags.getValue(SettingKey.DAST_BUTTON_ENABLED))
        assertEquals(true, read.flags.getValue(SettingKey.DAST_BUTTON_USE_LOGO))
        assertEquals(SettingKey.DAST_ACTION_OPEN_APP, read.choices.getValue(SettingKey.DAST_BUTTON_TAP))
        assertEquals(SettingKey.DAST_ACTION_NOTHING, read.choices.getValue(SettingKey.DAST_BUTTON_SWIPE_UP))
        assertEquals("com.example.notes", read.texts.getValue("dast_button_tap_app_package"))
        assertEquals("work", read.texts.getValue("dast_button_tap_app_profile"))
        assertTrue(BackupCodec.serialise(exported).contains(""""dast_button_tap": "open_app""""))
    }
}

private const val YEAR = 2026
private const val MONTH = 12
private const val DAY = 15
