package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion

@Immutable
data class IconPickerModel(
    val selection: IconSelection = IconSelection.System,
    val packs: List<Pack> = emptyList(),
    val monogram: String = "",
    val adjustment: IconConversion = IconConversion.NEUTRAL,
) {
    @Immutable
    data class Pack(
        val packageName: String,
        val label: String,
        val themed: Boolean,
        val drawableName: String,
    )
}
