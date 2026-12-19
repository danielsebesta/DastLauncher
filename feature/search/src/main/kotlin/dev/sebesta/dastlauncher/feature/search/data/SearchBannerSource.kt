package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import kotlinx.coroutines.flow.Flow

internal interface SearchBannerSource {
    val banners: Flow<List<SearchBanner>>

    fun confirm(banner: SearchBanner)

    suspend fun dismiss(banner: SearchBanner)

    fun refresh()
}
