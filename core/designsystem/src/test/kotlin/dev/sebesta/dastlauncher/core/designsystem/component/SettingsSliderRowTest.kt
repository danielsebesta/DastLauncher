package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class SettingsSliderRowTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var stored by mutableIntStateOf(30)
    private val reported = mutableListOf<Int>()
    private val finished = mutableListOf<Int>()
    private val played = mutableListOf<HapticFeedbackType>()
    private val recorder = object : HapticFeedback {
        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            played += hapticFeedbackType
        }
    }

    @Test
    fun theSliderSpeaksItsNameAndValueWithTheUnit() {
        show()

        composeRule.onNode(hasContentDescription(TITLE) and saying("30 %")).assertExists()
    }

    @Test
    fun theNameAndValueAreReadOnceOnTheSlider() {
        show()

        composeRule.onAllNodes(hasText(TITLE) or hasText("30 %")).assertCountEquals(0)
        composeRule.onAllNodes(hasContentDescription(TITLE)).assertCountEquals(1)
    }

    @Test
    fun theSpokenValueFollowsTheSlider() {
        show()

        moveTo(55f)

        composeRule.onNode(hasContentDescription(TITLE) and saying("55 %")).assertExists()
    }

    @Test
    fun everyNewStepTicksOnceAndTheSameStepStaysSilent() {
        show()

        listOf(35f, 36f, 40f).forEach(::moveTo)

        assertEquals(List(2) { HapticFeedbackType.SegmentTick }, played)
    }

    @Test
    fun everyNewStepIsReportedWhileTheThumbIsStillHeld() {
        show()

        drag { down(center) }
        drag { moveTo(centerRight) }

        assertEquals(80, reported.last())
        assertTrue(finished.isEmpty())

        drag { up() }
        assertEquals(listOf(80), finished)
        assertEquals(reported.distinct(), reported)
    }

    @Test
    fun aTouchThatReachesNoNewStepReportsNothing() {
        stored = 40
        show()

        drag { down(center) }
        drag { up() }

        assertTrue(reported.isEmpty())
        assertTrue(finished.isEmpty())
    }

    @Test
    fun aStoredStepThatArrivesLateDoesNotPullTheHeldThumbBack() {
        show()
        drag { down(center) }
        drag { moveTo(centerRight) }

        stored = 45
        composeRule.waitForIdle()
        composeRule.onNode(hasContentDescription(TITLE) and saying("80 %")).assertExists()

        drag { up() }
        stored = 80
        composeRule.waitForIdle()
        composeRule.onNode(hasContentDescription(TITLE) and saying("80 %")).assertExists()
    }

    @Test
    fun aValueChangedElsewhereMovesTheRestingThumb() {
        show()
        moveTo(55f)

        stored = 0
        composeRule.waitForIdle()

        composeRule.onNode(hasContentDescription(TITLE) and saying("0 %")).assertExists()
    }

    private fun drag(gesture: TouchInjectionScope.() -> Unit) {
        composeRule.onNodeWithContentDescription(TITLE).performTouchInput(gesture)
        composeRule.waitForIdle()
    }

    private fun moveTo(value: Float) {
        composeRule.onNodeWithContentDescription(TITLE)
            .performSemanticsAction(SemanticsActions.SetProgress) { it(value) }
        composeRule.waitForIdle()
    }

    private fun saying(value: String) = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value)

    private fun show() {
        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides recorder) {
                DastLauncherTheme {
                    SettingsSliderRow(
                        title = TITLE,
                        value = stored,
                        valueRange = 0..80,
                        step = 5,
                        valueLabel = { "$it %" },
                        onValueChangeFinished = { finished += it },
                        onValueChange = { reported += it },
                    )
                }
            }
        }
    }

    private companion object {
        const val TITLE = "Wallpaper dim"
    }
}
