package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SpringOverscrollTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(reducedMotion: Boolean) {
        compose.setContent {
            DastLauncherTheme(reducedMotion = reducedMotion) {
                LazyColumn(Modifier.fillMaxSize().testTag(LIST)) {
                    items(ROWS) { index -> Text("Row $index", Modifier.height(48.dp)) }
                }
            }
        }
    }

    private fun firstRowTop() = compose.onNodeWithText("Row 0").getUnclippedBoundsInRoot().top

    @Test
    fun pullingAListPastItsTopMovesItWithResistanceAndItSpringsBack() {
        show(reducedMotion = false)
        val rest = firstRowTop()

        compose.onNodeWithTag(LIST).performTouchInput {
            down(center)
            moveBy(Offset(0f, PULL))
        }
        val pulled = firstRowTop() - rest
        assertTrue("moved $pulled", pulled.value > 0f)
        assertTrue("moved $pulled", pulled < 48.dp)

        compose.onNodeWithTag(LIST).performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(rest, firstRowTop())
    }

    @Test
    fun reducedMotionLeavesTheListStill() {
        show(reducedMotion = true)
        val rest = firstRowTop()

        compose.onNodeWithTag(LIST).performTouchInput {
            down(center)
            moveBy(Offset(0f, PULL))
        }

        assertEquals(rest, firstRowTop())
    }

    private companion object {
        const val LIST = "list"
        const val PULL = 300f
        const val ROWS = 50
    }
}
