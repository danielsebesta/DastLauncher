package dev.sebesta.dastlauncher.feature.glance.bluetooth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class BluetoothGlancePreferencesTest {
    private val overridesKey = stringPreferencesKey("overrides")
    private val car = BluetoothDeviceOverride(alias = "Car")
    private val desk = BluetoothDeviceOverride(alias = "Desk")

    private class StoreWithFailingReads(var stored: Preferences) : DataStore<Preferences> {
        override val data: Flow<Preferences> = flow { throw IOException("unreadable") }

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            transform(stored).also { stored = it }
    }

    @Test
    fun `an override added after a failed read keeps the others`() = runBlocking {
        val store = StoreWithFailingReads(
            preferencesOf(overridesKey to BluetoothOverrideCodec.encode(mapOf("AA" to car))),
        )
        val preferences = DataStoreBluetoothGlancePreferences(store)
        preferences.awaitLoaded()

        preferences.setOverride("BB", desk)

        assertEquals(mapOf("AA" to car, "BB" to desk), BluetoothOverrideCodec.decode(store.stored[overridesKey]))
    }

    @Test
    fun `clearing an override removes only that device`() = runBlocking {
        val store = StoreWithFailingReads(
            preferencesOf(overridesKey to BluetoothOverrideCodec.encode(mapOf("AA" to car, "BB" to desk))),
        )

        DataStoreBluetoothGlancePreferences(store).setOverride("AA", BluetoothDeviceOverride())

        assertEquals(mapOf("BB" to desk), BluetoothOverrideCodec.decode(store.stored[overridesKey]))
    }
}
