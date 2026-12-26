package dev.sebesta.dastlauncher.feature.glance.weather

import android.content.Intent
import dev.sebesta.dastlauncher.core.model.WeatherPayload
import dev.sebesta.dastlauncher.core.model.WeatherValidator
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream

internal object WeatherGadgetbridge {
    const val ACTION = "nodomain.freeyourgadget.gadgetbridge.ACTION_GENERIC_WEATHER"
    const val EXTRA_WEATHER_JSON = "WeatherJson"
    const val EXTRA_SECONDARY_JSON = "WeatherSecondaryJson"
    const val EXTRA_WEATHER_GZ = "WeatherGz"
    private const val KELVIN_OFFSET = 273.15
    private const val MAX_DECOMPRESSED_BYTES = WeatherValidator.MAX_SHARED_PAYLOAD_BYTES
    private const val MAX_TIMESTAMP_IN_SECONDS = 100_000_000_000L
    private const val MILLIS_PER_SECOND = 1_000L
    private const val GUNZIP_BUFFER_BYTES = 8 * 1024
    private const val CLEAR_CODE = 800

    private val STORM_CODES = 200..232
    private val DRIZZLE_CODES = 300..321
    private val RAIN_CODES = 500..531
    private val SNOW_CODES = 600..622
    private val ATMOSPHERE_CODES = 700..781
    private val CLOUD_CODES = 801..804

    private val TEXT_CONDITIONS = listOf(
        "storm" to listOf("thunder", "storm"),
        "snow" to listOf("snow", "sleet", "hail", "blizzard"),
        "rain" to listOf("rain", "drizzle", "shower"),
        "fog" to listOf("fog", "mist", "haze"),
        "clear" to listOf("clear", "sun"),
        "cloudy" to listOf("cloud", "overcast"),
    )

    class Incoming(val payload: WeatherPayload, val payloadBytes: Int)

    fun read(intent: Intent): Incoming? =
        intent.getStringExtra(EXTRA_WEATHER_JSON)?.let(::fromJson)
            ?: intent.getByteArrayExtra(EXTRA_WEATHER_GZ)?.let(::fromGzip)
            ?: intent.getStringExtra(EXTRA_WEATHER_GZ)?.let(::fromJson)
            ?: fromJson(intent.getStringExtra(EXTRA_SECONDARY_JSON))

    fun fromJson(json: String?): Incoming? {
        if (json.isNullOrEmpty()) return null
        val spec = firstSpec(json) ?: return null
        return incomingOf(spec, json.toByteArray(Charsets.UTF_8).size)
    }

    fun fromGzip(gzip: ByteArray?): Incoming? {
        if (gzip == null || gzip.isEmpty()) return null
        return fromJson(gunzip(gzip))
    }

    private fun firstSpec(json: String): WeatherJson? {
        val element = runCatching { Json.parseToJsonElement(json) }.getOrNull()
        val spec = when (element) {
            is JsonObject -> element
            is JsonArray -> element.firstOrNull() as? JsonObject
            else -> null
        } ?: return null
        return WeatherJson.of(spec)
    }

    private fun incomingOf(spec: WeatherJson, payloadBytes: Int): Incoming? {
        val condition = conditionOf(spec) ?: return null
        val temperature = celsius(spec.double("currentTemp")) ?: return null
        val timestamp = timestampEpochMs(spec.long("timestamp")) ?: return null
        val payload = WeatherPayload(
            version = WeatherValidator.SUPPORTED_VERSION,
            timestampEpochMs = timestamp,
            temperatureC = temperature,
            conditionName = condition,
            locationLabel = spec.string("location"),
            tempMinC = celsius(spec.double("todayMinTemp") ?: spec.double("minTemp")),
            tempMaxC = celsius(spec.double("todayMaxTemp") ?: spec.double("maxTemp")),
        )
        return Incoming(payload, payloadBytes)
    }

    private fun celsius(kelvin: Double?): Double? = kelvin?.minus(KELVIN_OFFSET)

    private fun timestampEpochMs(timestamp: Long?): Long? = when {
        timestamp == null -> null
        timestamp > MAX_TIMESTAMP_IN_SECONDS -> timestamp
        else -> timestamp * MILLIS_PER_SECOND
    }

    private fun conditionOf(spec: WeatherJson): String? =
        conditionOfCode(spec.int("currentConditionCode"))
            ?: conditionOfText(spec.string("currentCondition"))

    private fun conditionOfCode(code: Int?): String? {
        val value = code ?: return null
        return when {
            value in STORM_CODES -> "storm"
            value in DRIZZLE_CODES || value in RAIN_CODES -> "rain"
            value in SNOW_CODES -> "snow"
            value in ATMOSPHERE_CODES -> "fog"
            value == CLEAR_CODE -> "clear"
            value in CLOUD_CODES -> "cloudy"
            else -> null
        }
    }

    private fun conditionOfText(text: String?): String? {
        val lowercased = text?.lowercase() ?: return null
        return TEXT_CONDITIONS.firstOrNull { (_, words) -> words.any(lowercased::contains) }?.first
    }

    private fun gunzip(gzip: ByteArray): String? = runCatching {
        GZIPInputStream(ByteArrayInputStream(gzip)).use { stream ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(GUNZIP_BUFFER_BYTES)
            while (out.size() <= MAX_DECOMPRESSED_BYTES) {
                val read = stream.read(buffer)
                if (read < 0) break
                out.write(buffer, 0, read)
            }
            out.toByteArray()
        }
    }.getOrNull()
        ?.takeIf { it.size <= MAX_DECOMPRESSED_BYTES }
        ?.toString(Charsets.UTF_8)
}
