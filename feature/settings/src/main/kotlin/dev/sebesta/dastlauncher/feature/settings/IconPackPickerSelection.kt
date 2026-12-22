package dev.sebesta.dastlauncher.feature.settings

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset

internal fun selectedIconSourcePreset(
    selectedPackages: List<String>,
    materialSymbolsDefault: Boolean = false,
): IconSourcePreset? {
    if (selectedPackages.isNotEmpty()) return null
    return if (materialSymbolsDefault) IconSourcePreset.MaterialSymbols else IconSourcePreset.MaterialYou
}

@StringRes
internal fun IconSourcePreset.pickerSummaryRes(): Int = when (this) {
    IconSourcePreset.MaterialYou -> R.string.settings_icon_pack_preset_material_you_summary
    IconSourcePreset.MaterialSymbols -> R.string.settings_icon_pack_preset_material_symbols_summary
}
