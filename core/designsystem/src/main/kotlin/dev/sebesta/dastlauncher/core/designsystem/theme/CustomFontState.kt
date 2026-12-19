package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File

object CustomFontState {
    var file: File? by mutableStateOf(null)
}
