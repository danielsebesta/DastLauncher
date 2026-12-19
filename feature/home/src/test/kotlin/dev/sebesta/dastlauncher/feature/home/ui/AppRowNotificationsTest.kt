package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationPreview
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR

/** What a row shows about its app's notifications: a count always, the newest text under the name. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class AppRowNotificationsTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val messages = PreviewData.favourites.first { it.label == "Messages" }
    private val launched = mutableListOf<AppEntry>()
    private val previewOpened = mutableListOf<String>()
    private val previewDismissed = mutableListOf<String>()
    private val detailsOpened = mutableListOf<AppEntry>()
    private val previewText = "Anna: On my way"

    @Test
    fun `a favourite row shows the newest notification under its name`() {
        show(RowLayer.Favourites)

        compose.onAllNodesWithContentDescription(unreadDescription()).assertCountEquals(1)
    }

    @Test
    fun `a favourite row marks how many notifications the app has`() {
        show(RowLayer.Favourites)

        compose.onNodeWithContentDescription(countDescription(2)).assertExists()
    }

    @Test
    fun `an app list row shows the newest notification too`() {
        show(RowLayer.AppList)

        compose.onAllNodesWithContentDescription(unreadDescription()).assertCountEquals(1)
        compose.onNodeWithContentDescription(countDescription(2)).assertExists()
    }

    @Test
    fun `an icon only favourite row is named by its label without drawing it`() {
        show(RowLayer.Favourites, showFavouriteLabels = false)

        compose.onNodeWithContentDescription(messages.label).assertExists()
        compose.onAllNodesWithText(messages.label).assertCountEquals(0)
    }

    @Test
    fun `tapping the preview opens the app like the rest of the row`() {
        show(RowLayer.Favourites)

        val preview = compose.onNode(hasText(previewText), useUnmergedTree = true)
            .fetchSemanticsNode()
            .boundsInRoot
        compose.onRoot().performTouchInput { click(preview.center) }
        compose.waitForIdle()

        assertEquals(listOf(messages), launched)
        assertTrue(previewOpened.isEmpty())
    }

    @Test
    fun `the arrow opens the notification detail instead of the app`() {
        show(RowLayer.Favourites)

        compose.onNodeWithContentDescription(context.getString(R.string.home_app_action_row_popup)).performClick()

        assertEquals(listOf(messages), detailsOpened)
        assertTrue(launched.isEmpty())
    }

    @Test
    fun `tapping the label still launches the app`() {
        show(RowLayer.Favourites)

        compose.onNodeWithText(messages.label).performClick()

        assertEquals(listOf(messages), launched)
        assertTrue(previewOpened.isEmpty())
        assertTrue(previewDismissed.isEmpty())
    }

    @Test
    fun `a row without notifications shows neither`() {
        show(RowLayer.Favourites, RowNotifications.None)

        compose.onAllNodesWithContentDescription(unreadDescription()).assertCountEquals(0)
        compose.onAllNodesWithContentDescription(countDescription(2)).assertCountEquals(0)
    }

    private fun show(
        layer: RowLayer,
        notifications: RowNotifications = indicators(),
        showFavouriteLabels: Boolean = true,
    ) {
        compose.setContent {
            DastLauncherTheme {
                AppRow(
                    app = messages,
                    layer = layer,
                    environment = RowEnvironment(
                        thumbSide = ThumbSide.Right,
                        bounds = RowBoundsRegistry(),
                        swipe = RowSwipeState(rememberCoroutineScope()),
                        highlighted = remember { mutableStateOf(null) },
                        notifications = remember { mutableStateOf(notifications) },
                        onLaunch = { app, _ -> launched += app },
                        onPreviewOpen = { _, key, _ -> previewOpened += key },
                        onPreviewDismiss = { key -> previewDismissed += key },
                        onOptions = {},
                        onFolder = {},
                        onRowPopup = { app, _ -> detailsOpened += app },
                        showFavouriteLabels = showFavouriteLabels,
                    ),
                    alpha = { 1f },
                )
            }
        }
    }

    private fun indicators(): RowNotifications {
        val key = NotificationAppKey(messages.id.packageName, messages.id.profileSerial)
        return RowNotifications(
            mapOf(
                key to AppNotifications(
                    key = key,
                    count = 2,
                    exceedsCap = false,
                    preview = RowNotificationPreview("chat-1", previewText, 1_000L),
                ),
            ),
        )
    }

    private fun unreadDescription(): String =
        context.getString(DesignSystemR.string.designsystem_unread_notification, "Anna: On my way")

    private fun countDescription(count: Int): String =
        context.resources.getQuantityString(DesignSystemR.plurals.designsystem_notification_count, count, count)
}
