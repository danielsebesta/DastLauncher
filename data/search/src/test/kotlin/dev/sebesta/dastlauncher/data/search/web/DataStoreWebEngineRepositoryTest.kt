package dev.sebesta.dastlauncher.data.search.web

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreWebEngineRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun TestScope.store(): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
        produceFile = { File(folder.newFolder(), "web.preferences_pb") },
    )

    @Test
    fun `DuckDuckGo is the default`() = runTest(UnconfinedTestDispatcher()) {
        assertEquals("duckduckgo", DataStoreWebEngineRepository(store()).engine.first().id)
    }

    @Test
    fun `a chosen engine is read back`() = runTest(UnconfinedTestDispatcher()) {
        val repository = DataStoreWebEngineRepository(store())
        repository.select("ecosia")
        assertEquals("ecosia", repository.engine.first().id)
    }

    @Test
    fun `none is stored and read back`() = runTest(UnconfinedTestDispatcher()) {
        val repository = DataStoreWebEngineRepository(store())
        repository.select(WebEngine.None.id)
        assertEquals(WebEngine.None, repository.engine.first())
    }

    @Test
    fun `an unknown id is ignored`() = runTest(UnconfinedTestDispatcher()) {
        val repository = DataStoreWebEngineRepository(store())
        repository.select("ecosia")
        repository.select("nope")
        assertEquals("ecosia", repository.engine.first().id)
    }

    @Test
    fun `a stored id that no longer exists reads as the default`() = runTest(UnconfinedTestDispatcher()) {
        val store = store()
        store.edit { it[stringPreferencesKey("web_engine")] = "gone" }
        assertEquals(WebEngine.Default, DataStoreWebEngineRepository(store).engine.first())
    }

    @Test
    fun `an engine is acknowledged on its own and none is never stored`() = runTest(UnconfinedTestDispatcher()) {
        val repository = DataStoreWebEngineRepository(store())

        assertEquals(emptySet<String>(), repository.acknowledgedIds.first())
        repository.acknowledge("google")
        repository.acknowledge(WebEngine.None.id)
        repository.acknowledge("nope")

        assertEquals(setOf("google"), repository.acknowledgedIds.first { it.isNotEmpty() })
    }

    @Test
    fun `a bang is acknowledged on its own`() = runTest(UnconfinedTestDispatcher()) {
        val repository = DataStoreWebEngineRepository(store())

        repository.acknowledge("bang:yt")
        repository.acknowledge("nope")
        repository.acknowledge(WebEngine.None.id)

        assertEquals(setOf("bang:yt"), repository.acknowledgedIds.first { it.isNotEmpty() })
    }
}
