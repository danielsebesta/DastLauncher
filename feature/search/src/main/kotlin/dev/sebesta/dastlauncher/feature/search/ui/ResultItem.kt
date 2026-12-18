package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.model.StoreApp

/** One entry of the results list. Immutable, so unchanged rows can skip recomposition. */
@Immutable
internal sealed interface ResultItem {
    val key: String

    data class SourceHeading(val source: SearchSource) : ResultItem {
        override val key: String get() = "heading:${source.name}"
    }

    data object SuggestionsHeading : ResultItem {
        override val key: String get() = "heading:suggestions"
    }

    data class Row(val row: SearchRow, val highlighted: Boolean) : ResultItem {
        override val key: String get() = row.key
    }

    data class ShowAll(val source: SearchSource, val count: Int) : ResultItem {
        override val key: String get() = "showall:${source.name}"
    }

    /** [blocked] says the system will not show its own permission dialog any more (spec section 3). */
    data class Banner(val banner: SearchBanner, val blocked: Boolean = false) : ResultItem {
        override val key: String get() = "banner:${banner.name}"
    }

    /** Empty text and nothing to suggest. */
    data object Hint : ResultItem {
        override val key: String get() = "hint"
    }

    data object LoadingApps : ResultItem {
        override val key: String get() = "loading"
    }

    data class NoResults(val text: String) : ResultItem {
        override val key: String get() = "none"
    }

    /** The last row of the results: searches [store] for [text] (rule 66). */
    data class StoreSearch(val text: String, val store: StoreApp) : ResultItem {
        override val key: String get() = "store"
    }

    data class Filters(val sources: List<SearchSource>, val selected: SearchSource?) : ResultItem {
        override val key: String get() = "filters"
    }
}
