package dev.sebesta.dastlauncher.data.settings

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
                gestures = GestureBindings(
                    swipeUp = GestureAction.LockScreen,
                    swipeDown = GestureAction.NotificationShade,
                    doubleTap = GestureAction.Nothing,
                    longPress = GestureAction.OpenHomeMenu,
                ),
            ),
        )

        assertEquals(listOf(LockOut.SearchUnreachable), found)
        assertEquals(SettingId.GlanceSearchButton, found.single().wayOut)
    }

    @Test
    fun anyOpenSearchGestureKeepsSearchReachable() {
        val closed = GestureBindings(
            swipeUp = GestureAction.Nothing,
            swipeDown = GestureAction.Nothing,
            doubleTap = GestureAction.Nothing,
            longPress = GestureAction.Nothing,
        )
        val openOnOneGesture = listOf(
            closed.copy(swipeUp = GestureAction.OpenSearch),
            closed.copy(swipeDown = GestureAction.OpenSearch),
            closed.copy(doubleTap = GestureAction.OpenSearch),
            closed.copy(longPress = GestureAction.OpenSearch),
            closed.copy(homePressedWhileHome = GestureAction.OpenSearch),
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
            lockOuts(
                settings(
                    glanceSearchButton = true,
                    gestures = GestureBindings(
                        swipeUp = GestureAction.Nothing,
                        swipeDown = GestureAction.Nothing,
                        doubleTap = GestureAction.Nothing,
                        longPress = GestureAction.Nothing,
                    ),
                ),
            ),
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
                gestures = GestureBindings(
                    swipeUp = GestureAction.Nothing,
                    swipeDown = GestureAction.NotificationShade,
                    doubleTap = GestureAction.Nothing,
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
        gestures: GestureBindings = GestureBindings(
            swipeUp = GestureAction.OpenSearch,
            swipeDown = GestureAction.NotificationShade,
            doubleTap = GestureAction.Nothing,
            longPress = GestureAction.OpenHomeMenu,
        ),
    ) = LockOutSettings(
        showIcons = showIcons,
        showLabels = showLabels,
        glanceSearchButton = glanceSearchButton,
        gestures = gestures,
    )
}
