package dev.sebesta.dastlauncher.data.library

import dev.sebesta.dastlauncher.core.model.LauncherMode
import kotlinx.coroutines.flow.StateFlow

interface ActiveFocusMode {
    val mode: StateFlow<LauncherMode?>

    val tagModeId: StateFlow<String?>

    fun endTagMode()
}
