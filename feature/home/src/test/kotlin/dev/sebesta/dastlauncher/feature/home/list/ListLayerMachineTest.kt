package dev.sebesta.dastlauncher.feature.home.list

import org.junit.Assert.assertEquals
import org.junit.Test

class ListLayerMachineTest {
    private fun reduce(state: ListLayerState, vararg events: ListLayerEvent) =
        events.fold(state) { current, event -> ListLayerMachine.reduce(current, event) }

    @Test
    fun touchDownOnALetterWithTheHomeLayerShownStartsScrubbingThatSection() {
        val state = reduce(ListLayerState.Home, ListLayerEvent.Selected(2))

        assertEquals(ListLayerState.Scrubbing(2, before = ListLayerState.Home), state)
        assertEquals(2, state.visibleSection)
        assertEquals(true, state.isScrubbing)
    }

    @Test
    fun scrubbingKeepsTheStateBeforeTheTouch() {
        val state = reduce(ListLayerState.Parked(5), ListLayerEvent.Selected(1), ListLayerEvent.Selected(2))

        assertEquals(ListLayerState.Scrubbing(2, before = ListLayerState.Parked(5)), state)
    }

    @Test
    fun releasingOnALetterParksTheListThere() {
        val state = reduce(ListLayerState.Home, ListLayerEvent.Selected(3), ListLayerEvent.Released)

        assertEquals(ListLayerState.Parked(3), state)
    }

    @Test
    fun theHomeEntryShowsTheHomeLayerWhileScrubbingAndKeepsItOnRelease() {
        val scrubbing = reduce(ListLayerState.Parked(3), ListLayerEvent.Selected(null))

        assertEquals(null, scrubbing.visibleSection)
        assertEquals(ListLayerState.Home, reduce(scrubbing, ListLayerEvent.Released))
    }

    @Test
    fun movingBackFromTheHomeEntryToALetterShowsTheListAgain() {
        val state = reduce(ListLayerState.Home, ListLayerEvent.Selected(null), ListLayerEvent.Selected(4))

        assertEquals(4, state.visibleSection)
        assertEquals(ListLayerState.Parked(4), reduce(state, ListLayerEvent.Released))
    }

    @Test
    fun aCancelReturnsToWhatWasShownBeforeTheTouch() {
        val fromHome = reduce(ListLayerState.Home, ListLayerEvent.Selected(3), ListLayerEvent.Cancelled)
        val fromList = reduce(
            ListLayerState.Parked(7),
            ListLayerEvent.Selected(1),
            ListLayerEvent.Selected(null),
            ListLayerEvent.Cancelled,
        )

        assertEquals(ListLayerState.Home, fromHome)
        assertEquals(ListLayerState.Parked(7), fromList)
    }

    @Test
    fun aCancelOrReleaseWithNoScrubChangesNothing() {
        assertEquals(ListLayerState.Parked(2), reduce(ListLayerState.Parked(2), ListLayerEvent.Cancelled))
        assertEquals(ListLayerState.Parked(2), reduce(ListLayerState.Parked(2), ListLayerEvent.Released))
        assertEquals(ListLayerState.Home, reduce(ListLayerState.Home, ListLayerEvent.Released))
    }

    @Test
    fun backAndHomeShowTheHomeLayerFromAnyState() {
        listOf(
            ListLayerState.Home,
            ListLayerState.Parked(4),
            ListLayerState.Scrubbing(2, before = ListLayerState.Parked(4)),
        ).forEach { state ->
            assertEquals(ListLayerState.Home, reduce(state, ListLayerEvent.Closed))
        }
    }

    @Test
    fun theAccessibilityActionParksTheListAtTheFirstSection() {
        assertEquals(ListLayerState.Parked(0), reduce(ListLayerState.Home, ListLayerEvent.OpenedAtFirstSection))
    }
}
