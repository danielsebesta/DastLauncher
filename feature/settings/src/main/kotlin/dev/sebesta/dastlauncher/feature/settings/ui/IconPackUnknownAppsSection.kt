package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

private const val OWN_ICON_CORNER_FRACTION = 0.3f

@Composable
internal fun ColumnScope.UnknownAppIconFallbackSection(
    selected: UnknownAppIconFallback,
    enabled: Boolean,
    onEvent: (SettingsEvent) -> Unit,
) {
    SectionHeader(
        text = stringResource(R.string.settings_unknown_app_icons_heading),
        backdrop = Backdrop.Surface,
    )
    SettingsCardGroup {
        UnknownAppIconFallback.entries.forEach { fallback ->
            setting(fallback.searchEntry()) {
                UnknownAppFallbackRow(
                    fallback = fallback,
                    selected = selected == fallback,
                    enabled = enabled,
                    onClick = { onEvent(SettingsEvent.UnknownAppIconFallbackSelected(fallback)) },
                )
            }
        }
    }
}

private fun UnknownAppIconFallback.searchEntry(): SearchableSetting = when (this) {
    UnknownAppIconFallback.AppIcon -> SearchableSetting.UnknownAppOwnIcon
    UnknownAppIconFallback.Monogram -> SearchableSetting.UnknownAppMonogram
    UnknownAppIconFallback.Ring -> SearchableSetting.UnknownAppRing
}

@Composable
private fun UnknownAppFallbackRow(
    fallback: UnknownAppIconFallback,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val (label, summary) = when (fallback) {
        UnknownAppIconFallback.AppIcon -> stringResource(R.string.settings_unknown_app_icon_own) to
            stringResource(R.string.settings_unknown_app_icon_own_summary)

        UnknownAppIconFallback.Monogram -> stringResource(R.string.settings_unknown_app_icon_monogram) to
            stringResource(R.string.settings_unknown_app_icon_monogram_summary)

        UnknownAppIconFallback.Ring -> stringResource(R.string.settings_unknown_app_icon_ring) to
            stringResource(R.string.settings_unknown_app_icon_ring_summary)
    }
    ListItem(
        onClick = onClick,
        enabled = enabled,
        leadingContent = {
            when (fallback) {
                UnknownAppIconFallback.AppIcon -> UnknownAppOwnIconPreview()
                UnknownAppIconFallback.Monogram -> UnknownAppMonogramPreview()
                UnknownAppIconFallback.Ring -> UnknownAppRingPreview()
            }
        },
        trailingContent = { RadioButton(selected = selected, onClick = null) },
        supportingContent = { Text(summary) },
        verticalAlignment = Alignment.CenterVertically,
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
        ),
    ) { Text(text = label) }
}

@Composable
internal fun UnknownAppMonogramPreview(modifier: Modifier = Modifier) {
    Text(
        text = "Ab",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.titleMedium,
        modifier = modifier.size(Sizes.AppIconSmall),
    )
}

@Composable
internal fun UnknownAppOwnIconPreview(modifier: Modifier = Modifier) {
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    val size = Sizes.AppIconSmall
    Canvas(modifier.size(size)) {
        val stroke = size.toPx() * 0.09f
        val inset = size.toPx() * 0.2f
        val side = size.toPx() - 2f * inset
        drawRoundRect(
            color = tint,
            topLeft = Offset(inset, inset),
            size = Size(side, side),
            cornerRadius = CornerRadius(side * OWN_ICON_CORNER_FRACTION),
            style = Stroke(width = stroke),
        )
    }
}

@Composable
internal fun UnknownAppRingPreview(modifier: Modifier = Modifier) {
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    val size = Sizes.AppIconSmall
    Canvas(modifier.size(size)) {
        val stroke = size.toPx() * 0.09f
        val inset = size.toPx() * 0.22f
        val center = Offset(size.toPx() / 2f, size.toPx() / 2f)
        val radius = size.toPx() / 2f - inset
        drawCircle(color = tint, center = center, radius = radius, style = Stroke(width = stroke))
    }
}

@Preview
@Composable
private fun UnknownAppRingPreviewPreview() {
    DastLauncherTheme { UnknownAppRingPreview() }
}

@Preview
@Composable
private fun UnknownAppOwnIconPreviewPreview() {
    DastLauncherTheme { UnknownAppOwnIconPreview() }
}
