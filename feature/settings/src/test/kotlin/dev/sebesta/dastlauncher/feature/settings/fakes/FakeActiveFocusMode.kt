package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.data.library.ActiveFocusMode
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeActiveFocusMode : ActiveFocusMode {
    override val mode = MutableStateFlow<LauncherMode?>(null)

    override val tagModeId = MutableStateFlow<String?>(null)

    override fun endTagMode() {
        tagModeId.value = null
    }
}
