package dev.sebesta.dastlauncher.feature.settings

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset

internal fun selectedIconSourcePreset(
    selectedPackages: List<String>,
    themedIcons: Boolean,
    materialSymbolsDefault: Boolean = false,
): IconSourcePreset? {
    if (selectedPackages.isNotEmpty()) return null
    if (materialSymbolsDefault) return IconSourcePreset.MaterialSymbols
    return if (themedIcons) IconSourcePreset.MaterialYou else IconSourcePreset.System
}

@StringRes
internal fun IconSourcePreset.pickerSummaryRes(): Int = when (this) {
    IconSourcePreset.System -> R.string.settings_icon_pack_system_summary
    IconSourcePreset.MaterialYou -> R.string.settings_icon_pack_preset_material_you_summary
    IconSourcePreset.MaterialSymbols -> R.string.settings_icon_pack_preset_material_symbols_summary
}
