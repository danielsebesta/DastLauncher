package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSliderRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun IconLookGroup(state: SettingsUiState, onEvent: (SettingsEvent) -> Unit) {
    var choosingShape by rememberSaveable { mutableStateOf(false) }
    val appearance = state.appearance
    val enabled = !state.isLoading
    SettingsGroup(stringResource(R.string.settings_icon_look_heading)) {
        SettingsCardGroup {
            setting(SearchableSetting.IconShape) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_icon_shape_title),
                    value = stringResource(appearance.iconShape.label()),
                    onClick = { choosingShape = true },
                    enabled = enabled,
                )
            }
            iconTweakRows(appearance, enabled, onEvent)
        }
    }
    if (choosingShape) {
        IconShapeDialog(
            selected = appearance.iconShape,
            onApply = {
                choosingShape = false
                onEvent(SettingsEvent.IconShapeSelected(it))
            },
            onDismiss = { choosingShape = false },
        )
    }
}

private fun SettingsCardGroupScope.iconTweakRows(
    appearance: AppearanceSettings,
    enabled: Boolean,
    onEvent: (SettingsEvent) -> Unit,
) {
    setting(SearchableSetting.IconContrast) {
        SettingsSliderRow(
            title = stringResource(R.string.settings_icon_contrast_title),
            value = appearance.iconTweaks.contrastPercent,
            valueRange = 0..IconTweaks.MAX_CONTRAST_PERCENT,
            step = IconTweaks.CONTRAST_STEP_PERCENT,
            valueLabel = { stringResource(R.string.settings_wallpaper_dim_value, it) },
            onValueChangeFinished = {
                onEvent(SettingsEvent.IconTweaksChanged(appearance.iconTweaks.copy(contrastPercent = it)))
            },
            enabled = enabled,
        )
    }
    setting(SearchableSetting.IconInvert) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_icon_invert_title),
            summary = stringResource(R.string.settings_icon_invert_summary),
            checked = appearance.iconTweaks.invert,
            onCheckedChange = {
                onEvent(SettingsEvent.IconTweaksChanged(appearance.iconTweaks.copy(invert = it)))
            },
            enabled = enabled,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun IconLookGroupPreview() {
    DastLauncherTheme { SettingsPageColumn { IconLookGroup(state = SettingsPreviewData.icons, onEvent = {}) } }
}
