package dev.sebesta.dastlauncher.data.icons

import coil3.key.Keyer
import coil3.request.Options
import dev.sebesta.dastlauncher.core.model.AppEntryId

/** Keys the memory cache by entry, profile, mask, style and pixel size, so no two different icons can collide. */
internal class AppEntryIdKeyer(private val defaultSizePx: Int) : Keyer<AppEntryId> {
    override fun key(data: AppEntryId, options: Options): String = options.toIconRequest(data, defaultSizePx).cacheKey()
}
