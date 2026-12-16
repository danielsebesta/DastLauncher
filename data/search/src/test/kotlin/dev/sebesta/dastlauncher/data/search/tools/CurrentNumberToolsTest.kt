package dev.sebesta.dastlauncher.data.search.tools

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** The calculator and the converter follow a per-app language switch instead of keeping the startup locale. */
@RunWith(RobolectricTestRunner::class)
internal class CurrentNumberToolsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `results take the separators of the language the app is in now`() {
        RuntimeEnvironment.setQualifiers("de")
        val tools = context.currentNumberTools()

        val german = tools()
        assertSame(german, tools())
        assertEquals(CalculatorResult.Value("1,5 + 1", "2,5"), german.calculator.evaluate("1,5 + 1"))
        assertEquals("1,60934 km", german.converter.convert("1 mi to km")!!.lines.single().text)

        RuntimeEnvironment.setQualifiers("en-rUS")
        val english = tools()
        assertEquals(CalculatorResult.Value("1.5 + 1", "2.5"), english.calculator.evaluate("1.5 + 1"))
        assertEquals("1.60934 km", english.converter.convert("1 mi to km")!!.lines.single().text)
    }
}
