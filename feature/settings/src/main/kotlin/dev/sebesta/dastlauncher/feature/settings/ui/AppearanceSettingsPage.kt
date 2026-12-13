package dev.sebesta.dastlauncher.feature.settings.ui

import android.os.Build
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSliderRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

/**
 * The Appearance rows this version can apply (customisation spec section 4, in its order). The sample pane, the
 * wallpaper-colour and slider parts of the colour picker, clock, density and icon pack rows wait for their own
 * milestones.
 */
@Composable
internal fun AppearanceSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var dialog by remember { mutableStateOf<AppearanceDialog?>(null) }
    val appearance = state.appearance
    val enabled = !state.isLoading
    LazyColumn(modifier = modifier) {
        item(key = "theme") {
            SettingsValueRow(
                title = stringResource(R.string.settings_theme_title),
                value = stringResource(appearance.theme.label()),
                onClick = { dialog = AppearanceDialog.Theme },
                enabled = enabled,
            )
        }
        item(key = "pitch-black") {
            SettingsSwitchRow(
                title = stringResource(R.string.settings_pitch_black_title),
                summary = stringResource(R.string.settings_pitch_black_summary),
                checked = appearance.pitchBlack,
                onCheckedChange = { onEvent(SettingsEvent.PitchBlackChanged(it)) },
                enabled = enabled,
            )
        }
        item(key = "accent-source") {
            SettingsValueRow(
                title = stringResource(R.string.settings_accent_source_title),
                value = stringResource(appearance.accent.kind().label),
                onClick = { dialog = AppearanceDialog.AccentSource },
                enabled = enabled,
            )
        }
        accentDetailRow(appearance.accent, enabled) { dialog = it }
        item(key = "wallpaper-dim") {
            SettingsSliderRow(
                title = stringResource(R.string.settings_wallpaper_dim_title),
                value = appearance.homeDimPercent,
                valueRange = 0..AppearanceSettings.MAX_HOME_DIM_PERCENT,
                step = AppearanceSettings.HOME_DIM_STEP_PERCENT,
                valueLabel = { stringResource(R.string.settings_wallpaper_dim_value, it) },
                onValueChangeFinished = { onEvent(SettingsEvent.WallpaperDimChanged(it)) },
                enabled = enabled,
            )
        }
        fontThemedIconsAndShapeRows(appearance, enabled, onEvent) { dialog = AppearanceDialog.IconShape }
    }
    AppearanceDialogs(dialog, appearance, onEvent) { dialog = null }
}

private enum class AppearanceDialog { Theme, AccentSource, PresetAccent, CustomAccent, IconShape }

private fun LazyListScope.accentDetailRow(
    accent: AccentSource,
    enabled: Boolean,
    open: (AppearanceDialog) -> Unit,
) {
    when (accent) {
        AccentSource.Wallpaper -> Unit

        is AccentSource.Preset -> item(key = "accent-detail") {
            SettingsValueRow(
                title = stringResource(R.string.settings_accent_preset_title),
                value = stringResource((AccentPreset.named(accent.name) ?: AccentPreset.entries.first()).label()),
                onClick = { open(AppearanceDialog.PresetAccent) },
                enabled = enabled,
            )
        }

        is AccentSource.Custom -> item(key = "accent-detail") {
            SettingsValueRow(
                title = stringResource(R.string.settings_accent_custom_title),
                value = "#" + AccentHex.format(accent.argb),
                onClick = { open(AppearanceDialog.CustomAccent) },
                enabled = enabled,
            )
        }
    }
}

