package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState

@Immutable
data class HomeRowPopup(
    val app: AppEntry,
    val bounds: SourceBounds,
    val ui: RowPopupUiState,
) {
    override fun toString(): String = "HomeRowPopup(ui=$ui)"
}
