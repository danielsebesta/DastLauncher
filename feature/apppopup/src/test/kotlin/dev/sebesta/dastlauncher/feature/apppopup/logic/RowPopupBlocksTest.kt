package dev.sebesta.dastlauncher.feature.apppopup.logic

import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentBlock
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentChoice
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RowPopupBlocksTest {
    private val card = RowNotification(key = "a", title = "Alice", body = "Hi", postedAtMillis = 0)
    private val shortcut = PopupShortcut(id = "go", shortLabel = "Go", longLabel = "", rank = 0, manifest = true)

    private fun state(
        profile: ProfileKind = ProfileKind.Personal,
        workPaused: Boolean = false,
        suspended: Boolean = false,
        archived: Boolean = false,
        isHome: Boolean = true,
        hasWidget: Boolean = true,
        shortcuts: List<PopupShortcut> = listOf(shortcut),
        notifications: List<RowNotification> = listOf(card),
        popupContent: PopupContentChoice = PopupContentChoice(),
    ) = RowPopupUiState(
        content = AppSheetContent(
            entryId = "app",
            shownName = "App",
            systemLabel = "App",
            profile = profile,
            workPaused = workPaused,
            suspended = suspended,
            archived = archived,
            isHome = isHome,
            hasWidget = hasWidget,
            shortcuts = shortcuts,
            popupContent = popupContent,
        ),
        anchor = RowAnchor(0, 0, 1, 1),
        notifications = notifications,
    )

    @Test
    fun anAppWithEverythingShowsWidgetNotificationsAndShortcuts() {
        val blocks = state().blocks(hasWidgetSlot = true)

        assertTrue(blocks.widget)
        assertEquals(listOf(card), blocks.notifications)
        assertTrue(blocks.shortcuts is ShortcutSection.Listed)
        assertFalse(blocks.isEmpty)
    }

    @Test
    fun theAccessPromptCountsAsContentExceptWhileWorkAppsArePaused() {
        val off = state(hasWidget = false, shortcuts = emptyList(), notifications = emptyList())
        val prompting = off.copy(content = off.content.copy(notificationAccessOff = true))

        assertTrue(prompting.blocks(true).accessPrompt)
        assertFalse(prompting.blocks(true).isEmpty)
        val paused = prompting.copy(content = prompting.content.copy(workPaused = true))
        assertFalse(paused.blocks(true).accessPrompt)
    }

    @Test
    fun noWidgetSlotMeansNoWidgetBlock() {
        assertFalse(state().blocks(hasWidgetSlot = false).widget)
    }

    @Test
    fun anAppWithNothingToShowIsEmpty() {
        val blocks = state(hasWidget = false, shortcuts = emptyList(), notifications = emptyList()).blocks(true)

        assertTrue(blocks.isEmpty)
        assertFalse(blocks.notificationsEmpty)
    }

    @Test
    fun noNotificationsWithAccessOnShowsTheEmptyLineWhenAnotherBlockRemains() {
        val blocks = state(notifications = emptyList()).blocks(true)

        assertTrue(blocks.notificationsEmpty)
        assertFalse(blocks.isEmpty)
    }

    @Test
    fun theEmptyLineIsNotShownWhileAccessIsOffOrWorkIsPausedOrNothingElseShows() {
        val base = state(notifications = emptyList())
        val accessOff = base.copy(content = base.content.copy(notificationAccessOff = true))
        assertTrue(accessOff.blocks(true).accessPrompt)
        assertFalse(accessOff.blocks(true).notificationsEmpty)

        assertFalse(state(workPaused = true, notifications = emptyList()).blocks(true).notificationsEmpty)
    }

    @Test
    fun pausedWorkHidesWidgetNotificationsAndShortcutsAndKeepsTheStateLine() {
        val blocks = state(workPaused = true).blocks(hasWidgetSlot = true)

        assertEquals(StateLine.WorkPaused, blocks.stateLine)
        assertFalse(blocks.widget)
        assertTrue(blocks.notifications.isEmpty())
        assertEquals(ShortcutSection.Hidden, blocks.shortcuts)
        assertFalse(blocks.isEmpty)
    }

    @Test
    fun aSuspendedAppHidesOnlyItsShortcuts() {
        val blocks = state(suspended = true).blocks(hasWidgetSlot = true)

        assertTrue(blocks.widget)
        assertEquals(listOf(card), blocks.notifications)
        assertEquals(ShortcutSection.Hidden, blocks.shortcuts)
    }

    @Test
    fun anArchivedAppHidesShortcutsAndWidget() {
        val blocks = state(archived = true).blocks(hasWidgetSlot = true)

        assertFalse(blocks.widget)
        assertEquals(listOf(card), blocks.notifications)
        assertEquals(ShortcutSection.Hidden, blocks.shortcuts)
    }

    @Test
    fun withoutTheHomeRoleTheShortcutBlockIsTheHomeRoleLine() {
        assertEquals(ShortcutSection.NeedsHome, state(isHome = false).blocks(true).shortcuts)
    }

    @Test
    fun aPrivateAppHasNotificationsAndShortcutsButNoWidgetAndNoPinning() {
        val blocks = state(profile = ProfileKind.Private).blocks(hasWidgetSlot = true)

        assertFalse(blocks.widget)
        assertEquals(listOf(card), blocks.notifications)
        assertEquals(false, (blocks.shortcuts as ShortcutSection.Listed).canPin)
    }

    @Test
    fun aSwitchedOffBlockIsNotShown() {
        val blocks = state(
            popupContent = PopupContentChoice(
                hidden = setOf(PopupContentBlock.Notifications, PopupContentBlock.Shortcuts),
            ),
        ).blocks(hasWidgetSlot = true)

        assertTrue(blocks.widget)
        assertTrue(blocks.notifications.isEmpty())
        assertEquals(ShortcutSection.Hidden, blocks.shortcuts)
        assertFalse(blocks.notificationsEmpty)
        assertFalse(blocks.isEmpty)
    }

    @Test
    fun switchingOffNotificationsAlsoHidesTheAccessPrompt() {
        val base = state(
            hasWidget = false,
            shortcuts = emptyList(),
            notifications = emptyList(),
            popupContent = PopupContentChoice(hidden = setOf(PopupContentBlock.Notifications)),
        )
        val off = base.copy(content = base.content.copy(notificationAccessOff = true))

        val blocks = off.blocks(hasWidgetSlot = true)
        assertFalse(blocks.accessPrompt)
        assertFalse(blocks.notificationsEmpty)
    }

    @Test
    fun hidingEveryBlockLeavesOnlyTheHeader() {
        val blocks = state(
            popupContent = PopupContentChoice(PopupContentBlock.entries.toSet()),
        ).blocks(hasWidgetSlot = true)

        assertTrue(blocks.isEmpty)
    }
}
