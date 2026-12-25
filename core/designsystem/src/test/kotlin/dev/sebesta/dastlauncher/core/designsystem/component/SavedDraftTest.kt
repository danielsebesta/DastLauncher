package dev.sebesta.dastlauncher.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Test

class SavedDraftTest {
    private val draft = SavedDraft(100)

    @Test
    fun `steps that come back late never replace the last one sent`() {
        val steps = listOf(110, 120, 110, 130)
        steps.forEach(draft::sent)

        steps.forEach { step ->
            draft.arrived(step)
            assertEquals(130, draft.shown)
        }
    }

    @Test
    fun `a preview shows over everything until it is sent`() {
        draft.sent(110)
        draft.preview(140)
        draft.arrived(110)
        assertEquals(140, draft.shown)

        draft.sent(145)
        assertEquals(145, draft.shown)
    }

    @Test
    fun `steps the store skipped do not matter`() {
        listOf(110, 120, 130).forEach(draft::sent)

        draft.arrived(130)

        assertEquals(130, draft.shown)
    }

    @Test
    fun `a value changed elsewhere wins over what was sent`() {
        listOf(110, 120).forEach(draft::sent)
        draft.arrived(120)

        draft.arrived(50)

        assertEquals(50, draft.shown)
    }
}
