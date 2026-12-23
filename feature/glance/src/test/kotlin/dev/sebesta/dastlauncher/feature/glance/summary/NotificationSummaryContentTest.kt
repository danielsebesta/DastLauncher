package dev.sebesta.dastlauncher.feature.glance.summary

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.data.notifications.model.SheetSummary
import dev.sebesta.dastlauncher.feature.glance.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.sebesta.dastlauncher.core.ui.R as UiR

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
internal class NotificationSummaryContentTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<NotificationSummaryEvent>()
    private val chat = AppEntryId("dev.example.chat", "dev.example.chat.Main", 0L)

    private fun show(state: NotificationSummaryUiState) {
        compose.setContent {
            DastLauncherTheme {
                NotificationSummaryContent(state = state, onEvent = { events += it })
            }
        }
    }

    private fun note(key: String, title: String, text: String = "", clearable: Boolean = true) =
        note(key, SheetSummary(title, text), clearable)

    private fun note(key: String, contents: SheetSummary, clearable: Boolean = true) =
        SummaryNotification(key = key, contents = contents, postedAtMillis = 1_000L, clearable = clearable)

    private fun group(vararg notifications: SummaryNotification) = NotificationSummaryGroup(
        appId = chat,
        label = "Chat",
        workProfile = false,
        notifications = notifications.toList(),
    )

    private fun withGroups(vararg groups: NotificationSummaryGroup) =
        NotificationSummaryUiState(open = true, accessGranted = true, groups = groups.toList(), nowMillis = 2_000L)

    @Test
    fun theAppHeaderOpensTheApp() {
        show(withGroups(group(note("a", "Alice", "On my way"))))

        compose.onNodeWithText(context.getString(R.string.glance_summary_group_header, "Chat", 1)).performClick()

        assertEquals(listOf(NotificationSummaryEvent.AppTapped(chat)), events)
    }

    @Test
    fun aNotificationRowOpensThatNotification() {
        show(withGroups(group(note("a", "Alice", "On my way"))))

        compose.onNodeWithText("Alice").performClick()

        assertEquals(listOf(NotificationSummaryEvent.NotificationTapped("a")), events)
    }

    @Test
    fun aRowsButtonDismissesJustThatNotification() {
        show(withGroups(group(note("a", "Alice"), note("b", "Bob"))))

        compose.onAllNodesWithContentDescription(
            context.getString(R.string.glance_summary_dismiss_notification, "Chat"),
        )
            .onFirst()
            .performClick()

        assertEquals(listOf(NotificationSummaryEvent.NotificationDismissed("a")), events)
    }

    @Test
    fun aPhotoInAGroupSaysWhoSentIt() {
        val photo = SheetSummary("Hike", sender = "Bob", attachment = MessageAttachment.Image)
        show(withGroups(group(note("photo", photo, clearable = false))))

        compose.onNodeWithText("Bob: ${context.getString(UiR.string.ui_attachment_photo)}", useUnmergedTree = true)
            .assertIsDisplayed()
        compose.onNodeWithContentDescription(context.getString(R.string.glance_summary_dismiss_notification, "Chat"))
            .assertDoesNotExist()
    }

    @Test
    fun anAppShowsFiveRowsAndTheRestOnRequest() {
        val many = Array(7) { index -> note("n$index", "Note $index") }
        show(withGroups(group(*many)))

        compose.onNodeWithText(
            context.resources.getQuantityString(R.plurals.glance_summary_show_more, 2, 2),
        ).performScrollTo().performClick()

        assertEquals(listOf(NotificationSummaryEvent.GroupExpansionToggled(chat)), events)
    }

    @Test
    fun theFooterClosesTheSummary() {
        show(withGroups(group(note("a", "Alice"))))

        compose.onNodeWithText(context.getString(R.string.glance_summary_close)).performScrollTo().performClick()

        assertEquals(listOf(NotificationSummaryEvent.Dismissed), events)
    }

    @Test
    fun theFooterSchedulesTheNextSummary() {
        show(withGroups(group(note("a", "Alice"))))

        compose.onNodeWithText(context.getString(R.string.glance_summary_close_and_schedule))
            .performScrollTo()
            .performClick()

        assertEquals(listOf(NotificationSummaryEvent.CloseAndScheduleNext), events)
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
