package dev.sebesta.dastlauncher.data.icons

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.os.UserHandle
import android.os.UserManager
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolIntentClassifier
import dev.sebesta.dastlauncher.data.icons.symbols.SymbolIntentResolver
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidIconPlatform @Inject constructor(
    @ApplicationContext private val context: Context,
) : IconPlatform {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)
    private val activityManager = context.getSystemService(ActivityManager::class.java)
    private val labelCache = LauncherActivityLabelCache()
    private val intentClassifier = MaterialSymbolIntentClassifier(
        SymbolIntentResolver { packageName, query ->
            val intent = Intent(query.action).setPackage(packageName)
            if (query.data != null) intent.data = query.data.toUri()
            if (query.mimeType != null) intent.type = query.mimeType
            runCatching { context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY) }
                .getOrNull()?.isNotEmpty() == true
        },
    )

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

    override fun applicationCategory(id: AppEntryId): Int = runCatching {
        context.packageManager.getApplicationInfo(id.packageName, 0).category
    }.getOrDefault(ApplicationInfo.CATEGORY_UNDEFINED)

    @Synchronized
    override fun symbolForIntents(id: AppEntryId): String? = intentClassifier.symbolFor(id.packageName)

    override fun monogramForLauncherActivity(id: AppEntryId): String {
        val user = userOf(id.profileSerial) ?: return "?"
        return labelCache.monogramFor(id) {
            val activities = try {
                launcherApps.getActivityList(id.packageName, user)
            } catch (_: SecurityException) {
                return@monogramFor null
            }
            activities.firstOrNull { it.componentName.className == id.activityName }?.label
        }
    }

    @Synchronized
    override fun forgetPackage(packageName: String) {
        intentClassifier.forget(packageName)
        labelCache.forget(packageName)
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
