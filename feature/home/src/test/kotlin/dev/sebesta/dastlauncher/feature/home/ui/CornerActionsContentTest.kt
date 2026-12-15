package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Corner quick-action sheet body: the four routes and the event each one emits (parity X5). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class CornerActionsContentTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<HomeEvent>()
    private var dismissed = 0

    private fun string(id: Int) = context.getString(id)

    private fun show() {
        compose.setContent {
            DastLauncherTheme {
                CornerActionsContent(
                    onEvent = { events += it },
                    onDismiss = { dismissed++ },
                )
            }
        }
    }

    @Test
    fun theSheetShowsItsTitleAndTheFourQuickActions() {
        show()

        compose.onNodeWithText(string(R.string.home_corner_actions)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_action_search)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_action_open_app_list)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_action_add_widget)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_settings_row)).assertIsDisplayed()
    }

    @Test
    fun everyRowDismissesThenEmitsItsHomeEvent() {
        show()

        compose.onNodeWithText(string(R.string.home_action_search)).performClick()
        compose.onNodeWithText(string(R.string.home_action_open_app_list)).performClick()
        compose.onNodeWithText(string(R.string.home_action_add_widget)).performClick()
        compose.onNodeWithText(string(R.string.home_settings_row)).performClick()

        assertEquals(
            listOf(
                HomeEvent.OpenSearchRequested,
                HomeEvent.OpenAppListRequested,
                HomeEvent.AddWidgetRequested,
                HomeEvent.OpenSettingsRequested,
            ),
            events,
        )
        assertEquals(4, dismissed)
    }
}
