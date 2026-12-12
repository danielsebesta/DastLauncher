package dev.sebesta.dastlauncher.core.designsystem.wallpaper

private const val MINIMUM_CONTRAST_RATIO = 4.5

internal enum class ScrimDecision {
    /** Contrast is at least 4.5:1. */
    None,

    /** A wallpaper colour is present and contrast against it is below 4.5:1. */
    Adaptive,

    /** The wallpaper reported no colours. */
    Fixed,
    ;

    val required: Boolean
        get() = this != None
}

/**
 * Decides whether [textColor] drawn on [wallpaperColor] needs a scrim.
 *
 * A null [wallpaperColor] means the wallpaper reported no colours, which is always [ScrimDecision.Fixed].
 * Otherwise the result is [ScrimDecision.Adaptive] below 4.5:1 and [ScrimDecision.None] at 4.5:1 or above.
 */
internal fun wallpaperScrim(wallpaperColor: SrgbColor?, textColor: SrgbColor): ScrimDecision {
    wallpaperColor ?: return ScrimDecision.Fixed
    return if (contrastRatio(wallpaperColor, textColor) < MINIMUM_CONTRAST_RATIO) {
        ScrimDecision.Adaptive
    } else {
        ScrimDecision.None
    }
}
