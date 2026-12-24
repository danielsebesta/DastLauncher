package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily

fun launcherFontFamily(font: LauncherFont): FontFamily = when (font) {
    LauncherFont.Allo -> AlloFamilies.label
    LauncherFont.PlusJakartaSans -> PlusJakartaFamilies.label
    LauncherFont.System -> FontFamily.Default
}

fun customFontFamily(): FontFamily? = CustomFontState.file?.let { FontFamily(Font(it)) }
