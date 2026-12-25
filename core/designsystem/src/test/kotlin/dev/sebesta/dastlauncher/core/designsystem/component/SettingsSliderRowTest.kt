package dev.sebesta.dastlauncher.core.designsystem.component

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

        composeRule.onNodeWithContentDescription(TITLE)
            .performSemanticsAction(SemanticsActions.SetProgress) { it(55f) }

        composeRule.onNode(hasContentDescription(TITLE) and saying("55 %")).assertExists()
    }

    private fun saying(value: String) = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value)

    private fun show() {
        composeRule.setContent {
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

    private companion object {
        const val TITLE = "Wallpaper dim"
    }
}
