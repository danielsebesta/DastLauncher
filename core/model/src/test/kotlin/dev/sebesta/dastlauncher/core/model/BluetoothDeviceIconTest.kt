package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BluetoothDeviceIconTest {
    @Test
    fun `headphones class is headphones unless the name says earbuds`() {
        assertEquals(BluetoothDeviceIcon.Headphones, bluetoothIconFor(1048, 1024, "WH-1000XM5"))
        assertEquals(BluetoothDeviceIcon.Headphones, bluetoothIconFor(1048, 1024, null))
        assertEquals(BluetoothDeviceIcon.Earbuds, bluetoothIconFor(1048, 1024, "Galaxy Buds2 Pro"))
        assertEquals(BluetoothDeviceIcon.Earbuds, bluetoothIconFor(1028, 1024, "FreeBuds 7i"))
        assertEquals(BluetoothDeviceIcon.Earbuds, bluetoothIconFor(1032, 1024, "AirPods Pro"))
    }

    @Test
    fun `speaker car and watch classes map to their icons`() {
        assertEquals(BluetoothDeviceIcon.Speaker, bluetoothIconFor(1044, 1024, "Living room"))
        assertEquals(BluetoothDeviceIcon.Speaker, bluetoothIconFor(1064, 1024, null))
        assertEquals(BluetoothDeviceIcon.Car, bluetoothIconFor(1056, 1024, "Car audio"))
        assertEquals(BluetoothDeviceIcon.Watch, bluetoothIconFor(1796, 1792, null))
    }

    @Test
    fun `the name decides when the class is wrong or missing`() {
        val named = mapOf(
            "Mi Smart Band 8" to BluetoothDeviceIcon.Watch,
            "MiBand8" to BluetoothDeviceIcon.Watch,
            "Galaxy Watch6" to BluetoothDeviceIcon.Watch,
            "Dacia" to BluetoothDeviceIcon.Car,
            "MEDIA NAV" to BluetoothDeviceIcon.Car,
            "Škoda Octavia" to BluetoothDeviceIcon.Car,
            "SKODA_BT 4021" to BluetoothDeviceIcon.Car,
            "My Car" to BluetoothDeviceIcon.Car,
            "BT RADIO" to BluetoothDeviceIcon.Car,
            "AirPods Pro" to BluetoothDeviceIcon.Earbuds,
            "AirPods Max" to BluetoothDeviceIcon.Headphones,
            "Pixel Buds" to BluetoothDeviceIcon.Earbuds,
            "Moje sluchátka" to BluetoothDeviceIcon.Headphones,
            "Słuchawki" to BluetoothDeviceIcon.Headphones,
            "Sony WH-1000XM5" to BluetoothDeviceIcon.Headphones,
            "USB Headset" to BluetoothDeviceIcon.Headphones,
            "Kitchen speaker" to BluetoothDeviceIcon.Speaker,
            "DualSense Wireless Controller" to BluetoothDeviceIcon.Gamepad,
        )

        named.forEach { (name, icon) ->
            assertEquals(name, icon, bluetoothIconFor(0, 0, name))
            assertEquals(name, icon, bluetoothIconFor(1032, 1024, name))
        }
    }

    @Test
    fun `a radio is a car unless it reports itself as a speaker`() {
        assertEquals(BluetoothDeviceIcon.Car, bluetoothIconFor(1032, 1024, "Radio"))
        assertEquals(BluetoothDeviceIcon.Speaker, bluetoothIconFor(1044, 1024, "Kitchen Radio"))
        assertEquals(BluetoothDeviceIcon.Car, bluetoothIconFor(1044, 1024, "Car Radio"))
    }

    @Test
    fun `short words count only as whole words`() {
        listOf("Audio Pro", "Scarlett", "Bandwidth", "Autumn", "Oscar", "").forEach { name ->
            assertEquals(name, BluetoothDeviceIcon.Generic, bluetoothIconFor(0, 0, name))
        }
    }

    @Test
    fun `a phone or a computer stays one whatever its name says`() {
        assertEquals(BluetoothDeviceIcon.Phone, bluetoothIconFor(524, 512, "Car phone"))
        assertEquals(BluetoothDeviceIcon.Computer, bluetoothIconFor(268, 256, "Audi office"))
    }

    @Test
    fun `the name given by the user comes before the advertised one`() {
        assertEquals(BluetoothDeviceIcon.Car, bluetoothIconFor(1048, 1024, "Pixel Buds", alias = "Auto"))
        assertEquals(BluetoothDeviceIcon.Earbuds, bluetoothIconFor(1048, 1024, "Pixel Buds", alias = "Moje"))
    }

    @Test
    fun `peripherals and toys map to keyboard mouse and gamepad`() {
        assertEquals(BluetoothDeviceIcon.Keyboard, bluetoothIconFor(1344, 1280, null))
        assertEquals(BluetoothDeviceIcon.Keyboard, bluetoothIconFor(1472, 1280, null))
        assertEquals(BluetoothDeviceIcon.Mouse, bluetoothIconFor(1408, 1280, null))
        assertEquals(BluetoothDeviceIcon.Gamepad, bluetoothIconFor(2064, 2048, "Controller"))
        assertEquals(BluetoothDeviceIcon.Gamepad, bluetoothIconFor(2068, 2048, null))
    }

    @Test
    fun `unknown minor class falls back to the major class`() {
        assertEquals(BluetoothDeviceIcon.Phone, bluetoothIconFor(524, 512, null))
        assertEquals(BluetoothDeviceIcon.Computer, bluetoothIconFor(268, 256, null))
        assertEquals(BluetoothDeviceIcon.Watch, bluetoothIconFor(1812, 1792, null))
        assertEquals(BluetoothDeviceIcon.Headphones, bluetoothIconFor(1024, 1024, null))
        assertEquals(BluetoothDeviceIcon.Generic, bluetoothIconFor(0, 0, null))
        assertEquals(BluetoothDeviceIcon.Generic, bluetoothIconFor(2304, 2304, null))
    }

    @Test
    fun `picker offers seven icons that are easy to tell apart`() {
        assertEquals(
            listOf(
                BluetoothDeviceIcon.Earbuds,
                BluetoothDeviceIcon.Headphones,
                BluetoothDeviceIcon.Watch,
                BluetoothDeviceIcon.Speaker,
                BluetoothDeviceIcon.Car,
                BluetoothDeviceIcon.Gamepad,
                BluetoothDeviceIcon.Generic,
            ),
            BluetoothDeviceIcon.pickerOrder,
        )
    }

    @Test
    fun `alias wins over the advertised name and long names shorten`() {
        assertEquals("Sluchátka", bluetoothDisplayName("Sluchátka", "WH-1000XM5"))
        assertEquals("WH-1000XM5", bluetoothDisplayName(null, "WH-1000XM5"))
        assertEquals("WH-1000XM5", bluetoothDisplayName("  ", "WH-1000XM5"))
        assertNull(bluetoothDisplayName(null, null))
        assertNull(bluetoothDisplayName("", " "))
        val shortened = bluetoothDisplayName(null, "A very long vendor device name", maxLength = 18)
        assertEquals(18, shortened?.length)
        assertTrue(shortened!!.endsWith("…"))
    }

    @Test
    fun `unknown battery stays hidden and known levels pass through`() {
        assertNull(bluetoothBatteryPercent(-1))
        assertNull(bluetoothBatteryPercent(101))
        assertEquals(0, bluetoothBatteryPercent(0))
        assertEquals(64, bluetoothBatteryPercent(64))
        assertEquals(100, bluetoothBatteryPercent(100))
    }
}
