package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.semantics.CustomAccessibilityAction
import dev.sebesta.dastlauncher.data.notifications.RowNotificationPreview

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
