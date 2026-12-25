package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperCardSurface
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightMetrics
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetRecovery
import dev.sebesta.dastlauncher.data.widgets.WidgetRecoveryAction
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement

@Composable
internal fun WidgetRecoveryCard(
    recovery: WidgetRecovery,
    label: String,
    onAction: (WidgetRecoveryAction) -> Unit,
    modifier: Modifier = Modifier,
    heightDp: Int = 0,
) {
    WallpaperCardSurface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = heightDp.coerceAtLeast(0).dp)
            .semantics { isTraversalGroup = true },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(Spacing.Small),
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.Small, vertical = Spacing.ExtraSmall)
                    .semantics(mergeDescendants = true) {},
            ) {
                Text(text = label, style = MaterialTheme.typography.titleMedium)
                recovery.statusRes()?.let { status ->
                    Text(
                        text = stringResource(status),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (recovery.actions.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.End),
                ) {
                    recovery.actions.forEach { action ->
                        TextButton(onClick = { onAction(action) }) {
                            Text(text = stringResource(action.labelRes()))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun widgetLabel(placement: WidgetPlacement): String = if (placement.profileKind == WidgetProfileKind.Work) {
    stringResource(R.string.widgets_label_work, placement.savedLabel)
} else {
    placement.savedLabel
}

internal fun WidgetPlacement.savedHeightDp(): Int = heightDp.takeIf { it > 0 } ?: WidgetHeightMetrics.FLOOR_HEIGHT_DP

@StringRes
private fun WidgetRecovery.statusRes(): Int? = when (this) {
    WidgetRecovery.SetUp -> R.string.widgets_not_set_up
    WidgetRecovery.AppNotInstalled -> R.string.widgets_app_not_installed
    WidgetRecovery.WidgetUnavailable -> R.string.widgets_unavailable
    WidgetRecovery.CouldNotLoad -> R.string.widgets_could_not_load
    WidgetRecovery.Updating -> R.string.widgets_updating
    else -> null
}

@StringRes
private fun WidgetRecoveryAction.labelRes(): Int = when (this) {
    WidgetRecoveryAction.SetUp -> R.string.widgets_set_up
    WidgetRecoveryAction.Remove -> R.string.widgets_action_remove
    WidgetRecoveryAction.Replace -> R.string.widgets_unavailable_replace
    WidgetRecoveryAction.Reload -> R.string.widgets_reload
}

@Preview(widthDp = 360)
@Composable
private fun WidgetRecoveryCardPreview() {
    DastLauncherTheme {
        WidgetRecoveryCard(
            recovery = WidgetRecovery.SetUp,
            label = "Weather",
            onAction = {},
            heightDp = PREVIEW_HEIGHT_DP,
        )
    }
}

private const val PREVIEW_HEIGHT_DP = 144
