package dev.sebesta.dastlauncher.data.icons

import android.app.ActivityManager
import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.os.UserHandle
import android.os.UserManager
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppEntryId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidIconPlatform @Inject constructor(
    @ApplicationContext private val context: Context,
) : IconPlatform {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)
    private val activityManager = context.getSystemService(ActivityManager::class.java)

    override val defaultSizePx: Int get() = activityManager.launcherLargeIconSize
    override val densityDpi: Int get() = activityManager.launcherLargeIconDensity
    override val memoryClassMb: Int get() = activityManager.memoryClass

    override fun loadIcon(id: AppEntryId): Drawable? {
        val user = userOf(id.profileSerial) ?: return null
        // The private profile answers a launcher that does not hold the home role with a SecurityException.
        val activities = try {
            launcherApps.getActivityList(id.packageName, user)
        } catch (_: SecurityException) {
            return null
        }
        return activities.firstOrNull { it.componentName.className == id.activityName }?.getIcon(densityDpi)
    }

    override fun badgeOnBlank(profileSerial: Long, sizePx: Int, badgeBounds: Rect): Drawable? {
        val user = userOf(profileSerial) ?: return null
        val blank = createBitmap(sizePx, sizePx).toDrawable(context.resources)
        val badged = context.packageManager.getUserBadgedDrawableForDensity(blank, user, badgeBounds, densityDpi)
        // The system hands the drawable back unchanged for a profile that has no badge.
        return badged.takeIf { it !== blank }
    }

    private fun userOf(profileSerial: Long): UserHandle? = userManager.getUserForSerialNumber(profileSerial)
}
