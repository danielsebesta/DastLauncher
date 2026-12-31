package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.model.StoreApp

@Immutable
internal sealed interface ResultItem {
    val key: String

    data class SourceHeading(val source: SearchSource) : ResultItem {
        override val key: String get() = "heading:${source.name}"
    }

    data object SuggestionsHeading : ResultItem {
        override val key: String get() = "heading:suggestions"
    }

    data object RecentlyInstalledHeading : ResultItem {
        override val key: String get() = "heading:$RECENTLY_INSTALLED_KEY_PREFIX"
    }

    data object RecentlyOpenedHeading : ResultItem {
        override val key: String get() = "heading:recently_opened"
    }

    data class RecentlyOpened(val apps: List<SearchRow.App>) : ResultItem {
        override val key: String get() = "recently_opened"
    }

    data class Row(val row: SearchRow, val highlighted: Boolean, val keyPrefix: String = "") : ResultItem {
        override val key: String get() = keyPrefix + row.key
    }

    data class ShowAll(val source: SearchSource, val count: Int) : ResultItem {
        override val key: String get() = "showall:${source.name}"
    }

    data class Banner(val banner: SearchBanner, val blocked: Boolean = false) : ResultItem {
        override val key: String get() = "banner:${banner.name}"
    }

    data object Hint : ResultItem {
        override val key: String get() = "hint"
    }

    data object LoadingApps : ResultItem {
        override val key: String get() = "loading"
    }

    data class NoResults(val text: String, val showWebHint: Boolean) : ResultItem {
        override val key: String get() = "none"
    }

    data class StoreSearch(val text: String, val store: StoreApp) : ResultItem {
        override val key: String get() = "store"
    }

    data class Filters(val sources: List<SearchSource>, val selected: SearchSource?) : ResultItem {
        override val key: String get() = "filters"
    }
}
