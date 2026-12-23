package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppShortcut
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.IconChoice
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo
import dev.sebesta.dastlauncher.feature.apppopup.Visibility
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSheetMappingTest {
    private val app = PreviewData.apps.first { it.label == "Maps" }

    @Test
    fun everyActionTheSheetOffersBecomesTheMatchingHomeEvent() {
        val expected = mapOf(
            AppPopupEvent.Close to HomeEvent.AppOptionsDismissed,
            AppPopupEvent.LaunchApp("maps") to HomeEvent.AppLaunchRequested(app, bounds = null),
            AppPopupEvent.OpenSuspended to HomeEvent.AppLaunchRequested(app, bounds = null),
            AppPopupEvent.RestoreArchived to HomeEvent.AppLaunchRequested(app, bounds = null),
            AppPopupEvent.LaunchShortcut("compose") to HomeEvent.ShortcutLaunchRequested(app, "compose"),
            AppPopupEvent.PinShortcut("compose", pinned = true) to
                HomeEvent.SetShortcutPinned(app, "compose", pinned = true),
            AppPopupEvent.PinShortcut("compose", pinned = false) to
                HomeEvent.SetShortcutPinned(app, "compose", pinned = false),
            AppPopupEvent.OpenScreenTime to HomeEvent.OpenScreenTimeRequested(app),
            AppPopupEvent.GrantUsageAccess to HomeEvent.GrantUsageAccessRequested,
            AppPopupEvent.SetMusicApp(marked = true) to HomeEvent.SetMusicApp(app, marked = true),
            AppPopupEvent.SetPauseBeforeOpening(enabled = false) to
                HomeEvent.SetPauseBeforeOpening(app, enabled = false),
            AppPopupEvent.DismissSuggestion to HomeEvent.SuggestionDismissed(app),
            AppPopupEvent.Favourite("maps", add = true) to HomeEvent.AddFavourite(app),
            AppPopupEvent.Favourite("maps", add = false) to HomeEvent.RemoveFavourite(app),
            AppPopupEvent.Rename("Karty") to HomeEvent.Rename(app, "Karty"),
            AppPopupEvent.ResetName to HomeEvent.Rename(app, ""),
            AppPopupEvent.Hide(Visibility.SearchOnly) to HomeEvent.Hide(app, HiddenLevel.SearchOnly),
            AppPopupEvent.Hide(Visibility.Never) to HomeEvent.Hide(app, HiddenLevel.Never),
            AppPopupEvent.Hide(Visibility.Shown) to HomeEvent.Hide(app, HiddenLevel.Shown),
            AppPopupEvent.AppInfo to HomeEvent.AppInfoRequested(app),
            AppPopupEvent.Uninstall to HomeEvent.UninstallRequested(app),
            AppPopupEvent.SetAsHome to HomeEvent.SetAsHomeRequested,
            AppPopupEvent.TurnOnWork to HomeEvent.WorkAppsPausedChanged(paused = false),
            AppPopupEvent.Undo to HomeEvent.OptionsUndone,
            AppPopupEvent.DismissNotice to HomeEvent.OptionsNoticeDismissed,
            AppPopupEvent.CreateFolder("Travel") to HomeFolderEvent.Created(app, "Travel"),
            AppPopupEvent.FolderMembership("7", member = true) to HomeFolderEvent.MembershipChanged(app, 7L, true),
        )

        for ((event, home) in expected) assertEquals(event.toString(), home, event.toHomeEvent(app))
    }

    @Test
    fun anIconChoiceBecomesTheStoredPerAppChoiceAndSystemClearsIt() {
        assertEquals(
            HomeEvent.ChangeAppIcon(app, PerAppIconChoice.BundledSymbol("home")),
            AppPopupEvent.ChooseIcon(IconChoice.Symbol("home")).toHomeEvent(app),
        )
        assertEquals(
            HomeEvent.ChangeAppIcon(
                app,
                PerAppIconChoice.PackDrawable("example.pack", "inbox", loads = true, themed = false),
            ),
            AppPopupEvent.ChooseIcon(IconChoice.Pack("example.pack", "inbox", themed = false)).toHomeEvent(app),
        )
        assertEquals(
            HomeEvent.ChangeAppIcon(app, PerAppIconChoice.Monogram("AB")),
            AppPopupEvent.ChooseIcon(IconChoice.Monogram("ab")).toHomeEvent(app),
        )
        assertEquals(
            HomeEvent.ChangeAppIcon(app, PerAppIconChoice.Automatic),
            AppPopupEvent.ChooseIcon(IconChoice.System).toHomeEvent(app),
        )
        assertEquals(
            HomeEvent.ChangeAppIcon(app, PerAppIconChoice.Automatic),
            AppPopupEvent.ResetIcon.toHomeEvent(app),
        )
        assertNull(AppPopupEvent.ChooseIcon(IconChoice.Symbol("missing_symbol")).toHomeEvent(app))
        assertNull(AppPopupEvent.ChooseIcon(IconChoice.Monogram("123")).toHomeEvent(app))
        val own = app.copy(isSelf = true)
        val private = app.copy(profileKind = ProfileKind.Private)
        assertNull(AppPopupEvent.ChooseIcon(IconChoice.System).toHomeEvent(own))
        assertNull(AppPopupEvent.ChooseIcon(IconChoice.System).toHomeEvent(private))
    }

    @Test
    fun iconChangesFollowPersonalWorkAndSystemEntries() {
        assertTrue(
            app.toSheetContent(isFavourite = false, isHomeApp = true, shortcuts = emptyList()).capabilities.changeIcon,
        )
        val work = PreviewData.apps.first { it.label == "Teams" }
        assertTrue(
            work.toSheetContent(isFavourite = false, isHomeApp = true, shortcuts = emptyList()).capabilities.changeIcon,
        )
        assertTrue(
            app.copy(isSystemApp = true)
                .toSheetContent(isFavourite = false, isHomeApp = true, shortcuts = emptyList())
                .capabilities.changeIcon,
        )
        assertFalse(
            app.copy(isSelf = true)
                .toSheetContent(isFavourite = false, isHomeApp = true, shortcuts = emptyList())
                .capabilities.changeIcon,
        )
        assertFalse(
            app.copy(profileKind = ProfileKind.Private)
                .toSheetContent(isFavourite = false, isHomeApp = true, shortcuts = emptyList())
                .capabilities.changeIcon,
        )
    }

    @Test
    fun whatHomeDoesNotOfferIsIgnored() {
        assertNull(AppPopupEvent.ChangeIcon.toHomeEvent(app))
        assertNull(AppPopupEvent.AddWidget.toHomeEvent(app))
    }

    @Test
    fun theSheetContentMarksPinnedShortcutsAndCarriesTheNewRows() {
        val content = app.toSheetContent(
            isFavourite = false,
            isHomeApp = true,
            shortcuts = listOf(
                shortcut("navigate"),
                shortcut("share"),
            ),
            pinnedShortcutIds = setOf("share"),
            screenTime = ScreenTimeInfo(minutesToday = 42, usageAccessGranted = true),
            replies = mapOf("key" to ReplyStatus.Sending),
            isMusicApp = true,
            pauseBeforeOpening = true,
        )

        assertEquals(listOf(false, true), content.shortcuts.map { it.pinned })
        assertEquals(ScreenTimeInfo(42, true), content.screenTime)
        assertEquals(mapOf("key" to ReplyStatus.Sending), content.replies)
        assertTrue(content.isMusicApp)
        assertTrue(content.pauseBeforeOpening)
    }

    @Test
    fun pinningIsOffForAPrivateEntryOnly() {
        assertTrue(
            app.toSheetContent(isFavourite = false, isHomeApp = true, shortcuts = emptyList())
                .capabilities.pinShortcuts,
        )
        assertFalse(
            app.copy(profileKind = ProfileKind.Private)
                .toSheetContent(isFavourite = false, isHomeApp = true, shortcuts = emptyList())
                .capabilities.pinShortcuts,
        )
    }

    private fun shortcut(id: String) = AppShortcut(
        id = id,
        shortLabel = id,
        longLabel = "",
        rank = 0,
        isManifest = true,
        isEnabled = true,
    )

    @Test
    fun hiddenLevelsAndVisibilitiesMatchOneToOne() {
        assertEquals(Visibility.Shown, HiddenLevel.Shown.toVisibility())
        assertEquals(Visibility.SearchOnly, HiddenLevel.SearchOnly.toVisibility())
        assertEquals(Visibility.Never, HiddenLevel.Never.toVisibility())
    }
}
