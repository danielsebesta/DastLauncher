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

/** Home menu body: row visibility and the event each row emits. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class HomeMenuContentTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<HomeEvent>()
    private var dismissed = 0

    private fun string(id: Int) = context.getString(id)

    private fun show(showWidgetsRow: Boolean = true, wallpaperAvailable: Boolean = true) {
        compose.setContent {
            DastLauncherTheme {
                HomeMenuContent(
                    showWidgetsRow = showWidgetsRow,
                    onEvent = { events += it },
                    onDismiss = { dismissed++ },
                    wallpaperAvailable = wallpaperAvailable,
                )
            }
        }
    }

    @Test
    fun theFixedRowsAreShownInSpecOrder() {
        show()

        compose.onNodeWithText(string(R.string.home_menu_title)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_action_search)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_action_open_app_list)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_menu_widgets)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_action_add_widget)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_menu_edit_favourites)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_menu_wallpaper)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_settings_row)).assertIsDisplayed()
    }

    @Test
    fun widgetsAndWallpaperAreOmittedWhenTheyDoNotApply() {
        show(showWidgetsRow = false, wallpaperAvailable = false)

        compose.onNodeWithText(string(R.string.home_menu_widgets)).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.home_menu_wallpaper)).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.home_action_add_widget)).assertIsDisplayed()
    }

    @Test
    fun widgetsAndAddWidgetBothRequestThePicker() {
        show()

        compose.onNodeWithText(string(R.string.home_menu_widgets)).performClick()
        compose.onNodeWithText(string(R.string.home_action_add_widget)).performClick()

        assertEquals(2, dismissed)
        assertEquals(
            listOf(HomeEvent.AddWidgetRequested, HomeEvent.AddWidgetRequested),
            events,
        )
    }

    @Test
    fun searchSettingsAndFavouritesEmitTheirEvents() {
        show(wallpaperAvailable = false)

        compose.onNodeWithText(string(R.string.home_action_search)).performClick()
        compose.onNodeWithText(string(R.string.home_action_open_app_list)).performClick()
        compose.onNodeWithText(string(R.string.home_menu_edit_favourites)).performClick()
        compose.onNodeWithText(string(R.string.home_settings_row)).performClick()

        assertEquals(
            listOf(
                HomeEvent.OpenSearchRequested,
                HomeEvent.OpenAppListRequested,
                HomeEvent.EditFavouritesRequested,
                HomeEvent.OpenSettingsRequested,
            ),
            events,
        )
        assertEquals(4, dismissed)
    }
}
