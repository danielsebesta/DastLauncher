package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class SheetExit {
    var leaving by mutableStateOf(false)

    var openSheets by mutableIntStateOf(0)
}

internal val LocalSheetExit = compositionLocalOf<SheetExit?> { null }
