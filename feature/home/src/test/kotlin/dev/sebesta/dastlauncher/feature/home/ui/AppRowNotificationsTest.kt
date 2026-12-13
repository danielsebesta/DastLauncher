package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationPreview
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR

/** What a row shows about its app's notifications: a count always, the newest text under favourites only. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class AppRowNotificationsTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val messages = PreviewData.favourites.first { it.label == "Messages" }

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
    fun `an app list row counts without showing the notification text`() {
        show(RowLayer.AppList)

        compose.onAllNodesWithContentDescription(unreadDescription()).assertCountEquals(0)
        compose.onNodeWithContentDescription(countDescription(2)).assertExists()
    }

    @Test
    fun `an icon only favourite row is named by its label without drawing it`() {
        show(RowLayer.Favourites, showFavouriteLabels = false)

        compose.onNodeWithContentDescription(messages.label).assertExists()
        compose.onAllNodesWithText(messages.label).assertCountEquals(0)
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
                        highlighted = null,
                        notifications = notifications,
                        onLaunch = { _, _ -> },
                        onOptions = {},
                        onFolder = {},
                        onRowPopup = { _, _ -> },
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
                    preview = RowNotificationPreview("chat-1", "Anna: On my way", 1_000L),
                ),
            ),
        )
    }

    private fun unreadDescription(): String =
        context.getString(DesignSystemR.string.designsystem_unread_notification, "Anna: On my way")

    private fun countDescription(count: Int): String =
        context.resources.getQuantityString(DesignSystemR.plurals.designsystem_notification_count, count, count)
}
