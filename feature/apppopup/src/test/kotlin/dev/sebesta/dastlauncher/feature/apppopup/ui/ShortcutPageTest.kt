package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.FolderSummary
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutSheetContent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class ShortcutPageTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<AppPopupEvent>()
    private val overlays = mutableListOf<ShortcutOverlay>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun theShortcutPageShowsItsHeaderActionsAndCustomisationOptions() {
        show(content())

        compose.onNodeWithText("Mastodon").assertIsDisplayed()
        compose.onNodeWithText("Browser").assertIsDisplayed()
        for (label in listOf(
            R.string.apppopup_edit,
            R.string.apppopup_folder,
            R.string.apppopup_remove_from_list,
            R.string.apppopup_change_icon,
        )) {
            compose.onNodeWithText(context.getString(label)).assertIsDisplayed()
        }
        compose.onNodeWithText(context.getString(R.string.apppopup_open_app_menu)).assertExists()
    }

    @Test
    fun editOpensTheNameAndIconEditor() {
        show(content())

        compose.onNodeWithText(context.getString(R.string.apppopup_edit)).performClick()

        assertEquals(listOf(ShortcutOverlay.Edit), overlays)
    }

    @Test
    fun changeIconOpensTheIconPicker() {
        show(content())

        compose.onNodeWithText(context.getString(R.string.apppopup_change_icon)).performClick()

        assertEquals(listOf(ShortcutOverlay.ChangeIcon), overlays)
    }

    @Test
    fun folderOpensTheFolderPicker() {
        show(content())

        compose.onNodeWithText(context.getString(R.string.apppopup_folder)).performClick()

        assertEquals(listOf(ShortcutOverlay.Folders), overlays)
    }

    @Test
    fun theFavouriteTileIsACheckedToggleForAFavouriteShortcut() {
        show(content(isFavourite = true))

        compose.onNodeWithText(context.getString(R.string.apppopup_tile_favourite))
            .assertIsOn()
            .assert(hasRoleCheckbox())
            .performClick()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.RemoveFromFavourites), events)
    }

    @Test
    fun theFavouriteTileAddsAnUnlistedShortcut() {
        show(content(isFavourite = false, isListed = false))

        compose.onNodeWithText(context.getString(R.string.apppopup_tile_favourite))
            .assertIsOff()
            .performClick()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.AddToFavourites), events)
    }

    @Test
    fun openingTheOwnerSheetReportsIt() {
        show(content())

        compose.onNodeWithText(context.getString(R.string.apppopup_open_app_menu)).performClick()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.OpenOwningApp), events)
    }

    @Test
    fun removingFromTheOriginFolderReportsIt() {
        show(content(originFolderId = "7"))

        compose.onNodeWithText(context.getString(R.string.apppopup_remove_from_folder)).performClick()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.RemoveFromFolder), events)
    }

    @Test
    fun removingAListedShortcutFromTheListReportsIt() {
        show(content(isListed = true))

        compose.onNodeWithText(context.getString(R.string.apppopup_remove_from_list)).performClick()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.RemoveFromList), events)
    }

    @Test
    fun theHeaderLaunchesTheShortcutAndCloseClosesTheSheet() {
        show(content())

        compose.onNodeWithText("Mastodon").performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_close)).performClick()

        assertEquals(
            listOf(AppPopupEvent.LaunchShortcut("preview-pwa"), AppPopupEvent.Close),
            events,
        )
    }

    @Test
    fun anUnlistedShortcutHasNoRemoveFromListAndAnUnpinnedOwnerHasNoOwnerSheet() {
        show(content(isListed = false, canOpenOwnerSheet = false))

        compose.onNodeWithText(context.getString(R.string.apppopup_remove_from_list)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.apppopup_open_app_menu)).assertDoesNotExist()
    }

    @Test
    fun aShortcutWithoutFoldersStillHasTheFolderAction() {
        show(content(folders = emptyList()))

        compose.onNodeWithText(context.getString(R.string.apppopup_folder)).assertExists()
    }

    private fun hasRoleCheckbox() = SemanticsMatcher.expectValue(
        SemanticsProperties.Role,
        androidx.compose.ui.semantics.Role.Checkbox,
    )

    private fun show(content: ShortcutSheetContent) {
        compose.setContent {
            DastLauncherTheme {
                ShortcutPage(
                    content = content,
                    icon = null,
                    onDismiss = { events += AppPopupEvent.Close },
                    onEvent = { events += it },
                    onOverlay = { overlays += it },
                )
            }
        }
    }

    private fun content(
        isFavourite: Boolean = true,
        isListed: Boolean = true,
        canOpenOwnerSheet: Boolean = true,
        originFolderId: String? = null,
        folders: List<FolderSummary> = listOf(FolderSummary("1", "Web", containsTarget = true)),
    ) = ShortcutSheetContent(
        shortcutId = "preview-pwa",
        shownName = "Mastodon",
        systemLabel = "Mastodon",
        appName = "Browser",
        appEntryId = if (canOpenOwnerSheet) "browser" else "",
        profile = ProfileKind.Work,
        profileLabel = "Work",
        folders = folders,
        isFavourite = isFavourite,
        isListed = isListed,
        canOpenOwnerSheet = canOpenOwnerSheet,
        originFolderId = originFolderId,
    )
}
