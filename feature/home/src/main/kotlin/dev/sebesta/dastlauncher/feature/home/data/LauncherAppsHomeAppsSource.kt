package dev.sebesta.dastlauncher.feature.home.data

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads the personal profile's launcher activities straight from the system and keeps favourites in memory.
 * It stands in for the app index and the favourites storage until those land.
 */
@Singleton
internal class LauncherAppsHomeAppsSource @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : HomeAppsSource {
    private val installed = MutableStateFlow<Result<List<InstalledApp>>?>(null)
    private val favouriteKeys = MutableStateFlow<List<AppKey>>(emptyList())

    override val snapshot: Flow<HomeAppsSnapshot> = combine(installed, favouriteKeys) { read, favourites ->
        when {
            read == null -> HomeAppsSnapshot.Loading
            read.isFailure -> HomeAppsSnapshot.Failed
            else -> loaded(read.getOrThrow(), favourites)
        }
    }

    // LauncherApps rethrows binder failures as assorted runtime exceptions; any of them means the list is unreadable.
    @Suppress("TooGenericExceptionCaught")
    override suspend fun refresh() {
        installed.value = withContext(ioDispatcher) {
            try {
                Result.success(readInstalledApps())
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: RuntimeException) {
                Result.failure(failure)
            }
        }
    }

    override suspend fun setFavourite(key: AppKey, favourite: Boolean) {
        favouriteKeys.update { current ->
            val without = current.filterNot { it == key }
            if (favourite) without + key else without
        }
    }

    private fun loaded(apps: List<InstalledApp>, favourites: List<AppKey>): HomeAppsSnapshot.Loaded {
        val byKey = apps.associateBy { it.key }
        val favouriteSet = favourites.toSet()
        val all = apps.map { HomeApp(it.key, it.label, isFavourite = it.key in favouriteSet) }
        val ordered = favourites.mapNotNull { key -> byKey[key]?.let { HomeApp(key, it.label, isFavourite = true) } }
        return HomeAppsSnapshot.Loaded(ordered, sectionApps(all))
    }

    private fun readInstalledApps(): List<InstalledApp> {
        val launcherApps = context.getSystemService(LauncherApps::class.java)
        val userManager = context.getSystemService(UserManager::class.java)
        val user = Process.myUserHandle()
        val serial = userManager.getSerialNumberForUser(user)
        return launcherApps.getActivityList(null, user)
            .filter { it.componentName.packageName != context.packageName }
            .map { info ->
                val label = info.label.toString().trim().ifEmpty { info.componentName.packageName }
                InstalledApp(AppKey(info.componentName.packageName, info.componentName.className, serial), label)
            }
    }
}
