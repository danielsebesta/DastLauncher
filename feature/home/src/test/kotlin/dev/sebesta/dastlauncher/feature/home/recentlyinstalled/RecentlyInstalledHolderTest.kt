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
    ) = PreviewData.entry(label, label.first().toString(), kind).copy(
        firstInstallTimeMillis = installedAt,
        isSelf = isSelf,
    )

    private fun visible(vararg entries: AppEntry) =
        holder.visibleApps(entries.toList(), favouriteIds = emptySet(), dismissedKeys = emptySet())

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
    fun aFavouriteOrTheOwnEntryOrAPrivateAppIsNotShown() {
        val favourite = app("Favourite", NOW - 1_000)
        val own = app("DastLauncher", NOW - 1_000, isSelf = true)
        val secret = app("Secret", NOW - 1_000, ProfileKind.Private)

        val shown = holder.visibleApps(
            entries = listOf(favourite, own, secret),
            favouriteIds = setOf(favourite.id),
            dismissedKeys = emptySet(),
        )

        assertTrue(shown.isEmpty())
    }

    @Test
    fun adismissalPersistsAcrossHoldersAndAReinstallShowsAgain() = runTest {
        val fresh = app("Fresh", NOW - TimeUnit.HOURS.toMillis(2))

        holder.dismiss(fresh)
        val nextHolder = RecentlyInstalledHolder(dismissals) { NOW }
        val dismissedKeys = dismissals.dismissed.first()
        val shown = nextHolder.visibleApps(listOf(fresh), emptySet(), dismissedKeys)

        assertTrue(shown.isEmpty())

        val reinstalled = fresh.copy(firstInstallTimeMillis = NOW - TimeUnit.HOURS.toMillis(1))
        assertEquals(
            listOf(reinstalled),
            nextHolder.visibleApps(listOf(reinstalled), emptySet(), dismissedKeys),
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
    }
}
