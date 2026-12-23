package dev.sebesta.dastlauncher.data.icons

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.UserHandle
import android.os.UserManager
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppEntryId
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidIconPlatform @Inject constructor(
    @ApplicationContext private val context: Context,
) : IconPlatform {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)
    private val activityManager = context.getSystemService(ActivityManager::class.java)
    private val updateTimes = ConcurrentHashMap<Pair<Long, String>, Long>()
    private val privateProfiles = ConcurrentHashMap<Long, Boolean>()

    override val defaultSizePx: Int get() = activityManager.launcherLargeIconSize
    override val densityDpi: Int get() = activityManager.launcherLargeIconDensity
    override val memoryClassMb: Int get() = activityManager.memoryClass

    override fun loadIcon(id: AppEntryId): Drawable? {
        val user = userOf(id.profileSerial) ?: return null
        val activities = try {
            launcherApps.getActivityList(id.packageName, user)
        } catch (_: RuntimeException) {
            return null
        } catch (_: OutOfMemoryError) {
            return null
        }
        return try {
            activities.firstOrNull { it.componentName.className == id.activityName }?.getIcon(densityDpi)
        } catch (_: RuntimeException) {
            null
        } catch (_: OutOfMemoryError) {
            null
        }
    }

    override fun applicationCategory(id: AppEntryId): Int = runCatching {
        context.packageManager.getApplicationInfo(id.packageName, 0).category
    }.getOrDefault(ApplicationInfo.CATEGORY_UNDEFINED)

    @Synchronized
    override fun forgetPackage(packageName: String) {
        updateTimes.keys.removeIf { (_, pkg) -> pkg == packageName }
    }

    override fun packageLastUpdateTime(id: AppEntryId): Long =
        updateTimes.getOrPut(id.profileSerial to id.packageName) { readLastUpdateTime(id) }

    override fun isPrivateProfile(profileSerial: Long): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return false
        return privateProfiles.getOrPut(profileSerial) {
            val user = userOf(profileSerial) ?: return@getOrPut false
            runCatching {
                launcherApps.getLauncherUserInfo(user)?.userType == UserManager.USER_TYPE_PROFILE_PRIVATE
            }.getOrDefault(false)
        }
    }

    private fun readLastUpdateTime(id: AppEntryId): Long {
        val info = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(id.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(id.packageName, 0)
            }
        }.getOrNull()
        if (info != null) return info.lastUpdateTime
        val user = userOf(id.profileSerial) ?: return 0L
        val appInfo = runCatching { launcherApps.getApplicationInfo(id.packageName, 0, user) }.getOrNull()
            ?: return 0L
        val apkPath = appInfo.sourceDir ?: return 0L
        return runCatching { File(apkPath).lastModified() }.getOrDefault(0L)
    }

    override fun badgeOnBlank(profileSerial: Long, sizePx: Int, badgeBounds: Rect): Drawable? {
        val user = userOf(profileSerial) ?: return null
        val blank = createBitmap(sizePx, sizePx).toDrawable(context.resources)
        val badged = context.packageManager.getUserBadgedDrawableForDensity(blank, user, badgeBounds, densityDpi)
        return badged.takeIf { it !== blank }
    }

    private fun userOf(profileSerial: Long): UserHandle? = userManager.getUserForSerialNumber(profileSerial)
}
