package dev.sebesta.dastlauncher.feature.home.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** In memory on purpose: DataStore replaces its file by renaming over it, which fails on Windows. */
class DataStoreRecentlyInstalledDismissalSourceTest {
    private class InMemoryStore : DataStore<Preferences> {
        private val state = MutableStateFlow(emptyPreferences())
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            transform(state.value).also { state.value = it }
    }

    private val key = RecentlyInstalledKey(AppEntryId("preview.maps", "Main", profileSerial = 0), 1_700_000_000_000L)

    @Test
    fun aFreshInstallResetClearsTheDismissalsAndTheStoreStaysUsable() = runTest {
        val store = InMemoryStore()
        val source = DataStoreRecentlyInstalledDismissalSource(store)

        source.dismiss(key)
        assertEquals(setOf(key), source.dismissed.first())

        ResettableStores.dataStore(RECENTLY_INSTALLED_STORE, store).reset()

        assertTrue(source.dismissed.first().isEmpty())

        source.dismiss(key)
        assertEquals(setOf(key), source.dismissed.first())
    }
}
