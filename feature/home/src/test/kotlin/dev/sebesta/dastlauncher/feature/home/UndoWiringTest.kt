package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.PendingUndoAction
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.UndoAnnouncementKind
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.data.library.PopupContentOverride
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutSnapshot
import dev.sebesta.dastlauncher.feature.home.data.HomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.LibraryUndoRestore
import dev.sebesta.dastlauncher.feature.home.data.favouriteRemovedAction
import dev.sebesta.dastlauncher.feature.home.data.undoModeEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.HiddenLevel as StoredHiddenLevel
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/**
 * The wiring seams the view model stands on (A3-A6): capture from the rows home already shows,
 * restore through [HomeLibrarySource] (never a store in the view model), the accessibility plan
 * seam, and message redaction. The slot's own offer/undo/expire/replace rules are
 * [UndoCoordinatorTest]'s; goldens at 200% font, RTL and both thumb sides, and the TalkBack pass,
 * are device checks no unit test here claims.
 */
class UndoWiringTest {
    private fun entry(profile: ProfileKind = ProfileKind.Personal) = AppEntry(
        id = AppEntryId("com.example.app", ".Main", profileSerial = 0),
        label = "Example",
        profileKind = profile,
        section = "E",
    )

    private val appKey = AppKey("com.example.app", ".Main", StoredProfileKind.Personal)
    private val otherKey = AppKey("com.example.other", ".Main", StoredProfileKind.Personal)

    @Test
    fun favouriteCaptureNamesTheSlotAndUsesTheLibraryIdentity() {
        val action = favouriteRemovedAction(
            entry(),
            favourites = listOf(FavouriteItem.App(otherKey), FavouriteItem.App(appKey)),
            folders = emptyList(),
        )
        assertEquals(1, action?.slotPosition)
        assertEquals(
            PendingUndoAction.FavouriteRemoved(
                target = dev.sebesta.dastlauncher.core.model.UndoTarget.App(
                    ModeEntry("com.example.app", ".Main", ProfileKind.Personal),
                ),
                slotPosition = 1,
            ),
            action,
        )
    }

    @Test
    fun favouriteCaptureRefusesPrivateAndNonFavourites() {
        assertNull(
            favouriteRemovedAction(
                entry(ProfileKind.Private),
                favourites = listOf(FavouriteItem.App(appKey)),
                folders = emptyList(),
            ),
        )
        assertNull(favouriteRemovedAction(entry(), favourites = emptyList(), folders = emptyList()))
        assertNull(entry(ProfileKind.Private).undoModeEntry())
    }

    @Test
    fun restoreWritesThroughTheSourceAtTheRecordedPositions() = runBlocking {
        val source = FakeHomeLibrarySource()
        val restore = LibraryUndoRestore(source)
        assertTrue(
            restore.restore(
                PendingUndoAction.FolderDeleted(
                    folderId = 7,
                    name = "Trips",
                    members = listOf(
                        dev.sebesta.dastlauncher.core.model.UndoTarget.App(
                            ModeEntry("com.example.app", ".Main", ProfileKind.Personal),
                        ),
                    ),
                    favouritePosition = 2,
                ),
            ),
        )
        assertEquals(listOf("restoreFolder:7:2"), source.calls)
        assertTrue(
            restore.restore(
                PendingUndoAction.AppHidden(
                    entry = ModeEntry("com.example.app", ".Main", ProfileKind.Personal),
                    previousLevel = HiddenLevel.SearchOnly,
                    newLevel = HiddenLevel.Never,
                ),
            ),
        )
        assertEquals("setHiddenLevel:SearchOnly", source.calls.last())
    }

    @Test
    fun restoreReportsFalseWhenAnyPartFails() = runBlocking {
        val source = FakeHomeLibrarySource(insertFavouriteResult = false)
        val restore = LibraryUndoRestore(source)
        assertFalse(
            restore.restore(
                PendingUndoAction.FavouriteRemoved(
                    target = dev.sebesta.dastlauncher.core.model.UndoTarget.App(
                        ModeEntry("com.example.app", ".Main", ProfileKind.Personal),
                    ),
                    slotPosition = 0,
                ),
            ),
        )
    }

    @Test
    fun idleAccessibilitySeamIsThePlainWindowAndAFakeCanExtendIt() {
        assertEquals(10_000L, IdleUndoAccessibility.plan().windowMs)
        assertFalse(IdleUndoAccessibility.plan().extendedForAccessibility)
        val extended = UndoAccessibility {
            UndoSnackbarPolicy.plan(accessibilityEnabled = true, touchExplorationEnabled = false)
        }
        assertEquals(30_000L, extended.plan().windowMs)
        assertEquals(UndoSnackbarDismissal.OwnTimer, extended.plan().dismissal)
    }

    /** Records the restore writes; every other source duty answers empty or false. */
    private class FakeHomeLibrarySource(
        private val insertFavouriteResult: Boolean = true,
    ) : HomeLibrarySource {
        val calls = mutableListOf<String>()

        override val favourites: Flow<List<FavouriteItem>> = flowOf(emptyList())
        override val popupContent: Flow<List<PopupContentOverride>> = flowOf(emptyList())
        override val listedShortcuts: Flow<List<ShortcutKey>> = flowOf(emptyList())
        override val customLabels: Flow<List<CustomLabel>> = flowOf(emptyList())

        override suspend fun insertFavouriteAt(target: LibraryTarget, index: Int): Boolean {
            calls += "insertFavouriteAt:$index"
            return insertFavouriteResult
        }

        override suspend fun insertFolderMemberAt(
            folderId: Long,
            member: LibraryTarget,
            index: Int,
        ): Boolean {
            calls += "insertFolderMemberAt:$folderId:$index"
            return true
        }

        override suspend fun restoreFolder(
            folderId: Long,
            name: String,
            members: List<LibraryTarget>,
            favouriteIndex: Int?,
        ): Boolean {
            calls += "restoreFolder:$folderId:$favouriteIndex"
            return true
        }

        override suspend fun setHiddenLevel(key: AppKey, level: StoredHiddenLevel): Boolean {
            calls += "setHiddenLevel:$level"
            return true
        }

        override suspend fun addFavourite(app: AppEntry): Boolean = false
        override suspend fun removeFavourite(app: AppEntry): Boolean = false
        override suspend fun moveFavourite(moved: FavouriteItem, anchor: FavouriteItem): Boolean = false
        override suspend fun setHiddenLevel(app: AppEntry, level: HiddenLevel): Boolean = false
        override suspend fun setPopupContent(
            app: AppEntry,
            hidden: Set<PopupContentBlock>,
        ): Boolean = false
        override suspend fun rename(app: AppEntry, label: String): Boolean = false
        override suspend fun addShortcutFavourite(app: AppEntry, shortcutId: String): Boolean = false
        override suspend fun removeShortcutFavourite(
            app: AppEntry,
            shortcutId: String,
        ): Boolean = false
        override suspend fun pinnedShortcutIds(app: AppEntry): Set<String> = emptySet()
        override suspend fun addShortcutFavourite(key: ShortcutKey): Boolean = false
        override suspend fun removeShortcutFavourite(key: ShortcutKey): Boolean = false
        override suspend fun removeListedShortcut(key: ShortcutKey): Boolean = false
        override suspend fun renameShortcut(key: ShortcutKey, label: String): Boolean = false
        override suspend fun snapshotShortcut(key: ShortcutKey): ShortcutSnapshot? = null
        override suspend fun restoreShortcut(snapshot: ShortcutSnapshot): Boolean = false
        override suspend fun pinnedShortcutIds(key: ShortcutKey): Set<String> = emptySet()
    }
}
