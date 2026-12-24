package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PopupSwipeArbiterTest {
    private fun config(thumbSide: ThumbSide = ThumbSide.Right, towardOther: Boolean = true) = ArbiterConfig(
        slop = 8f,
        swipeArmDistance = 72f,
        thumbSide = thumbSide,
        popupTowardThumb = true,
        popupTowardOther = towardOther,
        popupDistance = 32f,
    )

    private fun swipe(
        vararg xs: Float,
        config: ArbiterConfig = config(),
        hasPopup: Boolean = true,
        end: ArbiterInput = ArbiterInput.Up(1),
    ): List<ArbiterEffect> {
        val inputs = listOf(ArbiterInput.Down(1, 0f, 0f, TouchTarget.Row(KEY, hasPopup = hasPopup))) +
            xs.map { ArbiterInput.Move(1, it, 0f) } + end
        var state: ArbiterState = ArbiterState.Idle
        return inputs.flatMap { input ->
            val transition = TouchArbiter.reduce(state, input, config)
            state = transition.state
            transition.effects
        }.filterNot { it is ArbiterEffect.SwipeMoved }
    }

    private val opened = ArbiterEffect.SwipeArmed(KEY, opensPopup = true)
    private val folded = ArbiterEffect.SwipeDisarmed(KEY, opensPopup = true)
    private val cancelled = ArbiterEffect.SwipeCancelled(KEY, opensPopup = true)

    @Test
    fun thePopupOpensWhileTheFingerMovesPastTheThreshold() {
        assertEquals(cancelled, swipe(20f, 31f).single())
        assertEquals(opened, swipe(20f, 32f).first())
    }

    @Test
    fun liftingBeyondTheThresholdLeavesItOpen() {
        val committed = ArbiterEffect.SwipeCommitted(KEY, towardThumb = true, opensPopup = true)

        assertEquals(listOf(opened, committed), swipe(20f, 40f))
    }

    @Test
    fun aReturningFingerFoldsItAndLiftingLeavesNothingOpen() {
        assertEquals(listOf(opened, folded, cancelled), swipe(20f, 40f, 12f))
    }

    @Test
    fun aTremblingFingerAtTheThresholdDoesNotFlicker() {
        val effects = swipe(33f, 30f, 33f, 30f, 33f)

        assertEquals(1, effects.count { it == opened })
        assertTrue(folded !in effects)
    }

    @Test
    fun theFingerCanOpenItAgainInOneTouch() {
        assertEquals(listOf(opened, folded, opened), swipe(40f, 12f, 40f).take(3))
    }

    @Test
    fun bothDirectionsAndBothHandsWorkTheSame() {
        ThumbSide.entries.forEach { side ->
            listOf(1f, -1f).forEach { direction ->
                assertEquals(opened, swipe(20f * direction, 40f * direction, config = config(side)).first())
            }
        }
    }

    @Test
    fun aSideBoundToSomethingElseStillDecidesOnRelease() {
        val config = config(towardOther = false)

        assertEquals(ArbiterEffect.SwipeCancelled(KEY), swipe(-20f, -60f, config = config).single())
        assertEquals(ArbiterEffect.SwipeArmed(KEY), swipe(-20f, -90f, config = config).first())
    }

    @Test
    fun foldersShortcutsAndSuggestionsKeepTheLongSwipe() {
        assertEquals(ArbiterEffect.SwipeCancelled(KEY), swipe(20f, 60f, hasPopup = false).single())
    }

    @Test
    fun aGestureTakenByTheSystemIsCancelled() {
        assertEquals(listOf(opened, cancelled), swipe(20f, 40f, end = ArbiterInput.Cancel))
    }

    private companion object {
        const val KEY = "maps"
    }
}
