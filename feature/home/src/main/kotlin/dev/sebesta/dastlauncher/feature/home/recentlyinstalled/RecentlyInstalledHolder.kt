package dev.sebesta.dastlauncher.feature.home.recentlyinstalled

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.data.RecentlyInstalledDismissalSource
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

internal val RECENTLY_INSTALLED_WINDOW_MILLIS: Long = TimeUnit.HOURS.toMillis(72)

internal const val RECENTLY_INSTALLED_MAX_SHOWN = 3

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
