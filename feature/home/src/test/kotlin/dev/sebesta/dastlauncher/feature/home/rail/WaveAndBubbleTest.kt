package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class WaveAndBubbleTest {
    private val shape = WaveShape(base = 64f, restInset = 24f, gap = 16f, margin = 16f)
    private val bubble = 80f

    private fun layout(side: ThumbSide, windowWidth: Float = 360f, columnBottom: Float = 684f, count: Int = 27) =
        RailLayout.compute(
            windowWidth = windowWidth,
            railTop = 300f,
            columnBottom = columnBottom,
            entryCount = count,
            stripWidth = 48f,
            minPitch = 14f,
            maxPitch = 40f,
            thumbSide = side,
        )

    @Test
    fun sigmaIsAShareOfTheRailHeight() {
        assertEquals(0.55f * 400f, RailWave.sigma(400f), 0.001f)
        assertEquals(0f, RailWave.sigma(0f), 0f)
        assertEquals(0f, RailWave.sigma(-10f), 0f)
        assertEquals(0f, RailWave.sigma(Float.NaN), 0f)
    }

    @Test
    fun atRestTheRailIsStraight() {
        val sigma = RailWave.sigma(400f)
        listOf(-300f, -40f, 0f, 40f, 300f).forEach { distance ->
            assertEquals(0f, RailWave.offset(distance, sigma, depth = 0f, strength = 1f), 0f)
            assertEquals(0f, RailWave.offset(distance, sigma, depth = 120f, strength = 0f), 0f)
        }
    }

    @Test
    fun aTouchAtTheEdgeTakesTheBaseDepth() {
        val layout = layout(ThumbSide.Right)

        assertEquals(64f, shape.depth(layout, edgeDistance = 0f, bubbleDiameter = bubble), 0f)
        assertEquals(64f, shape.depth(layout, edgeDistance = shape.restInset, bubbleDiameter = bubble), 0f)
    }

    @Test
    fun theDepthFollowsTheFingerInwardOneToOne() {
        val layout = layout(ThumbSide.Right)

        assertEquals(64f + 30f, shape.depth(layout, edgeDistance = 24f + 30f, bubbleDiameter = bubble), 0.001f)
        assertEquals(64f + 60f, shape.depth(layout, edgeDistance = 24f + 60f, bubbleDiameter = bubble), 0.001f)
    }

    @Test
    fun theWavePeaksExactlyAtTheFingerIsSymmetricAndFadesTowardTheEnds() {
        val sigma = RailWave.sigma(400f)
        val peak = RailWave.offset(0f, sigma, depth = 100f, strength = 1f)

        assertEquals(100f, peak, 0f)
        listOf(10f, 50f, 136f, 300f).forEach { distance ->
            val below = RailWave.offset(distance, sigma, depth = 100f, strength = 1f)
            val above = RailWave.offset(-distance, sigma, depth = 100f, strength = 1f)
            assertEquals(below, above, 0f)
            assertTrue(below < peak)
        }
        val falling = listOf(0f, 40f, 80f, 160f, 220f).map { RailWave.offset(it, sigma, 100f, 1f) }
        falling.zipWithNext().forEach { (near, far) -> assertTrue(far < near) }
        assertEquals(0f, RailWave.offset(sigma, sigma, 100f, 1f), 0f)
        assertEquals(0f, RailWave.offset(4 * sigma, sigma, 100f, 1f), 0f)
        val slopeUpper = RailWave.offset(80f, sigma, 100f, 1f) - RailWave.offset(120f, sigma, 100f, 1f)
        val slopeLower = RailWave.offset(120f, sigma, 100f, 1f) - RailWave.offset(160f, sigma, 100f, 1f)
        assertEquals(slopeUpper, slopeLower, 3f)
    }

    @Test
    fun theStrengthScalesTheWholeWave() {
        val sigma = RailWave.sigma(400f)

        assertEquals(50f, RailWave.offset(0f, sigma, depth = 100f, strength = 0.5f), 0f)
        assertEquals(100f, RailWave.offset(0f, sigma, depth = 100f, strength = 3f), 0f)
    }

    @Test
    fun theDepthIsCappedSoTheBubbleFitsBesideThePeak() {
        val layout = layout(ThumbSide.Right)
        val ceiling = 360f - 24f - 16f - bubble - 16f

        assertEquals(ceiling, shape.depth(layout, edgeDistance = 10_000f, bubbleDiameter = bubble), 0f)
        ThumbSide.entries.forEach { side ->
            val sided = layout(side)
            val depth = shape.depth(sided, edgeDistance = 10_000f, bubbleDiameter = bubble)
            val placement = BubbleLayout.place(
                letterY = sided.geometry.centerY(5),
                letterOffset = depth,
                diameter = bubble,
                gap = shape.gap,
                restInset = shape.restInset,
                layout = sided,
            )
            assertTrue(placement.centerX - bubble / 2 >= sided.safeLeft)
            assertTrue(placement.centerX + bubble / 2 <= sided.safeRight)
        }
    }

    @Test
    fun aWindowNarrowerThanTheBubbleGivesNoDepthAndNoNaN() {
        val narrow = layout(ThumbSide.Right, windowWidth = 60f)

        assertEquals(0f, shape.depth(narrow, edgeDistance = 30f, bubbleDiameter = bubble), 0f)
        assertEquals(0f, RailWave.ceiling(Float.NaN, 24f, bubble, 16f, 16f), 0f)
        assertEquals(10f, RailWave.depth(Float.POSITIVE_INFINITY, 10f, 100f), 0f)
    }

    @Test
    fun aZeroHeightRailNeverProducesNaNOrInfinity() {
        val sigma = RailWave.sigma(0f)
        listOf(0f, 1f, -1f, 500f, Float.NaN, Float.POSITIVE_INFINITY).forEach { distance ->
            val offset = RailWave.offset(distance, sigma, depth = 80f, strength = 1f)
            assertTrue(offset.isFinite())
        }
        assertEquals(80f, RailWave.offset(0f, sigma, depth = 80f, strength = 1f), 0f)
        assertEquals(0f, RailWave.offset(1f, sigma, depth = 80f, strength = 1f), 0f)
        assertTrue(RailWave.offset(10f, sigma = Float.NaN, depth = 80f, strength = 1f).isFinite())
        assertTrue(RailWave.offset(10f, sigma = 40f, depth = Float.NaN, strength = Float.NaN).isFinite())
    }

    @Test
    fun aShortRailBowsTighterThanALongOne() {
        val short = layout(ThumbSide.Right, count = 6)
        val long = layout(ThumbSide.Right)
        val shortSigma = RailWave.sigma(short.geometry.bottom - short.geometry.top)
        val longSigma = RailWave.sigma(long.geometry.bottom - long.geometry.top)

        assertTrue(shortSigma < longSigma)
        assertTrue(RailWave.offset(100f, shortSigma, 100f, 1f) < RailWave.offset(100f, longSigma, 100f, 1f))
    }

    @Test
    fun theLeftHandMirrorsTheGlyphsAcrossTheWindow() {
        val width = 360f
        val restRight = width - 24f
        val restLeft = 24f
        listOf(0f, 12.5f, 64f, 150f).forEach { offset ->
            val right = RailWave.glyphX(restRight, offset, ThumbSide.Right)
            val left = RailWave.glyphX(restLeft, offset, ThumbSide.Left)

            assertEquals(width - right, left, 0.001f)
            assertTrue(right <= restRight)
            assertTrue(left >= restLeft)
        }
    }

    @Test
    fun theBubbleSitsBesideTheSelectedGlyphTowardTheMiddleOnBothSides() {
        val right = layout(ThumbSide.Right)
        val left = layout(ThumbSide.Left)
        val letterY = right.geometry.centerY(10)

        val r = BubbleLayout.place(letterY, letterOffset = 64f, diameter = bubble, gap = 16f, restInset = 24f, right)
        val l = BubbleLayout.place(letterY, letterOffset = 64f, diameter = bubble, gap = 16f, restInset = 24f, left)

        assertEquals(360f - (24f + 64f + 16f + bubble / 2), r.centerX, 0.001f)
        assertEquals(360f - r.centerX, l.centerX, 0.001f)
        assertEquals(letterY, r.centerY, 0.001f)
        assertEquals(r.centerY, l.centerY, 0f)
    }

    @Test
    fun theBubbleIsCentredOnEveryLetterOfAFullAndAShortRail() {
        ThumbSide.entries.forEach { side ->
            listOf(layout(side), layout(side, count = 6), layout(side, count = 2)).forEach { layout ->
                for (index in 0 until layout.geometry.count) {
                    val letterY = layout.geometry.centerY(index)

                    val placement = BubbleLayout.place(letterY, letterOffset = 64f, bubble, 16f, 24f, layout)

                    assertEquals(letterY, placement.centerY, 0f)
                    assertTrue(placement.centerX - bubble / 2 >= 0f)
                    assertTrue(placement.centerX + bubble / 2 <= 360f)
                }
            }
        }
    }

    @Test
    fun theBubbleNeverLeavesTheTopOfTheWindow() {
        val placement = BubbleLayout.place(10f, letterOffset = 64f, bubble, 16f, 24f, layout(ThumbSide.Right))

        assertEquals(bubble / 2, placement.centerY, 0f)
    }

    @Test
    fun theBubbleNeverOverlapsAFingerSizedCircleOnTheStrip() {
        ThumbSide.entries.forEach { side ->
            val layout = layout(side)
            val sigma = RailWave.sigma(layout.geometry.bottom - layout.geometry.top)
            val fingerRadius = 24f
            val strip = layout.strip
            for (index in 0 until layout.geometry.count) {
                val letterY = layout.geometry.centerY(index)
                listOf(strip.left + 1f, (strip.left + strip.right) / 2, strip.right - 1f).forEach { x ->
                    val depth = shape.depth(layout, layout.edgeDistance(x), bubble)
                    val offset = RailWave.offset(0f, sigma, depth, strength = 1f)
                    val placement = BubbleLayout.place(letterY, offset, bubble, shape.gap, shape.restInset, layout)
                    val distance = hypot(placement.centerX - x, placement.centerY - letterY)
                    assertTrue(distance >= bubble / 2 + fingerRadius)
                }
            }
        }
    }

    @Test
    fun theSelectionDependsOnTheFingerHeightOnly() {
        val layout = layout(ThumbSide.Right)
        val config = RailConfig(
            geometry = layout.geometry,
            tickStrengths = List(layout.geometry.count) { TickStrength.Letter },
            ticksEnabled = false,
            chooseEnabled = false,
            chooseEngageDistance = 72f,
            chooseDisengageDistance = 48f,
        )
        val y = layout.geometry.centerY(7)
        val down = RailStateMachine.reduce(RailState.Idle, RailInput.Down(y, inward = 0f), config)
        val moved = RailStateMachine.reduce(down.state, RailInput.Move(y, inward = 200f), config)

        assertEquals(RailState.Scrubbing(7, choosing = false), moved.state)
    }

    @Test
    fun opacityGoesFromTheRestValueToFull() {
        assertEquals(RailWave.REST_OPACITY, RailWave.opacity(0f), 0f)
        assertEquals(1f, RailWave.opacity(1f), 0f)
    }

    @Test
    fun theGlyphsPartAroundTheFingerWithoutChangingOrder() {
        val pitch = 20f

        assertEquals(0f, RailWave.spread(0f, pitch, strength = 1f), 0f)
        assertEquals(-RailWave.spread(30f, pitch, 1f), RailWave.spread(-30f, pitch, 1f), 0f)
        assertTrue(RailWave.spread(30f, pitch, 1f) > 0f)
        assertEquals(0f, RailWave.spread(30f, pitch, strength = 0f), 0f)
        assertTrue(RailWave.spread(40f * pitch, pitch, 1f) < 0.01f)
        val drawn = (-20..20).map { slot -> slot * pitch + RailWave.spread(slot * pitch, pitch, 1f) }
        drawn.zipWithNext().forEach { (upper, lower) -> assertTrue(lower - upper > pitch * 0.5f) }
        assertEquals(0f, RailWave.spread(30f, pitch = 0f, strength = 1f), 0f)
        assertEquals(0f, RailWave.spread(Float.NaN, pitch, 1f), 0f)
    }

    @Test
    fun theBubbleIsLevelWithTheDrawnGlyphForEveryFingerAndEveryEntry() {
        val wide = WaveShape(base = 80f, restInset = 24f, gap = 12f, margin = 16f, glyphHalfWidth = 8f)
        ThumbSide.entries.forEach { side ->
            listOf(layout(side), layout(side, count = 6)).forEach { layout ->
                val geometry = layout.geometry
                for (finger in 0 until geometry.count) {
                    val frame = RailWaveFrame(layout, wide, geometry.centerY(finger), 30f, strength = 1f, bubble)
                    for (index in 0 until geometry.count) {
                        val placement = frame.bubble(index, bubble, minY = 0f, maxY = 10_000f)
                        assertEquals(frame.glyphY(index), placement.centerY, 0.001f)
                        val glyphEdge = 24f + frame.glyphOffset(index) + 8f
                        val bubbleEdge = layout.edgeDistance(placement.centerX) - bubble / 2
                        assertEquals(12f, bubbleEdge - glyphEdge, 0.01f)
                    }
                }
            }
        }
    }

    @Test
    fun theBubbleStaysClearOfTheStatusAndNavigationBars() {
        val layout = layout(ThumbSide.Right)
        val top = BubbleLayout.place(10f, 64f, bubble, 12f, 24f, layout, minY = 60f, maxY = 700f)
        val bottom = BubbleLayout.place(690f, 64f, bubble, 12f, 24f, layout, minY = 60f, maxY = 700f)

        assertEquals(60f + bubble / 2, top.centerY, 0f)
        assertEquals(700f - bubble / 2, bottom.centerY, 0f)
    }

    @Test
    fun theWaveCanReachAlmostAcrossTheWindow() {
        val wide = WaveShape(base = 80f, restInset = 24f, gap = 12f, margin = 16f, glyphHalfWidth = 8f)
        val layout = layout(ThumbSide.Right)

        assertEquals(360f - 24f - 8f - 12f - bubble - 16f, wide.depth(layout, 10_000f, bubble), 0.001f)
    }

    @Test
    fun theProductionWaveStartsAtTheWidthShareAndFollowsTheFingerToTheCeiling() {
        val production = WaveShape(
            base = 0f,
            restInset = 24f,
            gap = 8f,
            margin = 16f,
            glyphHalfWidth = 6f,
            baseShare = 0.27f,
        )
        val phone = layout(ThumbSide.Right, windowWidth = 360f)
        val widePhone = layout(ThumbSide.Right, windowWidth = 412f)
        val ceiling = 360f - 24f - 6f - 8f - 48f - 16f
        val restDepth = production.depth(phone, edgeDistance = 24f, bubbleDiameter = 48f)
        val wideRestDepth = production.depth(widePhone, edgeDistance = 24f, bubbleDiameter = 48f)
        val pulledDepth = production.depth(phone, edgeDistance = 24f + 80f, bubbleDiameter = 48f)
        val extremeDepth = production.depth(phone, edgeDistance = 10_000f, bubbleDiameter = 48f)

        assertEquals(360f * 0.27f, restDepth, 0.001f)
        assertEquals(412f * 0.27f, wideRestDepth, 0.001f)
        assertEquals(restDepth + 80f, pulledDepth, 0.001f)
        assertEquals(ceiling, extremeDepth, 0.001f)
        assertEquals(ceiling, production.maxDepth(phone, bubbleDiameter = 48f), 0.001f)
    }

    @Test
    fun theBellWidensSmoothlyAsTheFingerPullsDeeperLikeNiagara() {
        val production = WaveShape(
            base = 0f,
            restInset = 24f,
            gap = 8f,
            margin = 16f,
            glyphHalfWidth = 6f,
            baseShare = 0.27f,
        )
        val phone = layout(ThumbSide.Right, windowWidth = 360f)
        val fingerY = phone.geometry.centerY(13)
        val edgeFrame =
            RailWaveFrame(phone, production, fingerY, edgeDistance = 24f, strength = 1f, bubbleDiameter = 48f)
        val deepFrame =
            RailWaveFrame(phone, production, fingerY, edgeDistance = 300f, strength = 1f, bubbleDiameter = 48f)

        assertEquals(0f, production.pullProgress(phone, edgeDistance = 24f, bubbleDiameter = 48f), 0.001f)
        assertEquals(1f, production.pullProgress(phone, edgeDistance = 300f, bubbleDiameter = 48f), 0.001f)
        assertEquals(RailWave.SIGMA_SHARE, RailWave.sigmaShare(0f), 0f)
        assertEquals(RailWave.DEEP_SIGMA_SHARE, RailWave.sigmaShare(1f), 0f)
        assertTrue(deepFrame.glyphWeight(0) > edgeFrame.glyphWeight(0))
    }

    @Test
    fun aNarrowWindowCapsTheWaveBeforeTheFarSafeEdge() {
        val production = WaveShape(
            base = 0f,
            restInset = 24f,
            gap = 8f,
            margin = 16f,
            glyphHalfWidth = 6f,
            baseShare = 0.27f,
        )
        val narrow = layout(ThumbSide.Right, windowWidth = 140f)
        val ceiling = 140f - 24f - 6f - 8f - 48f - 16f

        assertEquals(ceiling, production.depth(narrow, edgeDistance = 10_000f, bubbleDiameter = 48f), 0.001f)
        assertEquals(ceiling, production.maxDepth(narrow, bubbleDiameter = 48f), 0.001f)
    }

    @Test
    fun theEndsStayAnchoredCloserToTheEdgeWithTheNarrowerBell() {
        val sigma = RailWave.sigma(400f)
        val weightAtEnd = RailWave.weight(200f, sigma)

        assertTrue(weightAtEnd < 0.1f)
        assertEquals(weightAtEnd, RailWave.weight(-200f, sigma), 0f)
        assertTrue(RailWave.weight(40f, sigma) > weightAtEnd)
    }

    @Test
    fun theDodgedBubbleMovesToTheOppositeSideAndStaysInsideTheScreen() {
        val production = WaveShape(
            base = 0f,
            restInset = 24f,
            gap = 8f,
            margin = 16f,
            glyphHalfWidth = 6f,
            baseShare = 0.27f,
        )
        val compactBubble = 48f
        ThumbSide.entries.forEach { side ->
            val sided = layout(side)
            val index = 10
            val fingerY = sided.geometry.centerY(index)
            val normal = RailWaveFrame(sided, production, fingerY, 10_000f, 1f, compactBubble).bubble(
                index,
                compactBubble,
                0f,
                10_000f,
            )
            val dodged = RailWaveFrame(sided, production, fingerY, 10_000f, 1f, compactBubble, dodge = 1f).bubble(
                index,
                compactBubble,
                0f,
                10_000f,
            )
            val movedTowardThumb = if (side == ThumbSide.Right) {
                dodged.centerX > normal.centerX
            } else {
                dodged.centerX < normal.centerX
            }

            assertTrue(movedTowardThumb)
            assertTrue(dodged.centerX - compactBubble / 2 >= sided.safeLeft)
            assertTrue(dodged.centerX + compactBubble / 2 <= sided.safeRight)
            assertEquals(normal.centerY, dodged.centerY, 0f)
        }
    }

    @Test
    fun theDodgedBubbleSitsClearOfTheGlyphOnTheThumbSide() {
        val production = WaveShape(
            base = 0f,
            restInset = 24f,
            gap = 8f,
            margin = 16f,
            glyphHalfWidth = 6f,
            baseShare = 0.27f,
        )
        val compactBubble = 48f
        val sided = layout(ThumbSide.Right)
        val index = 10
        val fingerY = sided.geometry.centerY(index)
        val frame = RailWaveFrame(sided, production, fingerY, 10_000f, 1f, compactBubble, dodge = 1f)
        val placement = frame.bubble(index, compactBubble, 0f, 10_000f)
        val glyphEdge = 24f + frame.glyphOffset(index) - 6f
        val bubbleInnerEdge = sided.edgeDistance(placement.centerX) + compactBubble / 2

        assertEquals(8f, glyphEdge - bubbleInnerEdge, 0.01f)
    }
}
