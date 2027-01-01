package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupScreen
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupPage
import dev.sebesta.dastlauncher.feature.apppopup.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w700dp-h900dp-mdpi")
class FolderPopupTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<AppPopupEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int) = context.getString(id)

    private fun show() {
        val members = listOf("Docs", "Drive", "Tasks").map { name ->
            FolderMember(id = name, name = name, kind = FolderMember.Kind.App, profile = ProfileKind.Personal)
        }
        compose.setContent {
            DastLauncherTheme {
                Box {
                    AppPopupScreen(
                        state = AppPopupUiState(PopupPage.Folder(FolderSheetContent("1", "Work", members))),
                        onEvent = { events += it },
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun pane() = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle))
        .fetchSemanticsNode().boundsInRoot

    @Test
    fun theFolderOpensAsACentredCardNotABottomSheet() {
        show()

        val bounds = pane()
        assertEquals(360f, bounds.width, 0.5f)
        assertEquals(170f, bounds.left, 0.5f)
        assertEquals(170f, 700f - bounds.right, 0.5f)
        assertEquals(450f, (bounds.top + bounds.bottom) / 2, 0.5f)
        compose.onNodeWithText("Docs").assertIsDisplayed()
    }

    @Test
    fun theCardIsAnnouncedAsAPaneNamedAfterTheFolder() {
        show()

        val title = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle))
            .fetchSemanticsNode().config[SemanticsProperties.PaneTitle]
        assertEquals("Work", title)
    }

    @Test
    fun theActionsHeadingIsQuiet() {
        show()

        compose.onNodeWithText(string(R.string.apppopup_heading_actions)).assertIsDisplayed()
    }

    @Test
    fun theCloseButtonIsA48dpTargetAndCloses() {
        show()

        compose.onNodeWithContentDescription(string(R.string.apppopup_close))
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        compose.waitForIdle()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.Close), events)
    }

    @Test
    fun aTapOutsideTheCardCloses() {
        show()

        compose.onRoot().performTouchInput { click(Offset(5f, 5f)) }
        compose.waitForIdle()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.Close), events)
    }

    @Test
    fun aLongPressOnAMemberOpensOptionsBeforeUpAndUpDoesNotActivateTheMember() {
        show()
        compose.mainClock.autoAdvance = false
        val member = compose.onNodeWithText("Docs")

        member.performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(900)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        assertEquals(listOf(AppPopupEvent.OpenMember("Docs")), events)
        member.performTouchInput { up() }
        compose.waitForIdle()

        assertEquals(listOf(AppPopupEvent.OpenMember("Docs")), events)
    }

    @Test
    fun backCloses() {
        show()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        assertTrue(events.contains(AppPopupEvent.Close))
    }

    @Test
    fun theRenameSheetSlidesAwayAfterDone() {
        show()
        compose.onNodeWithText(string(R.string.apppopup_rename)).performClick()
        compose.waitForIdle()
        val done = compose.onNodeWithText(string(R.string.apppopup_done), useUnmergedTree = true)
        val open = done.fetchSemanticsNode().positionOnScreen.y

        compose.mainClock.autoAdvance = false
        done.performClick()
        repeat(6) { compose.mainClock.advanceTimeByFrame() }

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.Rename("Work")), events)
        assertTrue(done.fetchSemanticsNode().positionOnScreen.y > open)

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        done.assertDoesNotExist()
    }
}
