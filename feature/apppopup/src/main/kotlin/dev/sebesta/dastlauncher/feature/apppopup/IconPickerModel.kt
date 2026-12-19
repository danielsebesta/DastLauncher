package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class IconPickerModel(
    val selection: IconSelection = IconSelection.System,
    val packs: List<Pack> = emptyList(),
    val monogram: String = "",
) {
    @Immutable
    data class Pack(
        val packageName: String,
        val label: String,
        val themed: Boolean,
        val drawableName: String,
    )
}
