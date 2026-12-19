package dev.sebesta.dastlauncher.feature.search.model

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.search.SearchSource

@Immutable
internal sealed interface SearchBlock {
    val source: SearchSource

    data class Rows(
        override val source: SearchSource,
        val rows: List<SearchRow>,
        val hiddenCount: Int = 0,
    ) : SearchBlock

    data class Banner(val banner: SearchBanner) : SearchBlock {
        override val source: SearchSource get() = banner.source
    }
}
