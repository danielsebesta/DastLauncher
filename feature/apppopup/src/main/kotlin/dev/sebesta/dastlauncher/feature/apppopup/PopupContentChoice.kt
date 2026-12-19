package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class PopupContentChoice(val hidden: Set<PopupContentBlock> = emptySet()) {
    val isDefault: Boolean get() = hidden.isEmpty()

    fun shows(block: PopupContentBlock): Boolean = block !in hidden

    fun withVisible(block: PopupContentBlock, visible: Boolean): PopupContentChoice = copy(
        hidden = if (visible) hidden - block else hidden + block,
    )
}
