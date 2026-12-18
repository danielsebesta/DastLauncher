package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Receiver mapping, connected-set folding, alias/icon resolution and the override codec. */
class BluetoothGlanceModelTest {
    private fun device(
        address: String = "AA:BB",
        name: String? = "Headphones",
        deviceClass: Int = 1048,
        majorClass: Int = 1024,
        battery: Int? = null,
    ) = BluetoothDeviceSnapshot(address, name, deviceClass, majorClass, battery)

    @Test
    fun aclConnectAndDisconnectMapToEvents() {
        val connected = BluetoothBroadcasts.eventFor(
            BluetoothDevice.ACTION_ACL_CONNECTED,
            device(),
            batteryLevel = -1,
            adapterState = BluetoothAdapter.STATE_ON,
        )
        assertEquals(BluetoothBroadcastEvent.Connected(device()), connected)

        val disconnected = BluetoothBroadcasts.eventFor(
            BluetoothDevice.ACTION_ACL_DISCONNECTED,
            device(),
            batteryLevel = -1,
            adapterState = BluetoothAdapter.STATE_ON,
        )
        assertEquals(BluetoothBroadcastEvent.Disconnected("AA:BB"), disconnected)
    }

    @Test
    fun hiddenBatteryBroadcastMapsWithItsRawLevel() {
        val event = BluetoothBroadcasts.eventFor(
            "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED",
            device(),
            batteryLevel = 80,
            adapterState = BluetoothAdapter.STATE_ON,
        )
        assertEquals(BluetoothBroadcastEvent.BatteryChanged(device(), 80), event)
    }

    @Test
    fun adapterOffClearsAndUnknownActionsAreIgnored() {
        val off = BluetoothBroadcasts.eventFor(
            BluetoothAdapter.ACTION_STATE_CHANGED,
            device(),
            batteryLevel = -1,
            adapterState = BluetoothAdapter.STATE_OFF,
        )
        assertEquals(BluetoothBroadcastEvent.AdapterOff, off)
        assertNull(
            BluetoothBroadcasts.eventFor(
                "android.bluetooth.device.action.FOUND",
                device(),
                batteryLevel = -1,
                adapterState = BluetoothAdapter.STATE_ON,
            ),
        )
        assertNull(
            BluetoothBroadcasts.eventFor(
                BluetoothDevice.ACTION_ACL_CONNECTED,
                device = null,
                batteryLevel = -1,
                adapterState = BluetoothAdapter.STATE_ON,
            ),
        )
    }

    @Test
    fun unknownBatteryHidesThePercentAndNeverShowsZero() {
        val connected = reduceBluetoothDevices(emptyMap(), BluetoothBroadcastEvent.Connected(device()))
        val unknown = reduceBluetoothDevices(
            connected,
            BluetoothBroadcastEvent.BatteryChanged(device(), reportedLevel = -1),
        )
        assertNull(unknown.getValue("AA:BB").batteryPercent)

        val known = reduceBluetoothDevices(
            unknown,
            BluetoothBroadcastEvent.BatteryChanged(device(), reportedLevel = 0),
        )
        assertEquals(0, known.getValue("AA:BB").batteryPercent)

        val nonsense = reduceBluetoothDevices(
            known,
            BluetoothBroadcastEvent.BatteryChanged(device(), reportedLevel = 101),
        )
        assertNull(nonsense.getValue("AA:BB").batteryPercent)
    }

    @Test
    fun batteryForAnUnseenDeviceStillCountsAndDisconnectDropsIt() {
        val withBattery = reduceBluetoothDevices(
            emptyMap(),
            BluetoothBroadcastEvent.BatteryChanged(device(), reportedLevel = 55),
        )
        assertEquals(55, withBattery.getValue("AA:BB").batteryPercent)

        val gone = reduceBluetoothDevices(withBattery, BluetoothBroadcastEvent.Disconnected("AA:BB"))
        assertTrue(gone.isEmpty())
    }

    @Test
    fun reconnectKeepsTheLastKnownPercent() {
        val known = mapOf("AA:BB" to device(battery = 70))
        val reconnected = reduceBluetoothDevices(known, BluetoothBroadcastEvent.Connected(device()))
        assertEquals(70, reconnected.getValue("AA:BB").batteryPercent)
    }

    @Test
    fun aliasAndManualIconWinOverAdvertisedNameAndClass() {
        val resolved = bluetoothGlanceDevice(
            enabled = true,
            connected = listOf(device(name = "Vendor Headphones X200")),
            overrides = mapOf(
                "AA:BB" to BluetoothDeviceOverride(alias = "  My cans  ", icon = BluetoothDeviceIcon.Earbuds),
            ),
            pinnedAddress = null,
        )
        assertEquals("My cans", resolved?.displayName)
        assertEquals(BluetoothDeviceIcon.Earbuds, resolved?.icon)
    }

    @Test
    fun offOrPinnedAwayHidesTheRow() {
        val connected = listOf(device())
        assertNull(bluetoothGlanceDevice(false, connected, emptyMap(), pinnedAddress = null))
        assertNull(bluetoothGlanceDevice(true, connected, emptyMap(), pinnedAddress = "CC:DD"))
        assertEquals(
            "AA:BB",
            bluetoothGlanceDevice(true, connected, emptyMap(), pinnedAddress = "AA:BB")?.address,
        )
    }

    @Test
    fun overrideCodecRoundTripsAliasesWithSeparators() {
        val overrides = mapOf(
            "AA:BB" to BluetoothDeviceOverride(alias = "A|B%C\nD", icon = BluetoothDeviceIcon.Smartwatch),
            "CC:DD" to BluetoothDeviceOverride(alias = "Speaker"),
        )
        assertEquals(overrides, BluetoothOverrideCodec.decode(BluetoothOverrideCodec.encode(overrides)))
    }

    @Test
    fun overrideCodecSkipsMalformedLinesAndEmptyOverrides() {
        val decoded = BluetoothOverrideCodec.decode("garbage\nAA:BB|Nope|\nCC:DD|Car|")
        assertEquals(mapOf("CC:DD" to BluetoothDeviceOverride(icon = BluetoothDeviceIcon.Car)), decoded)
        assertEquals("", BluetoothOverrideCodec.encode(mapOf("AA:BB" to BluetoothDeviceOverride())))
        assertFalse(BluetoothDeviceOverride(alias = "x").isEmpty)
    }

    @Test
    fun snapshotToStringNeverPrintsNameOrAddress() {
        val text = device(name = "Daniel's headphones").toString()
        assertFalse(text.contains("Daniel"))
        assertFalse(text.contains("AA:BB"))
    }
}
