package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.RailEntryKind
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The letter shown while the list scrolls: there while it moves, gone while the rail scrubs or at favourites. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class ScrollLetterIndicatorTest {
    @get:Rule
    val compose = createComposeRule()

    private var scrolling by mutableStateOf(false)
    private var scrubbing by mutableStateOf(false)
    private var entry by mutableStateOf(RailEntry(key = "M", label = "M", kind = RailEntryKind.Section))

    private fun show() {
        compose.setContent {
            DastLauncherTheme {
                ScrollLetterIndicator(
                    entry = entry,
                    scrolling = scrolling,
                    scrubbing = scrubbing,
                    thumbSide = ThumbSide.Right,
                    stripWidthDp = 48,
                )
            }
        }
    }

    private fun letters() = compose.onAllNodesWithText("M", useUnmergedTree = true).fetchSemanticsNodes().size

    @Test
    fun theLetterShowsWhileTheListScrolls() {
        show()
        assertEquals(0, letters())

        scrolling = true
        compose.waitForIdle()

        assertEquals(1, letters())
    }

    @Test
    fun theRailsOwnBubbleTakesOverWhileScrubbing() {
        show()
        scrolling = true
        scrubbing = true
        compose.waitForIdle()

        assertEquals(0, letters())
    }

    @Test
    fun favouritesNeverShowALetter() {
        entry = RailEntry(key = "fav", label = "*", kind = RailEntryKind.Favourites)
        show()
        scrolling = true
        compose.waitForIdle()

        assertEquals(0, compose.onAllNodesWithText("*", useUnmergedTree = true).fetchSemanticsNodes().size)
    }
}
