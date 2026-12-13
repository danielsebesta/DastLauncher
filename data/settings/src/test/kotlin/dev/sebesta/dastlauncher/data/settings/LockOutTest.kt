package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import org.junit.Assert.assertEquals
import org.junit.Test

class LockOutTest {
    @Test
    fun reachableHomeIsNotLockedOut() {
        assertEquals(emptyList<LockOut>(), lockOuts(settings()))
    }

    @Test
    fun searchIsUnreachableWithoutAGestureOrTheGlanceButton() {
        val found = lockOuts(
            settings(
                glanceSearchButton = false,
                gestures = GestureBindings.AllNothing.copy(
                    swipeUp = GestureAction.LockScreen,
                    swipeDown = GestureAction.NotificationShade,
                    longPress = GestureAction.OpenHomeMenu,
                ),
            ),
        )

        assertEquals(listOf(LockOut.SearchUnreachable), found)
        assertEquals(SettingId.GlanceSearchButton, found.single().wayOut)
    }

    @Test
    fun anyOpenSearchGestureKeepsSearchReachable() {
        val closed = GestureBindings.AllNothing
        val openOnOneGesture = listOf(
            closed.copy(swipeUp = GestureAction.OpenSearch),
            closed.copy(swipeDown = GestureAction.OpenSearch),
            closed.copy(doubleTap = GestureAction.OpenSearch),
            closed.copy(longPress = GestureAction.OpenSearch),
            closed.copy(rowSwipeTowardThumb = GestureAction.OpenSearch),
            closed.copy(rowSwipeTowardOther = GestureAction.OpenSearch),
            closed.copy(homeWhileHome = GestureAction.OpenSearch),
        )

        openOnOneGesture.forEach { gestures ->
            assertEquals(
                emptyList<LockOut>(),
                lockOuts(settings(glanceSearchButton = false, gestures = gestures)),
            )
        }
    }

    @Test
    fun glanceSearchButtonKeepsSearchReachable() {
        assertEquals(
            emptyList<LockOut>(),
            lockOuts(settings(glanceSearchButton = true, gestures = GestureBindings.AllNothing)),
        )
    }

    @Test
    fun favouritesAreBlankWithoutAnIconAndALabel() {
        val found = lockOuts(settings(showIcons = false, showLabels = false))

        assertEquals(listOf(LockOut.FavouritesBlank), found)
        assertEquals(SettingId.ShowLabels, found.single().wayOut)
    }

    @Test
    fun eitherIconOrLabelKeepsFavouritesVisible() {
        assertEquals(emptyList<LockOut>(), lockOuts(settings(showIcons = true, showLabels = false)))
        assertEquals(emptyList<LockOut>(), lockOuts(settings(showIcons = false, showLabels = true)))
    }

    @Test
    fun searchAndFavouritesLockOutsAreBothReported() {
        val found = lockOuts(
            settings(
                showIcons = false,
                showLabels = false,
                glanceSearchButton = false,
                gestures = GestureBindings.AllNothing.copy(
                    swipeDown = GestureAction.NotificationShade,
                    longPress = GestureAction.OpenHomeMenu,
                ),
            ),
        )

        assertEquals(listOf(LockOut.SearchUnreachable, LockOut.FavouritesBlank), found)
        assertEquals(SettingId.GlanceSearchButton, found[0].wayOut)
        assertEquals(SettingId.ShowLabels, found[1].wayOut)
    }

    private fun settings(
        showIcons: Boolean = true,
        showLabels: Boolean = true,
        glanceSearchButton: Boolean = true,
        gestures: GestureBindings = GestureBindings.Defaults,
    ) = LockOutSettings(
        showIcons = showIcons,
        showLabels = showLabels,
        glanceSearchButton = glanceSearchButton,
        gestures = gestures,
    )
}
