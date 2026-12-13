package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.ActionButtonAction
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.testing.assertHasContentDescription
import dev.sebesta.dastlauncher.core.testing.assertHasRole
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTarget
import dev.sebesta.dastlauncher.feature.home.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeActionButtonTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val actions = mutableListOf<ActionButtonAction>()
    private var chooseRequests = 0

    private fun string(id: Int) = context.getString(id)

    private fun show(tap: ActionButtonAction = ActionButtonAction.Search) {
        compose.setContent {
            DastLauncherTheme {
                HomeActionButton(
                    tap = tap,
                    swipeUp = ActionButtonAction.Camera,
                    onAction = { actions += it },
                    onChooseActions = { chooseRequests++ },
                )
            }
        }
    }

    private fun button() = compose.onNodeWithTag(HomeTestTags.ACTION_BUTTON)

    @Test
    fun aTapRunsTheTapAction() {
        show()

        button().performClick()

        assertEquals(listOf(ActionButtonAction.Search), actions)
    }

    @Test
    fun aSwipeUpRunsTheSecondAction() {
        show()

        button().performTouchInput { swipeUp(startY = centerY, endY = centerY - 200f) }

        assertEquals(listOf(ActionButtonAction.Camera), actions)
    }

    @Test
    fun aShortOrDownwardDragRunsNothing() {
        show()

        button().performTouchInput { swipeUp(startY = centerY, endY = centerY - 60f) }
        assertEquals(emptyList<ActionButtonAction>(), actions)

        button().performTouchInput { swipeDown(startY = centerY, endY = centerY + 200f) }
        assertEquals(emptyList<ActionButtonAction>(), actions)
    }

    @Test
    fun aLongPressAsksToChooseTheActions() {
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
    fun theButtonMeetsTheMinimumTouchTarget() {
        show()

        button().assertMinTouchTarget()
    }

    @Test
    fun theButtonNamesItsLongPressAndOffersTheSwipeActionWithoutAGesture() {
        show()
        val config = button().fetchSemanticsNode().config

        assertEquals(string(R.string.home_action_search), config[SemanticsActions.OnClick].label)
        assertEquals(string(R.string.home_action_button_choose), config[SemanticsActions.OnLongClick].label)
        val camera = config[SemanticsActions.CustomActions].single { it.label == string(R.string.home_action_camera) }
        compose.runOnUiThread { camera.action() }
        assertEquals(listOf(ActionButtonAction.Camera), actions)
    }

    @Test
    fun aCameraTapActionIsNamedCamera() {
        show(tap = ActionButtonAction.Camera)

        button().assertHasContentDescription(string(R.string.home_action_camera))
        assertEquals(
            string(R.string.home_action_camera),
            button().fetchSemanticsNode().config.getOrNull(SemanticsActions.OnClick)?.label,
        )
    }
}
