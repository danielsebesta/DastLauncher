package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.SheetCapabilities
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeRowPopup
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class RowPopupHostTest {
    @get:Rule
    val compose = createComposeRule()

    private val received = mutableListOf<HomeEvent>()

    /** The screen also reports scroll rest on start; only the events a touch caused matter here. */
    private val events get() = received.filterNot { it is HomeEvent.ColumnAtRestChanged }
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val maps = PreviewData.favourites.first { it.label == "Phone" }
    private val bounds = SourceBounds(left = 0, top = 600, right = 1080, bottom = 760)

    private fun popup() = HomeRowPopup(
        app = maps,
        bounds = bounds,
        ui = RowPopupUiState(
            content = AppSheetContent(
                entryId = rowId(maps.id),
                shownName = maps.label,
                systemLabel = maps.label,
                profile = maps.profileKind,
                capabilities = SheetCapabilities(pinShortcuts = false),
                shortcuts = listOf(
                    PopupShortcut(id = "dial", shortLabel = "Dial", longLabel = "", rank = 0, manifest = true),
                ),
            ),
            anchor = RowAnchor(bounds.left, bounds.top, bounds.right, bounds.bottom),
            notifications = listOf(RowNotification("k", "Alice", "On my way", postedAtMillis = 0)),
        ),
    )

    private fun show(rowPopup: HomeRowPopup? = null) {
        val state = HomeUiState.Ready(
            favouriteItems = PreviewData.favouriteItems,
            sections = PreviewData.homeSections,
            preferences = HomePreferences(),
            rowPopup = rowPopup,
        )
        compose.setContent { DastLauncherTheme { HomeScreen(state, onEvent = { received += it }) } }
        compose.waitForIdle()
    }

    @Test
    fun theNotificationsAndShortcutsActionOpensThePopupWithoutAGesture() {
        show()
        val row = compose.onNodeWithText("Phone").fetchSemanticsNode()
        val label = context.getString(R.string.home_app_action_row_popup)

        val action = row.config[SemanticsActions.CustomActions].first { it.label == label }
        compose.runOnUiThread { action.action() }

        val requested = events.filterIsInstance<HomeEvent.RowPopupRequested>().single()
        assertEquals(maps, requested.app)
        assertTrue(requested.bounds.bottom > requested.bounds.top)
    }

    @Test
    fun theOpenPopupShowsTheRowsAppItsNotificationsAndItsShortcuts() {
        show(popup())

        compose.onNodeWithText("Alice").assertIsDisplayed()
        compose.onNodeWithText("Dial").assertIsDisplayed()
    }

    @Test
    fun choicesInThePopupBecomeHomeEvents() {
        show(popup())

        compose.onNodeWithText("Dial").performClick()
        compose.onNodeWithText("Alice").performClick()
        compose.onNodeWithText(
            context.getString(dev.sebesta.dastlauncher.feature.apppopup.R.string.apppopup_more_options),
        )
            .performClick()

        assertEquals(
            listOf(
                HomeEvent.RowPopupEvent(AppPopupEvent.LaunchShortcut("dial")),
                HomeEvent.RowPopupEvent(AppPopupEvent.OpenNotification("k")),
                HomeEvent.AppOptionsRequested(maps),
            ),
            events,
        )
    }

    @Test
    fun aTapOutsideThePopupDismissesItAndNothingBehindItReceivesTheTouch() {
        show(popup())

        compose.onRoot().performTouchInput { click(Offset(20f, 100f)) }
        compose.waitForIdle()

        assertEquals(listOf<HomeEvent>(HomeEvent.RowPopupDismissed), events)
    }

    @Test
    fun externalDismissalKeepsLastValidContentDuringExitAndClearsWhenSettled() {
        var rowPopup by mutableStateOf<HomeRowPopup?>(popup())
        compose.setContent {
            DastLauncherTheme(reducedMotion = false) {
                HomeScreen(
                    HomeUiState.Ready(
                        favouriteItems = PreviewData.favouriteItems,
                        sections = PreviewData.homeSections,
                        preferences = HomePreferences(),
                        rowPopup = rowPopup,
                    ),
                    onEvent = { received += it },
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Alice").assertIsDisplayed()

        compose.mainClock.autoAdvance = false
        rowPopup = null
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText("Alice").assertExists()

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText("Alice").assertDoesNotExist()
    }

    @Test
    fun externalDismissalWithReducedMotionClearsImmediately() {
        var rowPopup by mutableStateOf<HomeRowPopup?>(popup())
        compose.setContent {
            DastLauncherTheme(reducedMotion = true) {
                HomeScreen(
                    HomeUiState.Ready(
                        favouriteItems = PreviewData.favouriteItems,
                        sections = PreviewData.homeSections,
                        preferences = HomePreferences(),
                        rowPopup = rowPopup,
                    ),
                    onEvent = { received += it },
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Alice").assertIsDisplayed()

        rowPopup = null
        compose.waitForIdle()
        compose.onNodeWithText("Alice").assertDoesNotExist()
    }
}
