package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.actionsPerRow
import dev.sebesta.dastlauncher.feature.apppopup.logic.isDestructive
import dev.sebesta.dastlauncher.feature.apppopup.logic.useActionList

/** A grid label may wrap onto two lines; a single longest word must still fit the cell (no ellipsis). */
private const val ACTION_LABEL_MAX_LINES = 2

/** Below this many columns a grid cell is narrower than its icon plus label, so the actions become a list. */
private const val ACTION_GRID_MIN_COLUMNS = 2

@Composable
internal fun ActionBlock(
    items: List<ActionItem>,
    onAction: (SheetAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val list = useActionList(LocalDensity.current.fontScale)
    if (list) {
        ActionList(items = items, onAction = onAction, modifier = modifier)
    } else {
        ActionGrid(items = items, onAction = onAction, modifier = modifier)
    }
}

@Composable
private fun ActionList(
    items: List<ActionItem>,
    onAction: (SheetAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        for (item in items) {
            ActionListRow(item = item, onClick = { onAction(item.action) })
        }
    }
}

@Composable
private fun ActionGrid(
    items: List<ActionItem>,
    onAction: (SheetAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val maxColumns = actionsPerRow(windowSize().width)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val gridPaddingPx = with(LocalDensity.current) { Spacing.Small.roundToPx() }
        val availableWidthPx = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth - gridPaddingPx * 2).coerceAtLeast(0)
        } else {
            0
        }
        val columns = rememberGridColumns(items = items, maxColumns = maxColumns, availableWidthPx = availableWidthPx)
        if (columns == null) {
            ActionList(items = items, onAction = onAction)
        } else {
            Column(Modifier.fillMaxWidth().padding(horizontal = Spacing.Small, vertical = Spacing.Small)) {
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
    }
}

/**
 * The largest column count, up to [maxColumns], in which every label fits [ACTION_LABEL_MAX_LINES] lines at the
 * cell width [availableWidthPx] allows; `null` when even [ACTION_GRID_MIN_COLUMNS] columns would ellipsise a
 * label, so the caller shows a list instead. An unbounded width keeps [maxColumns], as before measurement existed.
 */
@Composable
private fun rememberGridColumns(items: List<ActionItem>, maxColumns: Int, availableWidthPx: Int): Int? {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelMedium
    val cellPaddingPx = with(LocalDensity.current) { Spacing.Small.roundToPx() }
    val labels = items.map { it.label }
    return remember(labels, maxColumns, availableWidthPx, style, cellPaddingPx) {
        if (availableWidthPx <= 0) {
            maxColumns
        } else {
            (maxColumns downTo ACTION_GRID_MIN_COLUMNS).firstOrNull { columns ->
                val textWidthPx = (availableWidthPx / columns - cellPaddingPx * 2).coerceAtLeast(0)
                labels.all { label -> measurer.fitsCell(label = label, style = style, textWidthPx = textWidthPx) }
            }
        }
    }
}

/**
 * True when [label] fits [ACTION_LABEL_MAX_LINES] lines at [textWidthPx] and no single word needs breaking:
 * a too-long word otherwise wraps mid-word instead of ellipsising, which reads just as badly.
 */
private fun TextMeasurer.fitsCell(label: String, style: TextStyle, textWidthPx: Int): Boolean {
    val fitsTwoLines = !measure(
        text = label,
        style = style,
        maxLines = ACTION_LABEL_MAX_LINES,
        overflow = TextOverflow.Ellipsis,
        constraints = Constraints(maxWidth = textWidthPx),
    ).hasVisualOverflow
    val wordsFitUnbroken = label.split(' ').filter { it.isNotBlank() }.all { word ->
        !measure(
            text = word,
            style = style,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            constraints = Constraints(maxWidth = textWidthPx),
        ).hasVisualOverflow
    }
    return fitsTwoLines && wordsFitUnbroken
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
            maxLines = ACTION_LABEL_MAX_LINES,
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
            maxLines = ACTION_LABEL_MAX_LINES,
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
