package dev.sebesta.dastlauncher.feature.search

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.FieldPosition
import dev.sebesta.dastlauncher.feature.search.model.FieldTextRequest
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.model.StoreApp

@Immutable
internal data class SearchUiState(
    val text: String = "",
    val body: SearchBody = SearchBody.Idle(),
    val chips: List<ActionChip> = emptyList(),
    val bestMatchKey: String? = null,
    val filters: List<SearchSource> = emptyList(),
    val store: StoreApp? = null,
    val selectedFilter: SearchSource? = null,
    val message: SearchMessage? = null,
    val fieldPosition: FieldPosition = FieldPosition.Bottom,
    val fieldText: FieldTextRequest? = null,
    val permissionToAsk: String? = null,
    val permissionBlocked: Boolean = false,
    val opening: String? = null,
    val closeRequested: Boolean = false,
    val menu: SearchMenuState = SearchMenuState(),
    val privacyNote: WebPrivacyPrompt? = null,
    val pendingCommand: SearchCommand? = null,
)
