package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.apps.AppShortcut
import dev.sebesta.dastlauncher.feature.home.AppOptions
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.toSheetContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.sebesta.dastlauncher.feature.apppopup.R as SheetR

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeAppSheetTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val phone = PreviewData.favourites.first { it.label == "Phone" }

    private var state by mutableStateOf<HomeUiState>(HomeUiState.Loading)

    private fun string(id: Int) = context.getString(id)

    private fun show(shortcuts: List<AppShortcut> = emptyList(), isOwn: Boolean = false) {
        val base = HomeUiState.Ready(favouriteItems = PreviewData.favouriteItems, sections = PreviewData.homeSections)
        state = base
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(state, onEvent = { event ->
                    events += event
                    if (event.changesTheSheet()) {
                        state = base.copy(optionsFor = optionsAfter(event, shortcuts, isOwn))
                    }
                })
            }
        }
    }

    private fun HomeEvent.changesTheSheet() = this is HomeEvent.AppOptionsRequested ||
        this is HomeEvent.AppOptionsDismissed ||
        this is HomeEvent.AppInfoRequested ||
        this is HomeEvent.UninstallRequested ||
        this is HomeEvent.ShortcutLaunchRequested

    private fun optionsAfter(event: HomeEvent, shortcuts: List<AppShortcut>, isOwn: Boolean): AppOptions? {
        val app: AppEntry = (event as? HomeEvent.AppOptionsRequested)?.app ?: return null
        val own = app.copy(id = app.id.copy(packageName = context.packageName), isSelf = true).takeIf { isOwn } ?: app
        val content = own.toSheetContent(isFavourite = true, isHomeApp = true, shortcuts = shortcuts)
        return AppOptions(own, content)
    }

    private fun longPress(label: String) {
        compose.onNodeWithText(label).performTouchInput { longClick() }
        compose.waitForIdle()
    }

    @Test
    fun aLongPressOnARowOpensTheSheetWithTheAppsNameAndActions() {
        show()

        longPress("Phone")

        assertTrue(events.any { it is HomeEvent.AppOptionsRequested && it.app == phone })
        compose.onNodeWithText(string(SheetR.string.apppopup_tile_favourite)).assertIsDisplayed()
        compose.onNodeWithText(string(SheetR.string.apppopup_edit)).assertIsDisplayed()
        compose.onNodeWithText(string(SheetR.string.apppopup_hide)).assertIsDisplayed()
        compose.onNodeWithContentDescription(string(SheetR.string.apppopup_app_info)).assertIsDisplayed()
        compose.onNodeWithContentDescription(string(SheetR.string.apppopup_uninstall)).assertIsDisplayed()
        compose.onNodeWithText(string(SheetR.string.apppopup_folder)).assertIsDisplayed()
        compose.onNodeWithText(string(SheetR.string.apppopup_reorder_favourites)).assertIsDisplayed()
    }

    @Test
    fun theSheetOfAFavouriteStartsReorderMode() {
        show()
        longPress("Phone")

        compose.onNodeWithText(string(SheetR.string.apppopup_reorder_favourites)).performClick()
        compose.waitForIdle()

        assertTrue(events.contains(HomeEvent.EditFavouritesRequested))
    }

    @Test
    fun aLongPressOpensTheSheetBeforeTheFingerLifts() {
        show()
        compose.mainClock.autoAdvance = false

        val row = HomeTestTags.appRow(rowId(phone.id))
        compose.onNodeWithTag(row).performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(900)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        assertTrue(events.any { it is HomeEvent.AppOptionsRequested && it.app == phone })
        compose.onNodeWithText(string(SheetR.string.apppopup_tile_favourite)).assertIsDisplayed()

        compose.onNodeWithTag(row).performTouchInput { up() }
        compose.waitForIdle()

        compose.onNodeWithText(string(SheetR.string.apppopup_tile_favourite)).assertIsDisplayed()
        assertTrue(events.none { it is HomeEvent.AppLaunchRequested })
        assertTrue(
            events.none {
                it is HomeEvent.AddFavourite || it is HomeEvent.RemoveFavourite ||
                    it is HomeEvent.ShortcutLaunchRequested
            },
        )
    }

    @Test
    fun theAccessibilityOptionsActionStillOpensTheSheet() {
        show()

        val optionsLabel = string(dev.sebesta.dastlauncher.feature.home.R.string.home_app_action_options)
        val option = compose.onNodeWithTag(HomeTestTags.appRow(rowId(phone.id)))
            .fetchSemanticsNode().config[SemanticsActions.CustomActions]
            .single { it.label == optionsLabel }
        compose.runOnIdle { option.action() }

        assertTrue(events.any { it is HomeEvent.AppOptionsRequested && it.app == phone })
        compose.onNodeWithText(string(SheetR.string.apppopup_tile_favourite)).assertIsDisplayed()
    }

    @Test
    fun theSheetsAppInfoAndUninstallBecomeHomeEvents() {
        show()
        longPress("Phone")

        compose.onNodeWithContentDescription(string(SheetR.string.apppopup_app_info)).performClick()
        longPress("Phone")
        compose.onNodeWithContentDescription(string(SheetR.string.apppopup_uninstall)).performClick()

        assertEquals(
            listOf(HomeEvent.AppInfoRequested(phone), HomeEvent.UninstallRequested(phone)),
            events.filter { it is HomeEvent.AppInfoRequested || it is HomeEvent.UninstallRequested },
        )
    }

    @Test
    fun aShortcutRowStartsTheShortcut() {
        show(shortcuts = listOf(AppShortcut("compose", "Compose", "", 0, isManifest = true, isEnabled = true)))
        longPress("Phone")

        compose.onNodeWithText("Compose").performClick()

        assertTrue(events.contains(HomeEvent.ShortcutLaunchRequested(phone, "compose")))
    }

    @Test
    fun theOwnEntrysSheetHasNoEditHideOrUninstall() {
        show(isOwn = true)

        longPress("Phone")

        compose.onNodeWithContentDescription(string(SheetR.string.apppopup_app_info)).assertIsDisplayed()
        compose.onAllNodesWithText(string(SheetR.string.apppopup_edit)).assertCountEquals(0)
        compose.onAllNodesWithText(string(SheetR.string.apppopup_hide)).assertCountEquals(0)
        compose.onAllNodesWithContentDescription(string(SheetR.string.apppopup_uninstall)).assertCountEquals(0)
    }
}
