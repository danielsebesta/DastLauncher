package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.LayoutDirection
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

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeTouchArbiterTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val effects = mutableListOf<ArbiterEffect>()
    private var clicks = 0
    private var thumbSide by mutableStateOf(ThumbSide.Right)
    private var layoutDirection by mutableStateOf(LayoutDirection.Ltr)

    private fun setContent(favourite: Boolean, inRailZone: Boolean = false) {
        val row = TouchTarget.Row("row", favourite)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                Box(
                    Modifier.homeTouchArbiter(
                        config = ArbiterConfig(
                            slop = 20f,
                            swipeArmDistance = 100f,
                            thumbSide = thumbSide,
                            atRest = true,
                            searchFromColumn = false,
                        ),
                        longPressMillis = 300L,
                        classify = { if (inRailZone) TouchTarget.RowInRailZone(row) else row },
                        onEffect = { effects += it },
                    ).size(200.dp),
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .combinedClickable(onClick = { clicks++ }, onLongClick = null)
                            .testTag("zone"),
                    )
                }
            }
        }
    }

    @Test
    fun aLongPressHoldOnAFavouriteOpensTheSheetAtTimeoutWithoutStartingADrag() {
        setContent(favourite = true)
        compose.mainClock.autoAdvance = false

        compose.onNodeWithTag("zone").performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(900)
        compose.waitForIdle()
        assertTrue(effects.contains(ArbiterEffect.LongPressed("row")))
        compose.onNodeWithTag("zone").performTouchInput { up() }
        compose.waitForIdle()

        assertEquals(0, clicks)
        assertEquals(ArbiterEffect.LongPressed("row"), effects.last())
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
    fun movingBeyondSlopBeforeTimeoutCancelsLongPressAndKeepsTheSwipe() {
        setContent(favourite = false)
        compose.mainClock.autoAdvance = false

        compose.onNodeWithTag("zone").performTouchInput {
            down(center)
            moveBy(Offset(120f, 0f))
        }
        compose.mainClock.advanceTimeBy(900)
        compose.onNodeWithTag("zone").performTouchInput { up() }
        compose.waitForIdle()

        assertTrue(effects.none { it is ArbiterEffect.LongPressed })
        assertEquals(1, effects.filterIsInstance<ArbiterEffect.SwipeCommitted>().size)
        assertEquals(0, clicks)
    }

    @Test
    fun aRightToLeftLayoutDoesNotFlipTheRowSwipeDirections() {
        setContent(favourite = false)
        for (side in ThumbSide.entries) {
            for (direction in LayoutDirection.entries) {
                thumbSide = side
                layoutDirection = direction
                compose.waitForIdle()
                effects.clear()

                compose.onNodeWithTag("zone").performTouchInput { swipeRight(left + 10f, right - 10f) }
                compose.onNodeWithTag("zone").performTouchInput { swipeLeft(right - 10f, left + 10f) }
                compose.waitForIdle()

                val towardThumbRightward = side == ThumbSide.Right
                assertEquals(
                    "$side $direction",
                    listOf(
                        ArbiterEffect.SwipeCommitted("row", towardThumb = towardThumbRightward),
                        ArbiterEffect.SwipeCommitted("row", towardThumb = !towardThumbRightward),
                    ),
                    effects.filterIsInstance<ArbiterEffect.SwipeCommitted>(),
                )
            }
        }
    }

    @Test
    fun aSecondFingerIsNeitherJudgedNorGivenTheTouch() {
        var judged = 0
        compose.setContent {
            Box(
                Modifier.homeTouchArbiter(
                    config = ArbiterConfig(
                        slop = 20f,
                        swipeArmDistance = 100f,
                        thumbSide = thumbSide,
                        atRest = true,
                    ),
                    longPressMillis = 300L,
                    classify = {
                        judged++
                        TouchTarget.Other
                    },
                    onEffect = { effects += it },
                ).size(200.dp).testTag("zone"),
            )
        }

        compose.onNodeWithTag("zone").performTouchInput {
            down(0, center)
            moveBy(0, Offset(0f, -60f), delayMillis = 100)
            down(1, topLeft)
            up(1)
            moveBy(0, Offset(0f, -60f), delayMillis = 100)
            up(0)
        }
        compose.waitForIdle()

        assertEquals(1, judged)
        assertEquals(ArbiterEffect.EmptySpaceSwipeUpCommitted, effects.last())
    }

    @Test
    fun aSecondFingerNeitherDelaysNorStopsTheRestOfTheFirstOnALetter() {
        compose.setContent {
            Box(
                Modifier.homeTouchArbiter(
                    config = ArbiterConfig(slop = 20f, swipeArmDistance = 100f, thumbSide = thumbSide),
                    longPressMillis = 300L,
                    classify = { TouchTarget.RailAtBackEdge },
                    onEffect = { effects += it },
                ).size(200.dp).testTag("zone"),
            )
        }
        compose.mainClock.autoAdvance = false

        compose.onNodeWithTag("zone").performTouchInput { down(0, center) }
        compose.mainClock.advanceTimeBy(48)
        compose.onNodeWithTag("zone").performTouchInput {
            down(1, topLeft)
            up(1)
        }
        assertTrue(effects.isEmpty())
        compose.mainClock.advanceTimeBy(80)

        assertTrue(effects.firstOrNull() is ArbiterEffect.RailDown)
        compose.onNodeWithTag("zone").performTouchInput { up(0) }
    }

    @Test
    fun aSlideThatBecomesTheRailsTakesThePressFromTheRow() {
        setContent(favourite = true, inRailZone = true)

        compose.onNodeWithTag("zone").performTouchInput {
            down(center)
            moveBy(Offset(0f, 60f))
            moveBy(Offset(0f, -60f), delayMillis = 900)
            up()
        }
        compose.waitForIdle()

        assertEquals(0, clicks)
        assertTrue(effects.first() is ArbiterEffect.RailDown)
        assertEquals(ArbiterEffect.RailUp, effects.last())
        assertTrue(effects.none { it is ArbiterEffect.LongPressed })
    }

    @Test
    fun aSlideThatOnlyShowsInTheLiftIsNotAClickToo() {
        setContent(favourite = true, inRailZone = true)

        compose.onNodeWithTag("zone").performTouchInput {
            down(center)
            updatePointerBy(0, Offset(0f, 60f))
            up()
        }
        compose.waitForIdle()

        assertEquals(ArbiterEffect.RailUp, effects.last())
        assertEquals(0, clicks)
    }

    @Test
    fun aTapInTheRailZoneStillClicksTheRow() {
        setContent(favourite = true, inRailZone = true)

        compose.onNodeWithTag("zone").performTouchInput {
            down(center)
            up()
        }
        compose.waitForIdle()

        assertEquals(1, clicks)
        assertTrue(effects.isEmpty())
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
