package dev.sebesta.dastlauncher.feature.home.modes

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeModeOverlayTest {
    private fun entry(
        pkg: String,
        activity: String = ".Main",
        kind: ProfileKind = ProfileKind.Personal,
        serial: Long = 0,
        hidden: HiddenLevel = HiddenLevel.Shown,
    ) = AppEntry(
        id = AppEntryId(pkg, activity, serial),
        label = pkg,
        profileKind = kind,
        section = "A",
        hiddenLevel = hidden,
    )

    private fun modeEntry(pkg: String, kind: ProfileKind = ProfileKind.Personal) =
        ModeEntry(pkg, ".Main", kind)

    private val mail = entry("mail")
    private val chat = entry("chat")
    private val bank = entry("bank")
    private val workMail = entry("mail", kind = ProfileKind.Work, serial = 10)
    private val cloneMail = entry("mail", kind = ProfileKind.Clone, serial = 11)
    private val privateBank = entry("bank", kind = ProfileKind.Private, serial = 12)
    private val index = listOf(mail, chat, bank, workMail, cloneMail, privateBank)

    @Test
    fun `mode favourites resolve in mode order and tombstones show nothing`() {
        val mode = LauncherMode(
            id = "work",
            name = "Work",
            favourites = listOf(modeEntry("chat"), modeEntry("gone"), modeEntry("mail")),
        )
        assertEquals(
            listOf(chat, mail),
            modeFavouriteEntries(index, userFavouriteApps = listOf(mail), mode = mode),
        )
    }

    @Test
    fun `no mode keeps the user favourites exactly`() {
        assertEquals(
            listOf(mail, bank),
            modeFavouriteEntries(index, userFavouriteApps = listOf(mail, bank), mode = null),
        )
    }

    @Test
    fun `private entries never resolve, match or get named`() {
        val mode = LauncherMode(
            id = "x",
            name = "X",
            favourites = listOf(
                ModeEntry("bank", ".Main", ProfileKind.Private),
                modeEntry("bank"),
            ),
            hidden = listOf(ModeEntry("bank", ".Main", ProfileKind.Private)),
        )
        // The personal bank resolves; the private bank is never a row.
        assertEquals(listOf(bank), modeFavouriteEntries(index, emptyList(), mode))
        assertNull(privateBank.toModeEntryOrNull())
        assertEquals(emptyList<ModeEntry>(), modeHiddenExtra(index, mode))
        // A mode can never hide the private entry either.
        val extra = listOf(modeEntry("bank"))
        assertEquals(listOf(privateBank), listOf(privateBank).withoutModeHidden(extra))
    }

    @Test
    fun `work mode entry matches work and clone, personal matches only personal`() {
        val work = LauncherMode(
            id = "w",
            name = "W",
            favourites = listOf(modeEntry("mail", ProfileKind.Work)),
        )
        // First exact match in index order wins; the personal mail is not it.
        assertEquals(listOf(workMail), modeFavouriteEntries(index, emptyList(), work))
        val personal = work.copy(favourites = listOf(modeEntry("mail")))
        assertEquals(listOf(mail), modeFavouriteEntries(index, emptyList(), personal))
        assertEquals(
            ModeEntry("mail", ".Main", ProfileKind.Work),
            cloneMail.toModeEntryOrNull(),
        )
    }

    @Test
    fun `renamed only activity keeps its mode row`() {
        val renamed = entry("chat", activity = ".NewMain")
        val mode = LauncherMode(id = "x", name = "X", favourites = listOf(modeEntry("chat")))
        assertEquals(listOf(renamed), modeFavouriteEntries(listOf(renamed), emptyList(), mode))
        // Two activities in the package: no guess, no row.
        val other = entry("chat", activity = ".Other")
        assertEquals(
            emptyList<AppEntry>(),
            modeFavouriteEntries(listOf(renamed, other), emptyList(), mode),
        )
    }

    @Test
    fun `hidden extra is additive and never unhides`() {
        val hiddenChat = chat.copy(hiddenLevel = HiddenLevel.SearchOnly)
        val entries = listOf(mail, hiddenChat, bank)
        val mode = LauncherMode(
            id = "x",
            name = "X",
            hidden = listOf(modeEntry("chat"), modeEntry("bank")),
        )
        // Chat is already user-hidden, so only bank is extra.
        assertEquals(listOf(modeEntry("bank")), modeHiddenExtra(entries, mode))
        assertEquals(
            listOf(mail),
            entries.withoutModeHidden(modeHiddenExtra(entries, mode))
                .filter { it.hiddenLevel == HiddenLevel.Shown },
        )
        assertEquals(emptyList<ModeEntry>(), modeHiddenExtra(entries, null))
    }

    @Test
    fun `splice keeps folder and shortcut rows in place`() {
        val user = listOf("app:mail", "folder", "app:chat", "shortcut", "app:bank")
        val spliced = spliceModeFavourites(user, listOf("app:bank", "app:mail")) {
            it.startsWith("app:")
        }
        assertEquals(listOf("app:bank", "folder", "app:mail", "shortcut"), spliced)
    }

    @Test
    fun `splice extras land after the last filled slot, or lead without slots`() {
        val user = listOf("folder", "app:mail", "shortcut")
        assertEquals(
            listOf("folder", "app:chat", "app:bank", "shortcut"),
            spliceModeFavourites(user, listOf("app:chat", "app:bank")) { it.startsWith("app:") },
        )
        assertEquals(
            listOf("app:chat", "folder", "shortcut"),
            spliceModeFavourites(listOf("folder", "shortcut"), listOf("app:chat")) {
                it.startsWith("app:")
            },
        )
        assertEquals(
            listOf("folder"),
            spliceModeFavourites(listOf("folder", "app:mail"), emptyList()) {
                it.startsWith("app:")
            },
        )
    }

    @Test
    fun `announcement baseline, foreground change and activation-only change`() {
        val tracker = ModeAnnouncementTracker()
        val none = ActiveMode(null, ModeActivation.None)
        val workManual = ActiveMode(LauncherMode("work", "Work"), ModeActivation.Manual)
        val workSchedule = ActiveMode(LauncherMode("work", "Work"), ModeActivation.Schedule)
        assertNull(tracker.onApplied(none, foreground = true))
        assertEquals(workManual, tracker.onApplied(workManual, foreground = true))
        assertNull(tracker.onApplied(workSchedule, foreground = true))
        assertEquals(none, tracker.onApplied(none, foreground = true))
    }

    @Test
    fun `announcement while hidden waits and only speaks if still news`() {
        val tracker = ModeAnnouncementTracker()
        val none = ActiveMode(null, ModeActivation.None)
        val work = ActiveMode(LauncherMode("work", "Work"), ModeActivation.Schedule)
        val evening = ActiveMode(LauncherMode("evening", "Evening"), ModeActivation.Schedule)
        assertNull(tracker.onApplied(none, foreground = true))
        assertNull(tracker.onApplied(work, foreground = false))
        assertNull(tracker.onApplied(evening, foreground = false))
        // Only the latest, once.
        assertEquals(evening, tracker.onForeground())
        assertNull(tracker.onForeground())
        // Away and back to the announced mode: nothing to say.
        assertNull(tracker.onApplied(work, foreground = false))
        assertNull(tracker.onApplied(evening, foreground = false))
        assertNull(tracker.onForeground())
    }

    @Test
    fun `switcher radio is the pin, dangling pin reads automatic`() {
        val modes = listOf(LauncherMode("work", "Work"))
        assertEquals("work", selectedSwitcherModeId(modes, "work"))
        assertNull(selectedSwitcherModeId(modes, "deleted"))
        assertNull(selectedSwitcherModeId(modes, null))
    }
}
