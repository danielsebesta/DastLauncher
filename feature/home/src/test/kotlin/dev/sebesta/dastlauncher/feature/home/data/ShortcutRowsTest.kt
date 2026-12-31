package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.LabelSections
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

class ShortcutRowsTest {
    @Test
    fun `a listed shortcut is a favourite row and a folder member`() {
        val pwa = homeShortcut("Example", listed = true)
        val folder = Folder(7, "Web", listOf(FolderMember.Shortcut(pwa.key)))
        val rows = listOf(FavouriteItem.Shortcut(pwa.key), FavouriteItem.Folder(7))

        val favourites = index().favouriteItems(rows, listOf(folder), mapOf(pwa.key to pwa))

        assertEquals(HomeFavourite.Shortcut(pwa), favourites[0])
        val folderRow = favourites[1] as HomeFavourite.Folder
        assertEquals(listOf(HomeFolderMember.Shortcut(pwa)), folderRow.members)
    }

    @Test
    fun `a folder holding only a shortcut does not hide`() {
        val pwa = homeShortcut("Example", listed = true)
        val folder = Folder(7, "Web", listOf(FolderMember.Shortcut(pwa.key)))

        val favourites = index().favouriteItems(
            listOf(FavouriteItem.Folder(7)),
            listOf(folder),
            mapOf(pwa.key to pwa),
        )

        assertEquals(1, favourites.size)
    }

    @Test
    fun `an owner-missing shortcut is a tombstone everywhere`() {
        val gone = resolved("Example", ResolvedShortcut.State.OwnerMissing)
        val shortcuts = index().homeShortcuts(mapOf(gone.key to gone), emptyList(), listOf(gone.key))
        val folder = Folder(7, "Web", listOf(FolderMember.Shortcut(gone.key)))

        assertTrue(shortcuts.isEmpty())
        assertEquals(
            emptyList<HomeFavourite>(),
            index().favouriteItems(
                listOf(FavouriteItem.Shortcut(gone.key), FavouriteItem.Folder(7)),
                listOf(folder),
                shortcuts,
            ),
        )
    }

    @Test
    fun `a disabled shortcut keeps its row and its custom name`() {
        val disabled = resolved("Example", ResolvedShortcut.State.Disabled("Try later"))
        val labels = listOf(CustomLabel(LibraryTarget.Shortcut(disabled.key), "Mine"))

        val shortcut = index().homeShortcuts(mapOf(disabled.key to disabled), labels, listOf(disabled.key))
            .getValue(disabled.key)

        assertEquals("Mine", shortcut.label)
        assertEquals("Example", shortcut.systemLabel)
        assertTrue(shortcut.isDimmed)
        assertTrue(shortcut.isListed)
    }

    @Test
    fun `a shortcut-only section merges into the list in collation order`() {
        val sections = index(
            AppSection("B", listOf(entry("Browser", "B"))),
            AppSection("D", listOf(entry("Docs", "D"))),
        ).homeListSections(
            listedShortcuts = listOf(homeShortcut("Chat", listed = true), homeShortcut("Banka", listed = true)),
            labelSections = FakeLabelSections,
        )

        assertEquals(listOf("B", "C", "D"), sections.map { it.label })
        assertEquals(listOf("Banka", "Browser"), sections[0].rows.map { it.label })
        assertTrue(sections[1].rows.single() is HomeListRow.Shortcut)
    }

    @Test
    fun `the hash section stays last even when only a shortcut files there`() {
        val sections = index(AppSection("Z", listOf(entry("Zprávy", "Z")))).homeListSections(
            listedShortcuts = listOf(homeShortcut("1Password web", listed = true)),
            labelSections = FakeLabelSections,
        )

        assertEquals(listOf("Z", "#"), sections.map { it.label })
    }

    @Test
    fun `usage order sinks an unscored shortcut below scored apps in its letter`() {
        val browser = entry("Browser", "B")
        val sections = index(AppSection("B", listOf(browser, entry("Banka", "B")))).homeListSections(
            listedShortcuts = listOf(homeShortcut("Blog", listed = true)),
            labelSections = FakeLabelSections,
            sortByUsage = true,
            scores = mapOf(
                dev.sebesta.dastlauncher.data.library.AppKey(
                    browser.id.packageName,
                    browser.id.activityName,
                    StoredProfileKind.Personal,
                ) to 5.0,
            ),
        )

        assertEquals(listOf("Browser", "Banka", "Blog"), sections.single().rows.map { it.label })
    }

