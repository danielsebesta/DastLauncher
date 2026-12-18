package dev.sebesta.dastlauncher.data.icons

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.choice.DataStorePerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IconChoiceRepositoryTest {
    private class FakeStore : DataStore<Preferences> {
        private val state = MutableStateFlow<Preferences>(emptyPreferences())
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
            val next = transform(state.value)
            state.value = next
            return next
        }
    }

    private val id = AppEntryId("com.example.mail", "com.example.mail.Main", profileSerial = 0)

    private fun repository(store: FakeStore) =
        DataStorePerAppIconChoiceRepository(store, CoroutineScope(Dispatchers.Unconfined))

    @Test
    fun `a saved choice reads back and is visible immediately`() = runBlocking {
        val repository = repository(FakeStore())
        val choice = PerAppIconChoice.Monogram("GM")
        assertTrue(repository.setChoice(id, choice))
        // The pipeline reads blocking, before any collecting coroutine could run.
        assertEquals(choice, repository.storedChoice(id))
        assertEquals(choice, repository.choices.first()[id])
    }

    @Test
    fun `clearing a choice removes it everywhere`() = runBlocking {
        val repository = repository(FakeStore())
        assertTrue(repository.setChoice(id, PerAppIconChoice.AppIcon))
        repository.clearChoice(id)
        assertEquals(PerAppIconChoice.Automatic, repository.storedChoice(id))
        assertTrue(repository.choices.first().isEmpty())
    }

    @Test
    fun `an unstoreable choice reports failure and keeps the old one`() = runBlocking {
        val repository = repository(FakeStore())
        assertTrue(repository.setChoice(id, PerAppIconChoice.AppIcon))
        assertFalse(repository.setChoice(id, PerAppIconChoice.BundledSymbol("not_a_real_symbol")))
        assertEquals(PerAppIconChoice.AppIcon, repository.storedChoice(id))
    }
}
