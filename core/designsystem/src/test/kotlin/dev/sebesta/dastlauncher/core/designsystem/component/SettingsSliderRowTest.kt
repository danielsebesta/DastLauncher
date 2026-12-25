package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performSemanticsAction
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsSliderRowTest {
    @get:Rule
    val compose = createComposeRule()

    private val played = mutableListOf<HapticFeedbackType>()
    private val recorder = object : HapticFeedback {
        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            played += hapticFeedbackType
        }
    }

    @Test
    fun everyNewStepTicksOnceAndTheSameStepStaysSilent() {
        compose.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides recorder) {
                DastLauncherTheme {
                    SettingsSliderRow(
                        title = "Dim",
                        value = 20,
                        valueRange = 0..80,
                        step = 5,
                        valueLabel = { "$it" },
                        onValueChangeFinished = {},
                    )
                }
            }
        }

        listOf(25f, 26f, 30f).forEach(::moveTo)

        assertEquals(List(2) { HapticFeedbackType.SegmentTick }, played)
    }

    private fun moveTo(value: Float) {
        compose.onNodeWithContentDescription("Dim").performSemanticsAction(SemanticsActions.SetProgress) { it(value) }
        compose.waitForIdle()
    }
}
