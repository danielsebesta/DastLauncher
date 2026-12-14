package dev.sebesta.dastlauncher.feature.home.recentlyinstalled

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.RecentlyInstalledDismissalSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class RecentlyInstalledHolderTest {
    private val dismissals = FakeDismissals()
    private val holder = RecentlyInstalledHolder(dismissals) { NOW }

    private fun app(
        label: String,
        installedAt: Long,
        kind: ProfileKind = ProfileKind.Personal,
        isSelf: Boolean = false,
        isSystemApp: Boolean = false,
        isUpdatedSystemApp: Boolean = false,
    ) = PreviewData.entry(label, label.first().toString(), kind).copy(
        firstInstallTimeMillis = installedAt,
        isSelf = isSelf,
        isSystemApp = isSystemApp,
        isUpdatedSystemApp = isUpdatedSystemApp,
    )

    private fun visible(vararg entries: AppEntry, firstRunAt: Long = FIRST_RUN) =
        holder.visibleApps(
            entries.toList(),
            favouriteIds = emptySet(),
            dismissedKeys = emptySet(),
            firstRunAtMillis = firstRunAt,
        )

    @Test
    fun anAppInstalledInsideTheWindowIsShownAndOneOutsideItIsNot() {
        val inside = app("Fresh", NOW - TimeUnit.HOURS.toMillis(71))
        val outside = app("Stale", NOW - RECENTLY_INSTALLED_WINDOW_MILLIS)

        assertEquals(listOf(inside), visible(inside, outside))
    }

    @Test
    fun anAppWithNoInstallTimeOrAFutureInstallTimeIsNotShown() {
        assertTrue(visible(app("Unknown", 0), app("Future", NOW + 1)).isEmpty())
    }

    @Test
    fun severalInstallsComeNewestFirstAndOnlyTheNewestFewAreShown() {
        val oldest = app("Oldest", NOW - TimeUnit.HOURS.toMillis(50))
        val newest = app("Newest", NOW - TimeUnit.HOURS.toMillis(1))
        val middle = app("Middle", NOW - TimeUnit.HOURS.toMillis(20))
        val fourth = app("Fourth", NOW - TimeUnit.HOURS.toMillis(60))

        assertEquals(listOf(newest, middle, oldest), visible(oldest, newest, middle, fourth))
    }

    @Test
    fun maxShownWidensTheListForTheDastLauncherSectionWhileTheCardKeepsThree() {
        val apps = (1..6).map { app("App$it", NOW - it * 1_000L) }

        val forSection = holder.visibleApps(
            entries = apps,
            favouriteIds = emptySet(),
            dismissedKeys = emptySet(),
            firstRunAtMillis = FIRST_RUN,
            maxShown = 5,
        )
        assertEquals(apps.sortedByDescending { it.firstInstallTimeMillis }.take(5), forSection)
        assertEquals(RECENTLY_INSTALLED_MAX_SHOWN, visible(*apps.toTypedArray()).size)
    }

    @Test
    fun aFavouriteOrTheOwnEntryOrAPrivateAppIsNotShown() {
        val favourite = app("Favourite", NOW - 1_000)
        val own = app("DastLauncher", NOW - 1_000, isSelf = true)
        val secret = app("Secret", NOW - 1_000, ProfileKind.Private)

        val shown = holder.visibleApps(
            entries = listOf(favourite, own, secret),
            favouriteIds = setOf(favourite.id),
            dismissedKeys = emptySet(),
            firstRunAtMillis = FIRST_RUN,
        )

        assertTrue(shown.isEmpty())
    }

    @Test
    fun aSystemAppUpdatedSinceTheImageIsNotShownEvenThoughItCanBeUninstalled() {
        val updated = app("Chrome", NOW - 1_000, isSystemApp = true, isUpdatedSystemApp = true)

        assertTrue(updated.canBeUninstalled)
        assertTrue(visible(updated).isEmpty())
    }

    @Test
    fun aSystemAppOrAnAppInstalledAtOrBeforeFirstRunIsNotShown() {
        val system = app("Settings", NOW - 1_000, isSystemApp = true)
        val beforeFirstRun = app("Photos", FIRST_RUN - 1)
        val atFirstRun = app("YouTube", FIRST_RUN)
        // Still inside the 72-hour window, but after the launcher's first run.
        val afterFirstRun = app("Fresh", NOW - TimeUnit.HOURS.toMillis(1))

        assertEquals(listOf(afterFirstRun), visible(system, beforeFirstRun, atFirstRun, afterFirstRun))
    }

    @Test
    fun adismissalPersistsAcrossHoldersAndAReinstallShowsAgain() = runTest {
        val fresh = app("Fresh", NOW - TimeUnit.HOURS.toMillis(2))

        holder.dismiss(fresh)
        val nextHolder = RecentlyInstalledHolder(dismissals) { NOW }
        val dismissedKeys = dismissals.dismissed.first()
        val shown = nextHolder.visibleApps(listOf(fresh), emptySet(), dismissedKeys, firstRunAtMillis = FIRST_RUN)

        assertTrue(shown.isEmpty())

        val reinstalled = fresh.copy(firstInstallTimeMillis = NOW - TimeUnit.HOURS.toMillis(1))
        assertEquals(
            listOf(reinstalled),
            nextHolder.visibleApps(listOf(reinstalled), emptySet(), dismissedKeys, firstRunAtMillis = FIRST_RUN),
        )
    }

    private class FakeDismissals : RecentlyInstalledDismissalSource {
        private val stored = MutableStateFlow<Set<RecentlyInstalledKey>>(emptySet())

        override val dismissed: StateFlow<Set<RecentlyInstalledKey>> = stored

        override suspend fun dismiss(key: RecentlyInstalledKey) {
            stored.value += key
        }
    }

    private companion object {
        const val NOW = 1_700_000_000_000L
        const val FIRST_RUN = NOW - 2_592_000_000L // 30 days
    }
}
