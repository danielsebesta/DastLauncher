package dev.sebesta.dastlauncher.feature.usagebreaker

import android.content.Context
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class UsageBreakerPauseTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun holdTheClock() {
        compose.mainClock.autoAdvance = false
    }

    @Test
    fun theCircleGrowsWithEveryFrame() {
        show(reducedMotion = false)
        compose.mainClock.advanceTimeBy(1_000)

        val heights = List(6) {
            compose.mainClock.advanceTimeByFrame()
            heightInsideTheCircle()
        }

        assertTrue(heights.toString(), heights.zipWithNext().all { (before, after) -> after > before })
    }

    @Test
    fun withReducedMotionTheCircleStaysAndThePauseStillEnds() {
        show(reducedMotion = true)
        compose.mainClock.advanceTimeBy(200)
        val start = heightInsideTheCircle()
        compose.mainClock.advanceTimeBy(1_500)
        assertEquals(start, heightInsideTheCircle(), 0f)

        compose.mainClock.advanceTimeBy(4_000)
        compose.onNodeWithText(context.getString(R.string.usagebreaker_open_anyway)).assertExists()
    }

    @Test
    fun theSpokenProgressRestsBetweenTwoSeconds() {
        show(reducedMotion = false)
        compose.mainClock.advanceTimeBy(1_200)
        val before = spokenProgress()
        compose.mainClock.advanceTimeBy(300)

        assertEquals(0.2f, before.current, 0.001f)
        assertEquals(before, spokenProgress())
    }

    @Test
    fun thePauseTakesItsTimeAndThenOffersTheApp() {
        show(reducedMotion = false)
        compose.mainClock.advanceTimeBy(4_800)
        compose.onNodeWithText(context.getString(R.string.usagebreaker_open_anyway)).assertDoesNotExist()

        compose.mainClock.advanceTimeBy(400)
        compose.onNodeWithText(context.getString(R.string.usagebreaker_open_anyway)).assertExists()
    }

    private fun show(reducedMotion: Boolean) {
        compose.setContent {
            DastLauncherTheme(reducedMotion = reducedMotion) { UsageBreakerPause(appLabel = "News", onEvent = {}) }
        }
    }

    private fun heightInsideTheCircle(): Float =
        compose.onNode(hasParent(hasTestTag(UsageBreakerTestTags.BREATH_CIRCLE)))
            .fetchSemanticsNode().boundsInRoot.height

    private fun spokenProgress(): ProgressBarRangeInfo =
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
}
