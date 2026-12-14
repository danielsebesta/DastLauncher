package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * What the icon picker draws for one entry. The host fills [packs] from the installed catalog;
 * the symbol grid is the bundled subset and does not depend on what is installed.
 */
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
