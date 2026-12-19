package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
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

/** A folder row among the favourites: what it shows and the three ways to open its sheet (folders spec rule 2). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class FolderRowTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val folderId = PreviewData.PREVIEW_FOLDER_ID

    private fun ready(thumbSide: ThumbSide = ThumbSide.Right) = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItemsWithFolder,
        sections = PreviewData.homeSections,
        preferences = HomePreferences(thumbSide = thumbSide),
    )

    private fun show(state: HomeUiState) {
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(
                    state,
                    onEvent = { event ->
                        if (event !is HomeEvent.TouchEnded && event !is HomeEvent.ColumnAtRestChanged) events += event
                    },
                )
            }
        }
    }

    private fun opened(): List<HomeFolderEvent> = events.filterIsInstance<HomeFolderEvent.Opened>()

    @Test
    fun theRowShowsTheNameAndHowManyAppsItHolds() {
        show(ready())

        compose.onNodeWithText("Work").assertIsDisplayed()
        compose.onNodeWithText(context.resources.getQuantityString(R.plurals.home_folder_item_count, 3, 3))
            .assertIsDisplayed()
    }

    @Test
    fun aTapOpensTheFolderSheetAndLaunchesNothing() {
        show(ready())

        compose.onNodeWithText("Work").performClick()

        assertEquals(listOf(HomeFolderEvent.Opened(folderId)), opened())
        assertTrue(events.none { it is HomeEvent.AppLaunchRequested })
    }

    @Test
    fun aLongPressOpensTheFolderSheetNotAnAppSheet() {
        show(ready())

        compose.onNodeWithText("Work").performTouchInput { longClick() }
        compose.waitForIdle()

        assertEquals(listOf(HomeFolderEvent.Opened(folderId)), opened())
        assertTrue(events.none { it is HomeEvent.AppOptionsRequested })
    }

    @Test
    fun aLongPressShowsTheFolderSheetBeforeTheFingerLiftsAndUpDoesNotCloseIt() {
        val members = listOf(FolderMember("member", "Folio", FolderMember.Kind.App, ProfileKind.Personal))
        var state by mutableStateOf<HomeUiState>(ready())
        compose.mainClock.autoAdvance = false
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(state, onEvent = { event ->
                    events += event
                    if (event == HomeFolderEvent.Opened(folderId)) {
                        state = (state as HomeUiState.Ready).copy(
                            folderSheet = FolderSheetContent(folderId.toString(), "Work", members),
                        )
                    }
                })
            }
        }
        val row = HomeTestTags.folderRow(folderId)

        compose.onNodeWithTag(row).performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(900)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        assertEquals(listOf(HomeFolderEvent.Opened(folderId)), opened())
        compose.onNodeWithText("Folio").assertIsDisplayed()
        compose.onNodeWithTag(row).performTouchInput { up() }
        compose.waitForIdle()

        compose.onNodeWithText("Folio").assertIsDisplayed()
        assertTrue(events.none { it is HomeEvent.AppLaunchRequested })
    }

    @Test
    fun aSwipeTowardTheThumbOpensTheFolderSheetNotARowPopup() {
        show(ready(thumbSide = ThumbSide.Right))

        compose.onNodeWithText("Work").performTouchInput {
            down(center)
            moveBy(Offset(150f, 0f))
            moveBy(Offset(150f, 0f))
            up()
        }
        compose.waitForIdle()

        assertEquals(listOf(HomeFolderEvent.Opened(folderId)), opened())
        assertTrue(events.none { it is HomeEvent.RowPopupRequested })
    }

    @Test
    fun theFolderSheetShowsItsAppsAndEveryChoiceReachesTheHost() {
        val members = listOf("Folio", "Sketch").map { name ->
            FolderMember(id = name, name = name, kind = FolderMember.Kind.App, profile = ProfileKind.Personal)
        }
        show(ready().copy(folderSheet = FolderSheetContent(folderId = "1", name = "Work", members = members)))

        compose.onNodeWithText("Folio").performClick()

        val sheet = events.filterIsInstance<HomeFolderEvent.Sheet>().single()
        assertEquals(AppPopupEvent.LaunchMember("Folio"), sheet.event)
    }
}
