package dev.sebesta.dastlauncher.feature.home.applist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppListMachineTest {
    private fun reduce(vararg inputs: AppListInput, from: AppListState = AppListState.Closed): AppListState =
        inputs.fold(from) { state, input -> AppListMachine.reduce(state, input) }

    @Test
    fun homeStartsWithTheListClosed() {
        assertFalse(AppListState.Closed.open)
    }

    @Test
    fun touchingTheRailOpensTheList() {
        assertTrue(reduce(AppListInput.RailTouched).open)
    }

    @Test
    fun liftingOnALetterKeepsTheListOpen() {
        assertTrue(reduce(AppListInput.RailTouched, AppListInput.RailReleased(atTop = false)).open)
    }

    @Test
    fun liftingOnTheFavouritesEntryClosesTheList() {
        assertFalse(reduce(AppListInput.RailTouched, AppListInput.RailReleased(atTop = true)).open)
    }

    @Test
    fun scrollingTheOpenListBackToItsStartClosesIt() {
        val open = reduce(AppListInput.RailTouched, AppListInput.RailReleased(atTop = false))

        assertTrue(reduce(AppListInput.ColumnAtTopChanged(atTop = false), from = open).open)
        assertFalse(reduce(AppListInput.ColumnAtTopChanged(atTop = true), from = open).open)
    }

    @Test
    fun aListOpenedAtItsStartStaysOpenUntilItHasScrolledAway() {
        val open = reduce(AppListInput.RailTouched)

        assertTrue(reduce(AppListInput.ColumnAtTopChanged(atTop = true), from = open).open)
        val scrolled = reduce(AppListInput.ColumnAtTopChanged(atTop = false), from = open)
        assertFalse(reduce(AppListInput.ColumnAtTopChanged(atTop = true), from = scrolled).open)
    }

    @Test
    fun aJumpToASectionOpensTheListAndAJumpHomeClosesIt() {
        val open = reduce(AppListInput.JumpedTo(entry = 3))
        assertTrue(open.open)

        assertFalse(reduce(AppListInput.JumpedTo(entry = 0), from = open).open)
    }

    @Test
    fun backHomeAndStoppingCloseTheList() {
        val open = reduce(AppListInput.RailTouched, AppListInput.RailReleased(atTop = false))

        assertEquals(AppListState.Closed, reduce(AppListInput.ReturnedToRest, from = open))
    }

    @Test
    fun theColumnMovingWhileTheListIsClosedChangesNothing() {
        assertEquals(AppListState.Closed, reduce(AppListInput.ColumnAtTopChanged(atTop = false)))
    }
}
