package dev.sebesta.dastlauncher.feature.glance

import org.junit.Assert.assertEquals
import org.junit.Test

class BatteryIconTest {
    @Test
    fun theIconFillsWithTheCharge() {
        assertEquals(R.drawable.glance_ic_battery_0, batteryIcon(0))
        assertEquals(R.drawable.glance_ic_battery_1, batteryIcon(15))
        assertEquals(R.drawable.glance_ic_battery_3, batteryIcon(43))
        assertEquals(R.drawable.glance_ic_battery_5, batteryIcon(68))
        assertEquals(R.drawable.glance_ic_battery_full, batteryIcon(97))
        assertEquals(R.drawable.glance_ic_battery_full, batteryIcon(100))
    }

    @Test
    fun aReadingOutOfRangeStaysOnTheScale() {
        assertEquals(R.drawable.glance_ic_battery_0, batteryIcon(-1))
        assertEquals(R.drawable.glance_ic_battery_full, batteryIcon(140))
    }
}
