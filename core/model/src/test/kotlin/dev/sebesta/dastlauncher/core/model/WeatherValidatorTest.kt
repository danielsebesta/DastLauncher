package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherValidatorTest {
    private val now = 1_700_000_000_000L

    private fun payload(
        version: Int? = 1,
        timestamp: Long? = now,
        temperature: Double? = 4.5,
        condition: String? = "rain",
        label: String? = "Klatovy",
        tempMin: Double? = 1.0,
        tempMax: Double? = 7.0,
        precip: Int? = 80,
    ) = WeatherPayload(version, timestamp, temperature, condition, label, tempMin, tempMax, precip)

    @Test
    fun validPayloadIsAccepted() {
        val snapshot = WeatherValidator.validate(payload(), payloadBytes = 128, nowEpochMs = now)
        assertEquals(WeatherCondition.Rain, snapshot?.condition)
        assertEquals("Klatovy", snapshot?.locationLabel)
        assertTrue(snapshot!!.isFresh(now))
    }

    @Test
    fun oversizedOrEmptyPayloadIsDropped() {
        assertNull(WeatherValidator.validate(payload(), payloadBytes = 0, nowEpochMs = now))
        assertNull(
            WeatherValidator.validate(
                payload(),
                payloadBytes = WeatherValidator.MAX_PAYLOAD_BYTES + 1,
                nowEpochMs = now,
            ),
        )
    }

    @Test
    fun sharedCapAdmitsForecastLadenPayloadsButStillBoundsThem() {
        val overOwnCap = WeatherValidator.MAX_PAYLOAD_BYTES + 1
        assertNull(WeatherValidator.validate(payload(), overOwnCap, now))
        assertTrue(
            WeatherValidator.validate(
                payload(),
                overOwnCap,
                now,
                maxPayloadBytes = WeatherValidator.MAX_SHARED_PAYLOAD_BYTES,
            ) != null,
        )
        assertNull(
            WeatherValidator.validate(
                payload(),
                WeatherValidator.MAX_SHARED_PAYLOAD_BYTES + 1,
                now,
                maxPayloadBytes = WeatherValidator.MAX_SHARED_PAYLOAD_BYTES,
            ),
        )
    }

    @Test
    fun unknownVersionAndConditionAreDropped() {
        assertNull(WeatherValidator.validate(payload(version = 2), 128, now))
        assertNull(WeatherValidator.validate(payload(condition = "hail"), 128, now))
        assertNull(WeatherValidator.validate(payload(condition = null), 128, now))
    }

    @Test
    fun implausibleTemperaturesAreDropped() {
        assertNull(WeatherValidator.validate(payload(temperature = 61.0), 128, now))
        assertNull(WeatherValidator.validate(payload(temperature = Double.NaN), 128, now))
        assertNull(WeatherValidator.validate(payload(tempMin = 9.0, tempMax = 2.0), 128, now))
    }

    @Test
    fun precipOutOfRangeIsDropped() {
        assertNull(WeatherValidator.validate(payload(precip = 101), 128, now))
        assertNull(WeatherValidator.validate(payload(precip = -1), 128, now))
    }

    @Test
    fun farFutureTimestampIsDroppedAndStaleIsNotFresh() {
        assertNull(WeatherValidator.validate(payload(timestamp = now + 2 * 60 * 60 * 1000L), 128, now))
        val old = WeatherValidator.validate(payload(timestamp = now - 4 * 60 * 60 * 1000L), 128, now)
        assertFalse(old!!.isFresh(now))
    }

    @Test
    fun tokenMustMatchWhenConfigured() {
        assertNull(
            WeatherValidator.validate(payload(), 128, now, expectedToken = "secret", providedToken = null),
        )
        assertNull(
            WeatherValidator.validate(payload(), 128, now, expectedToken = "secret", providedToken = "wrong"),
        )
        assertTrue(
            WeatherValidator.validate(payload(), 128, now, expectedToken = "secret", providedToken = "secret") != null,
        )
    }

    @Test
    fun labelIsSanitisedAndCapped() {
        val snapshot = WeatherValidator.validate(
            payload(label = "  Kla\u202Etovy\n  " + "x".repeat(100)),
            payloadBytes = 128,
            nowEpochMs = now,
        )
        assertEquals(WeatherValidator.MAX_LOCATION_LABEL_CHARS, snapshot?.locationLabel?.length)
        assertFalse(snapshot!!.locationLabel!!.contains('\u202E'))
        assertNull(WeatherValidator.validate(payload(label = "   "), 128, now)?.locationLabel)
    }
}
