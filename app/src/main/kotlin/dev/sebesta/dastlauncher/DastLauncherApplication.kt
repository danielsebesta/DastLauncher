package dev.sebesta.dastlauncher

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import dev.sebesta.dastlauncher.core.datastore.InstallIdGuard
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.crash.CrashGuard
import dev.sebesta.dastlauncher.data.apps.AppIconCatalog
import dev.sebesta.dastlauncher.data.icons.AppIconLoader
import dev.sebesta.dastlauncher.data.icons.AppIconPreloader
import dev.sebesta.dastlauncher.data.notifications.NotificationPictures
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryScheduleArmer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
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
    lateinit var notificationPictures: NotificationPictures

    @Inject
    lateinit var launcherSettingsStore: LauncherSettingsStore

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        CrashGuard.install(this)
        super.onCreate()
        if (CrashGuard.isCrashProcess(this)) return
        val installState = installIdGuard.check()
        if (installState.transferredDataFound) {
            Log.i(TAG, "Stored data came from another install and was discarded")
        }
        summaryScheduleArmer.start(applicationScope)
        applicationScope.launch {
            val ids = withContext(Dispatchers.IO) { appIconCatalog.readWarmupIds(Int.MAX_VALUE) }
            if (ids.isNotEmpty()) {
                val rowSizePx = (Sizes.HomeRowIcon.value * resources.displayMetrics.density).roundToInt()
                appIconPreloader.requestWarmup(ids, rowSizePx)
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

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (::appIconLoader.isInitialized) appIconLoader.trimMemory(level)
        if (::notificationPictures.isInitialized) notificationPictures.trimMemory(level)
    }

    override fun onTerminate() {
        runBlocking {
            withTimeoutOrNull(TERMINATE_TIMEOUT_MS) { applicationScope.coroutineContext.job.cancelAndJoin() }
        }
        super.onTerminate()
    }

    private fun scheduleIconWarmup() {
        applicationScope.launch {
            val ids = withContext(Dispatchers.IO) { appIconCatalog.readWarmupIds(Int.MAX_VALUE) }
            val rowSizePx = (Sizes.HomeRowIcon.value * resources.displayMetrics.density).roundToInt()
            appIconPreloader.requestWarmup(ids, rowSizePx)
        }
    }

    private companion object {
        const val TAG = "DastLauncher"
        const val TERMINATE_TIMEOUT_MS = 5_000L
    }
}
