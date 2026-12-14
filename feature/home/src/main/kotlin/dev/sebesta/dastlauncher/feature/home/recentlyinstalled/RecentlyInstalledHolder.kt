package dev.sebesta.dastlauncher.feature.home.recentlyinstalled

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.data.RecentlyInstalledDismissalSource
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** How long after installing an app the recently installed card stays: the "New" tag window (app index rule 38). */
internal val RECENTLY_INSTALLED_WINDOW_MILLIS: Long = TimeUnit.HOURS.toMillis(72)

/** The most apps the card lists, newest first. */
internal const val RECENTLY_INSTALLED_MAX_SHOWN = 3

/**
 * Decides which apps the recently installed card on home lists, and remembers the dismissals.
 *
 * An app is listed when it was first installed after DastLauncher's first run, inside
 * [RECENTLY_INSTALLED_WINDOW_MILLIS], it is not a preinstalled system app, it is not already a favourite, it is not
 * DastLauncher's own entry, and the user has not dismissed this install of it. Private entries never qualify: nothing
 * about them reaches a stored key or this list (app index rule 56).
 */
@Singleton
internal class RecentlyInstalledHolder internal constructor(
    private val dismissals: RecentlyInstalledDismissalSource,
    private val nowMillis: () -> Long,
) {
    @Inject
    constructor(dismissals: RecentlyInstalledDismissalSource) : this(dismissals, { System.currentTimeMillis() })

    val dismissed: Flow<Set<RecentlyInstalledKey>> get() = dismissals.dismissed

    fun visibleApps(
        entries: List<AppEntry>,
        favouriteIds: Set<AppEntryId>,
        dismissedKeys: Set<RecentlyInstalledKey>,
        firstRunAtMillis: Long = 0L,
        windowMillis: Long = RECENTLY_INSTALLED_WINDOW_MILLIS,
        maxShown: Int = RECENTLY_INSTALLED_MAX_SHOWN,
    ): List<AppEntry> {
        val now = nowMillis()
        return entries
            .filter { entry ->
                entry.profileKind != ProfileKind.Private &&
                    !entry.isSelf &&
                    !entry.isSystemApp &&
                    entry.id !in favouriteIds &&
                    entry.firstInstallTimeMillis > firstRunAtMillis &&
                    now - entry.firstInstallTimeMillis in 0 until windowMillis &&
                    RecentlyInstalledKey.of(entry) !in dismissedKeys
            }
            .sortedByDescending { it.firstInstallTimeMillis }
            .take(maxShown)
    }

    suspend fun dismiss(entry: AppEntry) {
        dismissals.dismiss(RecentlyInstalledKey.of(entry))
    }
}
