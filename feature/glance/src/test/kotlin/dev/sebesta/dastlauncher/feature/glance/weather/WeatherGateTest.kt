package dev.sebesta.dastlauncher.feature.glance.weather

import dev.sebesta.dastlauncher.core.model.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class WeatherGateTest {
    private val now = 1_766_736_000_000L
    private val on = WeatherSettingsState(enabled = true, providerPackage = "org.example.weather")

    private fun json(extra: String = ""): String =
        """{"version":1,"timestamp":$now,"temperatureC":4.5,"condition":"rain",""" +
            """"provider":"org.example.weather","locationLabel":"Klatovy"$extra}"""

    @Test
    fun validPayloadIsAcceptedWithUnknownFieldsIgnored() {
        val accepted = WeatherGate.accept(
            json(""","future":{"nested":[1,2]},"note":"x""""),
            providedToken = null,
            state = on,
            expectedToken = null,
            nowEpochMs = now,
        )
        assertEquals(WeatherCondition.Rain, accepted?.snapshot?.condition)
        assertEquals("Klatovy", accepted?.snapshot?.locationLabel)
        assertEquals("org.example.weather", accepted?.providerPackage)
    }

    @Test
    fun offByDefaultDropsEverything() {
        assertNull(WeatherGate.accept(json(), null, WeatherSettingsState(), null, now))
    }

    @Test
    fun wrongProviderAndWrongTokenAreDropped() {
        val other = json().replace("org.example.weather", "org.other.app")
        assertNull(WeatherGate.accept(other, null, on, null, now))
        assertNull(WeatherGate.accept(json(), "wrong", on, "secret", now))
        assertNull(WeatherGate.accept(json(), null, on, "secret", now))
        val accepted = WeatherGate.accept(json(), "secret", on, "secret", now)
        assertEquals(4.5, accepted?.snapshot?.temperatureC)
    }

    @Test
    fun malformedAndOversizedPayloadsAreDropped() {
        assertNull(WeatherGate.accept("{not json", null, on, null, now))
        assertNull(WeatherGate.accept("""{"version":1}""", null, on, null, now))
        val big = json(""","pad":"${"x".repeat(70_000)}"""")
        assertNull(WeatherGate.accept(big, null, on, null, now))
        val wrongType = json().replace("4.5", "\"warm\"")
        assertNull(WeatherGate.accept(wrongType, null, on, null, now))
    }

    @Test
    fun staleSnapshotIsHiddenAtTheThreeHourBoundary() {
        val accepted = WeatherGate.accept(json(), null, on, null, now)!!
        val state = on.copy(snapshot = accepted.snapshot)
        val threeHours = 3L * 60 * 60 * 1000
        assertEquals(accepted.snapshot, state.shownSnapshot(now + threeHours))
        assertNull(state.shownSnapshot(now + threeHours + 1))
        assertNull(state.copy(enabled = false).shownSnapshot(now))
    }

    @Test
    fun temperatureTextFollowsUnitAndLocale() {
        assertEquals("5 °C", temperatureText(4.6, WeatherUnit.Celsius))
        assertEquals("41 °F", temperatureText(5.0, WeatherUnit.Fahrenheit))
        assertEquals("41 °F", temperatureText(5.0, WeatherUnit.Auto, Locale.US))
        assertEquals("5 °C", temperatureText(5.0, WeatherUnit.Auto, Locale.forLanguageTag("cs-CZ")))
        assertEquals("-3 °C", temperatureText(-3.4, WeatherUnit.Celsius))
    }
}
