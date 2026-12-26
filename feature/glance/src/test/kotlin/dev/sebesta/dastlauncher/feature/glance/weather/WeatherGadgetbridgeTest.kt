package dev.sebesta.dastlauncher.feature.glance.weather

import dev.sebesta.dastlauncher.core.model.WeatherCondition
import dev.sebesta.dastlauncher.core.model.WeatherValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPOutputStream

class WeatherGadgetbridgeTest {
    private val now = 1_766_736_000_000L
    private val nowSeconds = now / 1_000L

    private fun spec(
        code: Int = 803,
        condition: String = "broken clouds",
        timestamp: Long = nowSeconds,
    ): String = """{"timestamp":$timestamp,"location":"Klatovy","currentTemp":277.65,""" +
        """"todayMinTemp":274.15,"todayMaxTemp":281.15,"currentCondition":"$condition",""" +
        """"currentConditionCode":$code,"currentHumidity":79,"windSpeed":5.75,"windDirection":290}"""

    private fun gzip(text: String): ByteArray {
        val out = ByteArrayOutputStream()
        GZIPOutputStream(out).use { it.write(text.toByteArray(Charsets.UTF_8)) }
        return out.toByteArray()
    }

    @Test
    fun weatherSpecIsConvertedToCelsiusAndMilliseconds() {
        val incoming = WeatherGadgetbridge.fromJson(spec())!!
        assertEquals(now, incoming.payload.timestampEpochMs)
        assertEquals(4.5, incoming.payload.temperatureC!!, 0.001)
        assertEquals(1.0, incoming.payload.tempMinC!!, 0.001)
        assertEquals(8.0, incoming.payload.tempMaxC!!, 0.001)
        assertEquals("cloudy", incoming.payload.conditionName)
        assertEquals("Klatovy", incoming.payload.locationLabel)
        assertEquals(1, incoming.payload.version)
    }

    @Test
    fun openWeatherMapCodesMapToTheWireConditions() {
        val cases = mapOf(
            200 to "storm",
            232 to "storm",
            301 to "rain",
            501 to "rain",
            601 to "snow",
            622 to "snow",
            741 to "fog",
            781 to "fog",
            800 to "clear",
            801 to "cloudy",
            804 to "cloudy",
        )
        for ((code, expected) in cases) {
            val condition = WeatherGadgetbridge.fromJson(spec(code = code))?.payload?.conditionName
            assertEquals("code $code", expected, condition ?: "none")
        }
        assertEquals("cloudy", WeatherGadgetbridge.fromJson(spec(code = 1))?.payload?.conditionName)
        assertNull(WeatherGadgetbridge.fromJson(spec(code = 0, condition = "weather")))
    }

    @Test
    fun conditionTextIsUsedWhenTheCodeIsUnknown() {
        val rain = spec(code = 0, condition = "broken clouds, Rain in 25 mins")
        assertEquals("rain", WeatherGadgetbridge.fromJson(rain)?.payload?.conditionName)
        val thunder = spec(code = 0, condition = "Thunderstorm nearby")
        assertEquals("storm", WeatherGadgetbridge.fromJson(thunder)?.payload?.conditionName)
    }

    @Test
    fun arraysUseTheFirstLocationAndGzipIsAccepted() {
        val array = "[${spec()},${spec(code = 800)}]"
        assertEquals("Klatovy", WeatherGadgetbridge.fromJson(array)?.payload?.locationLabel)
        assertEquals("cloudy", WeatherGadgetbridge.fromJson(array)?.payload?.conditionName)
        val gzipped = WeatherGadgetbridge.fromGzip(gzip(array))
        assertEquals("Klatovy", gzipped?.payload?.locationLabel)
        assertEquals("cloudy", gzipped?.payload?.conditionName)
    }

