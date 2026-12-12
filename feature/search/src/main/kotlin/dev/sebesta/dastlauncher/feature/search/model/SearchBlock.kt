package dev.sebesta.dastlauncher.feature.search.model

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.search.SearchSource

/** One source's part of the result list, in the fixed order of rule 9. */
@Immutable
internal sealed interface SearchBlock {
    val source: SearchSource

    /** @property hiddenCount rows left out by the cap; "Show all (n)" appears while it is above zero. */
    data class Rows(
        override val source: SearchSource,
        val rows: List<SearchRow>,
        val hiddenCount: Int = 0,
    ) : SearchBlock

    /** A source that cannot answer until the user acts; it takes the place of the block (section 3). */
    data class Banner(val banner: SearchBanner) : SearchBlock {
        override val source: SearchSource get() = banner.source
    }
}
