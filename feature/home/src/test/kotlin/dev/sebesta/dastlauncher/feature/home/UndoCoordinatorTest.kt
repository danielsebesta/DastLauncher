package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.PendingUndoAction
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.UndoAnnouncementKind
import dev.sebesta.dastlauncher.core.model.UndoRefusal
import dev.sebesta.dastlauncher.core.model.UndoTarget
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UndoCoordinatorTest {
    private class FakePort(var restoreResult: Boolean = true) : UndoRestorePort {
        val restored = mutableListOf<PendingUndoAction>()
        val committed = mutableListOf<PendingUndoAction>()

        override suspend fun restore(action: PendingUndoAction): Boolean {
            restored += action
            return restoreResult
        }

        override suspend fun committed(action: PendingUndoAction) {
            committed += action
        }
    }

    private fun hidden(profile: ProfileKind = ProfileKind.Personal) = PendingUndoAction.AppHidden(
        entry = ModeEntry("dev.example", "Main", profile),
        previousLevel = HiddenLevel.SearchOnly,
        newLevel = HiddenLevel.Never,
    )

    private fun folderDeleted() = PendingUndoAction.FolderDeleted(
        folderId = 7,
        name = "Trips",
        members = listOf(UndoTarget.App(ModeEntry("dev.example", "Main", ProfileKind.Personal))),
        favouritePosition = 1,
    )

    @Test
    fun `offer then undo restores once and announces the restored kind`() = runTest {
        var now = 1_000L
        val port = FakePort()
        val coordinator = UndoCoordinator(port, clockMs = { now })

        val offered = coordinator.offer(hidden(), "Maps")
        assertTrue(offered is UndoOfferOutcome.Offered)
        offered as UndoOfferOutcome.Offered
        assertEquals(UndoAnnouncementKind.AppHidden, offered.announcementKind)
        assertEquals(10_000L, offered.remainingMs)

        now += 3_000
        assertEquals(7_000L, coordinator.remainingMs())
        val outcome = coordinator.undo()
        assertEquals(
            UndoTapOutcome.Restored(UndoAnnouncementKind.HiddenLevelRestored, "Maps"),
            outcome,
        )
        assertEquals(listOf(hidden()), port.restored)
        assertEquals(UndoTapOutcome.NothingPending, coordinator.undo())
        assertTrue(port.committed.isEmpty())
    }

    @Test
    fun `a private offer is refused, stores no label and keeps the earlier pending undo`() = runTest {
        val port = FakePort()
        val coordinator = UndoCoordinator(port, clockMs = { 0L })
        coordinator.offer(folderDeleted(), "Trips")

        val refused = coordinator.offer(hidden(ProfileKind.Private), "Secret")
        assertEquals(UndoOfferOutcome.Refused(UndoRefusal.PrivateEntry), refused)
        assertEquals("Trips", coordinator.label)
        assertTrue(coordinator.undo() is UndoTapOutcome.Restored)
        assertEquals(listOf(folderDeleted()), port.restored)
    }

    @Test
    fun `replacement, expiry and dismissal each commit exactly once`() = runTest {
        var now = 0L
        val port = FakePort()
        val coordinator = UndoCoordinator(port, clockMs = { now })

        coordinator.offer(hidden(), "Maps")
        coordinator.offer(folderDeleted(), "Trips")
        assertEquals(listOf(hidden()), port.committed)

        now += 10_001
        coordinator.expire()
        coordinator.expire()
        assertEquals(listOf(hidden(), folderDeleted()), port.committed)
        assertEquals(UndoTapOutcome.NothingPending, coordinator.undo())

        coordinator.offer(hidden(), "Maps")
        coordinator.dismiss()
        coordinator.dismiss()
        assertEquals(3, port.committed.size)
        assertTrue(port.restored.isEmpty())
    }

    @Test
    fun `a late undo commits instead of restoring, a failed restore is reported`() = runTest {
        var now = 0L
        val port = FakePort()
        val coordinator = UndoCoordinator(port, clockMs = { now })
        coordinator.offer(hidden(), "Maps")
        now += 10_001
        assertEquals(UndoTapOutcome.Expired, coordinator.undo())
        assertEquals(listOf(hidden()), port.committed)
        assertTrue(port.restored.isEmpty())

        port.restoreResult = false
        coordinator.offer(hidden(), "Maps")
        assertTrue(coordinator.undo() is UndoTapOutcome.RestoreFailed)
    }

    @Test
    fun `a mode change commits the pending undo, the starting mode does not`() = runTest {
        val port = FakePort()
        val coordinator = UndoCoordinator(port, clockMs = { 0L })
        val work = ActiveMode(LauncherMode(id = "work", name = "Work"), ModeActivation.Schedule)
        val none = ActiveMode(null, ModeActivation.None)

        coordinator.onModeChanged(none)
        coordinator.offer(hidden(), "Maps")
        coordinator.onModeChanged(none)
        assertTrue(port.committed.isEmpty())

        coordinator.onModeChanged(work)
        assertEquals(listOf(hidden()), port.committed)
        assertEquals(UndoTapOutcome.NothingPending, coordinator.undo())
    }
}
