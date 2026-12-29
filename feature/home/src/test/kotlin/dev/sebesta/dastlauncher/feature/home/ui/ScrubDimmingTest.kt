package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.test.junit4.createComposeRule
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ScrubDimmingTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var column: HomeColumnState
    private lateinit var mask: ColumnMask
    private var compositions = 0

    @Before
    fun holdTheClock() {
        compose.mainClock.autoAdvance = false
    }

    private fun show(reducedMotion: Boolean = false) {
        compose.setContent {
            DastLauncherTheme(reducedMotion = reducedMotion) {
                column = rememberHomeColumnState(
                    state = HomeUiState.Ready(PreviewData.favouriteItems, PreviewData.homeSections),
                    entryItemIndexes = listOf(0, 4, 8, 12, 16),
                    reducedMotion = reducedMotion,
                )
                mask = columnMask(column, rememberListScrim(column, reducedMotion))
                Box {
                    val read = listOf(column.masked, column.coversHome, column.scrubbingList)
                    SideEffect { if (read.isNotEmpty()) compositions++ }
                }
            }
        }
        frames(1)
    }

    private fun frames(count: Int) = repeat(count) { compose.mainClock.advanceTimeByFrame() }

    private fun scrubTo(entry: Int) {
        compose.runOnUiThread { column.onSelected(entry) }
        frames(1)
    }

    private fun touch(entry: Int) {
        compose.runOnUiThread { column.onRailTouched() }
        scrubTo(entry)
    }

    private fun assertOnlyInFocus(entry: Int) {
        assertEquals(1f, mask.alphaOf(entry), 0f)
        (0..LAST_ENTRY).filter { it != entry }.forEach { other ->
            val alpha = mask.alphaOf(other)
            assertTrue("entry $other has alpha $alpha", alpha > 0f && alpha < 1f)
        }
    }

    @Test
    fun theOtherSectionsStayVisibleButDimmedWhileTheFingerMoves() {
        show()
        touch(entry = 2)
        frames(ENTRANCE_FRAMES)
        assertOnlyInFocus(entry = 2)

        scrubTo(3)
        assertOnlyInFocus(entry = 3)
        frames(30)
        assertOnlyInFocus(entry = 3)
        assertEquals(HomeTokens.SCRUB_DIMMED_ALPHA, mask.alphaOf(2), 0f)
    }

    @Test
    fun liftingTheFingerBrightensTheOtherSectionsSmoothly() {
        show()
        touch(entry = 2)
        frames(ENTRANCE_FRAMES)
        compose.runOnUiThread { column.onReleased() }

        val brightening = List(60) {
            frames(1)
            assertEquals(1f, mask.alphaOf(2), 0f)
            mask.alphaOf(3)
        }

        assertEquals(brightening.sorted(), brightening)
        assertTrue(brightening.any { it > HomeTokens.SCRUB_DIMMED_ALPHA && it < 1f })
        assertEquals(1f, brightening.last(), 0f)
    }

    @Test
    fun withReducedMotionTheOtherSectionsBrightenAtOnce() {
        show(reducedMotion = true)
        touch(entry = 2)
        assertOnlyInFocus(entry = 2)

        compose.runOnUiThread { column.onReleased() }
        frames(1)

        assertEquals(1f, mask.alphaOf(3), 0f)
    }

    @Test
    fun aJumpToAnotherLetterRecomposesNothingThatReadsTheScrub() {
        show()
        touch(entry = 1)
        frames(2)
        val before = compositions

        (2..LAST_ENTRY).forEach(::scrubTo)

        assertEquals(before, compositions)
    }

    private companion object {
        const val LAST_ENTRY = 4
        const val ENTRANCE_FRAMES = 60
    }
}
