package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class IndexStateProfilesTest {
    private fun activity(
        packageName: String,
        firstInstallTime: Long = 0,
        loadingProgress: Float = 1f,
    ) = PlatformActivity(
        packageName = packageName,
        activityName = "$packageName.Main",
        label = packageName,
        firstInstallTime = firstInstallTime,
        loadingProgress = loadingProgress,
    )

    private val personal = PlatformProfile(serial = 0, kind = ProfileKind.Personal, isQuietModeEnabled = false)
    private val work = PlatformProfile(serial = 10, kind = ProfileKind.Work, isQuietModeEnabled = false)
    private val private = PlatformProfile(serial = 20, kind = ProfileKind.Private, isQuietModeEnabled = false)

    private fun state() = IndexState(
        profiles = listOf(personal, work, private),
        activities = mapOf(
            0L to listOf(activity("example.alpha")),
            10L to listOf(activity("example.beta")),
            20L to listOf(activity("example.secret")),
        ),
    )

    @Test
    fun `lookups by serial and identity`() {
        val state = state()

        assertEquals(work, state.profile(10))
        assertNull(state.profile(99))
        assertEquals(listOf("example.beta"), state.activitiesOf(10).map { it.packageName })
        assertEquals(emptyList<PlatformActivity>(), state.activitiesOf(99))
        assertEquals(
            "example.alpha",
            state.activity(AppEntryId("example.alpha", "example.alpha.Main", 0))?.packageName,
        )
        assertNull(state.activity(AppEntryId("example.alpha", "example.alpha.Main", 10)))
    }

    @Test
    fun `without the private profile nothing of it stays in memory`() {
        val stripped = state().withoutPrivateProfile()

        assertEquals(listOf(personal, work), stripped.profiles)
        assertEquals(setOf(0L, 10L), stripped.activities.keys)
        assertEquals(emptyList<PlatformActivity>(), stripped.activitiesOf(20))
    }

    @Test
    fun `locking a profile drops its activities at once and keeps the profile`() {
        val locked = state().withLockedProfile(20)

        assertEquals(true, locked.profile(20)?.isQuietModeEnabled)
        assertEquals(emptyList<PlatformActivity>(), locked.activitiesOf(20))
        assertEquals(listOf("example.alpha"), locked.activitiesOf(0).map { it.packageName })
        assertEquals(state().profiles, state().withLockedProfile(99).profiles)
    }

    @Test
    fun `loading progress touches only the named package in the named profile`() {
        val state = IndexState(
            profiles = listOf(personal, work),
            activities = mapOf(
                0L to listOf(activity("example.alpha"), activity("example.beta")),
                10L to listOf(activity("example.alpha")),
            ),
        )

        val updated = state.withLoadingProgress(0, "example.alpha", 0.5f)

        assertEquals(0.5f, updated.activitiesOf(0)[0].loadingProgress)
        assertEquals(1f, updated.activitiesOf(0)[1].loadingProgress)
        assertEquals(1f, updated.activitiesOf(10)[0].loadingProgress)
        assertEquals(1f, state.activitiesOf(0)[0].loadingProgress)
    }

    @Test
    fun `with activities replaces one profile and leaves the rest`() {
        val updated = state().withActivities(10, listOf(activity("example.gamma")))

        assertEquals(listOf("example.gamma"), updated.activitiesOf(10).map { it.packageName })
        assertEquals(listOf("example.alpha"), updated.activitiesOf(0).map { it.packageName })
    }

    @Test
    fun `the state prints profile kinds and counts only`() {
        val printed = state().toString()

        assertFalse(printed.contains("example.secret"))
        assertFalse(printed.contains("example.alpha"))
        assertEquals(true, printed.contains("Private"))
    }
}
