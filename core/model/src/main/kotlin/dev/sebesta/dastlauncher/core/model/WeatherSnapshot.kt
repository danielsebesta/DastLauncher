package dev.sebesta.dastlauncher.core.model

/**
 * Weather pushed by an external provider app (the launcher itself stays
 * strict-offline and never fetches weather). The provider sends an explicit
 * intent with a JSON payload; the Android layer parses JSON into
 * [WeatherPayload] and this pure model decides whether it may be shown.
 * Payload data is untrusted: display only, never acted on, never backed up
 * or logged, and no coordinates are accepted at all.
 */
enum class WeatherCondition {
    Clear,
    Cloudy,
    Rain,
    Snow,
    Storm,
    Fog,
    ;

    companion object {
        fun fromWireName(name: String?): WeatherCondition? = when (name?.lowercase()) {
            "clear" -> Clear
            "cloudy" -> Cloudy
            "rain" -> Rain
            "snow" -> Snow
            "storm" -> Storm
            "fog" -> Fog
            else -> null
        }
    }
}

/** Raw fields as parsed from the provider payload, before validation. */
data class WeatherPayload(
    val version: Int?,
    val timestampEpochMs: Long?,
    val temperatureC: Double?,
    val conditionName: String?,
    val locationLabel: String? = null,
    val tempMinC: Double? = null,
    val tempMaxC: Double? = null,
    val precipProbabilityPercent: Int? = null,
)

/** A validated snapshot that is safe to cache and show in the glance. */
data class WeatherSnapshot(
    val timestampEpochMs: Long,
    val temperatureC: Double,
    val condition: WeatherCondition,
    val locationLabel: String?,
    val tempMinC: Double?,
    val tempMaxC: Double?,
    val precipProbabilityPercent: Int?,
) {
    /** Stale data is hidden silently rather than shown as current. */
    fun isFresh(nowEpochMs: Long): Boolean {
        val ageMs = nowEpochMs - timestampEpochMs
        return ageMs in -MAX_FUTURE_SKEW_MS..MAX_AGE_MS
    }

    companion object {
        const val MAX_AGE_MS: Long = 3L * 60L * 60L * 1000L
        const val MAX_FUTURE_SKEW_MS: Long = 60L * 60L * 1000L
    }
}

object WeatherValidator {
    const val SUPPORTED_VERSION: Int = 1
    const val MAX_PAYLOAD_BYTES: Int = 64 * 1024
    const val MAX_LOCATION_LABEL_CHARS: Int = 64
    const val MIN_TEMPERATURE_C: Double = -60.0
    const val MAX_TEMPERATURE_C: Double = 60.0
    private const val MAX_PERCENT: Int = 100

    /**
     * Returns the snapshot to cache, or null to drop the payload silently.
     * [payloadBytes] is the UTF-8 size of the raw JSON extra.
     * [expectedToken] is the optional shared token from settings; when set,
     * [providedToken] must match it exactly.
     */
    fun validate(
        payload: WeatherPayload,
        payloadBytes: Int,
        nowEpochMs: Long,
        expectedToken: String? = null,
        providedToken: String? = null,
    ): WeatherSnapshot? {
        if (!passesGate(payload, payloadBytes, expectedToken, providedToken)) return null
        val timestamp = payload.timestampEpochMs ?: return null
        if (timestamp - nowEpochMs > WeatherSnapshot.MAX_FUTURE_SKEW_MS) return null
        val temperature = payload.temperatureC?.takeIf(::isPlausibleTemperature) ?: return null
        val condition = WeatherCondition.fromWireName(payload.conditionName) ?: return null
        val range = TemperatureRange.of(payload.tempMinC, payload.tempMaxC, ::isPlausibleTemperature) ?: return null
        val precip = payload.precipProbabilityPercent?.also { if (it !in 0..MAX_PERCENT) return null }
        return WeatherSnapshot(
            timestampEpochMs = timestamp,
            temperatureC = temperature,
            condition = condition,
            locationLabel = sanitiseLabel(payload.locationLabel),
            tempMinC = range.min,
            tempMaxC = range.max,
            precipProbabilityPercent = precip,
        )
    }

    private fun passesGate(
        payload: WeatherPayload,
        payloadBytes: Int,
        expectedToken: String?,
        providedToken: String?,
    ): Boolean = payloadBytes in 1..MAX_PAYLOAD_BYTES &&
        (expectedToken == null || constantTimeEquals(expectedToken, providedToken)) &&
        payload.version == SUPPORTED_VERSION

    private class TemperatureRange(val min: Double?, val max: Double?) {
        companion object {
            /** Null when a bound is implausible or the bounds are inverted; absent bounds are fine. */
            fun of(min: Double?, max: Double?, plausible: (Double) -> Boolean): TemperatureRange? {
                val valid = (min == null || plausible(min)) && (max == null || plausible(max)) &&
                    !(min != null && max != null && min > max)
                return if (valid) TemperatureRange(min, max) else null
            }
        }
    }

    private fun isPlausibleTemperature(value: Double): Boolean =
        value.isFinite() && value in MIN_TEMPERATURE_C..MAX_TEMPERATURE_C

    /**
     * Labels are provider-controlled text shown in the glance: strip control
     * and bidi-override characters, collapse whitespace, cap the length.
     */
    private fun sanitiseLabel(raw: String?): String? {
        val cleaned = raw
            ?.filterNot { it.isISOControl() || it in BIDI_OVERRIDES }
            ?.replace(WHITESPACE_RUN, " ")
            ?.trim()
            ?.take(MAX_LOCATION_LABEL_CHARS)
            ?.trim()
        return cleaned?.takeIf { it.isNotEmpty() }
    }

    private fun constantTimeEquals(expected: String, provided: String?): Boolean {
        if (provided == null) return false
        var diff = expected.length xor provided.length
        val limit = maxOf(expected.length, provided.length)
        for (i in 0 until limit) {
            val a = if (i < expected.length) expected[i].code else 0
            val b = if (i < provided.length) provided[i].code else 0
            diff = diff or (a xor b)
        }
        return diff == 0
    }

    private val WHITESPACE_RUN = Regex("\\s+")
    private val BIDI_OVERRIDES = setOf(
        '\u202A', '\u202B', '\u202C', '\u202D', '\u202E',
        '\u2066', '\u2067', '\u2068', '\u2069',
    )
}
