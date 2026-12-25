package dev.sebesta.dastlauncher.feature.settings.hiddenapps

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR

@Composable
internal fun HiddenAppRow(
    item: HiddenAppItem,
    onChoose: () -> Unit,
    onUnhide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.settings_hidden_apps_change_level),
                onClick = onChoose,
            )
            .heightIn(min = Sizes.AppRowMinHeight)
            .padding(start = Spacing.Large, end = Spacing.Small, top = Spacing.Small, bottom = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(
            id = item.id,
            label = item.label,
            size = Sizes.AppIconSmall,
            badge = if (item.isWork) {
                { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
            } else {
                null
            },
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = item.label,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.summary(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onUnhide) {
            Icon(
                imageVector = Icons.Outlined.Visibility,
                contentDescription = stringResource(R.string.settings_hidden_apps_unhide, item.label),
            )
        }
    }
}

@Composable
private fun HiddenAppItem.summary(): String {
    val level = stringResource(
        if (level == HiddenLevel.Never) {
            R.string.settings_hidden_apps_level_never
        } else {
            R.string.settings_hidden_apps_level_search_only
        },
    )
    return if (isWork) stringResource(R.string.settings_hidden_apps_summary_work, level) else level
}

@Preview(widthDp = 360)
@Composable
private fun HiddenAppRowPreview() {
    DastLauncherTheme {
        HiddenAppRow(item = HiddenAppsPreviewData.apps[2], onChoose = {}, onUnhide = {})
    }
}
