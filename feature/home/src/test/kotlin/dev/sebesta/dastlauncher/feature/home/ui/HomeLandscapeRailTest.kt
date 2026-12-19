package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.feature.glance.GlanceHeader
import dev.sebesta.dastlauncher.feature.glance.GlanceSlot
import dev.sebesta.dastlauncher.feature.glance.GlanceUiState
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.toHomeSection
import dev.sebesta.dastlauncher.feature.home.data.toHomeSections
import dev.sebesta.dastlauncher.feature.home.rail.RailEntryKind
import dev.sebesta.dastlauncher.feature.home.rail.RailThinning
import dev.sebesta.dastlauncher.feature.home.rail.railEntries
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Home on a phone in landscape (the reference AVD's 914 × 411 dp): the rail's slots shrink to the minimum pitch, yet
 * no two glyphs it draws overlap, the gear included, and the Dast Button keeps at least 16 dp below the last glyph
 * (night lane, bug 5). The glyphs are drawn on a canvas, so their places are read back from the rail's measured strip.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w914dp-h411dp-land-420dpi")
class HomeLandscapeRailTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(letters: List<String>): Density {
        lateinit var density: Density
        val sections = letters.map { letter ->
            AppSection(letter, listOf(PreviewData.entry("$letter app", letter))).toHomeSection()
        }
        compose.setContent {
            density = LocalDensity.current
            DastLauncherTheme {
                HomeScreen(
                    state = HomeUiState.Ready(
                        favouriteItems = PreviewData.favouriteItems,
                        sections = sections,
                        dastButton = DastButtonState(),
                    ),
                    onEvent = {},
                    header = {
                        GlanceHeader(
                            state = GlanceUiState(clock = CLOCK, date = DATE, slot = GlanceSlot.Alarm(ALARM)),
                            onEvent = {},
                        )
                    },
                )
            }
        }
        compose.waitForIdle()
        return density
    }

    private fun boundsOf(tag: String): Rect = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun assertRailClearOfItselfAndTheButton(letters: List<String>) {
        val density = show(letters)
        val entries = railEntries(letters.map { AppSection(it, emptyList()) }.toHomeSections())
        val strip = boundsOf(HomeTestTags.RAIL)
        val button = boundsOf(HomeTestTags.ACTION_BUTTON)
        with(density) {
            // The strip reaches half a slot past the first and the last glyph's slot. A rail taller than the window
            // is cut to it, but its slots are then at the minimum pitch.
            val pitch = maxOf(strip.height / (entries.size + 1), HomeTokens.MinPitch.toPx())
            val centre = { index: Int -> strip.top + pitch * (index + 1) }
            val glyph = railGlyphHeight()
            val thinPitch = HomeTokens.ThinningPitch.toPx()
            val drawn = entries.indices.filter { !RailThinning.isThinned(entries, it, pitch, thinPitch) }
            drawn.zipWithNext().forEach { (upper, lower) ->
                val gap = centre(lower) - centre(upper)
                val needed = (heightOf(entries[upper].kind, glyph) + heightOf(entries[lower].kind, glyph)) / 2
                assertTrue("glyphs $upper and $lower are $gap px apart, under the $needed px they take", gap >= needed)
            }
            assertTrue("the gear is drawn", entries.last().kind == RailEntryKind.Settings && entries.lastIndex in drawn)
            val lastGlyphBottom = centre(entries.lastIndex) + glyph / 2
            val clearance = button.top - lastGlyphBottom
            assertTrue(
                "the button is ${clearance.toDp()} below the last glyph, under 16 dp",
                clearance >= MIN_BUTTON_CLEARANCE.dp.toPx() - ROUNDING,
            )
        }
    }

    /** How tall a glyph of [kind] is drawn: the symbols dot is small, the rest take up to [tallest]. */
    private fun Density.heightOf(kind: RailEntryKind, tallest: Float): Float =
        if (kind == RailEntryKind.Symbols) HomeTokens.SymbolsGlyphRadius.toPx() * 2 else tallest

    @Test
    fun theReferenceAlphabetKeepsTheYClearOfTheGearAndTheButton() {
        assertRailClearOfItselfAndTheButton(listOf("C", "D", "F", "G", "M", "P", "S", "T", "V", "Y"))
    }

    @Test
    fun aFullAlphabetKeepsEveryGlyphClearOfTheNextAndTheButton() {
        assertRailClearOfItselfAndTheButton(('A'..'Z').map { it.toString() } + AppSection.OTHER)
    }

    private companion object {
        const val MIN_BUTTON_CLEARANCE = 16
        const val ROUNDING = 1f
        const val CLOCK = "11:07 PM"
        const val DATE = "Tue, Dec 15"
        const val ALARM = "07:00"
    }
}
