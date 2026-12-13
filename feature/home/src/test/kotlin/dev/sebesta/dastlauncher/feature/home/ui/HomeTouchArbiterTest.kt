package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterConfig
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterEffect
import dev.sebesta.dastlauncher.feature.home.arbiter.TouchTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The touch feeder under the arbiter: a long-press the arbiter owns must never reach the row's own click on
 * lift (the sheet opens instead of the app launching), while a plain tap still clicks through.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeTouchArbiterTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val effects = mutableListOf<ArbiterEffect>()
    private var clicks = 0

    private fun setContent(favourite: Boolean) {
        compose.setContent {
            Box(
                Modifier.homeTouchArbiter(
                    config = ArbiterConfig(
                        slop = 20f,
                        swipeArmDistance = 100f,
                        thumbSide = ThumbSide.Right,
                        atRest = true,
                        searchFromColumn = false,
                    ),
                    longPressMillis = 300L,
                    classify = { TouchTarget.Row("row", favourite) },
                    onEffect = { effects += it },
                ).size(200.dp),
            ) {
                // Mirrors the designsystem AppRow: combinedClickable with no long-click handler, so a tap
                // would fire on lift after any hold unless the arbiter consumes the Up.
                Box(
                    Modifier
                        .fillMaxSize()
                        .combinedClickable(onClick = { clicks++ }, onLongClick = null)
                        .testTag("zone"),
                )
            }
        }
    }

    @Test
    fun aLongPressHoldOnAFavouriteArmsThenOpensTheSheetOnLiftInsteadOfLaunching() {
        setContent(favourite = true)
        compose.mainClock.autoAdvance = false

        compose.onNodeWithTag("zone").performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(900)
        compose.onNodeWithTag("zone").performTouchInput { up() }
        compose.waitForIdle()

        assertEquals(0, clicks)
        assertTrue(effects.contains(ArbiterEffect.DragArmed("row")))
        assertTrue(effects.contains(ArbiterEffect.LongPressed("row")))
    }

    @Test
    fun aLongPressHoldOnAListRowOpensTheSheetInsteadOfLaunching() {
        setContent(favourite = false)
        compose.mainClock.autoAdvance = false

        compose.onNodeWithTag("zone").performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(900)
        compose.onNodeWithTag("zone").performTouchInput { up() }
        compose.waitForIdle()

        assertEquals(0, clicks)
        assertTrue(effects.contains(ArbiterEffect.LongPressed("row")))
    }

    @Test
    fun aPlainTapStillClicks() {
        setContent(favourite = true)

        compose.onNodeWithTag("zone").performTouchInput {
            down(center)
            up()
        }
        compose.waitForIdle()

        assertEquals(1, clicks)
        assertTrue(effects.isEmpty())
    }
}
