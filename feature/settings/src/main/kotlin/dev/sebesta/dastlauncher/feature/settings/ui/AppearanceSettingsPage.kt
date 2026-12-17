package dev.sebesta.dastlauncher.feature.settings.ui

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSliderRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.LocalWallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsPage
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.selectedIconSourcePreset

/**
 * The Appearance rows this version can apply (customisation spec section 4, in its order). The sample pane, the
 * font family picker and the clock and density rows wait for their own milestones.
 */
@Composable
internal fun AppearanceSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var dialog by rememberSaveable { mutableStateOf<AppearanceDialog?>(null) }
    val appearance = state.appearance
    val enabled = !state.isLoading
    SettingsPageColumn(modifier = modifier) {
        SettingsGroup(stringResource(R.string.appearance_group_theme)) {
            AppearanceThemeGroup(appearance, enabled, onEvent) { dialog = it }
        }
        SettingsGroup(stringResource(R.string.appearance_group_text_icons)) {
            AppearanceTextIconsGroup(
                appearance = appearance,
                selectedIconPacks = state.selectedIconPacks,
                installedIconPacks = state.installedIconPacks,
                enabled = enabled,
                onEvent = onEvent,
            ) { dialog = it }
        }
    }
    AppearanceDialogs(dialog, appearance, onEvent) { dialog = null }
    state.fontImportError?.let { reason ->
        FontImportErrorDialog(reason = reason) { onEvent(SettingsEvent.FontImportErrorDismissed) }
    }
}

@Composable
private fun AppearanceThemeGroup(
    appearance: AppearanceSettings,
    enabled: Boolean,
    onEvent: (SettingsEvent) -> Unit,
    openDialog: (AppearanceDialog) -> Unit,
) {
    SettingsCardGroup {
        setting(SearchableSetting.Theme) {
            SettingsValueRow(
                title = stringResource(R.string.settings_theme_title),
                value = stringResource(appearance.theme.label()),
                onClick = { openDialog(AppearanceDialog.Theme) },
                enabled = enabled,
            )
        }
        setting(SearchableSetting.PitchBlack) {
            SettingsSwitchRow(
                title = stringResource(R.string.settings_pitch_black_title),
                summary = stringResource(R.string.settings_pitch_black_summary),
                checked = appearance.pitchBlack,
                onCheckedChange = { onEvent(SettingsEvent.PitchBlackChanged(it)) },
                enabled = enabled,
            )
        }
        setting(SearchableSetting.AccentSource) {
            SettingsValueRow(
                title = stringResource(R.string.settings_accent_source_title),
                value = stringResource(appearance.accent.kind().label),
                onClick = { openDialog(AppearanceDialog.AccentSource) },
                enabled = enabled,
            )
        }
        if (appearance.accent != AccentSource.Wallpaper) {
            val detail = if (appearance.accent is AccentSource.Preset) {
                SearchableSetting.PresetAccent
            } else {
                SearchableSetting.CustomAccent
            }
            setting(detail) { AccentDetailRow(appearance.accent, enabled, openDialog) }
        }
        setting(SearchableSetting.WallpaperDim) {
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
        setting(SearchableSetting.ThemePresets) {
            SettingsNavigationRow(
                title = stringResource(R.string.settings_themes_title),
                summary = stringResource(R.string.settings_themes_summary),
                onClick = { onEvent(SettingsEvent.PageOpened(SettingsPage.Themes)) },
                enabled = enabled,
            )
        }
    }
}

@Composable
private fun AppearanceTextIconsGroup(
    appearance: AppearanceSettings,
    selectedIconPacks: List<String>,
    installedIconPacks: List<dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption>,
    enabled: Boolean,
    onEvent: (SettingsEvent) -> Unit,
    openDialog: (AppearanceDialog) -> Unit,
) {
    SettingsCardGroup {
        setting(SearchableSetting.Font) {
            FontSettingsRow(
                appearance = appearance,
                onClick = { openDialog(AppearanceDialog.Font) },
                enabled = enabled,
            )
        }
        setting(SearchableSetting.FontSize) {
            FontSizeSettingsRow(
                fontSize = appearance.fontSize,
                onClick = { openDialog(AppearanceDialog.FontSize) },
                enabled = enabled,
            )
        }
        setting(SearchableSetting.ThemedIcons) {
            SettingsSwitchRow(
                title = stringResource(R.string.settings_themed_icons_title),
                summary = stringResource(themedIconsSummary()),
                checked = appearance.themedIcons,
                onCheckedChange = { onEvent(SettingsEvent.ThemedIconsChanged(it)) },
                enabled = enabled,
            )
        }
        iconTweakRows(appearance, enabled, onEvent)
        setting(SearchableSetting.IconShape) {
            SettingsValueRow(
                title = stringResource(R.string.settings_icon_shape_title),
                value = stringResource(appearance.iconShape.label()),
                onClick = { openDialog(AppearanceDialog.IconShape) },
                enabled = enabled,
            )
        }
        setting(SearchableSetting.IconPack) {
            val selected = selectedIconPacks.firstOrNull()
            val preset = selectedIconSourcePreset(
                selectedIconPacks,
                appearance.themedIcons,
                appearance.materialSymbolsDefault,
            )
            val value = installedIconPacks.firstOrNull { it.packageName == selected }?.label
                ?: selected
                ?: preset?.let { stringResource(it.labelRes) }
                ?: stringResource(R.string.settings_icon_pack_system)
            SettingsNavigationRow(
                title = stringResource(R.string.settings_icon_packs_title),
                summary = value,
                onClick = { onEvent(SettingsEvent.PageOpened(SettingsPage.IconPacks)) },
                enabled = enabled,
            )
        }
        setting(SearchableSetting.Language) {
            AppearanceLanguageRow(enabled)
        }
    }
}

private fun SettingsCardGroupScope.iconTweakRows(
    appearance: AppearanceSettings,
    enabled: Boolean,
    onEvent: (SettingsEvent) -> Unit,
) {
    setting(SearchableSetting.IconDeriveGlyph) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_icon_derive_title),
            summary = stringResource(R.string.settings_icon_derive_summary),
            checked = appearance.iconTweaks.deriveGlyph,
            onCheckedChange = {
                onEvent(SettingsEvent.IconTweaksChanged(appearance.iconTweaks.copy(deriveGlyph = it)))
            },
            enabled = enabled && appearance.themedIcons,
        )
    }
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

