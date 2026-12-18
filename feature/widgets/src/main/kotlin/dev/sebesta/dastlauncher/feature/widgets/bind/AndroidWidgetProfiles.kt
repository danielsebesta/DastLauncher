package dev.sebesta.dastlauncher.feature.widgets.bind

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidWidgetProfiles @Inject constructor(
    @ApplicationContext context: Context,
) : WidgetProfiles {
    private val launcherApps = checkNotNull(context.getSystemService(LauncherApps::class.java))
    private val userManager = checkNotNull(context.getSystemService(UserManager::class.java))

    override fun hostable(): List<UserHandle> =
        runCatching { launcherApps.profiles }.getOrDefault(emptyList()).filter {
            kindOf(it) !=
                WidgetProfileKind.PrivateSpace
        }

    override fun kindOf(profile: UserHandle): WidgetProfileKind {
        if (profile == Process.myUserHandle()) return WidgetProfileKind.Personal
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return WidgetProfileKind.Work
        // Fail closed (spec rule 29): a non-personal profile the platform will not identify is treated
        // as Private Space, never as work, so its apps and widgets stay out of the picker.
        val userType = runCatching { launcherApps.getLauncherUserInfo(profile)?.userType }.getOrNull()
        return if (userType == null || userType == UserManager.USER_TYPE_PROFILE_PRIVATE) {
            WidgetProfileKind.PrivateSpace
        } else {
            WidgetProfileKind.Work
        }
    }

    override fun serialOf(profile: UserHandle): Long? =
        runCatching { userManager.getSerialNumberForUser(profile) }.getOrNull()?.takeIf { it >= 0 }
}
