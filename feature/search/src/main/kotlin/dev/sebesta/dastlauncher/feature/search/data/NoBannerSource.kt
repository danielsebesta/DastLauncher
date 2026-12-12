package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/** Only apps, tools, typed values and web search exist so far, and none of them needs a permission. */
internal class NoBannerSource @Inject constructor() : SearchBannerSource {
    override val banners: Flow<List<SearchBanner>> = flowOf(emptyList())

    override fun confirm(banner: SearchBanner) = Unit

    override suspend fun dismiss(banner: SearchBanner) = Unit
}
