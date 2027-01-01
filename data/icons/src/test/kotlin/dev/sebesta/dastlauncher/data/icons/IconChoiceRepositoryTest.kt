package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.choice.DataStorePerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IconChoiceRepositoryTest {
    private val id = AppEntryId("com.example.mail", "com.example.mail.Main", profileSerial = 0)

    private fun repository(store: InMemoryPreferencesStore) =
        DataStorePerAppIconChoiceRepository(store, CoroutineScope(Dispatchers.Unconfined))

    @Test
    fun `a saved choice reads back and is visible immediately`() = runBlocking {
        val repository = repository(InMemoryPreferencesStore())
        val choice = PerAppIconChoice.Monogram("GM")
        assertTrue(repository.setChoice(id, choice))
        assertEquals(choice, repository.storedChoice(id))
        assertEquals(choice, repository.choices.first()[id])
    }

    @Test
    fun `clearing a choice removes it everywhere`() = runBlocking {
        val repository = repository(InMemoryPreferencesStore())
        assertTrue(repository.setChoice(id, PerAppIconChoice.AppIcon))
        repository.clearChoice(id)
        assertEquals(PerAppIconChoice.Automatic, repository.storedChoice(id))
        assertTrue(repository.choices.first().isEmpty())
    }

    @Test
    fun `an unstoreable choice reports failure and keeps the old one`() = runBlocking {
        val repository = repository(InMemoryPreferencesStore())
        assertTrue(repository.setChoice(id, PerAppIconChoice.AppIcon))
        assertFalse(repository.setChoice(id, PerAppIconChoice.BundledSymbol("not_a_real_symbol")))
        assertEquals(PerAppIconChoice.AppIcon, repository.storedChoice(id))
    }
}
