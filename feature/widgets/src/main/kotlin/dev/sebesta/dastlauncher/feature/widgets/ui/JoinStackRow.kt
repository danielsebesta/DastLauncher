package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetProviderInfo
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement

@Composable
internal fun JoinStackRow(widget: WidgetPlacement, info: AppWidgetProviderInfo?, onJoin: () -> Unit) {
    ListItem(
        modifier = Modifier.clip(MaterialTheme.shapes.large).clickable(
            onClickLabel = stringResource(R.string.widgets_action_add_to_stack),
            role = Role.Button,
            onClick = onJoin,
        ),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { WidgetThumbnail(info) },
        trailingContent = { Icon(imageVector = Icons.Outlined.Add, contentDescription = null) },
    ) { Text(text = widget.savedLabel) }
}