private fun LazyListScope.fontThemedIconsAndShapeRows(
    appearance: AppearanceSettings,
    enabled: Boolean,
    onEvent: (SettingsEvent) -> Unit,
    openIconShape: () -> Unit,
) {
    item(key = "system-font") {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_system_font_title),
            summary = stringResource(R.string.settings_system_font_summary),
            checked = appearance.useSystemFont,
            onCheckedChange = { onEvent(SettingsEvent.SystemFontChanged(it)) },
            enabled = enabled,
        )
    }
    item(key = "themed-icons") {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_themed_icons_title),
            summary = stringResource(themedIconsSummary()),
            checked = appearance.themedIcons,
            onCheckedChange = { onEvent(SettingsEvent.ThemedIconsChanged(it)) },
            enabled = enabled,
        )
    }
    item(key = "icon-shape") {
        SettingsValueRow(
            title = stringResource(R.string.settings_icon_shape_title),
            value = stringResource(appearance.iconShape.label()),
            onClick = openIconShape,
            enabled = enabled,
        )
    }
}

/** Below API 33 there is no platform monochrome layer to tint, so a themed look needs a themed pack (spec rule 41). */
private fun themedIconsSummary(): Int =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        R.string.settings_themed_icons_summary
    } else {
        R.string.settings_themed_icons_summary_before_api33
    }

@Composable
private fun AppearanceDialogs(
    dialog: AppearanceDialog?,
    appearance: AppearanceSettings,
    onEvent: (SettingsEvent) -> Unit,
    onClose: () -> Unit,
) {
    when (dialog) {
        null -> Unit

        AppearanceDialog.Theme -> SettingsChoiceDialog(
            title = stringResource(R.string.settings_theme_title),
            choices = ThemeMode.entries.map { SettingsChoice(it, stringResource(it.label())) },
            selected = appearance.theme,
            onSelect = {
                onClose()
                onEvent(SettingsEvent.ThemeSelected(it))
            },
            onDismiss = onClose,
        )

        AppearanceDialog.AccentSource -> SettingsChoiceDialog(
            title = stringResource(R.string.settings_accent_source_title),
            choices = AccentKind.entries.map { SettingsChoice(it, stringResource(it.label)) },
            selected = appearance.accent.kind(),
            onSelect = { kind ->
                onClose()
                if (kind != appearance.accent.kind()) onEvent(SettingsEvent.AccentChanged(kind.firstAccent()))
            },
            onDismiss = onClose,
        )

        AppearanceDialog.PresetAccent -> SettingsChoiceDialog(
            title = stringResource(R.string.settings_accent_preset_title),
            choices = AccentPreset.entries.map { SettingsChoice(it, stringResource(it.label()), it.seed) },
            selected = (appearance.accent as? AccentSource.Preset)?.let { AccentPreset.named(it.name) }
                ?: AccentPreset.entries.first(),
            onSelect = {
                onClose()
                onEvent(SettingsEvent.AccentChanged(AccentSource.Preset(it.name)))
            },
            onDismiss = onClose,
        )

        AppearanceDialog.IconShape -> SettingsChoiceDialog(
            title = stringResource(R.string.settings_icon_shape_title),
            choices = AppIconShape.entries.map { SettingsChoice(it, stringResource(it.label())) },
            selected = appearance.iconShape,
            onSelect = {
                onClose()
                onEvent(SettingsEvent.IconShapeSelected(it))
            },
            onDismiss = onClose,
        )

        AppearanceDialog.CustomAccent -> CustomAccentDialog(
            currentArgb = (appearance.accent as? AccentSource.Custom)?.argb ?: firstAccentArgb(),
            onSave = {
                onClose()
                onEvent(SettingsEvent.AccentChanged(AccentSource.Custom(it)))
            },
            onDismiss = onClose,
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AppearanceSettingsPagePreview() {
    DastLauncherTheme {
        AppearanceSettingsPage(state = SettingsUiState(isLoading = false), onEvent = {})
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AppearanceSettingsPageDarkPreview() {
    DastLauncherTheme(darkTheme = true, pitchBlack = true) {
        AppearanceSettingsPage(
            state = SettingsUiState(
                appearance = AppearanceSettings(
                    theme = ThemeMode.PureBlack,
                    accent = AccentSource.Preset("Teal"),
                    homeDimPercent = 30,
                    iconShape = AppIconShape.RoundedSquare,
                    useSystemFont = true,
                    themedIcons = true,
                ),
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}
