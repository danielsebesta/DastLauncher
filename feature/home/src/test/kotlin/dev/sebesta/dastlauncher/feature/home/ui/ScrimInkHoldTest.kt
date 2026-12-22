package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ScrimInkHoldTest {
    @get:Rule
    val compose = createComposeRule()

    private val scrim = ListScrim()
    private lateinit var column: HomeColumnState

    @Test
    fun touchingTheStarHoldsTheInkUntilTheFingerRestsThere() {
        show()
        touch(entry = 0)

        compose.mainClock.advanceTimeBy(BEFORE_REST)
        assertTrue(scrim.inkHeld)

        compose.mainClock.advanceTimeBy(TO_REST)
        assertFalse(scrim.inkHeld)
    }

    @Test
    fun passingTheStarNeverLetsTheInkGo() {
        show()
        touch(entry = 1)
        compose.mainClock.advanceTimeBy(BEFORE_REST)
        change { onSelected(0) }
        compose.mainClock.advanceTimeBy(BEFORE_REST)
        assertTrue(scrim.inkHeld)

        change { onSelected(1) }
        compose.mainClock.advanceTimeBy(BEFORE_REST + TO_REST)
        assertTrue(scrim.inkHeld)
    }

    @Test
    fun liftingTheFingerReleasesTheInk() {
        show()
        touch(entry = 1)
        compose.mainClock.advanceTimeBy(BEFORE_REST)
        assertTrue(scrim.inkHeld)

        change { onReleased() }
        compose.mainClock.advanceTimeBy(BEFORE_REST)
        assertFalse(scrim.inkHeld)
    }

    private fun show() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val scope = rememberCoroutineScope()
            column = remember { HomeColumnState(LazyListState(), scope) }
            DastLauncherTheme(darkTheme = true) { HoldInkWhileScrubbing(scrim, column) }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun touch(entry: Int) = change {
        onRailTouched()
        onSelected(entry)
    }

    private fun change(block: HomeColumnState.() -> Unit) {
        compose.runOnUiThread { column.block() }
        compose.waitForIdle()
    }

    private companion object {
        const val BEFORE_REST = 150L
        const val TO_REST = 200L
    }
}
