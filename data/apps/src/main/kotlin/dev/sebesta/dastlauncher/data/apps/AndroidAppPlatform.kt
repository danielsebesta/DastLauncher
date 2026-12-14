/*
 * Copyright 2026 ARK-Launcher contributors
 * Modified by DastLauncher contributors, 2026:
 * merged AndroidProfileSystem with the app listing and package callback of LauncherAppsSource, listed profiles
 * through LauncherApps, dropped the badge heuristic, icons, shortcuts and label cache, and reported package events
 * as "read these packages again".
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package dev.sebesta.dastlauncher.data.apps

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.LauncherUserInfo
import android.content.res.Resources
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import androidx.annotation.RequiresApi
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidAppPlatform @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppPlatform {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)
    private val users = ConcurrentHashMap<Long, UserHandle>()

    override val ownPackageName: String = context.packageName

    override val supportsPrivateSpace: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM

    override fun profiles(): List<PlatformProfile> = launcherApps.profiles.mapNotNull { user ->
        val serial = userManager.getSerialNumberForUser(user).takeIf { it >= 0 } ?: return@mapNotNull null
        // A profile the system does not describe may be a private space we were not told of: list it nowhere.
        val kind = kindOf(user) ?: return@mapNotNull null
        users[serial] = user
        PlatformProfile(
            serial = serial,
            kind = kind,
            isQuietModeEnabled = userManager.isQuietModeEnabled(user),
            isHiddenWhenLocked = if (kind == ProfileKind.Private) hiddenWhenLocked(user) else null,
        )
    }

    // Disabled and instant apps are not in the list: the system leaves them out for other apps.
    override fun activities(profileSerial: Long, packageName: String?): List<PlatformActivity> =
        launcherApps.getActivityList(packageName, user(profileSerial)).map { it.toPlatformActivity() }

    override fun locales(): List<Locale> {
        val list = Resources.getSystem().configuration.locales
        return List(list.size()) { list[it] }
    }

    override fun requestQuietMode(profileSerial: Long, enabled: Boolean): Boolean =
        userManager.requestQuietModeEnabled(enabled, user(profileSerial))

    override fun events(): Flow<PlatformEvent> = callbackFlow {
        val callback = PackageCallback { trySend(it) }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(platformEventOf(intent, userManager))
            }
        }
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        context.registerSystemBroadcasts(receiver)
        trySend(PlatformEvent.Listening)
        awaitClose {
            launcherApps.unregisterCallback(callback)
            context.unregisterReceiver(receiver)
        }
    }

    private fun user(profileSerial: Long): UserHandle =
        users[profileSerial]
            ?: userManager.getUserForSerialNumber(profileSerial)?.also { users[profileSerial] = it }
            ?: throw IllegalStateException("No profile with serial $profileSerial")

    private fun kindOf(user: UserHandle): ProfileKind? = when {
        user == Process.myUserHandle() -> ProfileKind.Personal
        Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM -> ProfileKind.Work
        else -> typedKindOf(user)
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    private fun typedKindOf(user: UserHandle): ProfileKind? =
        when (runCatching { launcherApps.getLauncherUserInfo(user) }.getOrNull()?.userType) {
            null -> null
            UserManager.USER_TYPE_PROFILE_MANAGED -> ProfileKind.Work
            UserManager.USER_TYPE_PROFILE_PRIVATE -> ProfileKind.Private
            else -> ProfileKind.Clone
        }

    private fun hiddenWhenLocked(user: UserHandle): Boolean? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            runCatching { entryPointHidden(user) }.getOrNull()
        } else {
            null
        }

    @RequiresApi(Build.VERSION_CODES.BAKLAVA)
    private fun entryPointHidden(user: UserHandle): Boolean? {
        val config = launcherApps.getLauncherUserInfo(user)?.userConfig ?: return null
        val key = LauncherUserInfo.PRIVATE_SPACE_ENTRYPOINT_HIDDEN
        return if (config.containsKey(key)) config.getBoolean(key) else null
    }

    private fun LauncherActivityInfo.toPlatformActivity(): PlatformActivity {
        val flags = applicationInfo.flags
        return PlatformActivity(
            packageName = componentName.packageName,
            activityName = componentName.className,
            label = label?.toString().orEmpty(),
            firstInstallTime = firstInstallTime,
            isSuspended = flags and ApplicationInfo.FLAG_SUSPENDED != 0,
            isArchived = Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM && applicationInfo.isArchived,
            loadingProgress = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) loadingProgress else 1f,
            isSystemApp = flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0,
            isUpdatedSystemApp = flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP != 0,
        )
    }

    private inner class PackageCallback(private val send: (PlatformEvent) -> Unit) : LauncherApps.Callback() {
        override fun onPackageAdded(packageName: String, user: UserHandle) = changed(user, packageName)

        override fun onPackageRemoved(packageName: String, user: UserHandle) = changed(user, packageName)

        override fun onPackageChanged(packageName: String, user: UserHandle) = changed(user, packageName)

        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) =
            changed(user, *packageNames)

        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            // An update in progress: the entry keeps its place and takes the new label when the update is available.
            if (!replacing) changed(user, *packageNames)
        }

        override fun onPackagesSuspended(packageNames: Array<out String>, user: UserHandle) =
            changed(user, *packageNames)

        override fun onPackagesUnsuspended(packageNames: Array<out String>, user: UserHandle) =
            changed(user, *packageNames)

        override fun onPackageLoadingProgressChanged(packageName: String, user: UserHandle, progress: Float) {
            serialOf(user)?.let { send(PlatformEvent.LoadingProgressChanged(it, packageName, progress)) }
        }

        // Android 16: the private space's hide-when-locked setting changed; it has no broadcast.
        override fun onUserConfigChanged(launcherUserInfo: LauncherUserInfo) = send(PlatformEvent.ProfilesChanged)

        private fun changed(user: UserHandle, vararg packageNames: String) {
            serialOf(user)?.let { send(PlatformEvent.PackagesChanged(it, packageNames.toList())) }
        }

        private fun serialOf(user: UserHandle): Long? =
            runCatching { userManager.getSerialNumberForUser(user) }.getOrNull()?.takeIf { it >= 0 }
    }
}
