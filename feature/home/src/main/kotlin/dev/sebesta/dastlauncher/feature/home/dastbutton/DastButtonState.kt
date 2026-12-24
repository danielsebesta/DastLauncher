package dev.sebesta.dastlauncher.feature.home.dastbutton

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.DastButtonAction

@Immutable
data class DastButtonState(
    val tap: DastButtonAction = DastButtonAction.Search,
    val swipeUp: DastButtonAction = DastButtonAction.Camera,
    val torchOn: Boolean = false,
    val tapApp: AppEntry? = null,
    val swipeApp: AppEntry? = null,
    val choices: List<DastButtonAction> = DastButtonAction.Fixed,
    val showLogo: Boolean = false,
    val canBeChanged: Boolean = true,
) {
    companion object {
        val SearchInList = DastButtonState(
            tap = DastButtonAction.Search,
            swipeUp = DastButtonAction.Nothing,
            canBeChanged = false,
        )
    }
}
