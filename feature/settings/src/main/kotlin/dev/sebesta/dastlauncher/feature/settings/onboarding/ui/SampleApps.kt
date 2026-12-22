package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.take
import javax.inject.Inject

private const val SAMPLE_COUNT = 6

internal class SampleApps @Inject constructor(
    private val appIndex: AppIndexRepository,
    private val defaultApps: DefaultApps,
) {
    val apps: Flow<List<AppEntry>> = appIndex.index
        .filter { it.status == AppIndexStatus.Ready }
        .take(1)
        .map { index ->
            val open = index.pickableApps()
                .filter { it.profileKind == ProfileKind.Personal && it.hiddenLevel == HiddenLevel.Shown }
            val known = FavouriteSuggestions.essentials(open, defaultApps.forEssentials()).mapNotNull(index::find)
            (known + open.filterNot { it.isSelf }).distinctBy { it.id.packageName }.take(SAMPLE_COUNT)
        }
}
