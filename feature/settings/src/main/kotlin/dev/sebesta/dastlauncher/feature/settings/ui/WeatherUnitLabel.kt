package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherUnit
import dev.sebesta.dastlauncher.feature.settings.R

@StringRes
internal fun WeatherUnit.labelRes(): Int = when (this) {
    WeatherUnit.Auto -> R.string.settings_weather_unit_auto
    WeatherUnit.Celsius -> R.string.settings_weather_unit_celsius
    WeatherUnit.Fahrenheit -> R.string.settings_weather_unit_fahrenheit
}
