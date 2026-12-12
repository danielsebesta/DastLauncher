package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.Visibility
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    fun whatHomeDoesNotOfferIsIgnored() {
        assertNull(AppPopupEvent.ChangeIcon.toHomeEvent(app))
        assertNull(AppPopupEvent.PinShortcut("compose", pinned = true).toHomeEvent(app))
        assertNull(AppPopupEvent.AddWidget.toHomeEvent(app))
    }

    @Test
    fun hiddenLevelsAndVisibilitiesMatchOneToOne() {
        assertEquals(Visibility.Shown, HiddenLevel.Shown.toVisibility())
        assertEquals(Visibility.SearchOnly, HiddenLevel.SearchOnly.toVisibility())
        assertEquals(Visibility.Never, HiddenLevel.Never.toVisibility())
    }
}