private enum class AppearanceDialog { Theme, AccentSource, PresetAccent, CustomAccent, Font, FontSize, IconShape }

@Composable
private fun AccentDetailRow(
    accent: AccentSource,
    enabled: Boolean,
    open: (AppearanceDialog) -> Unit,
) {
    when (accent) {
        AccentSource.Wallpaper -> Unit

        is AccentSource.Preset -> {
            SettingsValueRow(
                title = stringResource(R.string.settings_accent_preset_title),
                value = stringResource((AccentPreset.named(accent.name) ?: AccentPreset.entries.first()).label()),
                onClick = { open(AppearanceDialog.PresetAccent) },
                enabled = enabled,
            )
        }

        is AccentSource.Custom -> {
            SettingsValueRow(
                title = stringResource(R.string.settings_accent_custom_title),
                value = "#" + AccentHex.format(accent.argb),
                onClick = { open(AppearanceDialog.CustomAccent) },
                enabled = enabled,
            )
        }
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
    val wallpaperPrimary = LocalWallpaperHint.current.colors.firstOrNull()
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

        AppearanceDialog.AccentSource, AppearanceDialog.PresetAccent, AppearanceDialog.CustomAccent ->
            AccentAppearanceDialogs(dialog, appearance, wallpaperPrimary, onEvent, onClose)

        AppearanceDialog.IconShape -> IconShapeDialog(
            selected = appearance.iconShape,
            onApply = {
                onClose()
                onEvent(SettingsEvent.IconShapeSelected(it))
            },
            onDismiss = onClose,
        )

        AppearanceDialog.Font -> FontChoiceDialog(
            appearance = appearance,
            onSelect = { choice ->
                onClose()
                // The picked file is already the choice; selecting it again changes nothing.
                choice.font?.let { onEvent(SettingsEvent.FontSelected(it)) }
            },
            onAddFile = {
                onClose()
                onEvent(SettingsEvent.FontFilePickRequested)
            },
            onRemoveFile = {
                onClose()
                onEvent(SettingsEvent.CustomFontRemoved)
            },
            onDismiss = onClose,
        )

        AppearanceDialog.FontSize -> FontSizeChoiceDialog(
            selected = appearance.fontSize,
            onSelect = {
                onClose()
                onEvent(SettingsEvent.FontSizeSelected(it))
            },
            onDismiss = onClose,
        )
    }
}

/** The accent source, preset and custom-colour dialogs, which all read the wallpaper's primary colour. */
@Composable
private fun AccentAppearanceDialogs(
    dialog: AppearanceDialog?,
    appearance: AppearanceSettings,
    wallpaperPrimary: Color?,
    onEvent: (SettingsEvent) -> Unit,
    onClose: () -> Unit,
) {
    when (dialog) {
        AppearanceDialog.AccentSource -> SettingsChoiceDialog(
            title = stringResource(R.string.settings_accent_source_title),
            choices = AccentKind.entries.map { SettingsChoice(it, stringResource(it.label)) },
            selected = appearance.accent.kind(),
            onSelect = { kind ->
                onClose()
                if (kind != appearance.accent.kind()) {
                    onEvent(SettingsEvent.AccentChanged(kind.firstAccent(wallpaperPrimary)))
                }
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

        AppearanceDialog.CustomAccent -> CustomAccentPicker(
            accent = appearance.accent,
            wallpaperPrimary = wallpaperPrimary,
            onSave = {
                onClose()
                onEvent(SettingsEvent.AccentChanged(AccentSource.Custom(it)))
            },
            onDismiss = onClose,
        )

        else -> Unit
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
                    font = LauncherFont.System,
                    themedIcons = true,
                ),
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}
