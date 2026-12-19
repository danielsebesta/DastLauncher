package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.UndoAnnouncementKind
import org.junit.Assert.assertFalse
import org.junit.Test

/** Undo messages carry a label for the snackbar; it must never reach a log line through toString. */
class HomeMessageUndoTest {
    @Test
    fun undoMessagesNeverPrintTheLabel() {
        val plan = UndoSnackbarPolicy.plan(accessibilityEnabled = false, touchExplorationEnabled = false)
        val offered = HomeMessage.Undoable(
            kind = UndoAnnouncementKind.FolderDeleted,
            label = "Secret folder name",
            plan = plan,
            deadlineElapsedMs = 123,
        )
        assertFalse(offered.toString().contains("Secret"))
        assertFalse(
            HomeMessage.UndoRestored(UndoAnnouncementKind.FolderRestored, "Secret folder name")
                .toString().contains("Secret"),
        )
        assertFalse(
            HomeMessage.Announcement(UndoAnnouncementKind.AppHidden, "Secret app")
                .toString().contains("Secret"),
        )
    }
}
