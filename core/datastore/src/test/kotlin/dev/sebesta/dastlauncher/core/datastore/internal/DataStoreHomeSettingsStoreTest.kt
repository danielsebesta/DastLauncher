package dev.sebesta.dastlauncher.core.datastore.internal

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import dev.sebesta.dastlauncher.core.datastore.HomeSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DataStoreHomeSettingsStoreTest {
    private class FakeStore : DataStore<Preferences> {
        private val state = MutableStateFlow<Preferences>(emptyPreferences())
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
            val next = transform(state.value)
            state.value = next
            return next
        }
    }

    @Test
    fun `an empty store reads as the home defaults`() = runTest {
        val store = DataStoreHomeSettingsStore(FakeStore())

        assertEquals(HomeSettings(), store.settings.first())
        assertEquals(25, HomeSettings.DEFAULT_DIM_PERCENT)
        assertEquals(80, HomeSettings.MAX_DIM_PERCENT)
    }

    @Test
    fun `every home setting round trips`() = runTest {
        val store = DataStoreHomeSettingsStore(FakeStore())

        store.setShowAlphabetOnHome(false)
        store.setHomeDimPercent(40)

        assertEquals(
            HomeSettings(
                showAlphabetOnHome = false,
                homeDimPercent = 40,
            ),
            store.settings.first(),
        )
    }

    @Test
    fun `the dim is clamped to the ceiling and floor on write`() = runTest {
        val store = DataStoreHomeSettingsStore(FakeStore())

        store.setHomeDimPercent(101)
        assertEquals(HomeSettings.MAX_DIM_PERCENT, store.settings.first().homeDimPercent)

        store.setHomeDimPercent(-5)
        assertEquals(0, store.settings.first().homeDimPercent)
    }

    @Test
    fun `a planted out of range dim is clamped on read`() = runTest {
        val fake = FakeStore()
        fake.edit { it[intPreferencesKey("home_dim_percent")] = 500 }
        val store = DataStoreHomeSettingsStore(fake)

        assertEquals(HomeSettings.MAX_DIM_PERCENT, store.settings.first().homeDimPercent)
    }
}
