package dev.sebesta.dastlauncher.data.search.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.search.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
internal class LocaleKeyedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the value is built once per language and rebuilt when it changes`() {
        RuntimeEnvironment.setQualifiers("de")
        val keyed = LocaleKeyed(context) { it.getString(R.string.search_setting_date_time) }

        val german = keyed.get()

        assertSame(german, keyed.get())
        RuntimeEnvironment.setQualifiers("pl")
        val polish = keyed.get()
        assertNotSame(german, polish)
        assertEquals("Datum und Uhrzeit", german)
        assertEquals("Data i godzina", polish)
    }
}
