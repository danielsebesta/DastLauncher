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
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutSnapshot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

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

    private class FakeShortcutPort(var restoreResult: Boolean = true) : ShortcutUndoPort {
        val restored = mutableListOf<ShortcutKey>()
        val committed = mutableListOf<ShortcutKey>()

        override suspend fun restore(key: ShortcutKey, snapshot: ShortcutSnapshot): Boolean {
            restored += key
            return restoreResult
        }

        override suspend fun committed(key: ShortcutKey, snapshot: ShortcutSnapshot) {
            committed += key
        }
    }

    private val standardPlan = UndoSnackbarPolicy.plan(accessibilityEnabled = false, touchExplorationEnabled = false)
    private val accessibilityPlan = UndoSnackbarPolicy.plan(accessibilityEnabled = true, touchExplorationEnabled = true)

    private fun coordinator(
        port: FakePort = FakePort(),
        shortcutPort: FakeShortcutPort = FakeShortcutPort(),
        clockMs: () -> Long,
    ) = UndoCoordinator(port, shortcutPort, clockMs = clockMs)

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

    private fun shortcutKey(profile: StoredProfileKind = StoredProfileKind.Personal) =
        ShortcutKey(packageName = "dev.example.maps", shortcutId = "directions-home", profile = profile)

    private fun shortcutSnapshot(key: ShortcutKey = shortcutKey()) = ShortcutSnapshot(
        key = key,
        wasListed = true,
        favouriteIndex = 2,
        folders = listOf(
            ShortcutSnapshot.FolderMembership(
                folderId = 7,
                folderName = "Trips",
                memberIndex = 0,
                folderFavouriteIndex = 1,
            ),
        ),
        customLabel = "SecretLabel",
    )

    private suspend fun UndoCoordinator.offerShortcut(
        label: String = "Directions home",
        plan: UndoSnackbarPlan = standardPlan,
        key: ShortcutKey = shortcutKey(),
        snapshot: ShortcutSnapshot = shortcutSnapshot(key),
        removal: ShortcutRemovalKind = ShortcutRemovalKind.FromList,
    ): UndoOfferOutcome = offerShortcut(key, snapshot, removal, label, plan)

    @Test
    fun `offer then undo restores once and announces the restored kind`() = runTest {
        var now = 1_000L
        val port = FakePort()
        val coordinator = coordinator(port, clockMs = { now })

        val offered = coordinator.offer(hidden(), "Maps", standardPlan)
        assertTrue(offered is UndoOfferOutcome.Offered)
        offered as UndoOfferOutcome.Offered
        assertEquals(UndoAnnouncementKind.AppHidden, offered.announcementKind)
        assertEquals(standardPlan, offered.plan)
        assertEquals(10_000L, offered.remainingMs)
        assertNull(offered.shortcutRemoval)
        assertEquals(HomePendingUndoKind.Model, coordinator.pendingKind)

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
        assertNull(coordinator.label)
        assertNull(coordinator.plan)
        assertNull(coordinator.pendingKind)
    }

    @Test
    fun `a private offer is refused, stores no label and keeps the earlier pending undo`() = runTest {
        val port = FakePort()
        val coordinator = coordinator(port, clockMs = { 0L })
        coordinator.offer(folderDeleted(), "Trips", standardPlan)

        val refused = coordinator.offer(hidden(ProfileKind.Private), "Secret", accessibilityPlan)
        assertEquals(UndoOfferOutcome.Refused(UndoRefusal.PrivateEntry), refused)
        assertEquals("Trips", coordinator.label)
        assertEquals(standardPlan, coordinator.plan)
        assertTrue(coordinator.undo() is UndoTapOutcome.Restored)
        assertEquals(listOf(folderDeleted()), port.restored)
    }

    @Test
    fun `replacement, expiry and dismissal each commit exactly once`() = runTest {
        var now = 0L
        val port = FakePort()
        val coordinator = coordinator(port, clockMs = { now })

        coordinator.offer(hidden(), "Maps", standardPlan)
        coordinator.offer(folderDeleted(), "Trips", standardPlan)
        assertEquals(listOf(hidden()), port.committed)

        now += 10_001
        coordinator.expire()
        coordinator.expire()
        assertEquals(listOf(hidden(), folderDeleted()), port.committed)
        assertEquals(UndoTapOutcome.NothingPending, coordinator.undo())

        coordinator.offer(hidden(), "Maps", standardPlan)
        coordinator.dismiss()
        coordinator.dismiss()
        assertEquals(3, port.committed.size)
        assertTrue(port.restored.isEmpty())
    }

    @Test
    fun `a late undo commits instead of restoring, a failed restore is reported`() = runTest {
        var now = 0L
        val port = FakePort()
        val coordinator = coordinator(port, clockMs = { now })
        coordinator.offer(hidden(), "Maps", standardPlan)
        now += 10_001
        assertEquals(UndoTapOutcome.Expired, coordinator.undo())
        assertEquals(listOf(hidden()), port.committed)
        assertTrue(port.restored.isEmpty())

        port.restoreResult = false
        coordinator.offer(hidden(), "Maps", standardPlan)
        assertTrue(coordinator.undo() is UndoTapOutcome.RestoreFailed)
    }

    @Test
    fun `a mode change commits the pending undo, the starting mode does not`() = runTest {
        val port = FakePort()
        val coordinator = coordinator(port, clockMs = { 0L })
        val work = ActiveMode(LauncherMode(id = "work", name = "Work"), ModeActivation.Schedule)
        val none = ActiveMode(null, ModeActivation.None)

        coordinator.onModeChanged(none)
        coordinator.offer(hidden(), "Maps", standardPlan)
        coordinator.onModeChanged(none)
        assertTrue(port.committed.isEmpty())

        coordinator.onModeChanged(work)
        assertEquals(listOf(hidden()), port.committed)
        assertEquals(UndoTapOutcome.NothingPending, coordinator.undo())
    }

    @Test
    fun `an activation-only mode change keeps the pending undo, an id change commits it`() = runTest {
        val port = FakePort()
        val shortcutPort = FakeShortcutPort()
        val coordinator = coordinator(port, shortcutPort, clockMs = { 0L })
        val workManual = ActiveMode(LauncherMode(id = "work", name = "Work"), ModeActivation.Manual)
        val workSchedule = ActiveMode(LauncherMode(id = "work", name = "Work"), ModeActivation.Schedule)
        val home = ActiveMode(LauncherMode(id = "home", name = "Home"), ModeActivation.Manual)

        coordinator.onModeChanged(workManual)
        coordinator.offerShortcut()
        // Same list, different reason: no row moved, the undo survives.
        coordinator.onModeChanged(workSchedule)
        assertTrue(shortcutPort.committed.isEmpty())
        assertEquals(HomePendingUndoKind.Shortcut, coordinator.pendingKind)

        coordinator.onModeChanged(home)
        assertEquals(listOf(shortcutKey()), shortcutPort.committed)
        assertEquals(UndoTapOutcome.NothingPending, coordinator.undo())
    }

    @Test
    fun `the accessibility plan is honoured per offer and kept for a rebuild`() = runTest {
        var now = 1_000L
        val port = FakePort()
        val coordinator = coordinator(port, clockMs = { now })

        val offered = coordinator.offer(hidden(), "Maps", accessibilityPlan) as UndoOfferOutcome.Offered
        assertEquals(30_000L, offered.remainingMs)
        assertEquals(accessibilityPlan, coordinator.plan)

        // Past the standard window, inside the accessibility one: still undoable,
        // and a rebuilt snackbar would reuse this plan with the remaining time.
        now = 26_000L
        coordinator.expire()
        assertTrue(port.committed.isEmpty())
        assertEquals(5_000L, coordinator.remainingMs())
        assertEquals(accessibilityPlan, coordinator.plan)
        assertTrue(coordinator.undo() is UndoTapOutcome.Restored)
    }

    @Test
    fun `a shortcut offer replaces a model pending and commits it exactly once`() = runTest {
        val port = FakePort()
        val shortcutPort = FakeShortcutPort()
        val coordinator = coordinator(port, shortcutPort, clockMs = { 0L })

        coordinator.offer(hidden(), "Maps", standardPlan)
        val offered = coordinator.offerShortcut(removal = ShortcutRemovalKind.FromFavourites(listed = true))
            as UndoOfferOutcome.Offered
        assertEquals(listOf(hidden()), port.committed)
        assertTrue(shortcutPort.committed.isEmpty())
        assertEquals(UndoAnnouncementKind.ShortcutRemoved, offered.announcementKind)
        assertEquals(ShortcutRemovalKind.FromFavourites(listed = true), offered.shortcutRemoval)
        assertEquals(HomePendingUndoKind.Shortcut, coordinator.pendingKind)

        assertEquals(
            UndoTapOutcome.Restored(UndoAnnouncementKind.ShortcutRestored, "Directions home"),
            coordinator.undo(),
        )
        assertEquals(listOf(shortcutKey()), shortcutPort.restored)
        assertTrue(shortcutPort.committed.isEmpty())
    }

    @Test
    fun `a model offer replaces a shortcut pending and commits it exactly once`() = runTest {
        val port = FakePort()
        val shortcutPort = FakeShortcutPort()
        val coordinator = coordinator(port, shortcutPort, clockMs = { 0L })

        coordinator.offerShortcut()
        coordinator.offer(folderDeleted(), "Trips", standardPlan)
        // The shortcut commit is the pinned-set re-report (rule 51), once.
        assertEquals(listOf(shortcutKey()), shortcutPort.committed)
        assertEquals(HomePendingUndoKind.Model, coordinator.pendingKind)

        coordinator.dismiss()
        coordinator.dismiss()
        assertEquals(listOf(folderDeleted()), port.committed)
        assertEquals(1, shortcutPort.committed.size)
        assertTrue(shortcutPort.restored.isEmpty())
    }

    @Test
    fun `a refused model offer preserves a pending shortcut undo whole`() = runTest {
        val shortcutPort = FakeShortcutPort()
        val coordinator = coordinator(shortcutPort = shortcutPort, clockMs = { 0L })
        coordinator.offerShortcut(plan = accessibilityPlan)

        val refused = coordinator.offer(hidden(ProfileKind.Private), "Secret", standardPlan)
        assertEquals(UndoOfferOutcome.Refused(UndoRefusal.PrivateEntry), refused)
        assertEquals("Directions home", coordinator.label)
        assertEquals(accessibilityPlan, coordinator.plan)
        assertEquals(HomePendingUndoKind.Shortcut, coordinator.pendingKind)
        assertTrue(coordinator.undo() is UndoTapOutcome.Restored)
        assertEquals(listOf(shortcutKey()), shortcutPort.restored)
    }

    @Test
    fun `a private or inexact shortcut snapshot is refused and preserves the pending model undo`() = runTest {
        val port = FakePort()
        val coordinator = coordinator(port, clockMs = { 0L })
        coordinator.offer(hidden(), "Maps", standardPlan)

        val privateKey = shortcutKey(StoredProfileKind.Private)
        assertEquals(
            UndoOfferOutcome.Refused(UndoRefusal.PrivateEntry),
            coordinator.offerShortcut(key = privateKey, snapshot = shortcutSnapshot(privateKey)),
        )
        // Snapshot taken for a different key than the one offered under.
        assertEquals(
            UndoOfferOutcome.Refused(UndoRefusal.InvalidSnapshot),
            coordinator.offerShortcut(snapshot = shortcutSnapshot(shortcutKey().copy(shortcutId = "other"))),
        )
        assertEquals(
            UndoOfferOutcome.Refused(UndoRefusal.InvalidSnapshot),
            coordinator.offerShortcut(snapshot = shortcutSnapshot().copy(favouriteIndex = -1)),
        )
        assertEquals(
            UndoOfferOutcome.Refused(UndoRefusal.InvalidSnapshot),
            coordinator.offerShortcut(
                snapshot = shortcutSnapshot().copy(
                    folders = listOf(
                        ShortcutSnapshot.FolderMembership(7, "Trips", 0, 1),
                        ShortcutSnapshot.FolderMembership(7, "Trips", 1, 1),
                    ),
                ),
            ),
        )
        assertEquals("Maps", coordinator.label)
        assertTrue(coordinator.undo() is UndoTapOutcome.Restored)
        assertEquals(listOf(hidden()), port.restored)
    }

    @Test
    fun `the shortcut deadline matches the model one to the millisecond`() = runTest {
        var now = 1_000L
        val shortcutPort = FakeShortcutPort()
        val coordinator = coordinator(shortcutPort = shortcutPort, clockMs = { now })
        coordinator.offerShortcut()

        now = 11_000L
        coordinator.expire()
        assertTrue(shortcutPort.committed.isEmpty())
        assertTrue(coordinator.undo() is UndoTapOutcome.Restored)

        coordinator.offerShortcut()
        now = 21_001L
        assertEquals(UndoTapOutcome.Expired, coordinator.undo())
        assertEquals(listOf(shortcutKey()), shortcutPort.committed)
        assertTrue(shortcutPort.restored.size == 1)
    }

    @Test
    fun `a failed shortcut restore is reported and commits nothing`() = runTest {
        val shortcutPort = FakeShortcutPort(restoreResult = false)
        val coordinator = coordinator(shortcutPort = shortcutPort, clockMs = { 0L })
        coordinator.offerShortcut()
        assertEquals(
            UndoTapOutcome.RestoreFailed(UndoAnnouncementKind.ShortcutRestored, "Directions home"),
            coordinator.undo(),
        )
        assertTrue(shortcutPort.committed.isEmpty())
        assertNull(coordinator.pendingKind)
    }

    @Test
    fun `nothing identifying prints through a pending shortcut undo`() {
        val printed = HomePendingUndo.Shortcut(
            key = shortcutKey(),
            snapshot = shortcutSnapshot(),
            removal = ShortcutRemovalKind.FromList,
        ).toString()
        assertFalse(printed.contains("dev.example"))
        assertFalse(printed.contains("directions-home"))
        assertFalse(printed.contains("Trips"))
        assertFalse(printed.contains("SecretLabel"))
        assertTrue(printed.contains("folders=1"))
    }
}
