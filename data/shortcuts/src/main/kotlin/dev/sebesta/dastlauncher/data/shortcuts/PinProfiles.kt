package dev.sebesta.dastlauncher.data.shortcuts

import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import androidx.annotation.RequiresApi
import dev.sebesta.dastlauncher.core.model.AppDisplayName

internal class PinProfiles(context: Context) {
    private val packageManager = context.packageManager
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    fun kindOf(user: UserHandle): PinProfileKind = when {
        user == Process.myUserHandle() -> PinProfileKind.Personal
        Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM -> PinProfileKind.Work
        else -> typedKindOf(user)
    }

    fun serialOf(user: UserHandle): Long = userManager.getSerialNumberForUser(user)

    fun appLabel(packageName: String, user: UserHandle): String = try {
        val info = launcherApps.getApplicationInfo(packageName, 0, user)
        AppDisplayName.of(info.loadLabel(packageManager), packageName, info.className)
    } catch (_: PackageManager.NameNotFoundException) {
        AppDisplayName.fromPackage(packageName)
    } catch (_: SecurityException) {
        AppDisplayName.fromPackage(packageName)
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    private fun typedKindOf(user: UserHandle): PinProfileKind =
        when (runCatching { launcherApps.getLauncherUserInfo(user) }.getOrNull()?.userType) {
            null -> PinProfileKind.Private
            UserManager.USER_TYPE_PROFILE_PRIVATE -> PinProfileKind.Private
            else -> PinProfileKind.Work
        }
}
