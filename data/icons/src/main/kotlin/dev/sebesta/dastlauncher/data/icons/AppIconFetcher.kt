package dev.sebesta.dastlauncher.data.icons

import coil3.ImageLoader
import coil3.asImage
import coil3.decode.DataSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import coil3.request.Options
import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * Loads the icon of one [AppEntryId] from the two-layer cache or the system. Coil runs it on the loader's fetcher
 * dispatcher, so disk reads, PNG decoding and `PackageManager` icon loading stay off the main thread.
 *
 * On a memory miss, [diskCache] is checked before calling [IconPipeline.render]. Private Space icons bypass the disk
 * cache on both read and write.
 */
internal class AppIconFetcher(
    private val request: IconRequest,
    private val pipeline: IconPipeline,
    private val diskCache: IconDiskCache? = null,
) : Fetcher {
    override suspend fun fetch(): FetchResult {
        val isPrivate = pipeline.isPrivateProfile(request.id.profileSerial)
        val paletteHash = request.glyphTintPalette.hashCode()
        val diskKey = if (diskCache != null && !isPrivate) pipeline.diskCacheKey(request) else null
        if (diskCache != null && diskKey != null) {
            val cached = diskCache.read(diskKey, expectedPaletteHash = paletteHash)
            if (cached != null) {
                pipeline.rememberKind(request.id, request.style, cached.kind)
                return ImageFetchResult(cached.bitmap.asImage(), isSampled = false, dataSource = DataSource.DISK)
            }
        }
        val icon = pipeline.render(request) ?: throw IconUnavailableException()
        if (diskCache != null && diskKey != null && !pipeline.isPrivateProfile(request.id.profileSerial)) {
            diskCache.write(diskKey, icon, paletteHash = paletteHash)
        }
        return ImageFetchResult(icon.bitmap.asImage(), isSampled = false, dataSource = DataSource.DISK)
    }

    class Factory(
        private val pipeline: IconPipeline,
        private val defaultSizePx: Int,
        private val diskCache: IconDiskCache? = null,
    ) : Fetcher.Factory<AppEntryId> {
        override fun create(data: AppEntryId, options: Options, imageLoader: ImageLoader): Fetcher =
            AppIconFetcher(options.toIconRequest(data, defaultSizePx), pipeline, diskCache)
    }
}
