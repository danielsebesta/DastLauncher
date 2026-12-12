package dev.sebesta.dastlauncher.feature.apppopup.logic

import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState

/** Which of the popup's blocks have something to show. Header and "More options" are always there. */
internal data class RowPopupBlocks(
    val stateLine: StateLine?,
    val widget: Boolean,
    val notifications: List<RowNotification>,
    val shortcuts: ShortcutSection,
) {
    /** The "Nothing to show" line stands in for blocks 3 to 5, and a state line already explains an empty card. */
    val isEmpty: Boolean
        get() = stateLine == null && !widget && notifications.isEmpty() && shortcuts == ShortcutSection.Hidden
}

internal fun RowPopupUiState.blocks(hasWidgetSlot: Boolean): RowPopupBlocks = RowPopupBlocks(
    stateLine = content.stateLine(),
    widget = hasWidgetSlot && content.showsWidget(),
    // A Private Space app's popup keeps its notifications (rule 58); only paused work apps lose them.
    notifications = if (content.workPaused) emptyList() else notifications,
    shortcuts = content.shortcutSection(),
)
