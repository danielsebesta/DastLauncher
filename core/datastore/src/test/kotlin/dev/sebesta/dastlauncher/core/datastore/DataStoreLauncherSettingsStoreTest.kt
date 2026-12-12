package dev.sebesta.dastlauncher.core.datastore

import android.app.Application
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.internal.DataStoreLauncherSettingsStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DataStoreLauncherSettingsStoreTest {
    // Each test needs its own file: one DataStore file may have only one DataStore in a process.
    private val file = File(cacheDir(), "test-launcher-settings-${UUID.randomUUID()}.preferences_pb")
    private val store = DataStoreLauncherSettingsStore(PreferenceDataStoreFactory.create { file })

    @After
    fun tearDown() {
        file.delete()
    }

    @Test
    fun `a fresh install starts with no icon packs`() = runBlocking {
        assertEquals(emptyList<String>(), store.iconPacks.first())
    }

    @Test
    fun `writing the pack order keeps it in order and drops repeats`() = runBlocking {
        store.setIconPacks(listOf("pack.two", "pack.one", "pack.two"))

        assertEquals(listOf("pack.two", "pack.one"), store.iconPacks.first())
    }

    @Test
    fun `respecting do not disturb is on by default`() = runBlocking {
        assertEquals(true, store.respectDoNotDisturb.first())
    }

    @Test
    fun `writing the do not disturb choice keeps it`() = runBlocking {
        store.setRespectDoNotDisturb(false)

        assertEquals(false, store.respectDoNotDisturb.first())

        store.setRespectDoNotDisturb(true)

        assertEquals(true, store.respectDoNotDisturb.first())
    }

    @Test
    fun `writing an empty list clears the packs`() = runBlocking {
        store.setIconPacks(listOf("pack.one"))
        store.setIconPacks(emptyList())

        assertEquals(emptyList<String>(), store.iconPacks.first())
    }

    private fun cacheDir(): File = ApplicationProvider.getApplicationContext<Application>().cacheDir
}
