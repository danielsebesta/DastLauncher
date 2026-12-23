package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHeadset
import android.bluetooth.BluetoothProfile
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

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
            state = BluetoothAdapter.STATE_ON,
        )
        assertEquals(BluetoothBroadcastEvent.Connected(device()), connected)

        val disconnected = BluetoothBroadcasts.eventFor(
            BluetoothDevice.ACTION_ACL_DISCONNECTED,
            device(),
            batteryLevel = -1,
            state = BluetoothAdapter.STATE_ON,
        )
        assertEquals(BluetoothBroadcastEvent.Disconnected("AA:BB"), disconnected)
    }

    @Test
    fun hiddenBatteryBroadcastMapsWithItsRawLevel() {
        val event = BluetoothBroadcasts.eventFor(
            "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED",
            device(),
            batteryLevel = 80,
            state = BluetoothAdapter.STATE_ON,
        )
        assertEquals(BluetoothBroadcastEvent.BatteryChanged(device(), 80), event)
    }

    @Test
    fun adapterOffClearsAndUnknownActionsAreIgnored() {
        val off = BluetoothBroadcasts.eventFor(
            BluetoothAdapter.ACTION_STATE_CHANGED,
            device(),
            batteryLevel = -1,
            state = BluetoothAdapter.STATE_OFF,
        )
        assertEquals(BluetoothBroadcastEvent.AdapterOff, off)
        assertNull(
            BluetoothBroadcasts.eventFor(
                "android.bluetooth.device.action.FOUND",
                device(),
                batteryLevel = -1,
                state = BluetoothAdapter.STATE_ON,
            ),
        )
        assertNull(
            BluetoothBroadcasts.eventFor(
                BluetoothDevice.ACTION_ACL_CONNECTED,
                device = null,
                batteryLevel = -1,
                state = BluetoothAdapter.STATE_ON,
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
    fun anUnknownLevelAfterADisconnectDoesNotBringTheDeviceBack() {
        val event = BluetoothBroadcastEvent.BatteryChanged(device(), reportedLevel = -1)

        assertTrue(reduceBluetoothDevices(emptyMap(), event).isEmpty())
    }

    @Test
    fun audioProfilesConnectADeviceAndTheAdapterSwitchesBothWays() {
        fun event(action: String, state: Int) = BluetoothBroadcasts.eventFor(action, device(), -1, state)

        assertEquals(
            BluetoothBroadcastEvent.Connected(device()),
            event(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED, BluetoothProfile.STATE_CONNECTED),
        )
        assertNull(event(BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED, BluetoothProfile.STATE_DISCONNECTED))
        assertEquals(
            BluetoothBroadcastEvent.AdapterOn,
            event(BluetoothAdapter.ACTION_STATE_CHANGED, BluetoothAdapter.STATE_ON),
        )
    }

    @Test
    fun aDroppedLinkOfAStillConnectedDeviceChangesNothing() {
        val event = BluetoothBroadcasts.eventFor(
            BluetoothDevice.ACTION_ACL_DISCONNECTED,
            device(),
            batteryLevel = -1,
            state = -1,
            stillConnected = true,
        )

        assertNull(event)
    }

    @Test
    fun aReadingWithoutABatteryKeepsTheLastBroadcastPercent() {
        val known = mapOf("AA:BB" to device(battery = 70), "CC:DD" to device("CC:DD", battery = 10))

        val read = bluetoothDevicesAfterReading(known, listOf(device()))

        assertEquals(mapOf("AA:BB" to device(battery = 70)), read)
    }

    @Test
    fun automaticPrefersADeviceThatReportsItsBattery() {
        val connected = listOf(device("AA", name = "A watch"), device("BB", name = "Buds", battery = 60))

        assertEquals("BB", bluetoothGlanceDevice(true, connected, emptyMap(), pinnedAddress = null)?.address)
        assertEquals("AA", bluetoothGlanceDevice(true, connected.take(1), emptyMap(), pinnedAddress = null)?.address)
    }

    @Test
    fun reconnectKeepsTheLastKnownPercent() {
        val known = mapOf("AA:BB" to device(battery = 70))
        val reconnected = reduceBluetoothDevices(known, BluetoothBroadcastEvent.Connected(device()))
        assertEquals(70, reconnected.getValue("AA:BB").batteryPercent)
    }

    @Test
    fun aCarThatReportsItselfAsAHeadsetGetsTheCarIconFromEitherName() {
        val handsFree = device(name = "MEDIA NAV", deviceClass = 1032)
        val unnamed = device(name = "HF-2041", deviceClass = 1032)
        val alias = mapOf("AA:BB" to BluetoothDeviceOverride(alias = "Škoda"))

        assertEquals(BluetoothDeviceIcon.Car, bluetoothGlanceDevices(listOf(handsFree), emptyMap(), null).single().icon)
        assertEquals(BluetoothDeviceIcon.Car, bluetoothGlanceDevices(listOf(unnamed), alias, null).single().icon)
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
            "AA:BB" to BluetoothDeviceOverride(alias = "A|B%C\nD", icon = BluetoothDeviceIcon.Gamepad),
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
    fun iconsThatWereMergedKeepTheChoiceOfTheUser() {
        val decoded = BluetoothOverrideCodec.decode("AA:BB|Smartwatch|\nCC:DD|Headset|Work")

        assertEquals(BluetoothDeviceIcon.Watch, decoded["AA:BB"]?.icon)
        assertEquals(BluetoothDeviceOverride("Work", BluetoothDeviceIcon.Headphones), decoded["CC:DD"])
    }

    @Test
    fun snapshotToStringNeverPrintsNameOrAddress() {
        val text = device(name = "Daniel's headphones").toString()
        assertFalse(text.contains("Daniel"))
        assertFalse(text.contains("AA:BB"))
    }
}
