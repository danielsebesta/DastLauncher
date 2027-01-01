package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class SheetExit(private val owner: SheetExit? = null) {
    var released by mutableStateOf(false)

    var openSheets by mutableIntStateOf(0)
        private set

    val leaving: Boolean get() = released || owner?.leaving == true

    fun opened() {
        openSheets++
        owner?.opened()
    }

    fun closed() {
        openSheets--
        owner?.closed()
    }
}

internal val LocalSheetExit = compositionLocalOf<SheetExit?> { null }
