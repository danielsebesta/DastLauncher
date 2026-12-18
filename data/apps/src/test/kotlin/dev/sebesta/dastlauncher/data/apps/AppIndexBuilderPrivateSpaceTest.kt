package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/**
 * Building the sectioned index, above all that nothing of the Private Space shows without Android 15+ and the home
 * role. Robolectric, because building sorts through Android ICU collation.
 */
@RunWith(RobolectricTestRunner::class)
class AppIndexBuilderPrivateSpaceTest {
    private val now = 10_000_000L
    private val collation = LabelCollation(listOf(Locale.forLanguageTag("cs")))

    private fun builder(supportsPrivateSpace: Boolean = true, marks: LaunchMarks = LaunchMarks(firstRunAt = 0)) =
        AppIndexBuilder(
            collation = collation,
            marks = marks,
            now = now,
            ownPackageName = "example.launcher",
            supportsPrivateSpace = supportsPrivateSpace,
        )

    private fun activity(
        label: String,
        packageName: String = "example.${label.lowercase()}",
        firstInstallTime: Long = 0,
        loadingProgress: Float = 1f,
    ) = PlatformActivity(
        packageName = packageName,
        activityName = "$packageName.Main",
        label = label,
        firstInstallTime = firstInstallTime,
        loadingProgress = loadingProgress,
    )

    private val personal = PlatformProfile(serial = 0, kind = ProfileKind.Personal, isQuietModeEnabled = false)
    private val work = PlatformProfile(serial = 10, kind = ProfileKind.Work, isQuietModeEnabled = true)
    private val clone = PlatformProfile(serial = 11, kind = ProfileKind.Clone, isQuietModeEnabled = false)
    private val privateUnlocked =
        PlatformProfile(serial = 20, kind = ProfileKind.Private, isQuietModeEnabled = false)
    private val privateLocked = privateUnlocked.copy(isQuietModeEnabled = true)

    private fun activities() = mapOf(
        0L to listOf(activity("Alpha")),
        10L to listOf(activity("Beta")),
        11L to listOf(activity("Gamma")),
        20L to listOf(activity("Secret", firstInstallTime = now - 1000)),
    )

    @Test
    fun `without the home role the private space is nowhere in the index`() {
        val index = builder().build(
            profiles = listOf(personal, privateUnlocked),
            activities = activities(),
            isHomeApp = false,
        )

        assertNull(index.privateSpace)
        assertFalse(index.isPrivateSpaceEntryAvailable)
        assertFalse(index.canPauseProfiles)
        assertEquals(listOf(ProfileKind.Personal), index.profiles.map { it.kind })
        assertEquals(listOf("Alpha"), index.entries.map { it.label })
    }

    @Test
    fun `without private space support the private space is nowhere even for the home app`() {
        val index = builder(supportsPrivateSpace = false).build(
            profiles = listOf(personal, privateUnlocked),
            activities = activities(),
            isHomeApp = true,
        )

        assertNull(index.privateSpace)
        assertFalse(index.isPrivateSpaceEntryAvailable)
        assertTrue(index.canPauseProfiles)
        assertEquals(listOf("Alpha"), index.entries.map { it.label })
    }

    @Test
    fun `the private entry is available before any space exists`() {
        val index = builder().build(listOf(personal), activities(), isHomeApp = true)

        assertNull(index.privateSpace)
        assertTrue(index.isPrivateSpaceEntryAvailable)
    }

    @Test
    fun `an unlocked private space lists its entries outside the shared sections`() {
        val index = builder().build(
            profiles = listOf(personal, privateUnlocked),
            activities = activities(),
            isHomeApp = true,
        )

        val space = index.privateSpace
        assertEquals(20L, space?.serial)
        assertEquals(false, space?.isLocked)
        assertEquals(listOf("Secret"), space?.entries?.map { it.label })
        assertEquals(listOf("Alpha"), index.entries.map { it.label })
        assertEquals(listOf(ProfileKind.Personal), index.profiles.map { it.kind })
    }

    @Test
    fun `a locked private space lists nothing`() {
        val index = builder().build(
            profiles = listOf(personal, privateLocked),
            activities = activities(),
            isHomeApp = true,
        )

        assertEquals(true, index.privateSpace?.isLocked)
        assertEquals(emptyList<Any>(), index.privateSpace?.entries)
    }

    @Test
    fun `the system hide when locked flag wins over the stored preference`() {
        val systemHidden = privateLocked.copy(isHiddenWhenLocked = true)
        val systemShown = privateLocked.copy(isHiddenWhenLocked = false)

        fun hiddenOf(profile: PlatformProfile, preference: Boolean) = builder().build(
            profiles = listOf(personal, profile),
            activities = activities(),
            isHomeApp = true,
            hideWhenLocked = preference,
        ).privateSpace?.isHiddenWhenLocked

        assertEquals(true, hiddenOf(systemHidden, preference = false))
        assertEquals(false, hiddenOf(systemShown, preference = true))
        assertEquals(true, hiddenOf(privateLocked, preference = true))
        assertEquals(false, hiddenOf(privateLocked, preference = false))
    }

    @Test
    fun `a private entry is never renamed hidden new or paused and keeps no install time`() {
        val customisation = AppCustomisation(
            labels = mapOf(EntryKey("example.secret", "example.secret.Main", StoredProfileKind.Private) to "Renamed"),
            hidden = mapOf(
                EntryKey("example.secret", "example.secret.Main", StoredProfileKind.Private) to HiddenLevel.Never,
            ),
        )

        val index = builder(marks = LaunchMarks(firstRunAt = now - 2000)).build(
            profiles = listOf(personal, privateUnlocked),
            activities = activities(),
            isHomeApp = true,
            customisation = customisation,
        )

        val entry = index.privateSpace?.entries?.single()
        assertEquals("Secret", entry?.label)
        assertEquals(HiddenLevel.Shown, entry?.hiddenLevel)
        assertEquals(false, entry?.isNew)
        assertEquals(false, entry?.isProfilePaused)
        assertEquals(0L, entry?.firstInstallTimeMillis)
    }

