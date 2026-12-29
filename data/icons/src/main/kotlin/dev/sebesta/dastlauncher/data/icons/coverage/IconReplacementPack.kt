package dev.sebesta.dastlauncher.data.icons.coverage

import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem

data class IconReplacementPack(
    val packageName: String,
    val label: String,
    val icons: List<IconPickerItem.PackDrawable>,
)
