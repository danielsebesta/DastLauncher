package dev.sebesta.dastlauncher.feature.settings

import android.provider.Settings
import dev.sebesta.dastlauncher.feature.settings.ui.languageSettingsIntent
import dev.sebesta.dastlauncher.feature.settings.ui.languageSettingsSupported
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LanguageSettingsTest {
    @Test
    fun intentTargetsThisAppLanguageSettings() {
        val intent = languageSettingsIntent("dev.sebesta.dastlauncher.debug")

        assertEquals(Settings.ACTION_APP_LOCALE_SETTINGS, intent.action)
        assertEquals("package:dev.sebesta.dastlauncher.debug", intent.data.toString())
    }

    @Test
    fun languagePageRequiresAndroid13() {
        assertFalse(languageSettingsSupported(32))
        assertTrue(languageSettingsSupported(33))
    }
}
