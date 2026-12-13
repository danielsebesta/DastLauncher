package dev.sebesta.dastlauncher.feature.apppopup.ui

import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationDismissUndoTest {
    @Test
    fun undoDropsAPendingDismiss() {
        val committed = mutableListOf<String>()
        val undo = NotificationDismissUndo { committed += it }

        undo.arm("a")
        assertEquals(setOf("a"), undo.pending)
        undo.undo("a")
        undo.commit("a")

        assertTrue(committed.isEmpty())
        assertTrue(undo.pending.isEmpty())
        assertTrue(undo.hidden.isEmpty())
    }

    @Test
    fun commitHidesTheCardAndReportsItOnce() {
        val committed = mutableListOf<AppPopupEvent>()
        val undo = NotificationDismissUndo { committed += AppPopupEvent.DismissNotification(it) }

        undo.arm("a")
        undo.commit("a")
        undo.commit("a")

        assertEquals(listOf(AppPopupEvent.DismissNotification("a")), committed)
        assertTrue(undo.pending.isEmpty())
        assertEquals(setOf("a"), undo.hidden)
    }

    @Test
    fun retainForgetsKeysTheListDropped() {
        val undo = NotificationDismissUndo { }
        undo.arm("a")
        undo.commit("a")
        undo.arm("b")

        undo.retain(setOf("b"))

        assertEquals(setOf("b"), undo.pending)
        assertTrue(undo.hidden.isEmpty())
    }
}
