package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Gestures spec rule 8: each row-swipe direction runs its own binding. A direction bound to something is claimed by
 * the row with the same slop, 1.5:1 bias and arm distance as the other, mirrored; one bound to Nothing is not
 * claimed and falls to the home surface. The thumb edge is physical, so only the thumb side decides which way is
 * which.
 */
class RowSwipeBindingsArbiterTest {
    private val row = TouchTarget.Row("row")

    private fun config(thumbSide: ThumbSide, towardThumb: Boolean = true, towardOther: Boolean = true) =
        ArbiterConfig(
            slop = 10f,
            swipeArmDistance = 100f,
            thumbSide = thumbSide,
            rowSwipeTowardThumb = towardThumb,
            rowSwipeTowardOther = towardOther,
        )

    /** Swipes the row [distance] pixels toward the thumb edge, or toward the other edge, and lifts. */
    private fun swipe(
        config: ArbiterConfig,
        towardThumb: Boolean,
        distance: Float = 120f,
        target: TouchTarget = row,
    ): List<ArbiterEffect> {
        val sign = if (towardThumb) config.thumbSide.edgeSign else -config.thumbSide.edgeSign
        var state: ArbiterState = ArbiterState.Idle
        val effects = mutableListOf<ArbiterEffect>()
        listOf(
            ArbiterInput.Down(1, 500f, 500f, target),
            ArbiterInput.Move(1, 500f + sign * 30f, 500f),
            ArbiterInput.Move(1, 500f + sign * distance, 500f),
            ArbiterInput.Up(1),
        ).forEach { input ->
            val transition = TouchArbiter.reduce(state, input, config)
            state = transition.state
            effects += transition.effects
        }
        return effects
    }

    @Test
    fun eachDirectionBoundToAnActionArmsAtTheSameDistanceAndCommitsItsOwnSide() {
        for (thumbSide in ThumbSide.entries) {
            for (towardThumb in listOf(true, false)) {
                val effects = swipe(config(thumbSide), towardThumb)

                assertEquals(
                    "$thumbSide towardThumb=$towardThumb",
                    listOf(
                        ArbiterEffect.SwipeMoved("row", 20f, towardThumb),
                        ArbiterEffect.SwipeMoved("row", 110f, towardThumb),
                        ArbiterEffect.SwipeArmed("row"),
                        ArbiterEffect.SwipeCommitted("row", towardThumb),
                    ),
                    effects,
                )
            }
        }
    }

    @Test
    fun aShortSwipeInEitherDirectionSpringsBackWithoutRunningABinding() {
        for (thumbSide in ThumbSide.entries) {
            for (towardThumb in listOf(true, false)) {
                val effects = swipe(config(thumbSide), towardThumb, distance = 100f)

                assertEquals(ArbiterEffect.SwipeCancelled("row"), effects.last())
                assertTrue(effects.none { it is ArbiterEffect.SwipeArmed || it is ArbiterEffect.SwipeCommitted })
            }
        }
    }

    @Test
    fun aSuggestedRowClaimsBothDirectionsEvenWhenTheBindingsThereAreNothing() {
        val suggestion = TouchTarget.Row("row", suggestion = true)
        for (thumbSide in ThumbSide.entries) {
            for (towardThumb in listOf(true, false)) {
                val effects = swipe(
                    config(thumbSide, towardThumb = false, towardOther = false),
                    towardThumb,
                    target = suggestion,
                )

                assertEquals(ArbiterEffect.SwipeCommitted("row", towardThumb), effects.last())
            }
        }
    }

    @Test
    fun aDirectionBoundToNothingIsNotClaimedByTheRow() {
        for (thumbSide in ThumbSide.entries) {
            val thumbOff = config(thumbSide, towardThumb = false)
            val otherOff = config(thumbSide, towardOther = false)

            assertTrue("$thumbSide toward thumb, Nothing", swipe(thumbOff, towardThumb = true).isEmpty())
            assertTrue("$thumbSide toward other, Nothing", swipe(otherOff, towardThumb = false).isEmpty())
            assertEquals(
                ArbiterEffect.SwipeCommitted("row", towardThumb = false),
                swipe(thumbOff, towardThumb = false).last(),
            )
            assertEquals(
                ArbiterEffect.SwipeCommitted("row", towardThumb = true),
                swipe(otherOff, towardThumb = true).last(),
            )
        }
    }

    @Test
    fun anUnclaimedSidewaysTouchIsHiddenFromTheRowSoItCannotEndAsATap() {
        val config = config(ThumbSide.Right, towardOther = false)

        val transition = TouchArbiter.reduce(
            ArbiterState.Undecided(1, 500f, 500f, row),
            ArbiterInput.Move(1, 460f, 500f),
            config,
        )

        assertEquals(ArbiterState.Unowned(1), transition.state)
        assertTrue(transition.state.consumesTouches)
    }

    @Test
    fun theStartingDirectionHoldsSoPullingBackPastTheStartDoesNotFlipTheSide() {
        val config = config(ThumbSide.Right)
        var state: ArbiterState = ArbiterState.Idle
        val effects = mutableListOf<ArbiterEffect>()
        listOf(
            ArbiterInput.Down(1, 500f, 500f, row),
            ArbiterInput.Move(1, 380f, 500f),
            ArbiterInput.Move(1, 700f, 500f),
            ArbiterInput.Up(1),
        ).forEach { input ->
            val transition = TouchArbiter.reduce(state, input, config)
            state = transition.state
            effects += transition.effects
        }

        assertEquals(ArbiterEffect.SwipeMoved("row", 0f, towardThumb = false), effects[effects.size - 3])
        assertEquals(ArbiterEffect.SwipeCancelled("row"), effects.last())
    }

    @Test
    fun aMostlyVerticalMoveIsNeverARowSwipeInEitherDirection() {
        val config = config(ThumbSide.Right)
        for (dx in listOf(140f, -140f)) {
            val transition = TouchArbiter.reduce(
                ArbiterState.Undecided(1, 500f, 500f, row),
                ArbiterInput.Move(1, 500f + dx, 600f),
                config,
            )

            assertEquals(ArbiterState.ListOwned(1), transition.state)
        }
    }
}
