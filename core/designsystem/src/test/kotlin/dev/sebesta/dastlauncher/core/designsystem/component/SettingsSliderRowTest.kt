package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performSemanticsAction
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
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
                        value = 30,
                        valueRange = 0..80,
                        step = 5,
                        valueLabel = { "$it %" },
                        onValueChangeFinished = {},
                    )
                }
            }
        }
    }

    private companion object {
        const val TITLE = "Wallpaper dim"
    }
}
