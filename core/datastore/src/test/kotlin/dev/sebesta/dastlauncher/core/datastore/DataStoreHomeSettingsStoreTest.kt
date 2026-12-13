package dev.sebesta.dastlauncher.core.datastore

import android.app.Application
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.internal.DataStoreHomeSettingsStore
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
class DataStoreHomeSettingsStoreTest {
    private val file = File(cacheDir(), "test-home-settings-${UUID.randomUUID()}.preferences_pb")
    private val store = DataStoreHomeSettingsStore(PreferenceDataStoreFactory.create { file })

    @After
    fun tearDown() {
        file.delete()
    }

    @Test
    fun `a fresh install hides the alphabet and searches on tap and opens the camera on swipe up`() = runBlocking {
        assertEquals(HomeSettings(), store.settings.first())
        assertEquals(false, store.settings.first().showAlphabetOnHome)
        assertEquals(ActionButtonAction.Search, store.settings.first().actionButtonTap)
        assertEquals(ActionButtonAction.Camera, store.settings.first().actionButtonSwipeUp)
    }

    @Test
    fun `written values are read back`() = runBlocking {
        store.setShowAlphabetOnHome(true)
        store.setHomeDimPercent(40)
        store.setActionButtonActions(tap = ActionButtonAction.Camera, swipeUp = ActionButtonAction.Search)

        assertEquals(
            HomeSettings(true, 40, ActionButtonAction.Camera, ActionButtonAction.Search),
            store.settings.first(),
        )
    }

    @Test
    fun `the dim is clamped to its range`() = runBlocking {
        store.setHomeDimPercent(75)
        assertEquals(75, store.settings.first().homeDimPercent)

        store.setHomeDimPercent(95)
        assertEquals(HomeSettings.MAX_DIM_PERCENT, store.settings.first().homeDimPercent)

        store.setHomeDimPercent(-5)
        assertEquals(0, store.settings.first().homeDimPercent)
    }

    private fun cacheDir(): File = ApplicationProvider.getApplicationContext<Application>().cacheDir
}
