package dev.sebesta.dastlauncher.data.icons

import coil3.key.Keyer
import coil3.request.Options
import dev.sebesta.dastlauncher.core.model.AppEntryId

internal class AppEntryIdKeyer(private val defaultSizePx: Int) : Keyer<AppEntryId> {
    override fun key(data: AppEntryId, options: Options): String = options.toIconRequest(data, defaultSizePx).cacheKey()
}
