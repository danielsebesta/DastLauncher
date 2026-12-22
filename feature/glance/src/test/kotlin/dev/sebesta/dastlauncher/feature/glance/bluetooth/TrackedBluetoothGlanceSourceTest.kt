package dev.sebesta.dastlauncher.feature.glance.bluetooth

import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackedBluetoothGlanceSourceTest {
    private val platform = FakePlatform()
    private val source = TrackedBluetoothGlanceSource(platform, UnconfinedTestDispatcher())
    private val buds = BluetoothDeviceSnapshot("AA:BB", "Buds", deviceClass = 0, majorClass = 0, batteryPercent = 80)

    @Test
    fun devicesConnectedBeforeTheLauncherAreFound() {
        platform.found = listOf(buds)

        source.start(HOME)

        assertEquals(mapOf("AA:BB" to buds), source.devices.value)
        assertTrue(source.adapterOn.value)
    }

    @Test
    fun withoutAccessNothingIsReadOrListenedTo() {
        platform.granted = false
        platform.found = listOf(buds)

        source.start(HOME)

        assertTrue(source.devices.value.isEmpty())
        assertEquals(0, platform.listeners)
    }

    @Test
    fun accessTakenAwayWhileReadingDoesNotCrash() {
        platform.failure = SecurityException()

        source.start(HOME)

        assertTrue(source.devices.value.isEmpty())
    }

    @Test
    fun accessTakenAwayLaterStopsListening() {
        source.start(HOME)
        platform.granted = false

        source.start(HOME)

        assertEquals(0, platform.listeners)
    }

    @Test
    fun aBatteryBroadcastUpdatesTheDevice() {
        platform.found = listOf(buds.copy(batteryPercent = null))
        source.start(HOME)
        assertNull(source.devices.value.getValue("AA:BB").batteryPercent)

        platform.send(BluetoothBroadcastEvent.BatteryChanged(buds, reportedLevel = 40))

        assertEquals(40, source.devices.value.getValue("AA:BB").batteryPercent)
    }

    @Test
    fun turningBluetoothOffAndOnReadsAgain() {
        platform.found = listOf(buds)
        source.start(HOME)

        platform.send(BluetoothBroadcastEvent.AdapterOff)
        assertTrue(source.devices.value.isEmpty())
        assertFalse(source.adapterOn.value)

        platform.send(BluetoothBroadcastEvent.AdapterOn)
        assertEquals(mapOf("AA:BB" to buds), source.devices.value)
    }

    @Test
    fun oneListenerServesHomeAndSettingsAndEndsWithTheLastOne() {
        source.start(HOME)
        source.start(SETTINGS)
        source.start(HOME)
        assertEquals(1, platform.listeners)

        source.stop(HOME)
        assertEquals(1, platform.listeners)

        source.stop(SETTINGS)
        assertEquals(0, platform.listeners)
    }

    private class FakePlatform : BluetoothPlatform {
        var granted = true
        var found: List<BluetoothDeviceSnapshot> = emptyList()
        var failure: SecurityException? = null
        var listeners = 0
        private var onEvent: (BluetoothBroadcastEvent) -> Unit = {}

        override fun permissionGranted() = granted

        override fun adapterOn() = true

        override suspend fun connectedDevices(): List<BluetoothDeviceSnapshot> {
            failure?.let { throw it }
            return found
        }

        override fun listen(onEvent: (BluetoothBroadcastEvent) -> Unit): AutoCloseable {
            listeners++
            this.onEvent = onEvent
            return AutoCloseable { listeners-- }
        }

        fun send(event: BluetoothBroadcastEvent) = onEvent(event)
    }

    private companion object {
        const val HOME = "home"
        const val SETTINGS = "settings"
    }
}
