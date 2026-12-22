package dev.sebesta.dastlauncher.data.notifications

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef
import java.util.concurrent.ConcurrentHashMap

internal class NotificationProfiles(context: Context) {
    private val userManager = context.getSystemService(UserManager::class.java)
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val known = ConcurrentHashMap<UserHandle, ProfileRef>()

    fun of(user: UserHandle): ProfileRef = known[user] ?: read(user)

    private fun read(user: UserHandle): ProfileRef {
        val own = user == Process.myUserHandle()
        val typed = !own && Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM
        val userType = if (typed) userTypeOf(user) else null
        val kind = when {
            own -> ProfileKind.PERSONAL
            typed -> profileKindForUserType(userType)
            else -> ProfileKind.WORK
        }
        val serial = userManager.getSerialNumberForUser(user)
        val profile = ProfileRef(id = serial.toString(), kind = kind)
        val certain = serial >= 0 && (!typed || userType != null)
        if (certain) known[user] = profile
        return profile
    }

    private fun userTypeOf(user: UserHandle): String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            runCatching { launcherApps.getLauncherUserInfo(user) }.getOrNull()?.userType
        } else {
            null
        }
}
