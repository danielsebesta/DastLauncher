package dev.sebesta.dastlauncher.data.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * Entity <-> domain mapping is the backup-adjacent invariant of this module:
 * whatever a restore writes must read back as the same favourite, member,
 * label, hidden level or popup override, and a private target must never
 * become a row at all.
 */
class EntityMappingRoundTripTest {
    private val personalApp = AppKey("dev.example", "dev.example.Main", ProfileKind.Personal)
    private val workApp = AppKey("dev.example", "dev.example.Main", ProfileKind.Work)
    private val workShortcut = ShortcutKey("dev.example", "dial", ProfileKind.Work)
    private val privateApp = AppKey("dev.secret", "dev.secret.Main", ProfileKind.Private)
    private val privateShortcut = ShortcutKey("dev.secret", "secret", ProfileKind.Private)

    @Test
    fun `favourite slots round trip for apps shortcuts and folders`() {
        val appSlot = LibraryTarget.App(workApp).toSlot(position = 3, identity = "id-app")
        assertEquals(3, appSlot.position)
        assertEquals(KIND_APP, appSlot.kind)
        assertEquals(PROFILE_WORK, appSlot.profile)
        assertEquals(FavouriteItem.App(workApp), appSlot.toItem())

        val shortcutSlot = LibraryTarget.Shortcut(workShortcut).toSlot(position = 4, identity = "id-shortcut")
        assertEquals(KIND_SHORTCUT, shortcutSlot.kind)
        assertEquals(FavouriteItem.Shortcut(workShortcut), shortcutSlot.toItem())

        val folder = folderSlot(folderId = 7L, position = 5)
        assertEquals(folderIdentity(7L), folder.identity)
        assertEquals(FavouriteItem.Folder(7L), folder.toItem())
    }

    @Test
    fun `folder members round trip for apps and shortcuts`() {
        val appMember = LibraryTarget.App(personalApp).toMemberEntity(folderId = 1L, position = 0, identity = "a")
        assertEquals(FolderMember.App(personalApp), appMember.toMember())

        val shortcutMember =
            LibraryTarget.Shortcut(workShortcut).toMemberEntity(folderId = 1L, position = 1, identity = "s")
        assertEquals(FolderMember.Shortcut(workShortcut), shortcutMember.toMember())
    }

    @Test
    fun `custom labels round trip for apps and shortcuts`() {
        val appLabel = LibraryTarget.App(personalApp).toLabelEntity(identity = "a", label = "Bank")
        assertEquals(CustomLabel(LibraryTarget.App(personalApp), "Bank"), appLabel.toCustomLabel())

        val shortcutLabel = LibraryTarget.Shortcut(workShortcut).toLabelEntity(identity = "s", label = "Phone")
        assertEquals(CustomLabel(LibraryTarget.Shortcut(workShortcut), "Phone"), shortcutLabel.toCustomLabel())
    }

    @Test
    fun `hidden levels round trip and shown is never a stored level`() {
        assertEquals(
            HiddenApp(personalApp, HiddenLevel.SearchOnly),
            personalApp.toHiddenEntity("id", HIDDEN_SEARCH_ONLY).toHiddenApp(),
        )
        assertEquals(
            HiddenApp(workApp, HiddenLevel.Never),
            workApp.toHiddenEntity("id", HIDDEN_NEVER).toHiddenApp(),
        )
        // A planted "shown" (or anything unknown) is refused, never read back
        // as a level that could reveal a hidden app.
        for (level in listOf("shown", "", "never ", "NEVER")) {
            assertThrows(IllegalStateException::class.java) {
                personalApp.toHiddenEntity("id", level).toHiddenApp()
            }
        }
    }

    @Test
    fun `popup content is stored in enum order whatever the set order`() {
        val reversed = linkedSetOf(PopupContentBlock.Shortcuts, PopupContentBlock.Widget)
        val entity = personalApp.toPopupContentEntity("id", reversed)
        assertEquals("Widget,Shortcuts", entity.hidden)
        assertEquals(PopupContentOverride(personalApp, reversed), entity.toPopupContentOverride())

        val all = personalApp.toPopupContentEntity("id", PopupContentBlock.entries.toSet())
        assertEquals("Widget,Notifications,Shortcuts", all.hidden)
        assertEquals(PopupContentBlock.entries.toSet(), all.toPopupContentOverride().hidden)
    }

