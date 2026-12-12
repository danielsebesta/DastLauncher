package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import android.view.KeyEvent as AndroidKeyEvent

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FolderMembersTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<AppPopupEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int) = context.getString(id)

    private fun member(id: String, name: String) = FolderMember(
        id = id,
        name = name,
        kind = FolderMember.Kind.App,
        profile = ProfileKind.Personal,
    )

    private fun showEditing() {
        compose.setContent {
            DastLauncherTheme {
                FolderMemberBlock(
                    members = listOf(member("a", "Alpha"), member("b", "Beta"), member("c", "Gamma")),
                    editing = true,
                    onEvent = { events += it },
                    onAddApps = {},
                    onDone = {},
                )
            }
        }
    }

    private fun handle(index: Int) =
        compose.onAllNodesWithContentDescription(string(R.string.apppopup_reorder))[index]

    private fun pressOnHandle(index: Int, key: Key) {
        handle(index).performSemanticsAction(SemanticsActions.RequestFocus)
        compose.waitForIdle()
        handle(index).assertIsFocused()
        val keyCode = when (key) {
            Key.DirectionUp -> AndroidKeyEvent.KEYCODE_DPAD_UP
            Key.DirectionDown -> AndroidKeyEvent.KEYCODE_DPAD_DOWN
            else -> error("unsupported key $key")
        }
        handle(index).performKeyPress(KeyEvent(AndroidKeyEvent(AndroidKeyEvent.ACTION_DOWN, keyCode)))
        handle(index).performKeyPress(KeyEvent(AndroidKeyEvent(AndroidKeyEvent.ACTION_UP, keyCode)))
        compose.waitForIdle()
    }

    private fun invokeCustomAction(index: Int, label: String) {
        val action = handle(index).fetchSemanticsNode().config[SemanticsActions.CustomActions]
            .first { it.label == label }
        compose.runOnUiThread { action.action() }
        compose.waitForIdle()
    }

    @Test
    fun theMiddleHandleOffersMoveUpAndMoveDownCustomActions() {
        showEditing()

        val labels = handle(1).fetchSemanticsNode().config[SemanticsActions.CustomActions].map { it.label }

        assertTrue(string(R.string.apppopup_move_up) in labels)
        assertTrue(string(R.string.apppopup_move_down) in labels)
    }

    @Test
    fun theEdgeHandlesOmitTheImpossibleDirection() {
        showEditing()

        val first = handle(0).fetchSemanticsNode().config[SemanticsActions.CustomActions].map { it.label }
        val last = handle(2).fetchSemanticsNode().config[SemanticsActions.CustomActions].map { it.label }

        assertTrue(string(R.string.apppopup_move_up) !in first)
        assertTrue(string(R.string.apppopup_move_down) in first)
        assertTrue(string(R.string.apppopup_move_up) in last)
        assertTrue(string(R.string.apppopup_move_down) !in last)
    }

    @Test
    fun theCustomActionsMoveTheMember() {
        showEditing()

        invokeCustomAction(1, string(R.string.apppopup_move_up))
        invokeCustomAction(1, string(R.string.apppopup_move_down))

        assertEquals(
            listOf(
                AppPopupEvent.MoveMember("b", up = true),
                AppPopupEvent.MoveMember("b", up = false),
            ),
            events,
        )
    }

    @Test
    fun directionKeysMoveTheMemberOnKeyUp() {
        showEditing()

        pressOnHandle(1, Key.DirectionUp)
        pressOnHandle(1, Key.DirectionDown)
        compose.waitForIdle()

        assertEquals(
            listOf(
                AppPopupEvent.MoveMember("b", up = true),
                AppPopupEvent.MoveMember("b", up = false),
            ),
            events,
        )
    }

    @Test
    fun directionKeysAtTheEdgesDoNotMove() {
        showEditing()

        pressOnHandle(0, Key.DirectionUp)
        pressOnHandle(2, Key.DirectionDown)
        compose.waitForIdle()

        assertTrue(events.isEmpty())
    }
}
