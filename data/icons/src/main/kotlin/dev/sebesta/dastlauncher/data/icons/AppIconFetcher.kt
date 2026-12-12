package dev.sebesta.dastlauncher.data.icons

import coil3.ImageLoader
import coil3.asImage
import coil3.decode.DataSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import coil3.request.Options
import dev.sebesta.dastlauncher.core.model.AppEntryId

/** Loads the icon of one [AppEntryId] from the system. Coil runs it on the loader's fetcher dispatcher. */
internal class AppIconFetcher(
    private val request: IconRequest,
    private val pipeline: IconPipeline,
) : Fetcher {
    override suspend fun fetch(): FetchResult {
        val icon = pipeline.render(request) ?: throw IconUnavailableException()
        return ImageFetchResult(icon.bitmap.asImage(), isSampled = false, dataSource = DataSource.DISK)
    }

    class Factory(
        private val pipeline: IconPipeline,
        private val defaultSizePx: Int,
    ) : Fetcher.Factory<AppEntryId> {
        override fun create(data: AppEntryId, options: Options, imageLoader: ImageLoader): Fetcher =
            AppIconFetcher(options.toIconRequest(data, defaultSizePx), pipeline)
    }
}
