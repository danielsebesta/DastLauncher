package dev.sebesta.dastlauncher.data.icons.preset

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.icons.R

enum class IconSourcePreset(val id: String, @StringRes val labelRes: Int) {
    System("system", R.string.icon_source_preset_system),
    MaterialYou("material_you", R.string.icon_source_preset_material_you),
    MaterialSymbols("material_symbols", R.string.icon_source_preset_material_symbols),
    ;

    companion object {
        val catalog: List<IconSourcePreset> = entries

        fun fromId(id: String?): IconSourcePreset? = entries.firstOrNull { preset -> preset.id == id }
    }
}
