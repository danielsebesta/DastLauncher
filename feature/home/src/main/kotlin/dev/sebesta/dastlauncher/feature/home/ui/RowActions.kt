package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.notifications.RowNotificationPreview
import dev.sebesta.dastlauncher.feature.home.R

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

/** The visible dismiss button at a suggestion row's end (parity H5); the row's own tap still opens the app. */
@Composable
internal fun SuggestionDismissButton(app: AppEntry, environment: RowEnvironment, dismissLabel: String) {
    IconButton(onClick = { environment.onDismissSuggestion(app) }) {
        Icon(
            painter = painterResource(R.drawable.home_ic_close),
            contentDescription = dismissLabel,
            tint = DastTheme.onWallpaperColors.onWallpaperVariant,
        )
    }
}
