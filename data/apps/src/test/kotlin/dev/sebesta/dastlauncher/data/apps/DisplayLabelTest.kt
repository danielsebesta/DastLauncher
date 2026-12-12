package dev.sebesta.dastlauncher.data.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayLabelTest {
    @Test
    fun cleansLabels() {
        val cases = listOf(
            "  Maps \t" to "Maps",
            "Google\nMaps" to "Google Maps",
            "‎Bank‏" to "Bank",
            "Zero​width" to "Zerowidth",
            "⁦Signal⁩" to "Signal",
            " ​\n " to "com.example.app",
            "" to "com.example.app",
            "Čtečka 😀" to "Čtečka 😀",
        )

        cases.forEach { (raw, expected) -> assertEquals(raw, expected, displayLabel(raw, "com.example.app")) }
    }
}
