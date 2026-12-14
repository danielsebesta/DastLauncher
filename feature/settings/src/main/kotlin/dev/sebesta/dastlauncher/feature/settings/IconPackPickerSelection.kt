package dev.sebesta.dastlauncher.feature.settings

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset

/**
 * Derives which built-in preset row is selected from the stored global pack list and themed-icons switch.
 *
 * - Empty packs + themed off → [IconSourcePreset.System]
 * - Empty packs + themed on → [IconSourcePreset.MaterialYou]
 * - Any pack package stored → no preset (an installed pack row is selected)
 *
 * [IconSourcePreset.MaterialSymbols] is not offered in the picker yet: there is no global symbols-default store,
 * and the automatic per-app choice source always returns Automatic, so a Symbols row could neither apply nor stay
 * selected. It joins the picker when loader-backed global default exists.
 */
internal fun selectedIconSourcePreset(
    selectedPackages: List<String>,
    themedIcons: Boolean,
): IconSourcePreset? {
    if (selectedPackages.isNotEmpty()) return null
    return if (themedIcons) IconSourcePreset.MaterialYou else IconSourcePreset.System
}

@StringRes
internal fun IconSourcePreset.pickerSummaryRes(): Int = when (this) {
    IconSourcePreset.System -> R.string.settings_icon_pack_system_summary
    IconSourcePreset.MaterialYou -> R.string.settings_icon_pack_preset_material_you_summary
    IconSourcePreset.MaterialSymbols -> R.string.settings_icon_pack_preset_material_symbols_summary
}
