package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class UndoTrackerTest {
    private fun app(
        packageName: String,
        profileKind: ProfileKind = ProfileKind.Personal,
    ) = UndoTarget.App(ModeEntry(packageName, "$packageName.Main", profileKind))

    private fun folderDeleted(
        members: List<UndoTarget> = listOf(app("com.example.one"), app("com.example.two", ProfileKind.Work)),
        favouritePosition: Int? = 2,
    ) = PendingUndoAction.FolderDeleted(
        folderId = 7,
        name = "Travel",
        members = members,
        favouritePosition = favouritePosition,
    )

    private fun appHidden(
        previousLevel: HiddenLevel = HiddenLevel.SearchOnly,
        newLevel: HiddenLevel = HiddenLevel.Never,
        profileKind: ProfileKind = ProfileKind.Personal,
    ) = PendingUndoAction.AppHidden(
        entry = ModeEntry("com.example.hidden", "com.example.hidden.Main", profileKind),
        previousLevel = previousLevel,
        newLevel = newLevel,
    )

    private fun favouriteRemoved(slotPosition: Int = 1) = PendingUndoAction.FavouriteRemoved(
        target = UndoTarget.Shortcut("com.example.maps", "directions-home", ProfileKind.Personal),
        slotPosition = slotPosition,
        folderMemberships = listOf(UndoFolderMembership(folderId = 7, memberPosition = 0)),
    )

    private fun UndoTracker.offerAccepted(
        action: PendingUndoAction,
        nowElapsedMs: Long = 1_000,
    ): UndoOfferResult.Accepted = when (val result = offer(action, nowElapsedMs)) {
        is UndoOfferResult.Accepted -> result
        is UndoOfferResult.Refused -> error("expected acceptance, refused: ${result.reason}")
    }

    @Test
    fun `undoing a folder delete restores id name members in order and favourite row`() {
        val tracker = UndoTracker()
        val action = folderDeleted()
        tracker.offerAccepted(action)
        val restored = (tracker.undo(nowElapsedMs = 5_000) as UndoResult.Restored).action
        assertEquals(action, restored)
        val folder = restored as PendingUndoAction.FolderDeleted
        assertEquals(7L, folder.folderId)
        assertEquals("Travel", folder.name)
        assertEquals(
            listOf("com.example.one", "com.example.two"),
            folder.members.map {
                (it as UndoTarget.App).entry.packageName
            },
        )
        assertEquals(2, folder.favouritePosition)
    }

    @Test
    fun `undoing a hide restores the previous level not always shown`() {
        val tracker = UndoTracker()
        tracker.offerAccepted(appHidden(previousLevel = HiddenLevel.SearchOnly, newLevel = HiddenLevel.Never))
        val restored = (tracker.undo(nowElapsedMs = 2_000) as UndoResult.Restored).action
        assertEquals(HiddenLevel.SearchOnly, (restored as PendingUndoAction.AppHidden).previousLevel)
    }

    @Test
    fun `undoing a favourite removal restores the exact slot and folder memberships`() {
        val tracker = UndoTracker()
        val action = favouriteRemoved(slotPosition = 3)
        tracker.offerAccepted(action)
        val restored = (tracker.undo(nowElapsedMs = 2_000) as UndoResult.Restored).action
        assertEquals(action, restored)
        assertEquals(3, (restored as PendingUndoAction.FavouriteRemoved).slotPosition)
        assertEquals(
            listOf(UndoFolderMembership(folderId = 7, memberPosition = 0)),
            restored.folderMemberships,
        )
    }

    @Test
    fun `the last millisecond of the window still undoes and the next commits`() {
        val tracker = UndoTracker(windowMs = 10_000)
        tracker.offerAccepted(appHidden(), nowElapsedMs = 1_000)
        assertNull(tracker.expire(nowElapsedMs = 11_000))
        assertTrue(tracker.undo(nowElapsedMs = 11_000) is UndoResult.Restored)

        val late = UndoTracker(windowMs = 10_000)
        val action = appHidden()
        late.offerAccepted(action, nowElapsedMs = 1_000)
        assertEquals(action, late.expire(nowElapsedMs = 11_001))
        assertNull(late.pendingAt(nowElapsedMs = 11_001))
        assertEquals(UndoResult.NothingPending, late.undo(nowElapsedMs = 11_001))
    }

    @Test
    fun `an undo arriving after the window commits instead of restoring`() {
        val tracker = UndoTracker(windowMs = 10_000)
        val action = folderDeleted()
        tracker.offerAccepted(action, nowElapsedMs = 1_000)
        assertEquals(UndoResult.Expired(action), tracker.undo(nowElapsedMs = 60_000))
        assertEquals(UndoResult.NothingPending, tracker.undo(nowElapsedMs = 60_000))
    }

    @Test
    fun `a second action replaces the first and commits it`() {
        val tracker = UndoTracker()
        val first = folderDeleted()
        val second = favouriteRemoved()
        assertNull(tracker.offerAccepted(first, nowElapsedMs = 1_000).committedPrevious)
        assertEquals(first, tracker.offerAccepted(second, nowElapsedMs = 2_000).committedPrevious)
        assertEquals(second, (tracker.undo(nowElapsedMs = 3_000) as UndoResult.Restored).action)
        assertEquals(UndoResult.NothingPending, tracker.undo(nowElapsedMs = 3_000))
    }

    @Test
    fun `replacing an already expired action still hands it back as committed`() {
        val tracker = UndoTracker(windowMs = 10_000)
        val first = appHidden()
        tracker.offerAccepted(first, nowElapsedMs = 1_000)
        val accepted = tracker.offerAccepted(favouriteRemoved(), nowElapsedMs = 99_000)
        assertEquals(first, accepted.committedPrevious)
    }

    @Test
    fun `dismiss commits at once whatever is left of the window`() {
        val tracker = UndoTracker()
        val action = appHidden()
        tracker.offerAccepted(action, nowElapsedMs = 1_000)
        assertEquals(action, tracker.dismiss())
        assertNull(tracker.dismiss())
        assertEquals(UndoResult.NothingPending, tracker.undo(nowElapsedMs = 2_000))
    }

    @Test
    fun `looking at the pending undo consumes nothing`() {
        val tracker = UndoTracker(windowMs = 10_000)
        val action = appHidden()
        tracker.offerAccepted(action, nowElapsedMs = 1_000)
        assertEquals(action, tracker.pendingAt(nowElapsedMs = 4_000)?.action)
        assertEquals(7_000L, tracker.pendingAt(nowElapsedMs = 4_000)?.remainingMs(nowElapsedMs = 4_000))
        assertEquals(11_000L, tracker.pendingAt(nowElapsedMs = 4_000)?.expiresAtElapsedMs)
        assertNull(tracker.pendingAt(nowElapsedMs = 11_001))
        // The peek past the window committed nothing: expiry still hands it back once.
        assertEquals(action, tracker.expire(nowElapsedMs = 11_001))
    }

    @Test
    fun `a private member refuses the whole folder snapshot and stores nothing`() {
        val tracker = UndoTracker()
        val members = listOf(app("com.example.one"), app("com.example.secret", ProfileKind.Private))
        val action = folderDeleted(members = members)
        assertEquals(
            UndoOfferResult.Refused(UndoRefusal.PrivateEntry),
            tracker.offer(action, nowElapsedMs = 1_000),
        )
        assertNull(tracker.pendingAt(nowElapsedMs = 1_000))
        assertEquals(UndoResult.NothingPending, tracker.undo(nowElapsedMs = 1_000))
    }

    @Test
    fun `hiding or unfavouriting a private entry is refused`() {
        val tracker = UndoTracker()
        assertEquals(
            UndoOfferResult.Refused(UndoRefusal.PrivateEntry),
            tracker.offer(appHidden(profileKind = ProfileKind.Private), nowElapsedMs = 1_000),
        )
        val privateFavourite = PendingUndoAction.FavouriteRemoved(
            target = UndoTarget.Shortcut("com.example.secret", "open", ProfileKind.Private),
            slotPosition = 0,
        )
        assertEquals(
            UndoOfferResult.Refused(UndoRefusal.PrivateEntry),
            tracker.offer(privateFavourite, nowElapsedMs = 1_000),
        )
        assertNull(tracker.pendingAt(nowElapsedMs = 1_000))
    }

    @Test
    fun `a refused offer leaves an earlier pending undo untouched`() {
        val tracker = UndoTracker()
        val first = appHidden()
        tracker.offerAccepted(first, nowElapsedMs = 1_000)
        val refused = tracker.offer(
            folderDeleted(members = listOf(app("com.example.secret", ProfileKind.Private))),
            nowElapsedMs = 2_000,
        )
        assertEquals(UndoOfferResult.Refused(UndoRefusal.PrivateEntry), refused)
        assertEquals(first, (tracker.undo(nowElapsedMs = 3_000) as UndoResult.Restored).action)
    }

    @Test
    fun `snapshots that cannot restore exactly are refused`() {
        val tracker = UndoTracker()
        val invalid = listOf(
            appHidden(previousLevel = HiddenLevel.Never, newLevel = HiddenLevel.Never),
            appHidden(previousLevel = HiddenLevel.Never, newLevel = HiddenLevel.Shown),
            favouriteRemoved(slotPosition = -1),
            folderDeleted(favouritePosition = -1),
            folderDeleted(members = listOf(app("com.example.one"), app("com.example.one"))),
            folderDeleted(members = listOf(app(" "))),
            PendingUndoAction.FolderDeleted(
                folderId = 0,
                name = "Travel",
                members = emptyList(),
                favouritePosition = 0,
            ),
            PendingUndoAction.FavouriteRemoved(
                target = app("com.example.one"),
                slotPosition = 0,
                folderMemberships = listOf(
                    UndoFolderMembership(folderId = 7, memberPosition = 0),
                    UndoFolderMembership(folderId = 7, memberPosition = 1),
                ),
            ),
        )
        invalid.forEach { action ->
            assertEquals(
                UndoOfferResult.Refused(UndoRefusal.InvalidSnapshot),
                tracker.offer(action, nowElapsedMs = 1_000),
            )
        }
        assertNull(tracker.pendingAt(nowElapsedMs = 1_000))
    }

    @Test
    fun `a folder snapshot over the member cap is refused`() {
        val tracker = UndoTracker()
        val members = (0..UndoTracker.MAX_FOLDER_MEMBERS).map { app("com.example.app$it") }
        assertEquals(
            UndoOfferResult.Refused(UndoRefusal.InvalidSnapshot),
            tracker.offer(folderDeleted(members = members), nowElapsedMs = 1_000),
        )
    }

    @Test
    fun `a zero window disables undo and an overlong window is rejected`() {
        val tracker = UndoTracker(windowMs = 0)
        assertEquals(
            UndoOfferResult.Refused(UndoRefusal.Disabled),
            tracker.offer(appHidden(), nowElapsedMs = 1_000),
        )
        try {
            UndoTracker(windowMs = UndoTracker.MAX_WINDOW_MS + 1)
            fail("expected the window cap to be enforced")
        } catch (expected: IllegalArgumentException) {
            assertEquals("windowMs out of range", expected.message)
        }
    }

    @Test
    fun `a clock reading before the offer commits rather than restoring`() {
        val tracker = UndoTracker()
        val action = appHidden()
        tracker.offerAccepted(action, nowElapsedMs = 10_000)
        assertEquals(UndoResult.Expired(action), tracker.undo(nowElapsedMs = 5_000))
    }

    @Test
    fun `announcement kinds cover the offer and the restore for every action`() {
        assertEquals(UndoAnnouncementKind.FolderDeleted, folderDeleted().announcementKind)
        assertEquals(UndoAnnouncementKind.FolderRestored, folderDeleted().restoredAnnouncementKind)
        assertEquals(UndoAnnouncementKind.AppHidden, appHidden().announcementKind)
        assertEquals(UndoAnnouncementKind.HiddenLevelRestored, appHidden().restoredAnnouncementKind)
        assertEquals(UndoAnnouncementKind.FavouriteRemoved, favouriteRemoved().announcementKind)
        assertEquals(UndoAnnouncementKind.FavouriteRestored, favouriteRemoved().restoredAnnouncementKind)
    }

    @Test
    fun `nothing identifying prints through a snapshot or the pending undo`() {
        val tracker = UndoTracker()
        val accepted = tracker.offerAccepted(folderDeleted(), nowElapsedMs = 1_000)
        val printed = listOf(
            folderDeleted().toString(),
            appHidden().toString(),
            favouriteRemoved().toString(),
            accepted.pending.toString(),
            accepted.toString(),
        ).joinToString(separator = "\n")
        assertFalse(printed.contains("com.example"))
        assertFalse(printed.contains("Travel"))
        assertFalse(printed.contains("directions-home"))
        assertTrue(printed.contains("members=2"))
    }

    @Test
    fun `an empty folder snapshot still restores exactly`() {
        val tracker = UndoTracker()
        val action = folderDeleted(members = emptyList(), favouritePosition = null)
        tracker.offerAccepted(action)
        assertEquals(action, (tracker.undo(nowElapsedMs = 2_000) as UndoResult.Restored).action)
    }
}
