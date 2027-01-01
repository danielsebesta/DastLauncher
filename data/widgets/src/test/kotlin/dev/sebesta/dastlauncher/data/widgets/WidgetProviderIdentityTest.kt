package dev.sebesta.dastlauncher.data.widgets

import org.junit.Assert.assertThrows
import org.junit.Test

class WidgetProviderIdentityTest {
    @Test
    fun rejectsABlankPackageName() {
        assertThrows(IllegalArgumentException::class.java) {
            WidgetProviderIdentity(packageName = " ", className = "com.example.weather.WeatherWidget")
        }
    }
}
