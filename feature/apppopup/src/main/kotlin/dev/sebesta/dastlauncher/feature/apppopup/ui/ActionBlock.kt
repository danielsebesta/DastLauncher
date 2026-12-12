package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.actionsPerRow
import dev.sebesta.dastlauncher.feature.apppopup.logic.isDestructive
import dev.sebesta.dastlauncher.feature.apppopup.logic.useActionList

@Composable
internal fun ActionBlock(
    items: List<ActionItem>,
    onAction: (SheetAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val list = useActionList(LocalDensity.current.fontScale)
    if (list) {
        Column(modifier.fillMaxWidth()) {
            for (item in items) {
                ActionListRow(item = item, onClick = { onAction(item.action) })
            }
        }
    } else {
        ActionGrid(items = items, onAction = onAction, modifier = modifier)
    }
}

@Composable
private fun ActionGrid(
    items: List<ActionItem>,
    onAction: (SheetAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val columns = actionsPerRow(windowSize().width)
    Column(modifier.fillMaxWidth().padding(horizontal = Spacing.Small, vertical = Spacing.Small)) {
        for (row in items.chunked(columns)) {
            Row(Modifier.fillMaxWidth()) {
                for (item in row) {
                    ActionCell(
                        item = item,
                        onClick = { onAction(item.action) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ActionCell(
    item: ActionItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = actionTint(item.action)
    Column(
        modifier = modifier
            .widthIn(min = PopupMetrics.ActionMinWidth)
            .heightIn(min = Sizes.MinTouchTarget)
            .clickable(onClickLabel = item.label, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button }
            .padding(Spacing.Small),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Icon(imageVector = item.icon, contentDescription = null, tint = tint)
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ActionListRow(
    item: ActionItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = actionTint(item.action)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .clickable(onClickLabel = item.label, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button }
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = item.icon, contentDescription = null, tint = tint)
        Text(
            text = item.label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = tint,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun actionTint(action: SheetAction): Color = if (action.isDestructive()) {
    MaterialTheme.colorScheme.error
} else {
    MaterialTheme.colorScheme.onSurface
}

@Preview
@Composable
private fun ActionBlockPreview() {
    DastLauncherTheme {
        ActionBlock(
            items = listOf(
                ActionItem(SheetAction.AppInfo, stringResource(R.string.apppopup_app_info), Icons.Filled.Info),
                ActionItem(SheetAction.Uninstall, stringResource(R.string.apppopup_uninstall), Icons.Filled.Delete),
            ),
            onAction = {},
        )
    }
}
