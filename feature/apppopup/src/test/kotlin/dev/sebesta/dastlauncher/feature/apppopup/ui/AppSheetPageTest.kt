package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutCreation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class AppSheetPageTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<AppPopupEvent>()
    private val overlays = mutableListOf<AppOverlay>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun blocksStayInOrderWithTheActionGridLast() {
        show(app())

        val name = top("Maps")
        val widget = top(WIDGET)
        val notes = top(context.getString(R.string.apppopup_heading_notifications))
        val note = top(NOTE)
        val shortcuts = top(context.getString(R.string.apppopup_heading_shortcuts))
        val actions = top(context.getString(R.string.apppopup_heading_actions))
        assertTrue(name < widget)
        assertTrue(widget < notes)
        assertTrue(notes < note)
        assertTrue(note < shortcuts)
        assertTrue(shortcuts < actions)
        assertTrue(actions < top(context.getString(R.string.apppopup_uninstall)))
    }

    @Test
    fun uninstallIsTheLowestAction() {
        show(app())

        val uninstall = top(context.getString(R.string.apppopup_uninstall))
        val info = top(context.getString(R.string.apppopup_app_info))
        assertTrue(info <= uninstall)
    }

    @Test
    fun favouriteClickReportsTheEntry() {
        show(app())

        compose.onNodeWithText(context.getString(R.string.apppopup_add_favourite)).performClick()

        assertEquals(listOf(AppPopupEvent.Favourite(entryId = "maps", add = true)), events)
    }

    @Test
    fun privateSheetOmitsStoredActionsAndShortcutPins() {
        show(
            app(
                profile = ProfileKind.Private,
                creations = listOf(ShortcutCreation(id = "dial", label = "Dial")),
            ),
        )

        absent(R.string.apppopup_add_favourite)
        absent(R.string.apppopup_folder)
        absent(R.string.apppopup_edit)
        absent(R.string.apppopup_hide)
        absent(R.string.apppopup_create_shortcut)
        compose.onNodeWithText(context.getString(R.string.apppopup_app_info)).assertExists()
        compose.onNodeWithText(context.getString(R.string.apppopup_uninstall)).assertExists()
        compose.onNodeWithText("Navigate", substring = true).assertExists()
    }

    @Test
    fun systemAppHasNoUninstall() {
        show(app(isSystemApp = true))

        absent(R.string.apppopup_uninstall)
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

    private fun top(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().positionInRoot.y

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
    ) = AppSheetContent(
        entryId = "maps",
        shownName = "Maps",
        systemLabel = "Maps",
        profile = profile,
        isSystemApp = isSystemApp,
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
    )

    private companion object {
        const val WIDGET = "Widget block"
        const val NOTE = "Note block"
    }
}
