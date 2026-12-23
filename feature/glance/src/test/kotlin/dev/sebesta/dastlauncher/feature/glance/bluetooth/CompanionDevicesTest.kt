package dev.sebesta.dastlauncher.feature.glance.bluetooth

import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.data.notifications.CompanionBattery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CompanionDevicesTest {
    private val band = BluetoothDeviceSnapshot("AA", "HUAWEI Band 10-1A2", deviceClass = 0, majorClass = 0)
    private val buds = BluetoothDeviceSnapshot("BB", "Pixel Buds", deviceClass = 1048, majorClass = 1024)

    private fun percents(
        devices: List<BluetoothDeviceSnapshot>,
        vararg batteries: CompanionBattery,
        overrides: Map<String, BluetoothDeviceOverride> = emptyMap(),
    ) = devices.withCompanions(batteries.toList(), overrides).map { it.batteryPercent }

    @Test
    fun theBatteryGoesToTheDeviceOfTheSameName() {
        assertEquals(listOf(80, null), percents(listOf(band, buds), CompanionBattery("HUAWEI Band 10-1A2", 80)))
        assertEquals(listOf(80, null), percents(listOf(band, buds), CompanionBattery("Huawei Band 10", 80)))
    }

    @Test
    fun theOwnNameOfTheUserMatchesToo() {
        val named = mapOf("AA" to BluetoothDeviceOverride(alias = "Moje hodinky"))
        val other = CompanionBattery("Scale", 10)

        assertEquals(
            listOf(80, 10),
            percents(listOf(band), CompanionBattery("moje hodinky", 80), other, overrides = named),
        )
    }

    @Test
    fun aRenamedWatchIsFoundWhenItIsTheOnlyOne() {
        assertEquals(listOf(80, null), percents(listOf(band, buds), CompanionBattery("Wrist", 80)))
    }

    @Test
    fun aBandThatAndroidDoesNotListStandsOnItsOwn() {
        val shown = bluetoothGlanceDevice(
            enabled = true,
            connected = listOf(buds).withCompanions(listOf(CompanionBattery("HUAWEI Band 10", 80)), emptyMap()),
            overrides = emptyMap(),
            pinnedAddress = null,
        )

        assertEquals("HUAWEI Band 10", shown?.displayName)
        assertEquals(BluetoothDeviceIcon.Watch, shown?.icon)
        assertEquals(80, shown?.batteryPercent)
    }

    @Test
    fun aBandKeepsItsAddressWithoutCarryingItsName() {
        fun address(percent: Int) = emptyList<BluetoothDeviceSnapshot>()
            .withCompanions(listOf(CompanionBattery("Danova Band 10", percent)), emptyMap()).single().address

        assertEquals(address(80), address(12))
        assertFalse(address(80).contains("band", ignoreCase = true))
    }

    @Test
    fun aBatteryThatFitsNoDeviceIsNotGuessed() {
        val second = band.copy(address = "CC", name = "Galaxy Watch")

        assertEquals(listOf(null, null, 80), percents(listOf(band, second), CompanionBattery("Wrist", 80)))
        assertEquals(listOf(null, 80), percents(listOf(buds), CompanionBattery("Wrist", 80)))
    }

    @Test
    fun whatTheDeviceReportsItselfComesFirst() {
        assertEquals(
            listOf(64),
            percents(listOf(band.copy(batteryPercent = 64)), CompanionBattery("Huawei Band 10", 80)),
        )
    }
}
