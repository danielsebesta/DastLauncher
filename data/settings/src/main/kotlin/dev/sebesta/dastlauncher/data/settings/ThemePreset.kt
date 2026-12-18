package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode

/**
 * A ready-made look: one [AppearanceSettings] value the Themes page can preview and apply in one tap (parity C13).
 * The catalogue stores no new setting; applying a preset writes the same fields the Appearance rows write. No
 * preset carries a custom font, and applying one preserves the font file the user picked (see
 * [SettingsRepository.setAppearance]); removing that font stays an explicit Appearance choice.
 */
enum class ThemePreset(val appearance: AppearanceSettings) {
    Calm(
        appearance = AppearanceSettings(
            theme = ThemeMode.Light,
            accent = AccentSource.Preset("Teal"),
            homeDimPercent = 0,
            iconShape = AppIconShape.System,
            font = LauncherFont.Allo,
            fontSize = FontSize.Default,
            themedIcons = false,
            materialSymbolsDefault = false,
            unknownAppIconFallback = UnknownAppIconFallback.AppIcon,
        ),
    ),
    Midnight(
        appearance = AppearanceSettings(
            theme = ThemeMode.PureBlack,
            accent = AccentSource.Preset("Violet"),
            homeDimPercent = 20,
            iconShape = AppIconShape.Circle,
            font = LauncherFont.Allo,
            fontSize = FontSize.Default,
            themedIcons = true,
            materialSymbolsDefault = false,
            unknownAppIconFallback = UnknownAppIconFallback.AppIcon,
        ),
    ),
    Paper(
        appearance = AppearanceSettings(
            theme = ThemeMode.Light,
            accent = AccentSource.Preset("Amber"),
            homeDimPercent = 10,
            iconShape = AppIconShape.Squircle,
            font = LauncherFont.System,
            fontSize = FontSize.Small,
            themedIcons = false,
            materialSymbolsDefault = false,
            unknownAppIconFallback = UnknownAppIconFallback.AppIcon,
        ),
    ),
    Sunset(
        appearance = AppearanceSettings(
            theme = ThemeMode.Dark,
            accent = AccentSource.Preset("Orange"),
            homeDimPercent = 30,
            iconShape = AppIconShape.RoundedSquare,
            font = LauncherFont.Allo,
            fontSize = FontSize.Large,
            themedIcons = true,
            materialSymbolsDefault = false,
            unknownAppIconFallback = UnknownAppIconFallback.Monogram,
        ),
    ),
    Forest(
        appearance = AppearanceSettings(
            theme = ThemeMode.System,
            accent = AccentSource.Preset("Green"),
            homeDimPercent = 15,
            iconShape = AppIconShape.Pebble,
            font = LauncherFont.Allo,
            fontSize = FontSize.Default,
            themedIcons = true,
            materialSymbolsDefault = false,
            unknownAppIconFallback = UnknownAppIconFallback.AppIcon,
        ),
    ),
    Mono(
        appearance = AppearanceSettings(
            theme = ThemeMode.Dark,
            accent = AccentSource.Preset("Blue"),
            homeDimPercent = 0,
            iconShape = AppIconShape.Square,
            font = LauncherFont.System,
            fontSize = FontSize.Small,
            themedIcons = false,
            materialSymbolsDefault = true,
            unknownAppIconFallback = UnknownAppIconFallback.Ring,
        ),
    ),
}
