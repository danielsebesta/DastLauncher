package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderMemberSwipe
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.roundToInt

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FolderMemberSwipeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<AppPopupEvent>()
    private var inputMode: InputModeManager? = null

    private val app =
        FolderMember(id = "maps", name = "Maps", kind = FolderMember.Kind.App, profile = ProfileKind.Personal)

    private val shortcut = FolderMember(
        id = "call",
        name = "Call home",
        kind = FolderMember.Kind.Shortcut,
        profile = ProfileKind.Personal,
    )

    private fun show(
        editing: Boolean = false,
        swipe: FolderMemberSwipe = FolderMemberSwipe(popupActionLabel = LABEL, thumbSide = ThumbSide.Right),
    ) {
        compose.setContent {
            inputMode = LocalInputModeManager.current
            DastLauncherTheme {
                FolderMemberBlock(
                    members = listOf(app, shortcut),
                    editing = editing,
                    onEvent = { events += it },
                    onAddApps = {},
                    onDone = {},
                    swipe = swipe,
                )
            }
        }
    }

    private fun swipe(name: String, gesture: TouchInjectionScope.() -> Unit) {
        compose.onNodeWithText(name).performTouchInput(gesture)
        compose.waitForIdle()
    }

    private fun TouchInjectionScope.pullTo(dp: Float) {
        updatePointerTo(0, Offset(centerX + dp * DENSITY, centerY))
        move()
    }

    private fun popupOpens() = events.filterIsInstance<AppPopupEvent.OpenMemberPopup>()

    @Test
    fun thePopupOpensHeldWhileTheFingerMovesPastThirtyTwoDp() {
        show()

        swipe("Maps") {
            down(center)
            pullTo(MOVE_DP)
            pullTo(SHORT_OF_POPUP_DP)
        }
        assertTrue(popupOpens().isEmpty())

        swipe("Maps") { pullTo(PAST_POPUP_DP) }

        assertEquals(listOf(true), popupOpens().map { it.held })
        assertEquals("maps", popupOpens().single().memberId)
    }

    @Test
    fun thePopupIsHandedTheRowsBoundsInTheWindow() {
        show()
        val row = compose.onNodeWithText("Maps").fetchSemanticsNode().boundsInWindow

        swipe("Maps") {
            down(center)
            pullTo(MOVE_DP)
            pullTo(PAST_POPUP_DP)
        }

        val expected = RowAnchor(
            row.left.roundToInt(),
            row.top.roundToInt(),
            row.right.roundToInt(),
            row.bottom.roundToInt(),
        )
        assertEquals(expected, popupOpens().single().row)
    }

    @Test
    fun liftingPastTheThresholdLeavesThePopupOpen() {
        show()

        swipe("Maps") {
            down(center)
            pullTo(MOVE_DP)
            pullTo(PAST_POPUP_DP)
            up()
        }

        assertEquals(AppPopupEvent.ReleaseMemberPopup, events.last())
        assertFalse(AppPopupEvent.FoldMemberPopup in events)
    }

    @Test
    fun movingBackFoldsThePopupAndLiftingThenLeavesNothingOpen() {
        show()

        swipe("Maps") {
            down(center)
            pullTo(MOVE_DP)
            pullTo(PAST_POPUP_DP)
            pullTo(MOVE_DP)
            up()
        }

        assertEquals(AppPopupEvent.FoldMemberPopup, events.last())
        assertFalse(AppPopupEvent.ReleaseMemberPopup in events)
    }

    @Test
    fun aSystemCancelFoldsThePopup() {
        show()

        swipe("Maps") {
            down(center)
            pullTo(MOVE_DP)
            pullTo(PAST_POPUP_DP)
            cancel()
        }

        assertEquals(AppPopupEvent.FoldMemberPopup, events.last())
        assertFalse(AppPopupEvent.ReleaseMemberPopup in events)
    }

    @Test
    fun theOtherSideOpensThePopupToo() {
        show()

        swipe("Maps") {
            down(center)
            pullTo(-MOVE_DP)
            pullTo(-PAST_POPUP_DP)
        }

        assertEquals(1, popupOpens().size)
    }

    @Test
    fun aSideBoundToNothingIsNotARowSwipe() {
        show(swipe = FolderMemberSwipe(popupActionLabel = LABEL, thumbSide = ThumbSide.Right, towardOther = false))

        swipe("Maps") {
            down(center)
            pullTo(-MOVE_DP)
            pullTo(-PAST_POPUP_DP)
            up()
        }

        assertTrue(popupOpens().isEmpty())
    }

    @Test
    fun aVerticalDragNeverOpensThePopup() {
        show()

        swipe("Maps") {
            down(center)
            moveBy(Offset(MOVE_DP * DENSITY, PAST_POPUP_DP * DENSITY))
            moveBy(Offset(PAST_POPUP_DP * DENSITY, 0f))
            up()
        }

        assertTrue(popupOpens().isEmpty())
    }

    @Test
    fun aLongPressKeepsItsSheetAndTheLaterMoveOpensNoPopup() {
        show()

        swipe("Maps") {
            down(center)
            advanceEventTime(LONG_PRESS_MS)
            pullTo(MOVE_DP)
            pullTo(PAST_POPUP_DP)
            up()
        }

        assertTrue(AppPopupEvent.OpenMember("maps") in events)
        assertTrue(popupOpens().isEmpty())
    }

    @Test
    fun inEditModeTheSwipeDoesNothing() {
        show(editing = true)

        swipe("Maps") {
            down(center)
            pullTo(MOVE_DP)
            pullTo(PAST_SHEET_DP)
            up()
        }

        assertTrue(events.isEmpty())
    }

    @Test
    fun aPinnedShortcutOpensItsSheetOnReleaseAndNoPopup() {
        show()

        swipe("Call home") {
            down(center)
            pullTo(MOVE_DP)
            pullTo(PAST_POPUP_DP)
        }
        assertTrue(events.isEmpty())

        swipe("Call home") {
            pullTo(PAST_SHEET_DP)
            up()
        }

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.OpenMember("call")), events)
    }

    @Test
    fun anAppMemberOffersThePopupAsACustomAction() {
        show()

        val actions = compose.onNodeWithText("Maps").fetchSemanticsNode().config[SemanticsActions.CustomActions]
        compose.runOnUiThread { actions.single { it.label == LABEL }.action() }
        compose.waitForIdle()

        assertEquals(listOf(false), popupOpens().map { it.held })
        val shortcutActions = compose.onNodeWithText("Call home").fetchSemanticsNode().config
            .getOrElse(SemanticsActions.CustomActions) { emptyList() }
        assertTrue(shortcutActions.none { it.label == LABEL })
    }

    @Test
    fun shiftEnterOnAnAppMemberOpensThePopupAndDoesNotLaunchIt() {
        show()
        compose.runOnUiThread { inputMode?.requestInputMode(InputMode.Keyboard) }
        val row = compose.onNodeWithText("Maps")
        row.performSemanticsAction(SemanticsActions.RequestFocus)

        row.performKeyInput {
            keyDown(Key.ShiftLeft)
            keyDown(Key.Enter)
            keyUp(Key.Enter)
            keyUp(Key.ShiftLeft)
        }
        compose.waitForIdle()

        assertEquals(listOf(false), popupOpens().map { it.held })
        assertTrue(events.none { it is AppPopupEvent.LaunchMember })
    }

    private companion object {
        const val LABEL = "Notifications and shortcuts"
        const val DENSITY = 3f
        const val MOVE_DP = 12f
        const val SHORT_OF_POPUP_DP = 30f
        const val PAST_POPUP_DP = 40f
        const val PAST_SHEET_DP = 100f
        const val LONG_PRESS_MS = 1_000L
    }
}
