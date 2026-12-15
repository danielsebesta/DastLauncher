package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class CollapsingPaddingTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aSlotThatDrawsNothingTakesNoRoom() {
        compose.setContent {
            Column {
                Box(Modifier.verticalPaddingWhenShown(8.dp)) {}
                Box(Modifier.testTag(BELOW).size(40.dp))
            }
        }

        compose.onNodeWithTag(BELOW).assertTopPositionInRootIsEqualTo(0.dp)
    }

    @Test
    fun aSlotWithContentIsPaddedAboveAndBelow() {
        compose.setContent {
            Box(Modifier.testTag(SLOT).verticalPaddingWhenShown(8.dp)) { Box(Modifier.size(40.dp)) }
        }

        compose.onNodeWithTag(SLOT).assertHeightIsEqualTo(56.dp)
    }

    private companion object {
        const val SLOT = "slot"
        const val BELOW = "below"
    }
}
