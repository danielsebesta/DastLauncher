package dev.sebesta.dastlauncher.feature.settings.ui

import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont

internal enum class FontChoice(val font: LauncherFont?) {
    Allo(LauncherFont.Allo),
    PlusJakartaSans(LauncherFont.PlusJakartaSans),
    System(LauncherFont.System),
    Custom(null),
}
