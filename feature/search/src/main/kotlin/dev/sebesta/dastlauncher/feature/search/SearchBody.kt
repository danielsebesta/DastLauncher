package dev.sebesta.dastlauncher.feature.search

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchRow

/** What fills the space the results use. */
@Immutable
internal sealed interface SearchBody {
    /** Empty text: suggested apps, or a one-line hint when there are none (rule 8). */
    data class Idle(val suggestions: List<SearchRow.App> = emptyList()) : SearchBody

    /** @property appsLoading the app index has not finished its first read, so the apps block shows a loading row. */
    data class Results(val blocks: List<SearchBlock>, val appsLoading: Boolean = false) : SearchBody

    data object NoResults : SearchBody
}
