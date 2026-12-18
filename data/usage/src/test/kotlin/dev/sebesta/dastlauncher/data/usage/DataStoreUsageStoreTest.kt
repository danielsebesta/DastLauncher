package dev.sebesta.dastlauncher.data.usage

import android.app.Application
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException
import java.util.Base64
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DataStoreUsageStoreTest {
    private var now = 0L
    private var speed = RankingSpeed.Normal
    private val key = UsageKey(UsageKind.App, "com.example/.Main")

    private fun days(count: Int) = count * 86_400_000L

    private fun cacheFile(): File = File(
        ApplicationProvider.getApplicationContext<Application>().cacheDir,
        "test-usage-${UUID.randomUUID()}.preferences_pb",
    )

    private fun dataStore(file: File = cacheFile()): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { file }

    private fun storeOn(dataStore: DataStore<Preferences>) =
        DataStoreUsageStore(dataStore, clock = { now }, speed = { speed })

    @Test
    fun `records persist across separate store instances on the same file`() = runBlocking {
        val dataStore = dataStore()
        val first = storeOn(dataStore)
        repeat(3) { first.recordOpen(key) }

        // A fresh wrapper has no memory of the first, so what it sees came from the file.
        val restarted = storeOn(dataStore)
        assertEquals(2, restarted.snapshot().level(key))
        assertEquals(0L, restarted.snapshot().lastUsedMillis(key))
    }

    @Test
    fun `records survive in the file on disk`() = runBlocking {
        val file = cacheFile()
        val first = storeOn(dataStore(file))
        repeat(3) { first.recordOpen(key) }

        // Copying the file is the on-disk state a restart would reopen; only one DataStore may hold a file at once.
        val copy = cacheFile()
        file.copyTo(copy)
        val restarted = storeOn(dataStore(copy))
        assertEquals(2, restarted.snapshot().level(key))
    }

    @Test
    fun `score decays with the clock after a restart`() = runBlocking {
        val dataStore = dataStore()
        val first = storeOn(dataStore)
        repeat(8) { first.recordOpen(key) }
        assertEquals(3, first.snapshot().level(key))

        now = days(14)
        val restarted = storeOn(dataStore)
        assertEquals(2, restarted.snapshot().level(key))
        now = days(28)
        assertEquals(1, restarted.snapshot().level(key))
    }

    @Test
    fun `private profile items are never persisted`() = runBlocking {
        val dataStore = dataStore()
        val store = storeOn(dataStore)
        val private = UsageKey(UsageKind.App, "secret", ProfileKind.Private)
        repeat(10) { store.recordOpen(private) }

        assertEquals(0, store.snapshot().level(private))
        assertNull(store.snapshot().lastUsedMillis(private))
        assertTrue(storeOn(dataStore).snapshot().level(private) == 0)
        assertEquals(emptyMap<Preferences.Key<*>, Any>(), dataStore.data.first().asMap())
    }

    @Test
    fun `off clears persisted records and records nothing`() = runBlocking {
        val dataStore = dataStore()
        val store = storeOn(dataStore)
        repeat(5) { store.recordOpen(key) }

        speed = RankingSpeed.Off
        repeat(5) { store.recordOpen(key) }
        assertEquals(0, store.snapshot().level(key))

        speed = RankingSpeed.Normal
        assertEquals(0, storeOn(dataStore).snapshot().level(key))
        assertEquals(emptyMap<Preferences.Key<*>, Any>(), dataStore.data.first().asMap())
    }

    @Test
    fun `snapshot while off clears persisted records`() = runBlocking {
        val dataStore = dataStore()
        val store = storeOn(dataStore)
        repeat(5) { store.recordOpen(key) }

        speed = RankingSpeed.Off
        assertEquals(0, store.snapshot().level(key))

        speed = RankingSpeed.Normal
        assertEquals(0, storeOn(dataStore).snapshot().level(key))
    }

    @Test
    fun `clear wipes persisted records`() = runBlocking {
        val dataStore = dataStore()
        val store = storeOn(dataStore)
        repeat(10) { store.recordOpen(key) }
        store.clear()

        assertEquals(0, storeOn(dataStore).snapshot().level(key))
        assertEquals(emptyMap<Preferences.Key<*>, Any>(), dataStore.data.first().asMap())
    }

    @Test
    fun `special characters in the id round-trip and stay distinct`() = runBlocking {
        val dataStore = dataStore()
        val store = storeOn(dataStore)
        val slash = UsageKey(UsageKind.App, "com.example/.Main")
        val colon = UsageKey(UsageKind.App, "com.example:.Main")
        val delimiters = UsageKey(UsageKind.Contact, "contact|lookup:1\nsecond line")
        val tricky = UsageKey(UsageKind.App, listOf("fake", "App", "Personal", "injected").joinToString("\n"))
        val emptyId = UsageKey(UsageKind.Setting, "")
        val unicode = UsageKey(UsageKind.App, "příliš/žluťoučký\nkůň")

        repeat(1) { store.recordOpen(slash) }
        repeat(3) { store.recordOpen(colon) }
        repeat(7) { store.recordOpen(delimiters) }
        repeat(3) { store.recordOpen(tricky) }
        repeat(1) { store.recordOpen(emptyId) }
        repeat(3) { store.recordOpen(unicode) }

        val restarted = storeOn(dataStore)
        val snapshot = restarted.snapshot()
        assertEquals(1, snapshot.level(slash))
        assertEquals(2, snapshot.level(colon))
        assertEquals(3, snapshot.level(delimiters))
        assertEquals(2, snapshot.level(tricky))
        assertEquals(1, snapshot.level(emptyId))
        assertEquals(2, snapshot.level(unicode))
        assertEquals(0L, snapshot.lastUsedMillis(delimiters))
    }

    @Test
    fun `work and personal records are separate`() = runBlocking {
        val store = storeOn(dataStore())
        repeat(3) { store.recordOpen(key) }

        assertEquals(2, store.snapshot().level(key))
        assertEquals(0, store.snapshot().level(key.copy(profile = ProfileKind.Work)))
    }

    @Test
    fun `malformed entries are ignored and do not crash reads or writes`() = runBlocking {
        val dataStore = dataStore()
        repeat(5) { storeOn(dataStore).recordOpen(key) }
        dataStore.edit { prefs ->
            prefs[stringPreferencesKey("usage_garbage")] = "not-a-record"
            prefs[stringPreferencesKey("usage_!!!not-base64!!!")] = "5|0"
            prefs[stringPreferencesKey(encodedPrefixed("Nope\nPersonal\nx"))] = "5|0"
            prefs[stringPreferencesKey(encodedPrefixed("App\nPrivate\nsecret"))] = "9|0"
            prefs[stringPreferencesKey(encodedPrefixed("App\nPersonal\nbad-score"))] = "abc|xyz"
            prefs[stringPreferencesKey(encodedPrefixed("App\nPersonal\nnan"))] = "NaN|0"
            prefs[stringPreferencesKey(encodedPrefixed("App\nPersonal\nnegative"))] = "-3|0"
            prefs[stringPreferencesKey(encodedPrefixed("App\nPersonal\nbad-time"))] = "3|-1"
            prefs[stringPreferencesKey(encodedPrefixed("App\nPersonal\nextra"))] = "3|0|extra"
            prefs[stringPreferencesKey("unrelated")] = "junk"
            prefs[intPreferencesKey("usage_int")] = 42
        }

        val store = storeOn(dataStore)
        val snapshot = store.snapshot()
        assertEquals(2, snapshot.level(key))
        assertEquals(0, snapshot.level(UsageKey(UsageKind.App, "bad-score")))
        assertEquals(0, snapshot.level(UsageKey(UsageKind.App, "nan")))
        assertEquals(0, snapshot.level(UsageKey(UsageKind.App, "secret", ProfileKind.Private)))

        store.recordOpen(UsageKey(UsageKind.App, "bad-score"))
        assertEquals(1, store.snapshot().level(UsageKey(UsageKind.App, "bad-score")))
        assertEquals(2, store.snapshot().level(key))
    }

    private fun encodedPrefixed(raw: String): String {
        val encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(raw.toByteArray(Charsets.UTF_8))
        return "usage_$encoded"
    }

    @Test
    fun `an unreadable file reads as empty instead of failing`() = runBlocking {
        val failing = DataStoreUsageStore(
            FailingDataStore(IOException("unreadable")),
            clock = { now },
            speed = { speed },
        )
        assertEquals(0, failing.snapshot().level(key))
    }

    @Test
    fun `a non-IO read failure still propagates`() = runBlocking {
        val failing = DataStoreUsageStore(
            FailingDataStore(IllegalStateException("broken")),
            clock = { now },
            speed = { speed },
        )
        try {
            failing.snapshot()
            fail("expected the read failure to propagate")
        } catch (expected: IllegalStateException) {
            assertEquals("broken", expected.message)
        }
    }

    private class FailingDataStore(private val failure: Exception) : DataStore<Preferences> {
        override val data: Flow<Preferences> = flow { throw failure }

        override suspend fun updateData(
            transform: suspend (Preferences) -> Preferences,
        ): Preferences = throw failure
    }
}
