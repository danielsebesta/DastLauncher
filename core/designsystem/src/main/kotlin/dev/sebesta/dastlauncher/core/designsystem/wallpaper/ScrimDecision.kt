package dev.sebesta.dastlauncher.core.designsystem.wallpaper

private const val MINIMUM_CONTRAST_RATIO = 4.5

internal enum class ScrimDecision {
    None,

    Adaptive,

    Fixed,
    ;

    val required: Boolean
        get() = this != None
}

internal fun wallpaperScrim(wallpaperColor: SrgbColor?, textColor: SrgbColor): ScrimDecision {
    wallpaperColor ?: return ScrimDecision.Fixed
    return if (contrastRatio(wallpaperColor, textColor) < MINIMUM_CONTRAST_RATIO) {
        ScrimDecision.Adaptive
    } else {
        ScrimDecision.None
    }
}
