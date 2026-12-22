package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId

@Immutable
internal data class FavouritePickerState(
    val suggestions: List<FavouritePickerRow> = emptyList(),
    val sections: List<FavouritePickerSection> = emptyList(),
    val query: String = "",
    val selectedCount: Int = 0,
    val isLoading: Boolean = true,
    val isDone: Boolean = false,
) {
    val isUnavailable: Boolean get() = !isLoading && sections.isEmpty() && query.isEmpty()

    val rows: List<FavouritePickerRow> get() = sections.flatMap { it.rows }
}

@Immutable
internal data class FavouritePickerSection(
    val label: String,
    val rows: List<FavouritePickerRow>,
)

@Immutable
internal data class FavouritePickerRow(
    val id: AppEntryId,
    val label: String,
    val isSelected: Boolean,
)
