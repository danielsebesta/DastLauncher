package dev.sebesta.dastlauncher.feature.glance.weather

object WeatherProtocol {
    const val ACTION = "dev.sebesta.dastlauncher.action.WEATHER_UPDATE"
    const val EXTRA_JSON = "weatherJson"
    const val EXTRA_TOKEN = "weatherToken"
    const val RECEIVER_CLASS =
        "dev.sebesta.dastlauncher.feature.glance.weather.WeatherUpdateReceiver"
}
