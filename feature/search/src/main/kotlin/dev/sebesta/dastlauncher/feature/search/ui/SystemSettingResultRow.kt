package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * A device settings screen (search spec rule 11): a sliders icon where an app icon would be, the page's name and
 * "Settings" beneath it, as the device's own Settings app labels it. Tapping opens that page; [highlighted] marks the
 * best match (rule 31).
 */
@Composable
internal fun SystemSettingResultRow(
    row: SearchRow.SystemSetting,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val subtitle = row.subtitle
    val preview: (@Composable () -> Unit)? = if (subtitle == null) {
        null
    } else {
        { SystemSettingSource(subtitle) }
    }
    AppRow(
        label = row.label,
        onClick = onClick,
        icon = { SystemSettingIcon() },
        modifier = modifier.highlightedIf(highlighted),
        preview = preview,
        backdrop = Backdrop.Surface,
        contentPadding = SearchLayout.RowContentPadding,
        trailing = if (highlighted) ({ BestMatchMark() }) else null,
    )
}

@Composable
private fun SystemSettingSource(subtitle: String) {
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun SystemSettingIcon() {
    AppIconContainer {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.search_ic_tune),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun SystemSettingResultRowPreview() {
    SearchPreviewTheme {
        SystemSettingResultRow(
            row = SearchRow.SystemSetting("system-setting:wifi", "Wi-Fi", "Settings", null),
            highlighted = true,
            onClick = {},
        )
    }
}
