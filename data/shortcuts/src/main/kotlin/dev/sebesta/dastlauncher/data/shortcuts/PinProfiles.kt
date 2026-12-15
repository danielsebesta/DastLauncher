package dev.sebesta.dastlauncher.data.shortcuts

import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import androidx.annotation.RequiresApi

/** What the system says about the profile a pin request comes from, and the name of the app that sent it. */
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

    /** The app's own name, or its package name when the system cannot tell. */
    fun appLabel(packageName: String, user: UserHandle): String = try {
        launcherApps.getApplicationInfo(packageName, 0, user).loadLabel(packageManager).toString()
    } catch (_: PackageManager.NameNotFoundException) {
        packageName
    } catch (_: SecurityException) {
        packageName
    }

    // A profile the system does not describe may be a private space we were not told of: it is refused. A clone
    // profile counts as work, which is how the library stores it.
    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    private fun typedKindOf(user: UserHandle): PinProfileKind =
        when (runCatching { launcherApps.getLauncherUserInfo(user) }.getOrNull()?.userType) {
            null -> PinProfileKind.Private
            UserManager.USER_TYPE_PROFILE_PRIVATE -> PinProfileKind.Private
            else -> PinProfileKind.Work
        }
}