    @Test
    fun malformedAndOversizedPayloadsAreDropped() {
        assertNull(WeatherGadgetbridge.fromJson(null))
        assertNull(WeatherGadgetbridge.fromJson(""))
        assertNull(WeatherGadgetbridge.fromJson("{not json"))
        assertNull(WeatherGadgetbridge.fromJson("""{"location":"Klatovy"}"""))
        assertNull(WeatherGadgetbridge.fromGzip(ByteArray(0)))
        assertNull(WeatherGadgetbridge.fromGzip(byteArrayOf(1, 2, 3)))
        val many = (0..40).joinToString(",", prefix = "[", postfix = "]") { spec() }
        assertNull(WeatherGadgetbridge.fromGzip(gzip(many + " ".repeat(300_000))))
    }

    @Test
    fun forecastLadenSharedPayloadIsAcceptedUpToTheSharedCap() {
        val hourly = (0 until 450).joinToString(",") { hour ->
            """{"timestamp":${nowSeconds + hour * 3600},"temp":279,"conditionCode":804,"humidity":81,""" +
                """"windSpeed":5.1,"windDirection":155,"uvIndex":0.05,"precipProbability":0,""" +
                """"dewPoint":276,"pressure":1030.2,"cloudCover":100}"""
        }
        val json = """{"timestamp":$nowSeconds,"location":"Brno","currentTemp":279,""" +
            """"currentConditionCode":804,"currentCondition":"Overcast","currentHumidity":81,""" +
            """"todayMaxTemp":279,"todayMinTemp":277,"windSpeed":5.148,"windDirection":155,""" +
            """"uvIndex":0.05,"precipProbability":0,"dewPoint":276,"pressure":1030.2,"cloudCover":100,""" +
            """"visibility":13260.0,"feelsLikeTemp":277,"latitude":49.19522,"longitude":16.60796,""" +
            """"hourly":[$hourly]}"""
        val incoming = WeatherGadgetbridge.fromJson(json)!!
        assertTrue(incoming.payloadBytes > WeatherValidator.MAX_PAYLOAD_BYTES)
        assertTrue(incoming.payloadBytes <= WeatherValidator.MAX_SHARED_PAYLOAD_BYTES)
        assertEquals(now, incoming.payload.timestampEpochMs)
        assertEquals(5.85, incoming.payload.temperatureC!!, 0.001)
        assertEquals("cloudy", incoming.payload.conditionName)
        assertEquals("Brno", incoming.payload.locationLabel)
        assertEquals(3.85, incoming.payload.tempMinC!!, 0.001)
        assertEquals(5.85, incoming.payload.tempMaxC!!, 0.001)
        val on = WeatherSettingsState(enabled = true)
        val accepted = WeatherGate.acceptShared(
            payload = incoming.payload,
            payloadBytes = incoming.payloadBytes,
            providedToken = null,
            state = on,
            expectedToken = null,
            nowEpochMs = now,
        )
        assertEquals(WeatherCondition.Cloudy, accepted?.snapshot?.condition)
        assertEquals("Brno", accepted?.snapshot?.locationLabel)
        assertNull(
            WeatherGate.acceptShared(
                incoming.payload,
                WeatherValidator.MAX_SHARED_PAYLOAD_BYTES + 1,
                null,
                on,
                null,
                now,
            ),
        )
    }

    @Test
    fun sharedPayloadPassesTheSameGateAsOurOwnProtocol() {
        val incoming = WeatherGadgetbridge.fromJson(spec())!!
        val on = WeatherSettingsState(enabled = true)
        val accepted = WeatherGate.acceptShared(
            payload = incoming.payload,
            payloadBytes = incoming.payloadBytes,
            providedToken = null,
            state = on,
            expectedToken = null,
            nowEpochMs = now,
        )
        assertEquals(WeatherCondition.Cloudy, accepted?.snapshot?.condition)
        assertEquals(4.5, accepted?.snapshot?.temperatureC ?: 0.0, 0.001)
        assertNull(
            WeatherGate.acceptShared(
                incoming.payload,
                incoming.payloadBytes,
                null,
                WeatherSettingsState(),
                null,
                now,
            ),
        )
        val pinned = on.copy(providerPackage = "org.example.weather")
        assertNull(
            WeatherGate.acceptShared(incoming.payload, incoming.payloadBytes, null, pinned, null, now),
        )
        assertNull(
            WeatherGate.acceptShared(incoming.payload, incoming.payloadBytes, null, on, "secret", now),
        )
    }
}
