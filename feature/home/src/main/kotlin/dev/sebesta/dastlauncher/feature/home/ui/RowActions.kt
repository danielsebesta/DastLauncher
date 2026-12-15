package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.semantics.CustomAccessibilityAction
import dev.sebesta.dastlauncher.data.notifications.RowNotificationPreview

/** TalkBack's way to the preview choices, on the row itself (spec §5). */
internal fun previewActions(
    preview: RowNotificationPreview?,
    openLabel: String,
    dismissLabel: String,
    onOpen: (String) -> Unit,
    onDismiss: (String) -> Unit,
): List<CustomAccessibilityAction> = listOfNotNull(
    preview?.let { shown ->
        CustomAccessibilityAction(openLabel) {
            onOpen(shown.key)
            true
        }
    },
    preview?.takeIf { it.clearable }?.let { shown ->
        CustomAccessibilityAction(dismissLabel) {
            onDismiss(shown.key)
            true
        }
    },
)

/** TalkBack's way to dismiss a suggestion row, on the row itself (parity H5). */
internal fun suggestionActions(
    isSuggestion: Boolean,
    dismissLabel: String,
    onDismiss: () -> Unit,
): List<CustomAccessibilityAction> = if (isSuggestion) {
    listOf(
        CustomAccessibilityAction(dismissLabel) {
            onDismiss()
            true
        },
    )
} else {
    emptyList()
}