    @Test
    fun `a shortcut with a custom icon keeps the custom icon key`() {
        val resolved = resolved("Example", ResolvedShortcut.State.Ready)
        val id = AppEntryId("dev.example.browser", "shortcut:example", 0)
        val shortcut = index().homeShortcuts(
            mapOf(resolved.key to resolved),
            emptyList(),
            listOf(resolved.key),
            iconChoices = mapOf(id to PerAppIconChoice.BundledSymbol("home")),
        ).getValue(resolved.key)

        assertEquals(id, shortcut.customIconEntryId)
    }

    @Test
    fun `an automatic shortcut icon stays the shortcut icon`() {
        val resolved = resolved("Example", ResolvedShortcut.State.Ready)
        val id = AppEntryId("dev.example.browser", "shortcut:example", 0)
        val shortcut = index().homeShortcuts(
            mapOf(resolved.key to resolved),
            emptyList(),
            listOf(resolved.key),
            iconChoices = mapOf(id to PerAppIconChoice.Automatic),
        ).getValue(resolved.key)

        assertNull(shortcut.customIconEntryId)
    }

    @Test
    fun `a quick action names and shows the app it comes from`() {
        val shortcut = shortcutOf(resolved("Cart", ResolvedShortcut.State.Ready))

        assertEquals("Browser", shortcut.originLabel)
        assertEquals(BROWSER.id, shortcut.originEntryId)
    }

    @Test
    fun `a web app says nothing about the browser that pinned it`() {
        val shortcut = shortcutOf(resolved("Mastodon", ResolvedShortcut.State.Ready).copy(isWebApp = true))

        assertNull(shortcut.originLabel)
        assertNull(shortcut.originEntryId)
    }

    @Test
    fun `a work quick action keeps the work badge and still names its app`() {
        val shortcut = shortcutOf(resolved("Cart", ResolvedShortcut.State.Ready).copy(profileKind = ProfileKind.Work))

        assertEquals("Browser", shortcut.originLabel)
        assertNull(shortcut.originEntryId)
    }

    private fun shortcutOf(resolved: ResolvedShortcut) =
        index(AppSection("B", listOf(BROWSER))).homeShortcuts(mapOf(resolved.key to resolved), emptyList(), emptyList())
            .values.single()
}

private val BROWSER = entry("Browser", "B")

private object FakeLabelSections : LabelSections {
    override fun sectionOf(label: String): String =
        label.firstOrNull()?.takeIf { it.isLetter() }?.uppercase() ?: AppSection.OTHER

    override fun compare(first: String, second: String): Int {
        val bySection = sectionOf(first) to sectionOf(second)
        return when {
            bySection.first != bySection.second -> compareSections(bySection.first, bySection.second)
            else -> first.lowercase().compareTo(second.lowercase())
        }
    }

    private fun compareSections(first: String, second: String): Int = when {
        first == AppSection.OTHER -> 1
        second == AppSection.OTHER -> -1
        else -> first.compareTo(second)
    }
}

private fun entry(label: String, section: String) = AppEntry(
    id = AppEntryId("dev.example.${label.lowercase()}", "Main", 0),
    label = label,
    profileKind = ProfileKind.Personal,
    section = section,
)

private fun index(vararg sections: AppSection) = AppIndex(
    status = AppIndexStatus.Ready,
    sections = sections.toList(),
    profiles = listOf(AppProfile(0, ProfileKind.Personal, isPaused = false)),
    canPauseProfiles = true,
    privateSpace = null,
)

private fun resolved(label: String, state: ResolvedShortcut.State) = ResolvedShortcut(
    key = ShortcutKey("dev.example.browser", label.lowercase(), StoredProfileKind.Personal),
    label = label,
    ownerLabel = "Browser",
    activityName = null,
    profileKind = ProfileKind.Personal,
    profileSerial = 0,
    state = state,
)

private fun homeShortcut(label: String, listed: Boolean) =
    index().homeShortcuts(
        mapOf(resolved(label, ResolvedShortcut.State.Ready).let { it.key to it }),
        emptyList(),
        if (listed) listOf(resolved(label, ResolvedShortcut.State.Ready).key) else emptyList(),
    ).values.single()
