package dev.sebesta.dastlauncher.data.icons

import android.content.pm.ApplicationInfo
import android.graphics.Rect
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.model.AppEntryId

internal interface IconPlatform {
    val defaultSizePx: Int

    val densityDpi: Int

    val memoryClassMb: Int

    fun loadIcon(id: AppEntryId): Drawable?

    fun applicationCategory(id: AppEntryId): Int = ApplicationInfo.CATEGORY_UNDEFINED

    fun symbolForIntents(id: AppEntryId): String? = null

    fun forgetPackage(packageName: String) = Unit

    fun monogramForLauncherActivity(id: AppEntryId): String = "?"

    fun packageLastUpdateTime(id: AppEntryId): Long = 0L

    fun packRevision(): String = PLATFORM_PACK_REVISION

    fun isPrivateProfile(profileSerial: Long): Boolean = false

    fun badgeOnBlank(profileSerial: Long, sizePx: Int, badgeBounds: Rect): Drawable?

    companion object {
        const val PLATFORM_PACK_REVISION = "platform"
    }
}
