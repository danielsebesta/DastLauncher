package dev.sebesta.dastlauncher.data.icons.picker

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IconPickerHistoryTest {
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
    fun `recents are most recent first, deduplicated and capped`() {
        var recents = emptyList<String>()
        repeat(IconPickerHistory.MAX_RECENTS + 5) { recents = IconPickerHistory.recordPick(recents, "k$it") }
        assertEquals(IconPickerHistory.MAX_RECENTS, recents.size)
        assertEquals("k${IconPickerHistory.MAX_RECENTS + 4}", recents.first())
        recents = IconPickerHistory.recordPick(recents, "k10")
        assertEquals("k10", recents.first())
        assertEquals(1, recents.count { it == "k10" })
    }

    @Test
    fun `favourites toggle in place and keep their order`() {
        var favourites = IconPickerHistory.toggleFavourite(emptyList(), "sym:mail")
        favourites = IconPickerHistory.toggleFavourite(favourites, "sym:chat")
        assertEquals(listOf("sym:mail", "sym:chat"), favourites)
        favourites = IconPickerHistory.toggleFavourite(favourites, "sym:mail")
        assertEquals(listOf("sym:chat"), favourites)
    }

    @Test
    fun `resolve drops keys whose source is gone`() {
        val catalogue = IconPickerCatalog.symbols(labelOf = { it.name })
        val resolved = IconPickerHistory.resolve(
            listOf("sym:mail", "pack:gone.pack/com_whatsapp", "sym:chat", "sym:mail"),
            catalogue,
        )
        assertEquals(listOf("sym:mail", "sym:chat"), resolved.map { it.key })
        assertTrue(IconPickerHistory.resolve(emptyList(), catalogue).isEmpty())
    }

    @Test
    fun `repository stores recents and favourites across reads`() = runBlocking {
        val repository = DataStoreIconPickerHistoryRepository(FakeStore())
        repository.recordPick("sym:mail")
        repository.recordPick("sym:chat")
        repository.recordPick("sym:mail")
        assertEquals(listOf("sym:mail", "sym:chat"), repository.recents.first())
        assertTrue(repository.toggleFavourite("sym:star"))
        assertEquals(listOf("sym:star"), repository.favourites.first())
        assertFalse(repository.toggleFavourite("sym:star"))
        assertTrue(repository.favourites.first().isEmpty())
        repository.clearRecents()
        assertTrue(repository.recents.first().isEmpty())
    }

    @Test
    fun `picker items store the choice they promise`() {
        val symbol = IconPickerItem.Symbol("mail", label = "Mail")
        assertEquals(
            dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice.BundledSymbol("mail"),
            symbol.toChoice(),
        )
        val pack = IconPickerItem.PackDrawable("com.example.pack", "com_whatsapp", themed = true, label = "WhatsApp")
        val choice = pack.toChoice()
        assertTrue(choice is dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice.PackDrawable)
        assertEquals("pack:com.example.pack/com_whatsapp", pack.key)
    }
}
