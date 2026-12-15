package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.settings.ThemePreset

/**
 * Every theme by name with its accent as a swatch: the direct way to any card of the carousel, and the non-gesture
 * alternative to swiping through them. The row of the card in view is marked selected.
 */
@Composable
internal fun ThemePresetList(
    selected: ThemePreset,
    onShow: (ThemePreset) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    SettingsCardGroup(modifier) {
        unindexed(ThemePreset.entries) { preset ->
            val isSelected = preset == selected
            SettingsNavigationRow(
                title = stringResource(preset.label()),
                onClick = { onShow(preset) },
                modifier = Modifier.semantics { this.selected = isSelected },
                enabled = enabled,
                leadingContent = { PresetSwatch(preset) },
                showChevron = false,
                trailingContent = if (isSelected) {
                    { Icon(imageVector = Icons.Filled.Check, contentDescription = null) }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun PresetSwatch(preset: ThemePreset) {
    Box(
        modifier = Modifier
            .size(Sizes.RowIcon)
            .clip(CircleShape)
            .background(preset.appearance.accent.previewSeed())
            .clearAndSetSemantics {},
    )
}

@Preview(widthDp = 360)
@Composable
private fun ThemePresetListPreview() {
    DastLauncherTheme { ThemePresetList(selected = ThemePreset.Midnight, onShow = {}) }
}
