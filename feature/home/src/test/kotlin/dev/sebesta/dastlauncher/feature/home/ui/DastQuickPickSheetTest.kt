package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h1200dp-xxhdpi")
class DastQuickPickSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val picks = mutableListOf<Pair<DastButtonSlot, DastButtonAction>>()
    private var moreRequests = 0

    private fun string(id: Int) = context.getString(id)

    private fun show(state: DastButtonState = DastButtonState(), initialSlot: DastButtonSlot = DastButtonSlot.Tap) {
        compose.setContent {
            DastLauncherTheme {
                DastQuickPickContent(
                    state = state,
                    onPick = { slot, action -> picks += slot to action },
                    onMoreInSettings = { moreRequests++ },
                    initialSlot = initialSlot,
                )
            }
        }
    }

    @Test
    fun theTapListsEveryChoiceWithTheActionInUseMarkedAndNoNothing() {
        show(DastButtonState(tap = DastButtonAction.Camera))

        compose.onNodeWithText(string(R.string.home_action_search)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_dast_chooser_current)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_dast_nothing)).assertDoesNotExist()
    }

    @Test
    fun aPickReportsTheSlotAndTheAction() {
        show()

        compose.onNodeWithText(string(R.string.home_action_camera)).performClick()

        assertEquals(listOf(DastButtonSlot.Tap to DastButtonAction.Camera), picks)
    }

    @Test
    fun switchingToTheSwipeUpOffersNothingAndPicksForThatSlot() {
        show()

        compose.onNodeWithText(string(R.string.home_quickpick_slot_swipe_up)).performClick()
        compose.onNodeWithText(string(R.string.home_dast_nothing)).assertIsDisplayed().performClick()

        assertEquals(listOf(DastButtonSlot.SwipeUp to DastButtonAction.Nothing), picks)
    }

    @Test
    fun theFlashlightRowIsNamedWithoutAStateAndTheRowInUseSaysSo() {
        show(DastButtonState(tap = DastButtonAction.Flashlight, torchOn = true))

        compose.onNodeWithText(string(R.string.home_quickpick_flashlight)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_dast_flashlight_on)).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.home_dast_chooser_current)).assertIsDisplayed()
    }

    @Test
    fun theSettingsRouteIsStillThere() {
        show(initialSlot = DastButtonSlot.SwipeUp)

        compose.onNodeWithText(string(R.string.home_dast_chooser_more)).performClick()

        assertEquals(1, moreRequests)
        assertNull(picks.firstOrNull())
    }
}
