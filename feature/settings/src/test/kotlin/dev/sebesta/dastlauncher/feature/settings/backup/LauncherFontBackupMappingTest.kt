package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The font family in a backup (parity C7): the stable name of the family travels under the one `font` key, and a
 * name this version does not know reads back as the bundled default.
 */
class LauncherFontBackupMappingTest {
    @Test
    fun everyFamilyExportsItsStableName() {
        LauncherFont.entries.forEach { font ->
            assertEquals(font.key, backupWith(AppearanceSettings(font = font)).texts[SettingKey.FONT])
        }
    }

    @Test
    fun everyFamilyReadsBackFromItsStableName() {
        LauncherFont.entries.forEach { font ->
            assertEquals(
                font,
                BackupSettingsMapping.fontOf(BackupSettings(texts = mapOf(SettingKey.FONT to font.key))),
            )
        }
    }

    @Test
    fun aNameThisVersionDoesNotKnowReadsAsTheBundledDefault() {
        val unknown = BackupSettings(texts = mapOf(SettingKey.FONT to "family_from_a_later_version"))

        assertEquals(LauncherFont.Allo, BackupSettingsMapping.fontOf(unknown))
        assertEquals(LauncherFont.Allo, BackupSettingsMapping.fontOf(BackupSettings()))
    }

    private fun backupWith(appearance: AppearanceSettings): BackupSettings = BackupSettingsMapping.fromLive(
        appearance = appearance,
        home = HomeSettings(),
        gestures = GestureBindings.Defaults,
        iconPacks = emptyList(),
        respectDoNotDisturb = true,
        launchSingleMatch = false,
    )
}
