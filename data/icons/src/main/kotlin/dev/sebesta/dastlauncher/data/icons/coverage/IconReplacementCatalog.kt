package dev.sebesta.dastlauncher.data.icons.coverage

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem

interface IconReplacementCatalog {
    suspend fun replacementsFor(
        target: IconReplacementTarget,
        listedApps: List<IconReplacementTarget>,
    ): IconReplacements

    suspend fun image(
        icon: IconPickerItem.PackDrawable,
        sizePx: Int,
        shape: AppIconShape,
    ): IconReplacementImage?
}
