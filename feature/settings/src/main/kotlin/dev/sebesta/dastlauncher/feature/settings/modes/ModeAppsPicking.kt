package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.LauncherMode

internal class ModeAppsPicking(
    val list: ModeAppList,
    val mode: LauncherMode,
    val onPicked: (LauncherMode) -> Unit,
) {
    fun next(mode: LauncherMode): ModeAppsPicking = ModeAppsPicking(list, mode, onPicked)
}
