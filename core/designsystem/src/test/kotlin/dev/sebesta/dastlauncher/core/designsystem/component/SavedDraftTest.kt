package dev.sebesta.dastlauncher.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedDraftTest {
    private data class Look(val size: Int = 100, val inverted: Boolean = false)

    private val sent = mutableListOf<Look>()
    private val draft = SavedDraft(Look()) { sent += it }

    private fun resize(size: Int) = draft.finish { it.copy(size = size) }

    @Test
    fun `changes that come back late never replace the last one sent`() {
        listOf(110, 120, 110, 130).forEach(::resize)

        sent.toList().forEach { late ->
            draft.arrived(late)
            assertEquals(130, draft.shown.size)
        }
    }

    @Test
    fun `changes the store skipped do not matter`() {
        listOf(110, 120, 130).forEach(::resize)

        draft.arrived(Look(130))

        assertEquals(Look(130), draft.shown)
    }

    @Test
    fun `a value changed elsewhere wins over what was sent`() {
        listOf(110, 120).forEach(::resize)
        draft.arrived(Look(120))

        draft.arrived(Look(50))

        assertEquals(Look(50), draft.shown)
    }

    @Test
    fun `a preview is shown and not sent`() {
        assertFalse(draft.touched)

        draft.preview { it.copy(size = 140) }

        assertTrue(draft.touched)
        assertEquals(140, draft.shown.size)
        assertTrue(sent.isEmpty())
    }

    @Test
    fun `another change does not send a preview that is not finished and does not end it`() {
        draft.preview { it.copy(size = 140) }

        draft.change { it.copy(inverted = true) }

        assertEquals(listOf(Look(100, inverted = true)), sent)
        assertEquals(Look(140, inverted = true), draft.shown)

        resize(145)
        assertEquals(Look(145, inverted = true), sent.last())
        assertEquals(sent.last(), draft.shown)
    }
}