    @Test
    fun `popup content parsing tolerates blank and duplicate segments`() {
        val entity = personalApp.toPopupContentEntity("id", setOf(PopupContentBlock.Widget))
        assertEquals(
            setOf(PopupContentBlock.Widget, PopupContentBlock.Shortcuts),
            entity.copy(hidden = "Widget,,Shortcuts,Widget,").toPopupContentOverride().hidden,
        )
        assertEquals(emptySet<PopupContentBlock>(), entity.copy(hidden = "").toPopupContentOverride().hidden)
        assertThrows(IllegalStateException::class.java) {
            entity.copy(hidden = "Widget,Unknown").toPopupContentOverride()
        }
    }

    @Test
    fun `launch history rows read back with their score and time`() {
        val entity = LaunchHistoryEntity(
            identity = "id",
            packageName = "dev.example",
            activityClass = "dev.example.Main",
            profile = PROFILE_WORK,
            score = 1.5,
            lastLaunchedMillis = 123_456L,
        )
        assertEquals(LaunchHistoryEntry(workApp, 1.5, 123_456L), entity.toEntry())
    }

    @Test
    fun `a private target can never become a stored row`() {
        assertThrows(IllegalStateException::class.java) {
            LibraryTarget.App(privateApp).toSlot(position = 0, identity = "id")
        }
        assertThrows(IllegalStateException::class.java) {
            LibraryTarget.Shortcut(privateShortcut).toSlot(position = 0, identity = "id")
        }
        assertThrows(IllegalStateException::class.java) {
            LibraryTarget.App(privateApp).toMemberEntity(folderId = 1L, position = 0, identity = "id")
        }
        assertThrows(IllegalStateException::class.java) {
            LibraryTarget.Shortcut(privateShortcut).toLabelEntity(identity = "id", label = "Alias")
        }
        assertThrows(IllegalStateException::class.java) {
            privateApp.toHiddenEntity("id", HIDDEN_NEVER)
        }
        assertThrows(IllegalStateException::class.java) {
            privateApp.toPopupContentEntity("id", setOf(PopupContentBlock.Widget))
        }
    }

    @Test
    fun `unknown stored kinds are refused rather than guessed`() {
        val slot = LibraryTarget.App(personalApp).toSlot(position = 0, identity = "id")
        assertThrows(IllegalStateException::class.java) { slot.copy(kind = "widget").toItem() }
        assertThrows(IllegalStateException::class.java) { slot.copy(kind = "").toItem() }

        val member = LibraryTarget.App(personalApp).toMemberEntity(folderId = 1L, position = 0, identity = "id")
        assertThrows(IllegalStateException::class.java) { member.copy(kind = "folder").toMember() }

        val label = LibraryTarget.App(personalApp).toLabelEntity(identity = "id", label = "Bank")
        assertThrows(IllegalStateException::class.java) { label.copy(kind = "folder").toCustomLabel() }
    }

    @Test
    fun `rows missing the fields their kind needs are refused`() {
        val appSlot = LibraryTarget.App(personalApp).toSlot(position = 0, identity = "id")
        assertThrows(IllegalStateException::class.java) { appSlot.copy(packageName = null).toItem() }
        assertThrows(IllegalStateException::class.java) { appSlot.copy(activityClass = null).toItem() }
        assertThrows(IllegalStateException::class.java) { appSlot.copy(profile = null).toItem() }
        assertThrows(IllegalStateException::class.java) { folderSlot(1L, 0).copy(folderId = null).toItem() }

        val shortcutLabel = LibraryTarget.Shortcut(workShortcut).toLabelEntity(identity = "id", label = "Phone")
        assertThrows(IllegalStateException::class.java) {
            shortcutLabel.copy(shortcutId = null).toCustomLabel()
        }
    }

    @Test
    fun `a stored private profile in any row is refused on read`() {
        val slot = LibraryTarget.App(personalApp).toSlot(position = 0, identity = "id")
        assertThrows(IllegalStateException::class.java) { slot.copy(profile = "private").toItem() }

        val member = LibraryTarget.App(personalApp).toMemberEntity(folderId = 1L, position = 0, identity = "id")
        assertThrows(IllegalStateException::class.java) { member.copy(profile = "private").toMember() }

        val label = LibraryTarget.App(personalApp).toLabelEntity(identity = "id", label = "Bank")
        assertThrows(IllegalStateException::class.java) { label.copy(profile = "private").toCustomLabel() }

        assertThrows(IllegalStateException::class.java) {
            personalApp.toHiddenEntity("id", HIDDEN_NEVER).copy(profile = "private").toHiddenApp()
        }
        assertThrows(IllegalStateException::class.java) {
            personalApp.toPopupContentEntity("id", setOf(PopupContentBlock.Widget))
                .copy(profile = "private")
                .toPopupContentOverride()
        }
    }
}
