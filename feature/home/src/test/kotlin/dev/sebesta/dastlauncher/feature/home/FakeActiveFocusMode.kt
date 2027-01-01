package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.data.library.ActiveFocusMode
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeActiveFocusMode : ActiveFocusMode {
    var endedTagModes = 0
        private set

    override val mode = MutableStateFlow<LauncherMode?>(null)

    override val tagModeId = MutableStateFlow<String?>(null)

    override fun endTagMode() {
        endedTagModes++
        tagModeId.value = null
    }
}
