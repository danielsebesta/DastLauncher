package dev.sebesta.dastlauncher.data.icons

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

    /**
     * A transparent square of [sizePx] with the system's badge for the profile drawn on it, and the badge's place in
     * [badgeBounds]. Null when the profile has no badge or is not there.
     */
    fun badgeOnBlank(profileSerial: Long, sizePx: Int, badgeBounds: Rect): Drawable?
}
