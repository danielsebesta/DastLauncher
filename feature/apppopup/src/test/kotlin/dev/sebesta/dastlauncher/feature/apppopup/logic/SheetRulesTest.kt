package dev.sebesta.dastlauncher.feature.apppopup.logic

import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.FoldSpan
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo
import dev.sebesta.dastlauncher.feature.apppopup.SheetCapabilities
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutCreation
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.Visibility
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SheetRulesTest {
    @Test
    fun shortcutsKeepManifestBeforeDynamicAndDropTheRest() {
        val shown = listedShortcuts(
            listOf(
                shortcut(id = "d1", rank = 1, manifest = false),
                shortcut(id = "m2", rank = 2, manifest = true),
                shortcut(id = "off", rank = 0, manifest = true, enabled = false),
                shortcut(id = "m0", rank = 0, manifest = true),
                shortcut(id = "d0", rank = 0, manifest = false),
                shortcut(id = "m1", rank = 1, manifest = true),
                shortcut(id = "d2", rank = 2, manifest = false),
                shortcut(id = "d3", rank = 3, manifest = false),
            ),
        )

        assertEquals(listOf("m0", "m1", "m2", "d0", "d1"), shown.map { it.id })
    }

    @Test
    fun equalRanksKeepTheGivenOrder() {
        val shown = listedShortcuts(
            listOf(
                shortcut(id = "first", rank = 0, manifest = true),
                shortcut(id = "second", rank = 0, manifest = true),
            ),
        )

        assertEquals(listOf("first", "second"), shown.map { it.id })
    }

    @Test
    fun longLabelIsUsedOnlyWhenItFits() {
        assertEquals("Open inbox", shortcutLabel("Inbox", "Open inbox", longFitsOneLine = true))
        assertEquals("Inbox", shortcutLabel("Inbox", "Open inbox", longFitsOneLine = false))
        assertEquals("Inbox", shortcutLabel("Inbox", "  ", longFitsOneLine = true))
    }

    @Test
    fun ownEntryNeverOffersEditHideOrUninstall() {
        val actions = app(packageName = OWN_PACKAGE, publishesWidgets = true).actions(OWN_PACKAGE)

        assertEquals(
            listOf(SheetAction.Favourite, SheetAction.Folder, SheetAction.AddWidget, SheetAction.AppInfo),
            actions,
        )
        assertFalse(SheetAction.Edit in actions)
        assertFalse(SheetAction.Hide in actions)
        assertFalse(SheetAction.Rename in actions)
        assertFalse(SheetAction.Uninstall in actions)
    }

    @Test
    fun ownEntryCarriesNoHiddenTagEvenWhenAHiddenLevelNamesIt() {
        val tags = app(packageName = OWN_PACKAGE, hidden = true).headerTags(OWN_PACKAGE)

        assertFalse(HeaderTag.Hidden in tags)
        assertTrue(HeaderTag.Hidden in app(hidden = true).headerTags(OWN_PACKAGE))
    }

    @Test
    fun privateSheetKeepsInfoAndUninstallOnly() {
        val actions = app(profile = ProfileKind.Private).actions(OWN_PACKAGE)

        assertEquals(listOf(SheetAction.AppInfo, SheetAction.Uninstall), actions)
    }

    @Test
    fun systemAppOmitsUninstallAndUninstallStaysLast() {
        val actions = app(isSystemApp = true, publishesWidgets = true).actions(OWN_PACKAGE)

        assertFalse(SheetAction.Uninstall in actions)
        assertEquals(SheetAction.AddWidget, actions[actions.lastIndex - 1])
        assertEquals(SheetAction.AppInfo, actions.last())
    }

    @Test
    fun downloadedAppEndsWithUninstall() {
        val actions = app().actions(OWN_PACKAGE)

        assertEquals(SheetAction.Uninstall, actions.last())
        assertTrue(SheetAction.Uninstall.isDestructive())
        assertTrue(SheetAction.DeleteFolder.isDestructive())
        assertFalse(SheetAction.Hide.isDestructive())
    }

    @Test
    fun `folder actions offer add widget only when the host has providers`() {
        assertEquals(
            listOf(SheetAction.Rename, SheetAction.EditMembers, SheetAction.DeleteFolder),
            folderActions(canAddWidget = false),
        )
        assertEquals(
            listOf(
                SheetAction.Rename,
                SheetAction.EditMembers,
                SheetAction.AddWidget,
                SheetAction.DeleteFolder,
            ),
            folderActions(canAddWidget = true),
        )
    }

    @Test
    fun favouriteLabelFollowsMembershipAndOrderIsFixed() {
        assertEquals(SheetAction.Favourite, app(favourite = false).actions(OWN_PACKAGE).first())
        assertEquals(
            listOf(
                SheetAction.RemoveFavourite,
                SheetAction.Folder,
                SheetAction.ReorderFavourites,
                SheetAction.Edit,
                SheetAction.ChangeIcon,
                SheetAction.Hide,
                SheetAction.AppInfo,
                SheetAction.Uninstall,
            ),
            app(favourite = true).actions(OWN_PACKAGE),
        )
    }

    @Test
    fun pausedWorkHidesTheWidgetActionButKeepsUninstall() {
        val actions = app(workPaused = true, publishesWidgets = true).actions(OWN_PACKAGE)

        assertFalse(SheetAction.AddWidget in actions)
        assertEquals(SheetAction.Uninstall, actions.last())
        assertTrue(SheetAction.Favourite in actions || SheetAction.RemoveFavourite in actions)
    }

    @Test
    fun archivedKeepsAddWidgetWhileTheWidgetBlockStaysHidden() {
        val actions = app(archived = true, publishesWidgets = true).actions(OWN_PACKAGE)

        assertTrue(SheetAction.AddWidget in actions)
        assertFalse(app(archived = true, hasWidget = true).showsWidget())
    }

    @Test
    fun stateLineFollowsPriority() {
        assertEquals(StateLine.WorkPaused, app(workPaused = true, suspended = true, archived = true).stateLine())
        assertEquals(StateLine.Suspended("Focus"), app(suspended = true, reason = "Focus").stateLine())
        assertEquals(StateLine.Suspended(null), app(suspended = true, reason = "  ").stateLine())
        assertEquals(StateLine.Archived, app(archived = true).stateLine())
        assertNull(app(isHome = false).stateLine())
    }

    @Test
    fun headerTagsFollowTheSpecOrder() {
        val tags = app(
            workPaused = true,
            suspended = true,
            archived = true,
            hidden = true,
        ).headerTags(OWN_PACKAGE)

        assertEquals(
            listOf(HeaderTag.Paused, HeaderTag.Suspended, HeaderTag.Archived, HeaderTag.Hidden),
            tags,
        )
    }

    @Test
    fun blocksHideWhenTheStateSaysSo() {
        assertEquals(ShortcutSection.Hidden, app(workPaused = true).shortcutSection())
        assertEquals(ShortcutSection.NeedsHome, app(isHome = false).shortcutSection())
        assertEquals(ShortcutSection.Hidden, app(shortcuts = emptyList()).shortcutSection())
        assertFalse(app(profile = ProfileKind.Private, hasWidget = true).showsWidget())
        assertFalse(app(workPaused = true, hasWidget = true).showsWidget())
        assertFalse(app(archived = true, hasWidget = true).showsWidget())
        assertTrue(app(suspended = true, hasWidget = true).showsWidget())
        assertFalse(app(profile = ProfileKind.Private).showsNotifications())
        assertFalse(app(workPaused = true).showsNotifications())
    }

    @Test
    fun privateShortcutsCanStartButCannotBePinnedOrCreated() {
        val section = app(
            profile = ProfileKind.Private,
            shortcuts = listOf(shortcut(id = "go", rank = 0, manifest = true)),
            creations = listOf(ShortcutCreation(id = "dial", label = "Dial")),
        ).shortcutSection()

        val listed = section as ShortcutSection.Listed
        assertEquals(listOf("go"), listed.shortcuts.map { it.id })
        assertTrue(listed.creations.isEmpty())
        assertFalse(listed.canPin)
    }

    @Test
    fun changeIconFollowsTheCapabilityAndSkipsOwnPrivateAndNothingElse() {
        assertTrue(SheetAction.ChangeIcon in app(isSystemApp = true).actions(OWN_PACKAGE))
        assertFalse(SheetAction.ChangeIcon in app(packageName = OWN_PACKAGE).actions(OWN_PACKAGE))
        assertFalse(SheetAction.ChangeIcon in app(profile = ProfileKind.Private).actions(OWN_PACKAGE))
        assertFalse(
            SheetAction.ChangeIcon in app(capabilities = SheetCapabilities(changeIcon = false)).actions(OWN_PACKAGE),
        )
    }

    @Test
    fun theFolderActionIsLeftOutWhenTheHostHasNoFolders() {
        val actions = app(capabilities = SheetCapabilities(folders = false)).actions(OWN_PACKAGE)

        assertFalse(SheetAction.Folder in actions)
        assertTrue(SheetAction.Edit in actions)
    }

    @Test
    fun shortcutsCannotBePinnedWhenTheHostHasNoPinning() {
        val section = app(capabilities = SheetCapabilities(pinShortcuts = false)).shortcutSection()

        assertFalse((section as ShortcutSection.Listed).canPin)
    }

    @Test
    fun screenTimeSitsBetweenAddWidgetAndAppInfoOnlyWhenTheHostHasASystemScreen() {
        val actions = app(publishesWidgets = true, screenTime = ScreenTimeInfo(42, usageAccessGranted = true))
            .actions(OWN_PACKAGE)

        assertEquals(
            listOf(
                SheetAction.Favourite,
                SheetAction.Folder,
                SheetAction.Edit,
                SheetAction.ChangeIcon,
                SheetAction.Hide,
                SheetAction.AddWidget,
                SheetAction.ScreenTime,
                SheetAction.AppInfo,
                SheetAction.Uninstall,
            ),
            actions,
        )
    }

    @Test
    fun screenTimeIsLeftOutWithoutASystemScreenAndForPrivateEntries() {
        assertFalse(SheetAction.ScreenTime in app().actions(OWN_PACKAGE))
        assertFalse(SheetAction.ScreenTime in app(profile = ProfileKind.Private).actions(OWN_PACKAGE))
    }

    @Test
    fun shortcutActionsFollowListedFavouriteOwnerAndFolderMembership() {
        val listedFavourite = ShortcutSheetContent(
            shortcutId = "pwa",
            shownName = "Example",
            systemLabel = "Example",
            appName = "Browser",
            appEntryId = "browser",
            profile = ProfileKind.Personal,
            isFavourite = true,
            isListed = true,
        )
        val pinnedInFolder = listedFavourite.copy(
            appEntryId = "",
            canOpenOwnerSheet = false,
            isFavourite = false,
            isListed = false,
            originFolderId = "7",
        )

        assertEquals(
            listOf(
                SheetAction.Edit,
                SheetAction.Folder,
                SheetAction.OpenApp,
                SheetAction.RemoveFavourite,
                SheetAction.RemoveFromList,
            ),
            shortcutActions(listedFavourite),
        )
        assertEquals(
            listOf(
                SheetAction.Edit,
                SheetAction.Folder,
                SheetAction.RemoveFromFolder,
                SheetAction.Favourite,
            ),
            shortcutActions(pinnedInFolder),
        )
        assertTrue(SheetAction.RemoveFromList.isDestructive())
        assertFalse(SheetAction.RemoveFromFolder.isDestructive())
    }

    @Test
    fun hideOffersTheTwoOtherLevels() {
        assertEquals(listOf(Visibility.Never, Visibility.Shown), hideChoices(Visibility.SearchOnly))
        assertEquals(listOf(Visibility.SearchOnly, Visibility.Never), hideChoices(Visibility.Shown))
    }

    @Test
    fun namesTrimAndCutAndFoldersRejectBlank() {
        assertEquals("Pošta", normaliseName("  Pošta  ", PopupMetrics.MAX_NAME_LENGTH))
        val cut = normaliseName("a".repeat(TOO_LONG), PopupMetrics.MAX_NAME_LENGTH)
        assertEquals(PopupMetrics.MAX_NAME_LENGTH, cut.length)
        assertEquals(NameCommit.Reset, commitAppName("   "))
        assertEquals(NameCommit.Rename("Pošta"), commitAppName(" Pošta "))
        assertEquals("Folder", commitFolderName(" Folder "))
        assertNull(commitFolderName("   "))
    }

    @Test
    fun wideSheetSitsOnTheThumbSideAndDoesNotCrossAFold() {
        val phone = sheetFrame(PHONE, ThumbSide.Right, fold = null)
        assertEquals(PHONE, phone.width)
        assertEquals(0.dp, phone.x)

        val right = sheetFrame(TABLET, ThumbSide.Right, fold = null)
        assertEquals(PopupMetrics.MaxSheetWidth, right.width)
        assertEquals(TABLET - PopupMetrics.MaxSheetWidth, right.x)

        val left = sheetFrame(TABLET, ThumbSide.Left, fold = null)
        assertEquals(0.dp, left.x)

        val fold = FoldSpan(start = FOLD_START, end = FOLD_END)
        val foldedRight = sheetFrame(TABLET, ThumbSide.Right, fold)
        assertEquals(TABLET - FOLD_END, foldedRight.width)
        assertEquals(FOLD_END, foldedRight.x)
        assertTrue(foldedRight.x >= FOLD_END)

        val foldedLeft = sheetFrame(TABLET, ThumbSide.Left, fold)
        assertEquals(FOLD_START, foldedLeft.width)
        assertEquals(0.dp, foldedLeft.x)
        assertTrue(foldedLeft.x + foldedLeft.width <= FOLD_START)
    }

    @Test
    fun narrowWindowDoesNotUseTheWideCap() {
        val frame = sheetFrame(JUST_UNDER_WIDE, ThumbSide.Right, fold = null)

        assertEquals(JUST_UNDER_WIDE, frame.width)
        assertEquals(0.dp, frame.x)
    }

    @Test
    fun privateEntriesAreNotFolderMembers() {
        val members = visibleMembers(
            listOf(
                member("maps", ProfileKind.Personal),
                member("work", ProfileKind.Work),
                member("secret", ProfileKind.Private),
            ),
        )

        assertEquals(listOf("maps", "work"), members.map { it.id })
    }

    @Test
    fun undoIsOfferedForReversibleNoticesOnly() {
        assertTrue(PopupNotice.VisibilityChanged(Visibility.SearchOnly).offersUndo())
        assertTrue(PopupNotice.RemovedFromFavourites.offersUndo())
        assertTrue(PopupNotice.FolderDeleted.offersUndo())
        assertFalse(PopupNotice.Unavailable("Maps").offersUndo())
        assertFalse(PopupNotice.Failed("Missing").offersUndo())
    }

    @Test
    fun largeTextUsesAListAndWideWindowsFitMoreActions() {
        assertFalse(useActionList(fontScale = 1f))
        assertTrue(useActionList(PopupMetrics.LARGE_FONT_SCALE))
        assertEquals(PopupMetrics.COMPACT_ACTION_COLUMNS, actionsPerRow(PHONE))
        assertEquals(PopupMetrics.WIDE_ACTION_COLUMNS, actionsPerRow(PopupMetrics.WideWindow))
    }

    private fun app(
        packageName: String = "dev.example.maps",
        profile: ProfileKind = ProfileKind.Personal,
        favourite: Boolean = false,
        isSystemApp: Boolean = false,
        publishesWidgets: Boolean = false,
        hasWidget: Boolean = false,
        workPaused: Boolean = false,
        suspended: Boolean = false,
        reason: String? = null,
        archived: Boolean = false,
        hidden: Boolean = false,
        isHome: Boolean = true,
        shortcuts: List<PopupShortcut> = listOf(shortcut(id = "go", rank = 0, manifest = true)),
        creations: List<ShortcutCreation> = emptyList(),
        capabilities: SheetCapabilities = SheetCapabilities(),
        screenTime: ScreenTimeInfo? = null,
    ) = AppSheetContent(
        entryId = "maps",
        shownName = "Maps",
        systemLabel = "Maps",
        profile = profile,
        isFavourite = favourite,
        canUninstall = !isSystemApp,
        publishesWidgets = publishesWidgets,
        hasWidget = hasWidget,
        workPaused = workPaused,
        suspended = suspended,
        suspendedReason = reason,
        archived = archived,
        hidden = hidden,
        isHome = isHome,
        shortcuts = shortcuts,
        creations = creations,
        packageName = packageName,
        capabilities = capabilities,
        screenTime = screenTime,
    )

    private fun shortcut(id: String, rank: Int, manifest: Boolean, enabled: Boolean = true) = PopupShortcut(
        id = id,
        shortLabel = id,
        longLabel = id,
        rank = rank,
        manifest = manifest,
        enabled = enabled,
    )

    private fun member(id: String, profile: ProfileKind) = FolderMember(
        id = id,
        name = id,
        kind = FolderMember.Kind.App,
        profile = profile,
    )

    private companion object {
        const val OWN_PACKAGE = "dev.sebesta.dastlauncher"
        val PHONE = 360.dp
        val TABLET = 800.dp
        val JUST_UNDER_WIDE = 599.dp
        val FOLD_START = 390.dp
        val FOLD_END = 410.dp
        const val TOO_LONG = 60
    }
}
