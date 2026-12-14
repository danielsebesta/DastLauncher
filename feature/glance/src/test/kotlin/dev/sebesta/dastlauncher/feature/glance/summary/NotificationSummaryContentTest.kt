package dev.sebesta.dastlauncher.feature.glance.summary

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.glance.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The summary sheet's body: what each state shows and which events its taps send. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
internal class NotificationSummaryContentTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<NotificationSummaryEvent>()
    private val groups = NotificationSummaryPreviewData.groups

    private fun show(state: NotificationSummaryUiState) {
        compose.setContent {
            DastLauncherTheme {
                NotificationSummaryContent(state = state, onEvent = { events += it })
            }
        }
    }

    @Test
    fun aGroupTapOpensItAndItsButtonDismissesIt() {
        show(NotificationSummaryUiState(open = true, accessGranted = true, groups = groups))

        compose.onNodeWithText("Chat").performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.glance_summary_dismiss_app, "Chat"))
            .performClick()

        assertEquals(
            listOf(
                NotificationSummaryEvent.GroupTapped(groups[0].appId),
                NotificationSummaryEvent.GroupDismissed(groups[0].appId),
            ),
            events,
        )
    }

    @Test
    fun aHiddenTitleShowsOnlyThatContentsAreHidden() {
        show(NotificationSummaryUiState(open = true, accessGranted = true, groups = groups))

        compose.onNodeWithText(context.getString(R.string.glance_summary_contents_hidden), useUnmergedTree = true)
            .assertIsDisplayed()
        compose.onNodeWithContentDescription(context.getString(R.string.glance_summary_dismiss_app, "Bank"))
            .assertDoesNotExist()
    }

    @Test
    fun noNotificationsShowsTheEmptyState() {
        show(NotificationSummaryUiState(open = true, accessGranted = true))

        compose.onNodeWithText(context.getString(R.string.glance_summary_empty_title)).assertIsDisplayed()
    }

    @Test
    fun missingAccessAsksThroughTheBanner() {
        show(NotificationSummaryUiState(open = true, accessGranted = false))

        compose.onNodeWithText(context.getString(R.string.glance_summary_access_allow)).performClick()
        compose.onNodeWithText(context.getString(R.string.glance_summary_access_not_now)).performClick()

        assertEquals(listOf(NotificationSummaryEvent.AllowAccess, NotificationSummaryEvent.Dismissed), events)
    }
}
