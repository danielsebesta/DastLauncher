package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.assertHasRole
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTarget
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutCreation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.sebesta.dastlauncher.core.ui.R as UiR

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class AppSheetPageTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<AppPopupEvent>()
    private val overlays = mutableListOf<AppOverlay>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun blocksStayInOrderWithTheActionsLast() {
        show(app())

        val name = top("Maps")
        val shortcuts = top(context.getString(R.string.apppopup_heading_shortcuts))
        val notes = top(context.getString(R.string.apppopup_heading_notifications))
        val note = top(NOTE)
        val widget = top(WIDGET)
        val favourite = top(context.getString(R.string.apppopup_add_favourite))
        val folder = top(context.getString(R.string.apppopup_folder))
        assertTrue(name < shortcuts)
        assertTrue(shortcuts < notes)
        assertTrue(notes < note)
        assertTrue(note < widget)
        assertTrue(widget < favourite)
        assertTrue(favourite < folder)
    }

    @Test
    fun addWidgetLivesBelowTheActionsNotInTheShortcuts() {
        show(app().copy(hasWidget = false, publishesWidgets = true))

        val addWidget = top(context.getString(R.string.apppopup_add_widget))
        assertTrue(top(context.getString(R.string.apppopup_add_favourite)) < addWidget)
        assertTrue(addWidget < top(context.getString(R.string.apppopup_change_icon)))
        compose.onNodeWithText(context.getString(R.string.apppopup_add_widget)).performClick()
        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.AddWidget), events)
    }

    @Test
    fun theSwitchesAreMergedSwitchRowsAndToggleAtOnce() {
        show(app())

        compose.onNodeWithText(context.getString(R.string.apppopup_music_app))
            .assertHasRole(Role.Switch)
            .performClick()
        compose.onNodeWithText(context.getString(R.string.apppopup_pause_before_opening))
            .assertHasRole(Role.Switch)
            .performClick()

        assertEquals(listOf(AppPopupEvent.SetMusicApp(true), AppPopupEvent.SetPauseBeforeOpening(true)), events)
    }

    @Test
    fun uninstallSitsInTheHeaderWhenTheAppCanBeRemoved() {
        show(app())

        val uninstall = topDescription(context.getString(R.string.apppopup_uninstall))
        val favourite = top(context.getString(R.string.apppopup_add_favourite))
        assertTrue(uninstall < favourite)
        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_app_info)).assertExists()
    }

    @Test
    fun headerButtonsMeetTheMinimumTouchTarget() {
        show(app())

        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_app_info)).assertMinTouchTarget()
        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_uninstall)).assertMinTouchTarget()
        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_change_icon)).assertMinTouchTarget()
    }

    @Test
    fun headerButtonsFollowWhatTheEntryCanDo() {
        show(app())
        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_app_info)).performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_uninstall)).performClick()
        assertEquals(listOf(AppPopupEvent.AppInfo, AppPopupEvent.Uninstall), events)
    }

    @Test
    fun favouriteTileIsACheckedToggleOnlyWhenTheEntryIsFavourited() {
        show(app(isFavourite = true))
        compose.onNodeWithText(context.getString(R.string.apppopup_tile_favourite))
            .assertIsOn()
            .assertHasRole(Role.Checkbox)
    }

    @Test
    fun anAppThatIsNotAFavouriteHasNoStarTile() {
        show(app())

        absent(R.string.apppopup_tile_favourite)
        absent(R.string.apppopup_reorder_favourites)
    }

    @Test
    fun aFavouriteStartsWithEditFavourites() {
        show(app(isFavourite = true))

        absent(R.string.apppopup_add_favourite)
        compose.onNodeWithText(context.getString(R.string.apppopup_reorder_favourites)).performClick()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.ReorderFavourites), events)
    }

    @Test
    fun folderEditAndHideTilesAreButtonsWithoutSelectionState() {
        show(app(isFavourite = true))
        for (label in listOf(R.string.apppopup_folder, R.string.apppopup_edit, R.string.apppopup_hide)) {
            compose.onNodeWithText(context.getString(label))
                .assertHasRole(Role.Button)
                .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
        }
    }

    @Test
    fun favouriteClickReportsTheEntry() {
        show(app())

        compose.onNodeWithText(context.getString(R.string.apppopup_add_favourite)).performClick()

        assertEquals(listOf(AppPopupEvent.Favourite(entryId = "maps", add = true)), events)
    }

    @Test
    fun removingAFavouriteReportsIt() {
        show(app(isFavourite = true))

        compose.onNodeWithText(context.getString(R.string.apppopup_tile_favourite)).performClick()

        assertEquals(listOf(AppPopupEvent.Favourite(entryId = "maps", add = false)), events)
    }

    @Test
    fun privateSheetOmitsStoredActionsAndShortcutPins() {
        show(
            app(
                profile = ProfileKind.Private,
                creations = listOf(ShortcutCreation(id = "dial", label = "Dial")),
            ),
        )

        absent(R.string.apppopup_tile_favourite)
        absent(R.string.apppopup_folder)
        absent(R.string.apppopup_edit)
        absent(R.string.apppopup_hide)
        absent(R.string.apppopup_create_shortcut)
        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_app_info)).assertExists()
        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_uninstall)).assertExists()
        compose.onNodeWithText("Navigate", substring = true).assertExists()
    }

    @Test
    fun systemAppHasNoUninstall() {
        show(app(isSystemApp = true))

        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_uninstall)).assertDoesNotExist()
        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_app_info)).assertExists()
    }

    @Test
    fun theLaunchersOwnEntryHasNoEditHideOrUninstall() {
        show(app(packageName = context.packageName))

        absent(R.string.apppopup_edit)
        absent(R.string.apppopup_hide)
        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_uninstall)).assertDoesNotExist()
        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_app_info)).assertExists()
        compose.onNodeWithText(context.getString(R.string.apppopup_add_favourite)).assertIsDisplayed()
    }

    @Test
    fun theAppSheetNeverShowsTheNotificationAccessPrompt() {
        show(app(notificationAccessOff = true))

        compose.onNodeWithText(context.getString(UiR.string.ui_notification_access_card)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(UiR.string.ui_notification_access_allow)).assertDoesNotExist()
    }

    @Test
    fun withoutHomeRoleTheShortcutBlockIsOneLine() {
        show(app(isHome = false))

        compose.onNodeWithText(context.getString(R.string.apppopup_shortcuts_need_home)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.apppopup_set_as_home)).performClick()
        compose.onNodeWithText("Navigate").assertDoesNotExist()
        assertEquals(listOf(AppPopupEvent.SetAsHome), events)
    }

    @Test
    fun pausedWorkHidesShortcutsAndOffersTurnOn() {
        show(app(workPaused = true))

        compose.onNodeWithText(context.getString(R.string.apppopup_work_paused)).assertIsDisplayed()
        compose.onNodeWithText("Navigate").assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.apppopup_add_favourite)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.apppopup_turn_on)).performClick()
        assertEquals(listOf(AppPopupEvent.TurnOnWork), events)
    }

    @Test
    fun suspendedWithAReasonOffersOpen() {
        show(app(suspended = true, reason = "Focus"))

        compose.onNodeWithText(context.getString(R.string.apppopup_paused_by, "Focus")).assertExists()
        compose.onNodeWithText(context.getString(R.string.apppopup_open)).performClick()
        assertEquals(listOf(AppPopupEvent.OpenSuspended), events)
    }

    @Test
    fun suspendedWithoutAReasonUsesTheGenericLine() {
        show(app(suspended = true))

        compose.onNodeWithText(context.getString(R.string.apppopup_app_paused)).assertExists()
    }

    @Test
    fun archivedOffersRestore() {
        show(app(archived = true))

        compose.onNodeWithText(context.getString(R.string.apppopup_archived_line)).assertExists()
        compose.onNodeWithText(context.getString(R.string.apppopup_restore)).performClick()
        assertEquals(listOf(AppPopupEvent.RestoreArchived), events)
    }

    @Test
    fun oneCreationScreenStartsImmediately() {
        show(app(creations = listOf(ShortcutCreation(id = "dial", label = "Dial"))))

        compose.onNodeWithText(context.getString(R.string.apppopup_create_shortcut)).performClick()

        assertEquals(listOf(AppPopupEvent.CreateShortcut("dial")), events)
        assertTrue(overlays.isEmpty())
    }

    @Test
    fun severalCreationScreensOpenThePicker() {
        show(
            app(
                creations = listOf(
                    ShortcutCreation(id = "dial", label = "Dial"),
                    ShortcutCreation(id = "message", label = "Message"),
                ),
            ),
        )

        compose.onNodeWithText(context.getString(R.string.apppopup_create_shortcut)).performClick()

        assertEquals(listOf(AppOverlay.CreateShortcut), overlays)
    }

    @Test
    fun changeIconOpensThePicker() {
        show(app())
        compose.onNodeWithText(context.getString(R.string.apppopup_change_icon)).performClick()
        assertEquals(listOf(AppOverlay.ChangeIcon), overlays)
    }

    @Test
    fun aPrivateEntryOmitsChangeIcon() {
        show(app(profile = ProfileKind.Private))
        compose.onNodeWithText(context.getString(R.string.apppopup_change_icon)).assertDoesNotExist()
    }

    @Test
    fun screenTimeRowIsHiddenWhenTheHostHasNoSystemScreen() {
        show(app())
        compose.onNodeWithText(context.getString(R.string.apppopup_screen_time)).assertDoesNotExist()
    }

    @Test
    fun screenTimeRowShowsTodaysMinutesAndOpensTheSystemScreen() {
        show(app(screenTime = ScreenTimeInfo(minutesToday = 42, usageAccessGranted = true)))

        compose.onNodeWithText(context.getString(R.string.apppopup_screen_time)).assertIsDisplayed()
        compose.onNodeWithText(context.resources.getQuantityString(R.plurals.apppopup_screen_time_minutes, 42, 42))
            .assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.apppopup_screen_time)).performClick()

        assertEquals(listOf(AppPopupEvent.OpenScreenTime), events)
    }

    @Test
    fun screenTimeRowWithoutAccessOffersGrantUsageAccess() {
        show(app(screenTime = ScreenTimeInfo(minutesToday = null, usageAccessGranted = false)))

        compose.onNodeWithText(context.getString(R.string.apppopup_screen_time)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.apppopup_grant_usage_access)).performClick()

        assertEquals(listOf(AppPopupEvent.GrantUsageAccess), events)
    }

    private fun show(
        content: AppSheetContent,
    ) {
        compose.setContent {
            DastLauncherTheme {
                AppSheetPage(
                    content = content,
                    onEvent = { events += it },
                    onOverlay = { overlays += it },
                    widget = { Text(WIDGET) },
                    notifications = { Text(NOTE) },
                )
            }
        }
    }

    @Test
    fun theBigIconOpensChangeIconAndTheNameStillOpensTheApp() {
        val app = app()
        show(app)

        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_change_icon)).performClick()
        assertEquals(listOf<AppOverlay>(AppOverlay.ChangeIcon), overlays)
        assertTrue(events.isEmpty())

        compose.onNodeWithText(app.shownName).performClick()
        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.LaunchApp(app.entryId)), events)
    }

    @Test
    fun aPrivateAppHasNoIconToChange() {
        show(app().copy(profile = ProfileKind.Private))

        compose.onNodeWithContentDescription(context.getString(R.string.apppopup_change_icon)).assertDoesNotExist()
    }

    @Test
    fun theDontSuggestRowIsOfferedForASuggestedAppAndDismissesIt() {
        show(app().copy(isSuggestion = true))

        val dontSuggest = context.getString(R.string.apppopup_dont_suggest)
        assertTrue(top(dontSuggest) < top(context.getString(R.string.apppopup_change_icon)))
        compose.onNodeWithText(dontSuggest).performClick()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.DismissSuggestion), events)
    }

    @Test
    fun anAppThatIsNoSuggestionHasNoDontSuggestRow() {
        show(app())

        absent(R.string.apppopup_dont_suggest)
    }

    private fun top(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().positionInRoot.y

    private fun topDescription(text: String) =
        compose.onNodeWithContentDescription(text).fetchSemanticsNode().positionInRoot.y

    private fun absent(id: Int) {
        compose.onNodeWithText(context.getString(id)).assertDoesNotExist()
    }

    private fun app(
        profile: ProfileKind = ProfileKind.Personal,
        isSystemApp: Boolean = false,
        isHome: Boolean = true,
        workPaused: Boolean = false,
        suspended: Boolean = false,
        reason: String? = null,
        archived: Boolean = false,
        creations: List<ShortcutCreation> = emptyList(),
        isFavourite: Boolean = false,
        packageName: String = "",
        notificationAccessOff: Boolean = false,
        screenTime: ScreenTimeInfo? = null,
    ) = AppSheetContent(
        entryId = "maps",
        shownName = "Maps",
        systemLabel = "Maps",
        profile = profile,
        canUninstall = !isSystemApp,
        isFavourite = isFavourite,
        isHome = isHome,
        workPaused = workPaused,
        suspended = suspended,
        suspendedReason = reason,
        archived = archived,
        hasWidget = true,
        shortcuts = listOf(
            PopupShortcut(
                id = "navigate",
                shortLabel = "Navigate",
                longLabel = "Navigate home",
                rank = 0,
                manifest = true,
            ),
        ),
        creations = creations,
        packageName = packageName,
        notificationAccessOff = notificationAccessOff,
        screenTime = screenTime,
    )

    private companion object {
        const val WIDGET = "Widget block"
        const val NOTE = "Note block"
    }
}
