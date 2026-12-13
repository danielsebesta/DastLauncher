package dev.sebesta.dastlauncher.feature.home.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.ProfileKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** In memory on purpose: DataStore replaces its file by renaming over it, which fails on Windows. */
class DataStoreSuggestionDismissalSourceTest {
    private class InMemoryStore : DataStore<Preferences> {
        private val state = MutableStateFlow(emptyPreferences())
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            transform(state.value).also { state.value = it }
    }

    private val key = AppKey("preview.spotify", "Main", ProfileKind.Personal)

    @Test
    fun aDismissalSurvivesANewSourceOverTheSameStore() = runTest {
        val store = InMemoryStore()
        DataStoreSuggestionDismissalSource(store).dismiss(key)

        assertEquals(setOf(key), DataStoreSuggestionDismissalSource(store).dismissed.first())
    }

    @Test
    fun aFreshInstallResetClearsTheDismissalsAndTheStoreStaysUsable() = runTest {
        val store = InMemoryStore()
        val source = DataStoreSuggestionDismissalSource(store)

        source.dismiss(key)
        assertEquals(setOf(key), source.dismissed.first())

        ResettableStores.dataStore(SUGGESTED_APPS_STORE, store).reset()

        assertTrue(source.dismissed.first().isEmpty())

        source.dismiss(key)
        assertEquals(setOf(key), source.dismissed.first())
    }
}
