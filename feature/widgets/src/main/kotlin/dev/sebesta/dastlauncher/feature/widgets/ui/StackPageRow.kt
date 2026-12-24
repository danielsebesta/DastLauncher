package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetProviderInfo
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.LayersClear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.WidgetsEvent
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement

@Composable
internal fun StackPageRow(
    page: WidgetPlacement,
    info: AppWidgetProviderInfo?,
    position: Int,
    count: Int,
    onEvent: (WidgetsEvent) -> Unit,
) {
    val stacked = count > 1
    val belowTheName = LocalDensity.current.fontScale >= LARGE_TEXT
    val buttons: @Composable () -> Unit = { PageActions(page, position, count, onEvent) }
    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { WidgetThumbnail(info) },
        supportingContent = if (stacked) {
            {
                Column {
                    Text(text = stringResource(R.string.widgets_stack_page, position + 1, count))
                    if (belowTheName) buttons()
                }
            }
        } else {
            null
        },
        trailingContent = buttons.takeIf { stacked && !belowTheName },
    ) { Text(text = page.savedLabel) }
}

@Composable
private fun PageActions(page: WidgetPlacement, position: Int, count: Int, onEvent: (WidgetsEvent) -> Unit) {
    val name = page.savedLabel
    Row {
        RowAction(Icons.Outlined.ArrowUpward, R.string.widgets_action_move_up, name, position > 0) {
            onEvent(WidgetsEvent.StackPageMoved(page.uuid, -1))
        }
        RowAction(Icons.Outlined.ArrowDownward, R.string.widgets_action_move_down, name, position < count - 1) {
            onEvent(WidgetsEvent.StackPageMoved(page.uuid, 1))
        }
        RowAction(Icons.Outlined.LayersClear, R.string.widgets_action_remove_from_stack, name) {
            onEvent(WidgetsEvent.WidgetRemoveFromStackRequested(page.uuid))
        }
    }
}

@Composable
private fun RowAction(icon: ImageVector, label: Int, name: String, enabled: Boolean = true, onClick: () -> Unit) {
    val spoken = stringResource(label) + ", " + name
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.semantics { contentDescription = spoken }) {
        Icon(imageVector = icon, contentDescription = null)
    }
}

private const val LARGE_TEXT = 1.5f
