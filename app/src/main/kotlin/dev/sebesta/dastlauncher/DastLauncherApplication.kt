package dev.sebesta.dastlauncher

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import dev.sebesta.dastlauncher.core.datastore.InstallIdGuard
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.apps.AppIconCatalog
import dev.sebesta.dastlauncher.data.icons.AppIconLoader
import dev.sebesta.dastlauncher.data.icons.AppIconPreloader
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryScheduleArmer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltAndroidApp
class DastLauncherApplication : Application() {
    @Inject
    lateinit var installIdGuard: InstallIdGuard

    @Inject
    lateinit var summaryScheduleArmer: SummaryScheduleArmer

    @Inject
    lateinit var appIconCatalog: AppIconCatalog

    @Inject
    lateinit var appIconPreloader: AppIconPreloader

    @Inject
    lateinit var appIconLoader: AppIconLoader

    @Inject
    lateinit var launcherSettingsStore: LauncherSettingsStore

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        // First thing after the graph is built: the graph opens no store until a reader asks, and no reader exists
        // before this returns, so the stores are reset before anything reads them (settings rule 68).
        val installState = installIdGuard.check()
        if (installState.transferredDataFound) {
            // The event only. What was discarded is not logged, because none of it may leave the phone.
            Log.i(TAG, "Stored data came from another install and was discarded")
        }
        // After the guard, so a reset has already emptied the schedule: the armer then cancels a stale alarm. The
        // launcher starts at boot as the home app, which is what re-arms the alarm without a boot receiver.
        summaryScheduleArmer.start(applicationScope)
        applicationScope.launch {
            val ids = withContext(Dispatchers.IO) { appIconCatalog.readWarmupIds(Int.MAX_VALUE) }
            if (ids.isNotEmpty()) {
                val rowSizePx = (Sizes.HomeRowIcon.value * resources.displayMetrics.density).roundToInt()
                appIconPreloader.prefetch(ids, rowSizePx)
            }
        }
        applicationScope.launch {
            combine(
                launcherSettingsStore.iconPacks,
                launcherSettingsStore.iconShape,
                settingsRepository.appearance,
            ) { packs, shape, appearance -> Triple(packs, shape, appearance) }
                .distinctUntilChanged()
                .drop(1)
                .collect { scheduleIconWarmup() }
        }
        applicationScope.launch {
            appIconLoader.revision.drop(1).collect { scheduleIconWarmup() }
        }
    }

    private fun scheduleIconWarmup() {
        applicationScope.launch {
            val ids = withContext(Dispatchers.IO) { appIconCatalog.readWarmupIds(Int.MAX_VALUE) }
            val rowSizePx = (Sizes.HomeRowIcon.value * resources.displayMetrics.density).roundToInt()
            appIconPreloader.requestPrefetch(ids, rowSizePx)
        }
    }

    private companion object {
        const val TAG = "DastLauncher"
    }
}
