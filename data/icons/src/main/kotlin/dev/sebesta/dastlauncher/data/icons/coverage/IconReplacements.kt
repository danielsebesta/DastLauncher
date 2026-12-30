package dev.sebesta.dastlauncher.data.icons.coverage

import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem

data class IconReplacements(
    val suggested: List<IconPickerItem.PackDrawable> = emptyList(),
    val packs: List<IconReplacementPack> = emptyList(),
)
