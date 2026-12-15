package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.testing.assertHasContentDescription
import dev.sebesta.dastlauncher.core.testing.assertHasRole
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTarget
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class DastButtonTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val actions = mutableListOf<DastButtonAction>()
    private var chooseRequests = 0

    private fun string(id: Int) = context.getString(id)

    private fun show(state: DastButtonState = DastButtonState()) {
        compose.setContent {
            DastLauncherTheme {
                DastButton(state = state, onAction = { actions += it }, onChoose = { chooseRequests++ })
            }
        }
    }

    private fun button() = compose.onNodeWithTag(HomeTestTags.ACTION_BUTTON)

    @Test
    fun aTapRunsTheTapAction() {
        show()

        button().performClick()

        assertEquals(listOf(DastButtonAction.Search), actions)
    }

    @Test
    fun aSwipeUpRunsTheSwipeUpAction() {
        show()

        button().performTouchInput { swipeUp(startY = centerY, endY = centerY - 200f) }

        assertEquals(listOf(DastButtonAction.Camera), actions)
    }

    @Test
    fun aShortOrDownwardDragRunsNothing() {
        show()

        button().performTouchInput { swipeUp(startY = centerY, endY = centerY - 60f) }
        button().performTouchInput { swipeDown(startY = centerY, endY = centerY + 200f) }

        assertEquals(emptyList<DastButtonAction>(), actions)
    }

    @Test
    fun withoutASwipeUpActionASwipeRunsNothingAndTalkBackOffersOnlyTheChooser() {
        show(DastButtonState(swipeUp = DastButtonAction.Nothing))

        button().performTouchInput { swipeUp(startY = centerY, endY = centerY - 200f) }

        assertTrue(actions.none { it == DastButtonAction.Nothing })
        val custom = button().fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(listOf(string(R.string.home_action_button_choose)), custom.map { it.label })
    }

    @Test
    fun aLongPressOpensTheChooser() {
        show()

        button().performTouchInput { longClick() }

        assertEquals(1, chooseRequests)
        assertTrue(actions.isEmpty())
    }

    @Test
    fun talkBackReadsTheTapActionAsTheButtonsName() {
        show()

        button()
            .assertHasContentDescription(string(R.string.home_action_search))
            .assertHasClickAction()
            .assertHasRole(Role.Button)
    }

    @Test
    fun theFlashlightSaysWhetherItIsOn() {
        show(DastButtonState(tap = DastButtonAction.Flashlight, torchOn = true))

        button().assertHasContentDescription(string(R.string.home_quickpick_flashlight))
        assertEquals(
            string(R.string.home_quickpick_state_on),
            button().fetchSemanticsNode().config[SemanticsProperties.StateDescription],
        )
    }

    @Test
    fun theButtonMeetsTheMinimumTouchTarget() {
        show()

        button().assertMinTouchTarget()
    }

    @Test
    fun theSwipeUpAndTheChooserAreCustomActionsSoNoGestureIsNeeded() {
        show()
        val config = button().fetchSemanticsNode().config
        val swipeLabel = context.getString(R.string.home_dast_swipe_up, string(R.string.home_action_camera))

        assertEquals(string(R.string.home_action_search), config[SemanticsActions.OnClick].label)
        assertEquals(string(R.string.home_action_button_choose), config[SemanticsActions.OnLongClick].label)
        val custom = config[SemanticsActions.CustomActions]
        compose.runOnUiThread {
            custom.single { it.label == swipeLabel }.action()
            custom.single { it.label == string(R.string.home_action_button_choose) }.action()
        }
        assertEquals(listOf(DastButtonAction.Camera), actions)
        assertEquals(1, chooseRequests)
    }
}
