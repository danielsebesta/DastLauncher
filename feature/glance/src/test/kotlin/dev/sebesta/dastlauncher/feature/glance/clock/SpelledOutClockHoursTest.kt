package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "cs-rCZ-w360dp-h800dp-xhdpi")
internal class SpelledOutClockHoursTest {
    @get:Rule
    val compose = createComposeRule()

    private var clock by mutableStateOf("0:00")

    @Test
    fun everyHourReadsAsOneTime() {
        showFace()
        CZECH_HOURS.forEachIndexed { hour, (word, unit) ->
            show("$hour:00")
            compose.onNodeWithText(word).assertExists()
            compose.onNodeWithText(unit).assertExists()
        }
    }

    @Test
    fun minutesKeepTheirOwnWords() {
        showFace()
        show("14:22")
        compose.onNodeWithText("Dvacet dva").assertExists()

        show("14:02")
        compose.onNodeWithText("Nula dvě").assertExists()
    }

    private fun showFace() {
        compose.setContent {
            GlancePreviewTheme {
                SpelledOutFace(parts = ClockParts.of(clock), ink = surfaceInk(), size = ClockSize.Header)
            }
        }
    }

    private fun show(clock: String) {
        this.clock = clock
        compose.waitForIdle()
    }

    private companion object {
        val CZECH_HOURS = listOf(
            "Nula" to "Hodin",
            "Jedna" to "Hodina",
            "Dvě" to "Hodiny",
            "Tři" to "Hodiny",
            "Čtyři" to "Hodiny",
            "Pět" to "Hodin",
            "Šest" to "Hodin",
            "Sedm" to "Hodin",
            "Osm" to "Hodin",
            "Devět" to "Hodin",
            "Deset" to "Hodin",
            "Jedenáct" to "Hodin",
            "Dvanáct" to "Hodin",
            "Třináct" to "Hodin",
            "Čtrnáct" to "Hodin",
            "Patnáct" to "Hodin",
            "Šestnáct" to "Hodin",
            "Sedmnáct" to "Hodin",
            "Osmnáct" to "Hodin",
            "Devatenáct" to "Hodin",
            "Dvacet" to "Hodin",
            "Dvacet jedna" to "Hodin",
            "Dvacet dva" to "Hodin",
            "Dvacet tři" to "Hodin",
        )
    }
}
