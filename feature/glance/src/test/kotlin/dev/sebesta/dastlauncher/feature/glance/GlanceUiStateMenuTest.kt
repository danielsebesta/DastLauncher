package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothAccess
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceDevice
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothSheetState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

internal class GlanceUiStateMenuTest {
    @Test
    fun `a bare state is quiet on every line`() {
        val state = GlanceUiState(clock = "9:05", date = "Thu 17 Dec")

        assertNull(state.slot)
        assertFalse(state.doNotDisturbOn)
        assertFalse(state.calendarPermissionToAsk)
        assertFalse(state.mediaControlsAvailable)
        assertFalse(state.mediaControlsHidden)
        assertFalse(state.menuOpen)
        assertFalse(state.nextEvent)
        assertFalse(state.batteryPercentage)
        assertNull(state.batteryPercentOnDateLine)
        assertEquals(GlanceClockStyle.Default, state.clockStyle)
        assertEquals(GlanceTapAction.ClockDefault, state.clockTapAction)
        assertEquals(GlanceTapAction.DateDefault, state.dateTapAction)
        assertNull(state.bluetoothDevice)
        assertTrue(state.bluetooth.devices.isEmpty())
        assertFalse(state.bluetooth.enabled)
        assertNull(state.bluetooth.pinnedAddress)
        assertEquals(BluetoothAccess.Missing, state.bluetooth.access)
        assertFalse(state.bluetoothPermissionToAsk)
        assertFalse(state.bluetoothSheetOpen)
    }

    @Test
    fun `the menu carries the header's choices and the live clock`() {
        val device = BluetoothGlanceDevice(
            address = "AA:BB:CC:DD:EE:FF",
            displayName = "Headphones",
            icon = BluetoothDeviceIcon.Headphones,
            batteryPercent = 80,
            alias = null,
            manualIcon = null,
            pinned = true,
        )
        val state = GlanceUiState(
            clock = "9:05",
            date = "Thu 17 Dec",
            mediaControlsAvailable = true,
            mediaControlsHidden = true,
            nextEvent = true,
            batteryPercentage = true,
            clockStyle = GlanceClockStyle.BoldTwoLine,
            bluetoothDevice = device,
            bluetooth = BluetoothSheetState(
                enabled = true,
                access = BluetoothAccess.Granted,
                devices = listOf(device),
                pinnedAddress = device.address,
            ),
        )

        val menu = state.menu
        assertTrue(menu.nextEvent)
        assertTrue(menu.batteryPercentage)
        assertTrue(menu.mediaControlsAvailable)
        assertTrue(menu.mediaControlsHidden)
        assertEquals(GlanceClockStyle.BoldTwoLine, menu.clockStyle)
        assertEquals("9:05", menu.clock)
        assertTrue(menu.bluetooth.enabled)
        assertEquals(listOf(device), menu.bluetooth.devices)
        assertEquals(device.address, menu.bluetooth.pinnedAddress)
        assertEquals(BluetoothAccess.Granted, menu.bluetooth.access)
    }

    @Test
    fun `the menu of a bare state is off and empty`() {
        val menu = GlanceUiState(clock = "9:05", date = "Thu 17 Dec").menu

        assertFalse(menu.nextEvent)
        assertFalse(menu.batteryPercentage)
        assertFalse(menu.mediaControlsAvailable)
        assertFalse(menu.mediaControlsHidden)
        assertEquals(GlanceClockStyle.Default, menu.clockStyle)
        assertEquals("9:05", menu.clock)
        assertFalse(menu.bluetooth.enabled)
        assertTrue(menu.bluetooth.devices.isEmpty())
        assertNull(menu.bluetooth.pinnedAddress)
        assertEquals(BluetoothAccess.Missing, menu.bluetooth.access)
    }

    @Test
    fun `a calendar slot never prints its title`() {
        val slot = GlanceSlot.CalendarEvent(
            title = "Secret appointment",
            timeText = "10:00",
            beginMillis = 1_000L,
            endMillis = 2_000L,
            eventId = 42L,
        )

        val printed = slot.toString()
        assertFalse(printed.contains("Secret appointment"))
        assertTrue(printed.contains("titleChars=18"))
        assertTrue(printed.contains("timeText=10:00"))
        assertTrue(printed.contains("eventId=42"))
    }
}
