package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.data.icons.coverage.IconReplacementImage
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem

internal typealias IconReplacementLoader =
    suspend (icon: IconPickerItem.PackDrawable, sizePx: Int, shape: AppIconShape) -> IconReplacementImage?
