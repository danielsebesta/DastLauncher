package dev.sebesta.dastlauncher.feature.settings.ui

import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont

/**
 * The four fonts the Font row offers (parity C7): the two bundled families, the platform font, and the file the user
 * picked. [font] is null for the picked file, which is a document rather than a family (parity C8).
 */
internal enum class FontChoice(val font: LauncherFont?) {
    Allo(LauncherFont.Allo),
    PlusJakartaSans(LauncherFont.PlusJakartaSans),
    System(LauncherFont.System),
    Custom(null),
}
