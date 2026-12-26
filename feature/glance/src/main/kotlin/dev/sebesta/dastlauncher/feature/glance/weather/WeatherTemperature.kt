package dev.sebesta.dastlauncher.feature.glance.weather

import java.util.Locale
import kotlin.math.roundToInt

internal fun temperatureText(
    celsius: Double,
    unit: WeatherUnit,
    locale: Locale = Locale.getDefault(),
): String {
    val fahrenheit = when (unit) {
        WeatherUnit.Celsius -> false
        WeatherUnit.Fahrenheit -> true
        WeatherUnit.Auto -> locale.country in FAHRENHEIT_COUNTRIES
    }
    return if (fahrenheit) {
        "${(celsius * FAHRENHEIT_RATIO + FAHRENHEIT_OFFSET).roundToInt()} °F"
    } else {
        "${celsius.roundToInt()} °C"
    }
}

private val FAHRENHEIT_COUNTRIES = setOf("US", "LR", "MM")
private const val FAHRENHEIT_RATIO = 9.0 / 5.0
private const val FAHRENHEIT_OFFSET = 32.0
