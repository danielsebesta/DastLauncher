package dev.sebesta.dastlauncher.core.testing

import androidx.compose.ui.unit.LayoutDirection

/** The seed [ScreenshotVariant.SeedColour] records in: a warm red, far in hue from the default blue seed. */
private const val SEED_COLOUR_ARGB: Long = 0xFFB3261E

/**
 * The conditions a scene is recorded in, shared by every module's screenshot tests.
 *
 * This is the superset of the variants modules recorded before the harness was shared: each module selects the
 * subset it records in its parameter list. [LowContrast] is the one variant with no condition of its own beyond
 * light, LTR and 1x: the wallpaper it stands for is each module's fixture, so modules map it (and [Dark]) to
 * their dark and busy stand-in wallpapers.
 *
 * [DarkFontScale200] is the combination the WP-5 audit found missing: dark theme at 200 % font scale.
 * [SeedColour] carries [seedColorArgb], a fixed seed far from the default seed's hue; a module applies it only
 * if its test wrapper maps the value to its theme's seed (designsystem does, through its preview theme). Every
 * other variant leaves [seedColorArgb] null, meaning "the module's default seed", so existing lists are unchanged.
 */
enum class ScreenshotVariant(
    val darkTheme: Boolean,
    val fontScale: Float,
    val layoutDirection: LayoutDirection,
    val pitchBlack: Boolean = false,
    val reducedMotion: Boolean = false,
    val seedColorArgb: Long? = null,
) {
    Light(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    Dark(darkTheme = true, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    FontScale200(darkTheme = false, fontScale = 2f, layoutDirection = LayoutDirection.Ltr),
    Rtl(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Rtl),
    ReducedMotion(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr, reducedMotion = true),
    PureBlack(darkTheme = true, fontScale = 1f, layoutDirection = LayoutDirection.Ltr, pitchBlack = true),
    LowContrast(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    DarkFontScale200(darkTheme = true, fontScale = 2f, layoutDirection = LayoutDirection.Ltr),
    SeedColour(
        darkTheme = false,
        fontScale = 1f,
        layoutDirection = LayoutDirection.Ltr,
        seedColorArgb = SEED_COLOUR_ARGB,
    ),
}
