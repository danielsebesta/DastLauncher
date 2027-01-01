package dev.sebesta.dastlauncher.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.IOException
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ReadableDataTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val key = stringPreferencesKey("key")
    private val saved = preferencesOf(key to "saved")

    private class ScriptedStore(private val read: suspend (attempt: Int) -> Preferences) : DataStore<Preferences> {
        var attempts = 0
            private set

        override val data: Flow<Preferences> = flow { emit(read(++attempts)) }

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            throw IOException("unreadable")
    }

    @Test
    fun `an unreadable file answers at once with empty preferences that are not stored ones`() = runTest {
        val first = ScriptedStore { throw IOException("unreadable") }.readableData().first()

        assertEquals(emptyPreferences(), first)
        assertFalse(first.isStored)
        assertEquals(0L, currentTime)
    }

    @Test
    fun `an empty file that can be read counts as stored`() = runTest {
        assertTrue(ScriptedStore { emptyPreferences() }.readableData().first().isStored)
    }

    @Test
    fun `the saved values come back after a temporary failure`() = runTest {
        val store = ScriptedStore { attempt -> if (attempt < 4) throw IOException("unreadable") else saved }

        val seen = store.readableData().toList()

        assertEquals(listOf(emptyPreferences(), saved), seen)
        assertEquals(listOf(false, true), seen.map { it.isStored })
    }

    @Test
    fun `a failure after a good read does not replace the values`() = runTest {
        val store = object : DataStore<Preferences> {
            var reads = 0

            override val data: Flow<Preferences> = flow {
                emit(saved)
                if (++reads == 1) throw IOException("unreadable")
            }

            override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
                throw IOException("unreadable")
        }

        assertEquals(listOf(saved, saved), store.readableData().toList())
    }

    @Test
    fun `a file that stays unreadable is read again ever more rarely and answers once`() = runTest {
        val store = ScriptedStore { throw IOException("unreadable") }
        val seen = mutableListOf<Preferences>()
        backgroundScope.launch { store.readableData().collect { seen += it } }

        advanceTimeBy(1.minutes)
        runCurrent()
        val attemptsInTheFirstMinute = store.attempts
        advanceTimeBy(10.minutes)
        runCurrent()

        assertEquals(6, attemptsInTheFirstMinute)
        assertEquals(20, store.attempts - attemptsInTheFirstMinute)
        assertEquals(1, seen.size)
    }

    @Test
    fun `any other failure still propagates`() {
        assertThrows(IllegalStateException::class.java) {
            runTest { ScriptedStore { error("broken") }.readableData().toList() }
        }
    }

    @Test
    fun `a real store is read again once its file is back`() = runTest {
        val written = File(folder.root, "written.preferences_pb")
        val writer = CoroutineScope(Dispatchers.IO + Job())
        PreferenceDataStoreFactory.create(scope = writer) { written }.edit { it[key] = "saved" }
        writer.coroutineContext.job.cancelAndJoin()
        val blocked = File(folder.root, "blocked.preferences_pb").apply { mkdir() }
        val reader = CoroutineScope(Dispatchers.IO + Job())

        val seen = PreferenceDataStoreFactory.create(scope = reader) { blocked }.readableData()
            .onEach { preferences ->
                if (!preferences.isStored) {
                    blocked.delete()
                    written.copyTo(blocked)
                }
            }
            .take(2)
            .toList()
        reader.coroutineContext.job.cancelAndJoin()

        assertEquals(listOf(null, "saved"), seen.map { it[key] })
    }
}
