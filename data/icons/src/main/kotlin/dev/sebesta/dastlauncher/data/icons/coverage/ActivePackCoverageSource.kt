package dev.sebesta.dastlauncher.data.icons.coverage

import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.IconPackSource
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.resolve.IconPackCatalog
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

internal class ActivePackCoverageSource @Inject constructor(
    private val packSource: IconPackSource,
    private val settingsStore: LauncherSettingsStore,
    private val settings: SettingsRepository,
    private val iconChoices: PerAppIconChoiceRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : IconPackCoverageSource {
    override fun coverageOf(apps: Flow<List<AppEntryId>>): Flow<IconPackCoverage> {
        val uncovered = combine(packsInUse(), themedIcons()) { packs, themed ->
            UncoveredApps(
                activePacks = packs,
                themedIcons = themed,
                dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH),
                drawableExists = packSource::hasDrawable,
            )
        }
        return combine(uncovered, apps, iconChoices.choices) { check, ids, choices -> check.among(ids, choices) }
            .distinctUntilChanged()
            .flowOn(dispatcher)
    }

    private fun packsInUse(): Flow<List<IconPackCatalog>> =
        combine(settingsStore.iconPacks, packSource.activeCatalogs) { chosen, loaded ->
            val expected = chosen.filter { it.isNotBlank() }.distinct()
            loaded.takeIf { catalogs -> catalogs.map { it.packageName } == expected }
        }.filterNotNull().distinctUntilChanged()

    private fun themedIcons(): Flow<Boolean> = settings.appearance.map { !it.originalIcons }.distinctUntilChanged()
}
