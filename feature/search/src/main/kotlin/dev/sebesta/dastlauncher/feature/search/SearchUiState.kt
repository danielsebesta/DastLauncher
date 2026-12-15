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

/**
 * Everything the search screen draws.
 *
 * @property text what is in the field; the screen writes it into the field when it differs.
 * @property fieldText text the view model puts into the field, as when search opens with a key's character or with the
 *   text of the last search; the screen applies it once (rules 1 and 5).
 * @property chips typed-value chips first, then web chips, between the field and the results.
 * @property bestMatchKey the row or chip that Enter opens, or null while it is undecided or nothing can be opened.
 * @property filters the sources that have a block, for the filter chips; empty while there is no block.
 * @property store the app store that the last row searches, or null when none is installed and the row is hidden.
 * @property selectedFilter the one block shown in full, or null for all of them.
 * @property permissionToAsk a permission the screen must request for a card's source, or null.
 * @property permissionBlocked Android no longer shows its own dialog for the card's permission, so the card offers the
 *   app's settings page instead (spec section 3).
 * @property opening the app that auto-launch opens, for the screen reader's announcement (rule 40).
 * @property closeRequested the screen should close; it tells the view model when it has.
 * @property menu the search options the field menu shows and writes.
 * @property privacyNote the web hand-off waiting for confirm or cancel, or null when nothing is waiting.
 * @property pendingCommand the slash command waiting for the confirmation dialog, or null (parity S12).
 */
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
