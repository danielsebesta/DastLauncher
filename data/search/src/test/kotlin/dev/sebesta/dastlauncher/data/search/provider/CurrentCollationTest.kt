package dev.sebesta.dastlauncher.data.search.provider

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
internal class CurrentCollationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the order follows a per-app language switch`() {
        RuntimeEnvironment.setQualifiers("de")
        val collation = CurrentCollation(context)
        assertTrue(collation.compare("Äpfel", "Zebra") < 0)

        RuntimeEnvironment.setQualifiers("sv")
        assertTrue(collation.compare("Äpfel", "Zebra") > 0)
    }
}
