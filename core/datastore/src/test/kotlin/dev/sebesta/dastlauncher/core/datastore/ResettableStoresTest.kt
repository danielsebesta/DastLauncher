package dev.sebesta.dastlauncher.core.datastore

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ResettableStoresTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun aDatabaseFileIsDeleted() = runTest {
        val file = context.getDatabasePath("library.db").apply {
            parentFile?.mkdirs()
            writeText("rows")
        }

        ResettableStores.database("library.db", context).reset()

        assertFalse(file.exists())
    }

    @Test
    fun aPreferencesFileIsClearedEvenWhenLoaded() = runTest {
        val loaded = context.getSharedPreferences("onboarding", Context.MODE_PRIVATE)
        loaded.edit().putBoolean("finished", true).commit()

        ResettableStores.sharedPreferences("onboarding", context).reset()

        assertFalse(loaded.getBoolean("finished", false))
        assertFalse(context.getSharedPreferences("onboarding", Context.MODE_PRIVATE).contains("finished"))
    }

    @Test
    fun theNameIsTheOneGiven() {
        assertEquals("onboarding", ResettableStores.sharedPreferences("onboarding", context).name)
    }
}
