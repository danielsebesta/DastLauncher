package dev.sebesta.dastlauncher.data.icons

import android.content.pm.ApplicationInfo
import android.graphics.Rect
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * The parts of the system the loader reads, behind an interface so the pipeline can be tested with a fake. Calls
 * block and may read resources from disk; the pipeline runs them off the main thread.
 */
internal interface IconPlatform {
    /** The launcher icon size in pixels, used when a request names no size. */
    val defaultSizePx: Int

    /** The density the system wants launcher icons at. */
    val densityDpi: Int

    /** The memory class of the app in megabytes, which bounds the memory cache. */
    val memoryClassMb: Int

    /** The icon the app ships for [id], without a profile badge, or null when the activity or profile is not there. */
    fun loadIcon(id: AppEntryId): Drawable?

    /** Category of the personal-profile package, or -1 when unavailable. */
    fun applicationCategory(id: AppEntryId): Int = ApplicationInfo.CATEGORY_UNDEFINED

    /** First confident standard-intent family recognized for this package, if any. */
    fun symbolForIntents(id: AppEntryId): String? = null

    fun forgetPackage(packageName: String) = Unit

    /** Up to two letters from the launcher activity label for unknown-app monograms. */
    fun monogramForLauncherActivity(id: AppEntryId): String = "?"

    /**
     * Package last-update timestamp in epoch milliseconds for [id], or 0 when unavailable. Used in the disk cache key
     * so an updated app misses stale cached bitmaps.
     */
    fun packageLastUpdateTime(id: AppEntryId): Long = 0L

    /**
     * Revision stamp of the active icon pack configuration, or `"platform"` when no pack is active. Used in the disk
     * cache key so pack changes miss stale cached bitmaps.
     */
    fun packRevision(): String = PLATFORM_PACK_REVISION

    /** True when [profileSerial] belongs to the Private Space profile, whose icons must never touch disk. */
    fun isPrivateProfile(profileSerial: Long): Boolean = false

    /**
     * A transparent square of [sizePx] with the system's badge for the profile drawn on it, and the badge's place in
     * [badgeBounds]. Null when the profile has no badge or is not there.
     */
    fun badgeOnBlank(profileSerial: Long, sizePx: Int, badgeBounds: Rect): Drawable?

    companion object {
        const val PLATFORM_PACK_REVISION = "platform"
    }
}
