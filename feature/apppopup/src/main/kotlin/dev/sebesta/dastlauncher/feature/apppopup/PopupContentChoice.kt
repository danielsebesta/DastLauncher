package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * What one app's Row popup shows, as the user chose it (parity P9). The default is [hidden] empty: every block
 * shows. A block switched off is neither drawn nor loaded.
 */
@Immutable
data class PopupContentChoice(val hidden: Set<PopupContentBlock> = emptySet()) {
    val isDefault: Boolean get() = hidden.isEmpty()

    fun shows(block: PopupContentBlock): Boolean = block !in hidden

    /** The choice with [block] shown or hidden; hiding the last shown block is allowed, the popup keeps its header. */
    fun withVisible(block: PopupContentBlock, visible: Boolean): PopupContentChoice = copy(
        hidden = if (visible) hidden - block else hidden + block,
    )
}
