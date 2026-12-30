package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.ConnectedButtonGroup
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun ListDensitySetting(
    density: ListDensity,
    onSelect: (ListDensity) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier.padding(Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Text(
            text = stringResource(R.string.settings_list_density_title),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        ConnectedButtonGroup(
            options = ListDensity.entries,
            selected = density,
            onSelect = onSelect,
            label = { stringResource(it.label()) },
            enabled = enabled,
            compact = true,
        )
    }
}

private fun ListDensity.label() = when (this) {
    ListDensity.Compact -> R.string.settings_density_compact
    ListDensity.Normal -> R.string.settings_density_normal
    ListDensity.Large -> R.string.settings_density_large
}

@Preview(widthDp = 360)
@Composable
private fun ListDensitySettingPreview() {
    DastLauncherTheme { ListDensitySetting(ListDensity.Normal, onSelect = {}) }
}
