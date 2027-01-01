package dev.sebesta.dastlauncher.core.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StartActivityTest {
    private class RefusingContext(private val failures: Map<String, RuntimeException>) :
        ContextWrapper(ApplicationProvider.getApplicationContext<Context>()) {
        val started = mutableListOf<String?>()

        override fun startActivity(intent: Intent) {
            failures[intent.action]?.let { throw it }
            started += intent.action
        }
    }

    private val missing = mapOf(Settings.ACTION_NFC_SETTINGS to ActivityNotFoundException())
    private val forbidden = mapOf(Settings.ACTION_NFC_SETTINGS to SecurityException())
    private val nfc = Intent(Settings.ACTION_NFC_SETTINGS)

    @Test
    fun `a started activity reports success`() {
        val context = RefusingContext(emptyMap())

        assertTrue(context.tryStartActivity(nfc))
        assertEquals(listOf<String?>(Settings.ACTION_NFC_SETTINGS), context.started)
    }

    @Test
    fun `a missing or forbidden activity reports failure instead of crashing`() {
        assertFalse(RefusingContext(missing).tryStartActivity(nfc))
        assertFalse(RefusingContext(forbidden).tryStartActivity(nfc))
    }

    @Test
    fun `a page that cannot open falls back to the system settings`() {
        for (failures in listOf(missing, forbidden)) {
            val context = RefusingContext(failures)

            context.startActivityOrSettings(nfc)

            assertEquals(listOf<String?>(Settings.ACTION_SETTINGS), context.started)
        }
    }
}
