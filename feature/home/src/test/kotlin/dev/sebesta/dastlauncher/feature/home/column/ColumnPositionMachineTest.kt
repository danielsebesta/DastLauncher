package dev.sebesta.dastlauncher.feature.home.column

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColumnPositionMachineTest {
    private fun reduce(position: ColumnPosition, input: ColumnInput) = ColumnPositionMachine.reduce(position, input)

    @Test
    fun touchingALetterWhileFreeStartsScrubbingRemembersWhereTheColumnWasAndShowsTheSection() {
        val transition = reduce(ColumnPosition.Free, ColumnInput.Selected(entry = 3))

        assertEquals(ColumnPosition.Scrubbing(3), transition.position)
        assertEquals(listOf(ColumnEffect.RememberPosition, ColumnEffect.ShowEntry(3)), transition.effects)
    }

    @Test
    fun movingToAnotherEntryShowsItWithoutRememberingAgain() {
        val transition = reduce(ColumnPosition.Scrubbing(3), ColumnInput.Selected(entry = 4))

        assertEquals(ColumnPosition.Scrubbing(4), transition.position)
        assertEquals(listOf<ColumnEffect>(ColumnEffect.ShowEntry(4)), transition.effects)
    }

    @Test
    fun selectingTheEntryAlreadyShownChangesNothing() {
        val transition = reduce(ColumnPosition.Scrubbing(3), ColumnInput.Selected(entry = 3))

        assertEquals(ColumnPosition.Scrubbing(3), transition.position)
        assertTrue(transition.effects.isEmpty())
    }

    @Test
    fun theHomeEntryShowsTheColumnAtRest() {
        val transition = reduce(ColumnPosition.Free, ColumnInput.Selected(entry = 0))

        assertEquals(ColumnPosition.Scrubbing(0), transition.position)
        assertEquals(ColumnEffect.ShowEntry(0), transition.effects.last())
    }

    @Test
    fun releasingKeepsTheColumnWhereItIsAndReturnsToFreeScrolling() {
        val transition = reduce(ColumnPosition.Scrubbing(3), ColumnInput.Released)

        assertEquals(ColumnPosition.Free, transition.position)
        assertTrue(transition.effects.isEmpty())
    }

    @Test
    fun cancellingPutsTheColumnBackWhereItWasBeforeTheTouch() {
        val transition = reduce(ColumnPosition.Scrubbing(3), ColumnInput.Cancelled)

        assertEquals(ColumnPosition.Free, transition.position)
        assertEquals(listOf<ColumnEffect>(ColumnEffect.RestorePosition), transition.effects)
    }

    @Test
    fun aCancelWithNoTouchChangesNothing() {
        val transition = reduce(ColumnPosition.Free, ColumnInput.Cancelled)

        assertEquals(ColumnPosition.Free, transition.position)
        assertTrue(transition.effects.isEmpty())
    }

    @Test
    fun backAndHomeReturnToRestFromAnyPosition() {
        listOf(ColumnPosition.Free, ColumnPosition.Scrubbing(5)).forEach { position ->
            val transition = reduce(position, ColumnInput.ReturnedToRest)

            assertEquals(ColumnPosition.Free, transition.position)
            assertEquals(listOf<ColumnEffect>(ColumnEffect.ReturnToRest), transition.effects)
        }
    }

    @Test
    fun theAccessibilityActionParksAtTheFirstSectionWithNoScrub() {
        val transition = reduce(ColumnPosition.Free, ColumnInput.OpenedAt(entry = 1))

        assertEquals(ColumnPosition.Free, transition.position)
        assertEquals(listOf<ColumnEffect>(ColumnEffect.ShowEntry(1)), transition.effects)
    }

    @Test
    fun theScrubbedEntryIsOnlyKnownWhileScrubbing() {
        assertEquals(null, ColumnPosition.Free.scrubbedEntry)
        assertEquals(2, ColumnPosition.Scrubbing(2).scrubbedEntry)
    }
}
