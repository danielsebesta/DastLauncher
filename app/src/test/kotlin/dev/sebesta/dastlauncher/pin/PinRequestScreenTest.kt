package dev.sebesta.dastlauncher.pin

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.shortcuts.PinProfileKind
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestKind
import dev.sebesta.dastlauncher.data.shortcuts.PinSheet
import dev.sebesta.dastlauncher.data.shortcuts.PinSheetVariant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PinRequestScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private var lastEvent: PinRequestUiEvent? = null

    @Test
    fun theConfirmationNamesTheShortcutAndTheAppThatAsked() {
        show(PinSheetVariant.Confirm)

        composeRule.onNodeWithText("Example site").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.pin_request_from_app, "Browser")).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.pin_request_title)).assertIsDisplayed()
    }

    @Test
    fun addAndCancelAreBothOnTheConfirmation() {
        show(PinSheetVariant.Confirm)

        composeRule.onNodeWithText(context.getString(R.string.pin_request_add)).performClick()
        assertEquals(PinRequestUiEvent.Add, lastEvent)

        composeRule.onNodeWithText(context.getString(R.string.pin_request_cancel)).performClick()
        assertEquals(PinRequestUiEvent.Cancel, lastEvent)
    }

    @Test
    fun aWorkRequestSaysWhichProfileItComesFrom() {
        show(PinSheetVariant.Confirm, PinProfileKind.Work)

        composeRule.onNodeWithText(context.getString(R.string.pin_request_work_profile)).assertIsDisplayed()
    }

    @Test
    fun aShortcutThatIsAlreadyThereOnlyOffersClose() {
        show(PinSheetVariant.AlreadyInFavourites)

        composeRule.onNodeWithText(context.getString(R.string.pin_request_add)).assertDoesNotExist()
        composeRule.onNodeWithText(context.getString(R.string.pin_request_already_pinned)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.pin_request_close)).performClick()
        assertEquals(PinRequestUiEvent.Close, lastEvent)
    }

    @Test
    fun aPrivateSpaceRequestSaysItCannotBeAdded() {
        show(PinSheetVariant.PrivateSpaceRefused, PinProfileKind.Private)

        composeRule.onNodeWithText(context.getString(R.string.pin_request_private_space)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.pin_request_close)).assertIsDisplayed()
    }

    @Test
    fun aWidgetAsksInWidgetWords() {
        show(PinSheetVariant.Confirm, kind = PinRequestKind.AppWidget)

        composeRule.onNodeWithText(context.getString(R.string.pin_request_widget_title)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.pin_request_add_widget)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.pin_request_add_widget)).performClick()
        assertEquals(PinRequestUiEvent.Add, lastEvent)
    }

    @Test
    fun aWidgetThatLapsedSaysSo() {
        show(PinSheetVariant.CannotAddAnymore, kind = PinRequestKind.AppWidget)

        composeRule.onNodeWithText(context.getString(R.string.pin_request_widget_cannot_add)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.pin_request_close)).assertIsDisplayed()
    }

    @Test
    fun theSheetSlidesAwayBeforeTheRequestEnds() {
        var state by mutableStateOf(PinRequestUiState(sheet = sheet(PinSheetVariant.Confirm)))
        var finished = 0
        composeRule.setContent {
            DastLauncherTheme(reducedMotion = false) {
                PinRequestFlow(state, onEvent = {}, onFinish = { finished++ })
            }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        state = PinRequestUiState(isDone = true)
        Snapshot.sendApplyNotifications()
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.onNodeWithText("Example site").assertExists()
        assertEquals(0, finished)

        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Example site").assertDoesNotExist()
        assertEquals(1, finished)
    }

    @Test
    fun aRequestThatNeverShowedASheetEndsAtOnce() {
        var finished = 0
        composeRule.setContent {
            DastLauncherTheme {
                PinRequestFlow(PinRequestUiState(isDone = true), onEvent = {}, onFinish = { finished++ })
            }
        }
        composeRule.waitForIdle()

        assertEquals(1, finished)
    }

    private fun sheet(
        variant: PinSheetVariant,
        profileKind: PinProfileKind = PinProfileKind.Personal,
        kind: PinRequestKind = PinRequestKind.Shortcut,
    ) = PinSheet(
        variant = variant,
        kind = kind,
        label = "Example site",
        requestingAppLabel = "Browser",
        profileKind = profileKind,
    )

    private fun show(
        variant: PinSheetVariant,
        profileKind: PinProfileKind = PinProfileKind.Personal,
        kind: PinRequestKind = PinRequestKind.Shortcut,
    ) {
        composeRule.setContent {
            DastLauncherTheme {
                PinRequestContent(
                    state = PinRequestUiState(sheet = sheet(variant, profileKind, kind)),
                    onEvent = { lastEvent = it },
                )
            }
        }
    }
}
