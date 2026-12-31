package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentBlock
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentChoice
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.apppopup.RowPopup
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WidgetInvitationTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<AppPopupEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val bare = AppSheetContent(
        entryId = "camera",
        shownName = "Camera",
        systemLabel = "Camera",
        profile = ProfileKind.Personal,
        isHome = true,
        publishesWidgets = true,
    )

    private fun show(content: AppSheetContent = bare, reading: Boolean = false) {
        compose.setContent {
            DastLauncherTheme {
                RowPopup(
                    state = RowPopupUiState(content, RowAnchor(0, 100, 300, 160), reading = reading),
                    onEvent = { events += it },
                    widget = {},
                )
            }
        }
        compose.waitForIdle()
    }

    private fun invitation() = compose.onNodeWithText(context.getString(R.string.apppopup_widget_invitation))

    private fun nothing() = compose.onNodeWithText(context.getString(R.string.apppopup_nothing_to_show))

    @Test
    fun anEmptyPopupInvitesAWidget() {
        show()

        nothing().assertDoesNotExist()
        invitation().assertIsDisplayed().performClick()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.AddWidget), events)
    }

    @Test
    fun theInvitationWaitsUntilTheShortcutsAreRead() {
        show(reading = true)

        invitation().assertDoesNotExist()
        nothing().assertDoesNotExist()
    }

    @Test
    fun aPopupThatHidesWidgetsSaysThereIsNothing() {
        show(bare.copy(popupContent = PopupContentChoice(setOf(PopupContentBlock.Widget))))

        invitation().assertDoesNotExist()
        nothing().assertIsDisplayed()
    }
}
