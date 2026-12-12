package dev.sebesta.dastlauncher.data.usagebreaker

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Test

class UsageBreakerGateTest {
    private val flagged = AppEntryId("com.example.news", "com.example.news.Main", PERSONAL_SERIAL)

    private fun entry(id: AppEntryId = flagged, profile: ProfileKind = ProfileKind.Personal) = AppEntry(
        id = id,
        label = "News",
        profileKind = profile,
        section = "N",
    )

    @Test
    fun flaggedAppShowsThePause() {
        assertEquals(
            UsageBreakerDecision.ShowPause,
            UsageBreakerGate.decide(entry(), flaggedApps = setOf(flagged)),
        )
    }

    @Test
    fun unflaggedAppLaunchesNow() {
        assertEquals(
            UsageBreakerDecision.LaunchNow,
            UsageBreakerGate.decide(entry(), flaggedApps = emptySet()),
        )
    }

    @Test
    fun otherAppsFlaggedStillLaunchesNow() {
        val other = flagged.copy(packageName = "com.example.other")
        assertEquals(
            UsageBreakerDecision.LaunchNow,
            UsageBreakerGate.decide(entry(), flaggedApps = setOf(other)),
        )
    }

    @Test
    fun samePackageInAnotherProfileIsNotTheFlaggedEntry() {
        val work = entry(id = flagged.copy(profileSerial = WORK_SERIAL), profile = ProfileKind.Work)
        assertEquals(
            UsageBreakerDecision.LaunchNow,
            UsageBreakerGate.decide(work, flaggedApps = setOf(flagged)),
        )
    }

    @Test
    fun privateEntryNeverPausesEvenWhenItsIdIsInTheSet() {
        val private = entry(id = flagged.copy(profileSerial = PRIVATE_SERIAL), profile = ProfileKind.Private)
        assertEquals(
            UsageBreakerDecision.LaunchNow,
            UsageBreakerGate.decide(private, flaggedApps = setOf(private.id)),
        )
    }

    private companion object {
        const val PERSONAL_SERIAL = 0L
        const val WORK_SERIAL = 10L
        const val PRIVATE_SERIAL = 11L
    }
}