    @Test
    fun `shared profiles order personal work clone and a paused profile marks its entries`() {
        val index = builder().build(
            profiles = listOf(clone, work, personal),
            activities = activities(),
            isHomeApp = true,
        )

        assertEquals(
            listOf(ProfileKind.Personal, ProfileKind.Work, ProfileKind.Clone),
            index.profiles.map { it.kind },
        )
        assertEquals(listOf(false, true, false), index.profiles.map { it.isPaused })
        assertEquals(true, index.entries.first { it.label == "Beta" }.isProfilePaused)
        assertEquals(false, index.entries.first { it.label == "Alpha" }.isProfilePaused)
    }

    @Test
    fun `czech entries file under basic letters in czech order with the other section last`() {
        val index = builder().build(
            profiles = listOf(personal),
            activities = mapOf(
                0L to listOf(
                    activity("1Password", packageName = "example.one"),
                    activity("Chata"),
                    activity("Četa"),
                    activity("Cesta"),
                    activity("Hora"),
                ),
            ),
            isHomeApp = true,
        )

        assertEquals(listOf("C", "H", "#"), index.sections.map { it.label })
        assertEquals(
            listOf("Cesta", "Četa", "Chata", "Hora", "1Password"),
            index.entries.map { it.label },
        )
    }

    @Test
    fun `identical labels order personal before work`() {
        val index = builder().build(
            profiles = listOf(work.copy(isQuietModeEnabled = false), personal),
            activities = mapOf(
                0L to listOf(activity("Alpha", packageName = "example.zeta")),
                10L to listOf(activity("Alpha", packageName = "example.alpha")),
            ),
            isHomeApp = true,
        )

        assertEquals(listOf(0L, 10L), index.entries.map { it.id.profileSerial })
        assertEquals(1, index.sections.size)
    }

    @Test
    fun `a renamed entry sorts and files by its custom label and keeps the system label`() {
        val customisation = AppCustomisation(
            labels = mapOf(EntryKey("example.alpha", "example.alpha.Main", StoredProfileKind.Personal) to "Zebra"),
            hidden = mapOf(
                EntryKey("example.alpha", "example.alpha.Main", StoredProfileKind.Personal) to HiddenLevel.SearchOnly,
            ),
        )

        val index = builder().build(
            profiles = listOf(personal),
            activities = mapOf(0L to listOf(activity("Alpha"), activity("Beta"))),
            isHomeApp = true,
            customisation = customisation,
        )

        assertEquals(listOf("Beta", "Zebra"), index.entries.map { it.label })
        val renamed = index.entries.last()
        assertEquals("Z", renamed.section)
        assertEquals("Alpha", renamed.systemLabel)
        assertEquals(HiddenLevel.SearchOnly, renamed.hiddenLevel)
    }

    @Test
    fun `loading progress becomes a percent only while loading`() {
        val index = builder().build(
            profiles = listOf(personal),
            activities = mapOf(
                0L to listOf(
                    activity("Alpha", loadingProgress = 0.5f),
                    activity("Beta", loadingProgress = 1f),
                    activity("Gamma", loadingProgress = 0f),
                ),
            ),
            isHomeApp = true,
        )

        assertEquals(50, index.entries.first { it.label == "Alpha" }.loadingPercent)
        assertNull(index.entries.first { it.label == "Beta" }.loadingPercent)
        assertEquals(0, index.entries.first { it.label == "Gamma" }.loadingPercent)
    }

    @Test
    fun `the launcher itself is marked self and never new while a fresh install is`() {
        val marks = LaunchMarks(
            firstRunAt = now - 2000,
            launchedInstallTimes = mapOf(AppEntryId("example.beta", "example.beta.Main", 0) to now - 1000),
        )
        val index = builder(marks = marks).build(
            profiles = listOf(personal),
            activities = mapOf(
                0L to listOf(
                    activity("Launcher", packageName = "example.launcher", firstInstallTime = now - 1000),
                    activity("Alpha", firstInstallTime = now - 1000),
                    activity("Beta", firstInstallTime = now - 1000),
                ),
            ),
            isHomeApp = true,
        )

        val self = index.entries.first { it.label == "Launcher" }
        assertTrue(self.isSelf)
        assertFalse(self.isNew)
        assertTrue(index.entries.first { it.label == "Alpha" }.isNew)
        assertFalse(index.entries.first { it.label == "Beta" }.isNew)
        assertFalse(index.entries.first { it.label == "Alpha" }.isSelf)
    }

    @Test
    fun `a snapshot taken from the index never contains the private space`() {
        val index = builder().build(
            profiles = listOf(personal, work, privateUnlocked),
            activities = activities(),
            isHomeApp = true,
        )

        val snapshot = AppCatalogSnapshot.fromIndex(index, collation, ownPackageName = "example.launcher")

        assertEquals(listOf("Alpha", "Beta"), snapshot.entries.map { it.label }.sorted())
        assertEquals(
            listOf(SnapshotProfileKind.Personal, SnapshotProfileKind.Work),
            snapshot.profiles.map { it.kind },
        )
        assertEquals(listOf("cs"), snapshot.localeTags)
        assertFalse(snapshot.entries.any { it.packageName == "example.secret" })
    }
}
