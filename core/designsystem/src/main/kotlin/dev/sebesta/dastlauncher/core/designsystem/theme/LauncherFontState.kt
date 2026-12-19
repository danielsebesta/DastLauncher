package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object LauncherFontState {
    var font: LauncherFont by mutableStateOf(LauncherFont.Allo)
}
