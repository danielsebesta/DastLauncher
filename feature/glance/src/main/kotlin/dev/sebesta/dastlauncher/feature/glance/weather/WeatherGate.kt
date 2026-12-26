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
        if (json.isNullOrEmpty()) return null
        val bytes = json.toByteArray(Charsets.UTF_8).size
        if (bytes > WeatherValidator.MAX_PAYLOAD_BYTES) return null
        val fields = WeatherJson.parse(json) ?: return null
        val provider = fields.string("provider")?.trim()?.takeIf { it.isNotEmpty() }
        if (!isTrusted(state, provider)) return null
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
        return acceptPayload(payload, bytes, provider, providedToken, state, expectedToken, nowEpochMs)
    }

    fun acceptShared(
        payload: WeatherPayload,
        payloadBytes: Int,
        providedToken: String?,
        state: WeatherSettingsState,
        expectedToken: String?,
        nowEpochMs: Long,
    ): AcceptedWeather? =
        acceptPayload(
            payload,
            payloadBytes,
            null,
            providedToken,
            state,
            expectedToken,
            nowEpochMs,
            WeatherValidator.MAX_SHARED_PAYLOAD_BYTES,
        )

    @Suppress("LongParameterList")
    private fun acceptPayload(
        payload: WeatherPayload,
        payloadBytes: Int,
        provider: String?,
        providedToken: String?,
        state: WeatherSettingsState,
        expectedToken: String?,
        nowEpochMs: Long,
        maxPayloadBytes: Int = WeatherValidator.MAX_PAYLOAD_BYTES,
    ): AcceptedWeather? {
        if (!state.enabled) return null
        if (!isTrusted(state, provider)) return null
        val snapshot = WeatherValidator.validate(
            payload = payload,
            payloadBytes = payloadBytes,
            nowEpochMs = nowEpochMs,
            expectedToken = expectedToken,
            providedToken = providedToken,
            maxPayloadBytes = maxPayloadBytes,
        ) ?: return null
        return AcceptedWeather(snapshot, provider ?: state.providerPackage)
    }

    private fun isTrusted(state: WeatherSettingsState, provider: String?): Boolean {
        val trusted = state.providerPackage ?: return true
        return provider == trusted
    }
}
