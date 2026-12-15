package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.apps.PrivateSpaceSearchEntry
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.feature.search.data.PrivateSpaceSearchOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppLauncher
import dev.sebesta.dastlauncher.feature.search.fakes.FakeChipRunner
import dev.sebesta.dastlauncher.feature.search.fakes.FakeContactOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeLauncherSettingsOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakePrivateSpaceSettingsOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeResultCopier
import dev.sebesta.dastlauncher.feature.search.fakes.FakeShortcutLauncher
import dev.sebesta.dastlauncher.feature.search.fakes.FakeStoreSearch
import dev.sebesta.dastlauncher.feature.search.fakes.FakeSystemSettingsOpener
import dev.sebesta.dastlauncher.feature.search.fakes.indexOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The synthetic Private Space row (app index rule 55) opens the way in, never an app (see PR #170 patch). */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchOpenerPrivateSpaceTest {
    private val index = FakeAppIndexRepository()
    private val launcher = FakeAppLauncher()
    private val privateSpaceOpener = FakePrivateSpaceSettingsOpener()

    private fun opener(scope: CoroutineScope) = SearchOpener(
        index,
        launcher,
        FakeContactOpener(),
        FakeShortcutLauncher(),
        FakeResultCopier(),
        FakeChipRunner(),
        FakeStoreSearch(),
        FakeLauncherSettingsOpener(),
        PrivateSpaceSearchOpener(index, privateSpaceOpener, scope),
        FakeSystemSettingsOpener(),
    )

    private fun synthetic(id: String) = EntryResult(
        PrivateSpaceSearchEntry.entry(id, "Private space", "Soukromý prostor"),
        FieldMatch(MatchTier.Prefix, FieldRole.Shown, 0, 0, 0, emptyList()),
        usageLevel = 0,
    )

    @Test
    fun theUnlockRowUnpausesTheLockedSpaceAndOpens() = runTest {
        index.index.value = indexOf().copy(
            privateSpace = PrivateSpace(serial = 42, isLocked = true, isHiddenWhenLocked = null, entries = emptyList()),
        )
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler))

        val outcome = opener(scope).open(synthetic(PrivateSpaceSearchEntry.ID_UNLOCK), "")

        assertTrue(outcome is SearchOutcome.Opened)
        assertEquals(listOf(42L to false), index.profilePauses)
        assertTrue(launcher.started.isEmpty())
        assertEquals(0, privateSpaceOpener.opened)
    }

    @Test
    fun theUnlockRowWithoutASpaceOpensNothing() = runTest {
        index.index.value = indexOf()
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler))

        val outcome = opener(scope).open(synthetic(PrivateSpaceSearchEntry.ID_UNLOCK), "")

        assertTrue(outcome is SearchOutcome.Kept)
        assertTrue(index.profilePauses.isEmpty())
    }

    @Test
    fun theSetupRowOpensTheSystemSettings() = runTest {
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler))

        val outcome = opener(scope).open(synthetic(PrivateSpaceSearchEntry.ID_SETUP), "")

        assertTrue(outcome is SearchOutcome.Opened)
        assertEquals(1, privateSpaceOpener.opened)
        assertTrue(launcher.started.isEmpty())
    }

    @Test
    fun theSetupRowReportsWhenSettingsCannotOpen() = runTest {
        privateSpaceOpener.succeeds = false
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler))

        val outcome = opener(scope).open(synthetic(PrivateSpaceSearchEntry.ID_SETUP), "")

        assertTrue(outcome is SearchOutcome.Kept)
        assertEquals(1, privateSpaceOpener.opened)
    }
}
