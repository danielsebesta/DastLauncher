package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.settings.ThemePreset
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * Low enough that the list under the card shows three or four themes on a phone. The miniature home is drawn at a
 * fixed font scale, so only the name and Apply button below it grow with the system font.
 */
private val ThemePreviewHeight = 152.dp

/** One carousel card: the preset's miniature home over its name and Apply button. */
@Composable
internal fun ThemePresetCard(
    preset: ThemePreset,
    onApply: (ThemePreset) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val name = stringResource(preset.label())
    val applyDescription = stringResource(R.string.settings_themes_apply_theme, name)
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            ThemePresetPreview(
                appearance = preset.appearance,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ThemePreviewHeight),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Button(
                    onClick = { onApply(preset) },
                    enabled = enabled,
                    modifier = Modifier.semantics { contentDescription = applyDescription },
                ) {
                    Text(text = stringResource(R.string.settings_themes_apply))
                }
            }
        }
    }
}

@Preview(widthDp = 320)
@Composable
private fun ThemePresetCardPreview() {
    DastLauncherTheme {
        ThemePresetCard(preset = ThemePreset.Calm, onApply = {})
    }
}
