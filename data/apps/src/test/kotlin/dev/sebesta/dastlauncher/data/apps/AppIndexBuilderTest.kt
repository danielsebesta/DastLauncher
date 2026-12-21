package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.activity
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.personal
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.private
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.work
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppIndexBuilderTest {
    private val clone = PlatformProfile(serial = 12, kind = ProfileKind.Clone, isQuietModeEnabled = false)

    private fun build(
        profiles: List<PlatformProfile>,
        activities: Map<Long, List<PlatformActivity>>,
        isHomeApp: Boolean = true,
        marks: LaunchMarks = LaunchMarks(firstRunAt = 0),
        now: Long = 0,
        ownPackageName: String = OWN_PACKAGE,
        supportsPrivateSpace: Boolean = false,
        hideWhenLocked: Boolean = false,
    ) = AppIndexBuilder(
        LabelCollation(listOf(Locale.ENGLISH)),
        marks,
        now,
        ownPackageName,
        supportsPrivateSpace,
    ).build(profiles, activities, isHomeApp, hideWhenLocked = hideWhenLocked)

    @Test
    fun `the private entry is available on a supporting device with the home role, even with no space`() {
        val index = build(
            listOf(personal),
            mapOf(0L to listOf(activity("p", "Alpha"))),
            supportsPrivateSpace = true,
        )

        assertTrue(index.isPrivateSpaceEntryAvailable)
        assertNull(index.privateSpace)
    }

    @Test
    fun `the private entry is unavailable without support or without the home role`() {
        val activities = mapOf(0L to listOf(activity("p", "Alpha")))

        assertFalse(build(listOf(personal), activities).isPrivateSpaceEntryAvailable)
        assertFalse(
            build(listOf(personal), activities, isHomeApp = false, supportsPrivateSpace = true)
                .isPrivateSpaceEntryAvailable,
        )
    }

    @Test
    fun `personal, work and clone apps share one list, with the profile on each entry`() {
        val index = build(
            listOf(clone, work, personal),
            mapOf(
                0L to listOf(activity("p", "Alpha")),
                10L to listOf(activity("w", "Beta")),
                12L to listOf(activity("c", "Gamma")),
            ),
        )

        assertEquals(listOf("Alpha", "Beta", "Gamma"), index.entries.map { it.label })
        assertEquals(
            listOf(ProfileKind.Personal, ProfileKind.Work, ProfileKind.Clone),
            index.entries.map { it.profileKind },
        )
        assertEquals(listOf(ProfileKind.Personal, ProfileKind.Work, ProfileKind.Clone), index.profiles.map { it.kind })
        assertEquals(AppIndexStatus.Ready, index.status)
    }

    @Test
    fun `identical labels list personal before work and are stable`() {
        val shared = listOf(activity("com.b", "Mail"), activity("com.a", "Mail"))
        val index = build(listOf(work, personal), mapOf(0L to shared, 10L to shared))

        assertEquals(
            listOf(0L to "com.a", 0L to "com.b", 10L to "com.a", 10L to "com.b"),
            index.entries.map { it.id.profileSerial to it.id.packageName },
        )
    }

    @Test
    fun `an app with two launcher activities gives two entries`() {
        val index = build(
            listOf(personal),
            mapOf(0L to listOf(activity("a", "Camera"), PlatformActivity("a", "a.Video", "Video", 0))),
        )

        assertEquals(listOf("Camera", "Video"), index.entries.map { it.label })
        assertEquals(2, index.entriesOf("a", 0).size)
        assertEquals("Video", index.find(AppEntryId("a", "a.Video", 0))?.label)
        assertNull(index.find(AppEntryId("a", "a.Renamed", 0)))
    }

    @Test
    fun `only a preinstalled app without an update cannot be uninstalled`() {
        val index = build(
            listOf(personal),
            mapOf(
                0L to listOf(
                    activity("d", "Downloaded"),
                    activity("p", "Preinstalled").copy(isSystemApp = true),
                    activity("u", "Updated").copy(isSystemApp = true, isUpdatedSystemApp = true),
                ),
            ),
        )
        val byLabel = index.entries.associateBy { it.label }

        assertTrue(byLabel.getValue("Downloaded").canBeUninstalled)
        assertFalse(byLabel.getValue("Preinstalled").canBeUninstalled)
        assertTrue(byLabel.getValue("Updated").canBeUninstalled)
    }

    @Test
    fun `labels are cleaned and fall back to a name read from the package`() {
        val index = build(
            listOf(personal),
            mapOf(0L to listOf(activity("a", "\u200EBank\u200F "), activity("b", " \u200B\n"))),
        )

        assertEquals(listOf("B", "Bank"), index.entries.map { it.label })
    }

    @Test
    fun `states of the platform reach the entry`() {
        val index = build(
            listOf(personal, work.copy(isQuietModeEnabled = true)),
            mapOf(
                0L to listOf(
                    activity("s", "Suspended").copy(isSuspended = true),
                    activity("a", "Archived").copy(isArchived = true),
                    activity("l", "Loading").copy(loadingProgress = 0.4f),
                    activity("y", "System").copy(isSystemApp = true),
                ),
                10L to listOf(activity("w", "Work")),
            ),
        )
        val byLabel = index.entries.associateBy { it.label }

        assertTrue(byLabel.getValue("Suspended").isSuspended)
        assertTrue(byLabel.getValue("Archived").isArchived)
        assertEquals(40, byLabel.getValue("Loading").loadingPercent)
        assertTrue(byLabel.getValue("System").isSystemApp)
        assertTrue(byLabel.getValue("Work").isProfilePaused)
        assertFalse(byLabel.getValue("System").isProfilePaused)
        assertNull(byLabel.getValue("System").loadingPercent)
    }

    @Test
    fun `a device that cannot host a private space shows nothing of one`() {
        val index = build(
            listOf(personal, private),
            mapOf(0L to listOf(activity("p", "Alpha")), 11L to listOf(activity("s", "Secret"))),
            supportsPrivateSpace = false,
        )

        assertNull(index.privateSpace)
        assertFalse(index.isPrivateSpaceEntryAvailable)
        assertEquals(listOf("Alpha"), index.entries.map { it.label })
        assertFalse(index.toString().contains("Secret"))
    }

    @Test
    fun `android 15 uses the launcher hide setting when the system reports none`() {
        val shown = build(
            listOf(personal, private.copy(isQuietModeEnabled = true)),
            mapOf(0L to listOf(activity("p", "Alpha")), 11L to listOf(activity("s", "Secret"))),
            supportsPrivateSpace = true,
        )
        assertEquals(false, shown.privateSpace?.isHiddenWhenLocked)
        assertTrue(shown.privateSpace?.entries?.isEmpty() == true)

        val hidden = build(
            listOf(personal, private.copy(isQuietModeEnabled = true)),
            mapOf(0L to listOf(activity("p", "Alpha")), 11L to listOf(activity("s", "Secret"))),
            supportsPrivateSpace = true,
            hideWhenLocked = true,
        )
        assertEquals(true, hidden.privateSpace?.isHiddenWhenLocked)
        assertFalse(hidden.toString().contains("Secret"))
    }

    @Test
    fun `the system hide flag wins over the launcher setting`() {
        val index = build(
            listOf(personal, private.copy(isQuietModeEnabled = true, isHiddenWhenLocked = false)),
            mapOf(0L to listOf(activity("p", "Alpha"))),
            supportsPrivateSpace = true,
            hideWhenLocked = true,
        )

        assertEquals(false, index.privateSpace?.isHiddenWhenLocked)
    }

    @Test
    fun `private apps have their own sorted section and never reach the shared list`() {
        val activities = mapOf(
            0L to listOf(activity("p", "Alpha")),
            11L to listOf(activity("s2", "Zebra"), activity("s1", "Bank")),
        )

        val index = build(listOf(personal, private), activities, supportsPrivateSpace = true)

        assertEquals(listOf("Alpha"), index.entries.map { it.label })
        val space = index.privateSpace!!
        assertFalse(space.isLocked)
        assertEquals(listOf("Bank", "Zebra"), space.entries.map { it.label })
        assertTrue(space.entries.none { it.isNew })
        assertTrue(index.canPauseProfiles)
    }

    @Test
    fun `a locked private space lists nothing`() {
        val index = build(
            listOf(personal, private.copy(isQuietModeEnabled = true, isHiddenWhenLocked = true)),
            mapOf(0L to listOf(activity("p", "Alpha")), 11L to listOf(activity("s", "Secret"))),
            supportsPrivateSpace = true,
        )

        val space = index.privateSpace!!
        assertTrue(space.isLocked)
        assertEquals(true, space.isHiddenWhenLocked)
        assertTrue(space.entries.isEmpty())
        assertFalse(index.toString().contains("Secret"))
    }

    @Test
    fun `without the home role there is no private space and no pausing`() {
        val index = build(
            listOf(personal, private),
            mapOf(0L to listOf(activity("p", "Alpha")), 11L to listOf(activity("s", "Secret"))),
            isHomeApp = false,
        )

        assertNull(index.privateSpace)
        assertFalse(index.canPauseProfiles)
        assertFalse(index.toString().contains("Secret"))
    }

    @Test
    fun `the own entry is flagged as self and is never new`() {
        val marks = LaunchMarks(firstRunAt = 10)
        val index = build(
            listOf(personal),
            mapOf(
                0L to listOf(
                    activity(OWN_PACKAGE, "DastLauncher", firstInstallTime = 20),
                    activity("a", "Alpha", firstInstallTime = 20),
                ),
            ),
            marks = marks,
            now = 30,
        )

        val byLabel = index.entries.associateBy { it.label }
        assertTrue(byLabel.getValue("DastLauncher").isSelf)
        assertFalse(byLabel.getValue("DastLauncher").isNew)
        assertFalse(byLabel.getValue("Alpha").isSelf)
        assertTrue(byLabel.getValue("Alpha").isNew)
    }

    @Test
    fun `the new tag is set on shared entries only`() {
        val marks = LaunchMarks(firstRunAt = 10)
        val fresh = activity("a", "Fresh", firstInstallTime = 20)
        val index = build(
            listOf(personal, private),
            mapOf(0L to listOf(fresh), 11L to listOf(activity("s", "Secret", firstInstallTime = 20))),
            marks = marks,
            now = 30,
            supportsPrivateSpace = true,
        )

        assertTrue(index.entries.single().isNew)
        assertFalse(index.privateSpace!!.entries.single().isNew)
    }

    private companion object {
        const val OWN_PACKAGE = "dev.sebesta.dastlauncher"
    }
}
