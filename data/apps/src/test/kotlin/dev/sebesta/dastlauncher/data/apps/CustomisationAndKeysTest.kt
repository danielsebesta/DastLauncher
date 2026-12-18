package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.HiddenLevel as StoredHiddenLevel
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/** Custom names and hidden levels, and the keys the library stores them under. Private entries never reach either. */
class CustomisationAndKeysTest {
    private fun appLabel(
        label: String,
        profile: StoredProfileKind = StoredProfileKind.Personal,
        packageName: String = "example.alpha",
        activityClass: String = "example.Main",
    ) = CustomLabel(LibraryTarget.App(AppKey(packageName, activityClass, profile)), label)

    @Test
    fun `a stored label and hidden level are found by package activity and profile`() {
        val customisation = customisationOf(
            labels = listOf(appLabel("Renamed")),
            hidden = listOf(
                HiddenApp(AppKey("example.alpha", "example.Main", StoredProfileKind.Personal), StoredHiddenLevel.Never),
            ),
        )

        assertEquals("Renamed", customisation.labelOf("example.alpha", "example.Main", ProfileKind.Personal))
        assertEquals(
            HiddenLevel.Never,
            customisation.hiddenLevelOf("example.alpha", "example.Main", ProfileKind.Personal),
        )
        assertNull(customisation.labelOf("example.alpha", "example.Other", ProfileKind.Personal))
        assertEquals(
            HiddenLevel.Shown,
            customisation.hiddenLevelOf("example.alpha", "example.Main", ProfileKind.Work),
        )
    }

    @Test
    fun `a clone profile shares the work profile customisation`() {
        val customisation = customisationOf(
            labels = listOf(appLabel("Work name", StoredProfileKind.Work)),
            hidden = listOf(
                HiddenApp(
                    AppKey("example.alpha", "example.Main", StoredProfileKind.Work),
                    StoredHiddenLevel.SearchOnly,
                ),
            ),
        )

        assertEquals("Work name", customisation.labelOf("example.alpha", "example.Main", ProfileKind.Clone))
        assertEquals(
            HiddenLevel.SearchOnly,
            customisation.hiddenLevelOf("example.alpha", "example.Main", ProfileKind.Clone),
        )
    }

    @Test
    fun `private customisation is dropped on the way in and refused on the way out`() {
        val customisation = customisationOf(
            labels = listOf(appLabel("Secret name", StoredProfileKind.Private)),
            hidden = listOf(
                HiddenApp(AppKey("example.alpha", "example.Main", StoredProfileKind.Private), StoredHiddenLevel.Never),
            ),
        )

        assertNull(customisation.labelOf("example.alpha", "example.Main", ProfileKind.Private))
        assertEquals(
            HiddenLevel.Shown,
            customisation.hiddenLevelOf("example.alpha", "example.Main", ProfileKind.Private),
        )
        // Even a directly built value holding a private key cannot rename or hide a private entry.
        val planted = AppCustomisation(
            labels = mapOf(EntryKey("example.alpha", "example.Main", StoredProfileKind.Private) to "Secret name"),
            hidden = mapOf(EntryKey("example.alpha", "example.Main", StoredProfileKind.Private) to HiddenLevel.Never),
        )
        assertNull(planted.labelOf("example.alpha", "example.Main", ProfileKind.Private))
        assertEquals(HiddenLevel.Shown, planted.hiddenLevelOf("example.alpha", "example.Main", ProfileKind.Private))
    }

    @Test
    fun `shortcut labels do not become app labels`() {
        val customisation = customisationOf(
            labels = listOf(
                CustomLabel(
                    LibraryTarget.Shortcut(ShortcutKey("example.alpha", "shortcut-1", StoredProfileKind.Personal)),
                    "Shortcut name",
                ),
            ),
            hidden = emptyList(),
        )

        assertNull(customisation.labelOf("example.alpha", "example.Main", ProfileKind.Personal))
    }

    @Test
    fun `the last of duplicate stored values wins`() {
        val customisation = customisationOf(
            labels = listOf(appLabel("First"), appLabel("Second")),
            hidden = listOf(
                HiddenApp(AppKey("example.alpha", "example.Main", StoredProfileKind.Personal), StoredHiddenLevel.Never),
                HiddenApp(AppKey("example.alpha", "example.Main", StoredProfileKind.Personal), StoredHiddenLevel.Shown),
            ),
        )

        assertEquals("Second", customisation.labelOf("example.alpha", "example.Main", ProfileKind.Personal))
        assertEquals(
            HiddenLevel.Shown,
            customisation.hiddenLevelOf("example.alpha", "example.Main", ProfileKind.Personal),
        )
    }

    @Test
    fun `customisation and its keys print counts and profile only`() {
        val customisation = customisationOf(labels = listOf(appLabel("My secret name")), hidden = emptyList())

        assertEquals("AppCustomisation(labelCount=1, hiddenCount=0)", customisation.toString())
        assertFalse(customisation.toString().contains("secret"))
        val key = EntryKey("example.secret", "example.Main", StoredProfileKind.Work)
        assertEquals("EntryKey(profile=Work)", key.toString())
    }

    @Test
    fun `launch history is never recorded for the private profile and clone counts as work`() {
        val id = AppEntryId("example.alpha", "example.Main", 10)

        assertNull(launchHistoryKey(id, ProfileKind.Private))
        assertEquals(
            AppKey("example.alpha", "example.Main", StoredProfileKind.Work),
            launchHistoryKey(id, ProfileKind.Clone),
        )
        assertEquals(
            AppKey("example.alpha", "example.Main", StoredProfileKind.Personal),
            launchHistoryKey(id, ProfileKind.Personal),
        )
        assertNull(ProfileKind.Private.toLibraryProfileKind())
    }

    @Test
    fun `library keys and levels round trip with clone stored as work`() {
        val entry = AppEntry(
            id = AppEntryId("example.alpha", "example.Main", 11),
            label = "Alpha",
            profileKind = ProfileKind.Clone,
            section = "A",
        )

        assertEquals(AppKey("example.alpha", "example.Main", StoredProfileKind.Work), entry.libraryKey())
        assertTrue(entry.hasLibraryKey(AppKey("example.alpha", "example.Main", StoredProfileKind.Work)))
        assertFalse(entry.hasLibraryKey(AppKey("example.alpha", "example.Other", StoredProfileKind.Work)))
        assertFalse(entry.hasLibraryKey(AppKey("example.alpha", "example.Main", StoredProfileKind.Personal)))
        for (level in HiddenLevel.entries) {
            assertEquals(level, level.storedLevel().modelLevel())
        }
        assertEquals(StoredProfileKind.Personal, ProfileKind.Personal.storedProfile())
        assertEquals(StoredProfileKind.Work, ProfileKind.Work.storedProfile())
        assertEquals(StoredProfileKind.Work, ProfileKind.Clone.storedProfile())
    }
}
