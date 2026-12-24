package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks

data class ShortcutLook(
    val shape: AppIconShape,
    val tweaks: IconTweaks,
    val ownColours: Boolean,
) {
    constructor(settings: AppearanceSettings) : this(settings.iconShape, settings.iconTweaks, settings.originalIcons)
}
