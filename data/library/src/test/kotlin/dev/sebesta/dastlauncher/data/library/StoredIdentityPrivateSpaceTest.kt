package dev.sebesta.dastlauncher.data.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * The stored identity is a primary key and part of every backup/restore of this
 * module, so its exact shape is pinned here: changing the separator, the kind
 * strings or the profile strings would orphan every existing row.
 */
class StoredIdentityPrivateSpaceTest {
    @Test
    fun `app identity is the persisted kind package activity profile tuple`() {
        assertEquals(
            "app\u001fdev.example\u001fdev.example.Main\u001fpersonal",
            AppKey("dev.example", "dev.example.Main", ProfileKind.Personal).identity(),
        )
        assertEquals(
            "app\u001fdev.example\u001fdev.example.Main\u001fwork",
            AppKey("dev.example", "dev.example.Main", ProfileKind.Work).identity(),
        )
    }

    @Test
    fun `shortcut and folder identities use their own persisted kinds`() {
        assertEquals(
            "shortcut\u001fdev.example\u001fdial\u001fpersonal",
            ShortcutKey("dev.example", "dial", ProfileKind.Personal).identity(),
        )
        assertEquals("folder\u001f42", folderIdentity(42L))
        assertNotEquals(folderIdentity(42L), folderIdentity(43L))
    }

    @Test
    fun `identity distinguishes activity profile and target kind`() {
        val main = AppKey("dev.example", "dev.example.Main", ProfileKind.Personal)
        val otherActivity = AppKey("dev.example", "dev.example.Other", ProfileKind.Personal)
        val work = AppKey("dev.example", "dev.example.Main", ProfileKind.Work)
        val shortcut = ShortcutKey("dev.example", "dev.example.Main", ProfileKind.Personal)

        val identities = listOf(main.identity(), otherActivity.identity(), work.identity(), shortcut.identity())
        assertEquals(identities.size, identities.toSet().size)
        // The same key always mints the same identity, whichever wrapper asks.
        assertEquals(main.identity(), LibraryTarget.App(main).identity())
        assertEquals(shortcut.identity(), LibraryTarget.Shortcut(shortcut).identity())
    }

    @Test
    fun `private space targets have no stored identity`() {
        val privateApp = AppKey("dev.secret", "dev.secret.Main", ProfileKind.Private)
        val privateShortcut = ShortcutKey("dev.secret", "secret", ProfileKind.Private)

        assertNull(privateApp.identity())
        assertNull(privateShortcut.identity())
        assertNull(LibraryTarget.App(privateApp).identity())
        assertNull(LibraryTarget.Shortcut(privateShortcut).identity())
        assertNull(ProfileKind.Private.stored())
    }

    @Test
    fun `blank package activity or shortcut id has no stored identity`() {
        for (blank in listOf("", " ", "\t\n")) {
            assertNull(AppKey(blank, "Main", ProfileKind.Personal).identity())
            assertNull(AppKey("dev.example", blank, ProfileKind.Personal).identity())
            assertNull(ShortcutKey(blank, "dial", ProfileKind.Personal).identity())
            assertNull(ShortcutKey("dev.example", blank, ProfileKind.Work).identity())
        }
    }

    @Test
    fun `stored profile strings round trip for personal and work only`() {
        assertEquals("personal", ProfileKind.Personal.stored())
        assertEquals("work", ProfileKind.Work.stored())
        assertEquals(ProfileKind.Personal, parseProfile("personal"))
        assertEquals(ProfileKind.Work, parseProfile("work"))
        for (kind in ProfileKind.entries) {
            kind.stored()?.let { assertEquals(kind, parseProfile(it)) }
        }
    }

    @Test
    fun `a stored private or unknown profile is refused rather than surfaced`() {
        // Fail-closed: a planted or future "private" row must never be read back
        // as a listable profile. It currently fails by throwing; see the batch
        // README finding on unknown stored values crashing flow collection.
        for (stored in listOf("private", "clone", "", "Personal", "PERSONAL", " personal")) {
            assertThrows(IllegalStateException::class.java) { parseProfile(stored) }
        }
    }

    @Test
    fun `persisted kind and hidden level strings are stable`() {
        assertEquals("app", KIND_APP)
        assertEquals("shortcut", KIND_SHORTCUT)
        assertEquals("folder", KIND_FOLDER)
        assertEquals("search_only", HIDDEN_SEARCH_ONLY)
        assertEquals("never", HIDDEN_NEVER)
    }

    @Test
    fun `enum order that stored text and tie breaks rely on is stable`() {
        // PopupContentEntity joins hidden blocks in enum order, and launch
        // history breaks score ties by profile, so both orders are observable.
        assertEquals(
            listOf(PopupContentBlock.Widget, PopupContentBlock.Notifications, PopupContentBlock.Shortcuts),
            PopupContentBlock.entries,
        )
        assertEquals(
            listOf(ProfileKind.Personal, ProfileKind.Work, ProfileKind.Private),
            ProfileKind.entries,
        )
        assertEquals(
            listOf(HiddenLevel.Shown, HiddenLevel.SearchOnly, HiddenLevel.Never),
            HiddenLevel.entries,
        )
    }
}
