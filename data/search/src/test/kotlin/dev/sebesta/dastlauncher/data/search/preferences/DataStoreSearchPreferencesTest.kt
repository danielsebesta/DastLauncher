package dev.sebesta.dastlauncher.data.search.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** The search settings that survive a restart (spec section 4): auto-launch. */
class DataStoreSearchPreferencesTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private fun preferences(): DataStoreSearchPreferences {
        val file = File(folder.root, "search_settings.preferences_pb")
        return DataStoreSearchPreferences(PreferenceDataStoreFactory.create(produceFile = { file }), scope)
    }

    @Test
    fun `auto-launch is off by default`() = runTest {
        assertFalse(preferences().autoLaunch.first())
    }

    @Test
    fun `auto-launch is kept once it is turned on`() = runTest {
        val preferences = preferences()

        preferences.setAutoLaunch(true)

        assertTrue(preferences.autoLaunch.first { it })
    }
}
