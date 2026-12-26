package dev.sebesta.dastlauncher.feature.glance.weather

import dev.sebesta.dastlauncher.core.model.WeatherPayload
import dev.sebesta.dastlauncher.core.model.WeatherValidator

object WeatherGate {
    fun accept(
        json: String?,
        providedToken: String?,
        state: WeatherSettingsState,
        expectedToken: String?,
        nowEpochMs: Long,
    ): AcceptedWeather? {
        if (!state.enabled || json.isNullOrEmpty()) return null
        val bytes = json.toByteArray(Charsets.UTF_8).size
        if (bytes > WeatherValidator.MAX_PAYLOAD_BYTES) return null
        val fields = WeatherJson.parse(json) ?: return null
        val provider = fields.string("provider")?.trim()?.takeIf { it.isNotEmpty() }
        val trusted = state.providerPackage
        if (trusted != null && provider != trusted) return null
        val payload = WeatherPayload(
            version = fields.int("version"),
            timestampEpochMs = fields.long("timestamp"),
            temperatureC = fields.double("temperatureC"),
            conditionName = fields.string("condition"),
            locationLabel = fields.string("locationLabel"),
            tempMinC = fields.double("tempMinC"),
            tempMaxC = fields.double("tempMaxC"),
            precipProbabilityPercent = fields.int("precipProbability"),
        )
        val snapshot = WeatherValidator.validate(
            payload = payload,
            payloadBytes = bytes,
            nowEpochMs = nowEpochMs,
            expectedToken = expectedToken,
            providedToken = providedToken,
        ) ?: return null
        return AcceptedWeather(snapshot, provider ?: trusted)
    }
}
