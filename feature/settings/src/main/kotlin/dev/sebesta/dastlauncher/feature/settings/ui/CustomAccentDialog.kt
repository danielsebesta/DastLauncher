package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.rememberWallpaperHint
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The custom-accent entry point of the Appearance dialogs: opens the picker seeded with the stored colour, or
 * with the wallpaper's primary colour when the accent source is not custom yet.
 */
@Composable
internal fun CustomAccentPicker(
    accent: AccentSource,
    wallpaperPrimary: Color?,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    CustomAccentDialog(
        currentArgb = (accent as? AccentSource.Custom)?.argb ?: firstAccentArgb(wallpaperPrimary),
        onSave = onSave,
        onDismiss = onDismiss,
    )
}

/**
 * The colour picker sheet of the custom accent (customisation spec rule 13 and settings spec rule 27): the
 * wallpaper's own colours, the presets, hue, chroma and tone sliders in the HCT space, and a hex field. The value
 * is one opaque colour; a hex entry that is not six digits shows an inline error and is not saved. The strip on
 * top previews the scheme the colour generates, so a slider move is seen before it is saved.
 */
@Composable
internal fun CustomAccentDialog(currentArgb: Int, onSave: (Int) -> Unit, onDismiss: () -> Unit) {
    var argb by remember { mutableIntStateOf(currentArgb) }
    var text by remember { mutableStateOf(AccentHex.format(currentArgb)) }
    var showsError by remember { mutableStateOf(false) }
    val wallpaper = rememberWallpaperHint()
    val darkTheme = isSystemInDarkTheme()
    val scheme = remember(argb, darkTheme) {
        dynamicColorScheme(
            seedColor = Color(argb),
            isDark = darkTheme,
            style = PaletteStyle.TonalSpot,
            contrastLevel = 0.0,
        )
    }
    val hct = remember(argb) { AccentHct.of(argb) }

    fun select(newArgb: Int) {
        argb = newArgb
        text = AccentHex.format(newArgb)
        showsError = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_accent_custom_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                AccentSchemePreview(scheme)
                if (wallpaper.colors.isNotEmpty()) {
                    AccentSectionTitle(stringResource(R.string.settings_accent_source_wallpaper))
                    AccentSwatchRow {
                        wallpaper.colors.forEachIndexed { index, color ->
                            AccentColourSwatch(
                                color = color,
                                selected = sameRgb(color, argb),
                                description = stringResource(R.string.settings_accent_wallpaper_colour, index + 1),
                            ) { select(color.toOpaqueArgb()) }
                        }
                    }
                }
                AccentSectionTitle(stringResource(R.string.settings_accent_picker_presets))
                AccentPresetRow(selectedArgb = argb, onSelect = ::select)
                AccentHctSliders(hct = hct, onChange = { changed -> select(changed.toArgb()) })
                AccentHexField(
                    text = text,
                    showsError = showsError,
                    onValueChange = {
                        text = it
                        showsError = false
                        AccentHex.parse(it)?.let { parsed -> argb = parsed }
                    },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = AccentHex.parse(text)
                    if (parsed == null) showsError = true else onSave(parsed)
                },
            ) { Text(text = stringResource(R.string.settings_choice_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.settings_choice_cancel)) }
        },
    )
}

/** A miniature of the surfaces the accent re-tints: its container, a filled button and a text role. */
@Composable
private fun AccentSchemePreview(scheme: ColorScheme) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = Spacing.Medium)
            .clip(MaterialTheme.shapes.medium)
            .background(scheme.surfaceContainer)
            .padding(Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Box(
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .background(scheme.primary)
                .padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
        ) {
            Text(
                text = "Aa",
                style = MaterialTheme.typography.labelLarge,
                color = scheme.onPrimary,
            )
        }
        Text(text = "Aa", style = MaterialTheme.typography.titleMedium, color = scheme.primary)
        Text(
            text = "Aa",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AccentPresetRow(selectedArgb: Int, onSelect: (Int) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
        modifier = Modifier.padding(bottom = Spacing.Medium),
    ) {
        AccentPreset.entries.forEach { preset ->
            val presetArgb = preset.seed.toArgb()
            val isSelected = sameRgb(preset.seed, selectedArgb)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(presetArgb) }
                    .padding(vertical = Spacing.ExtraSmall),
            ) {
                Box(
                    modifier = Modifier
                        .size(Sizes.MinTouchTarget)
                        .clip(CircleShape)
                        .background(preset.seed)
                        .border(
                            width = if (isSelected) Sizes.StrokeThick else Sizes.Stroke,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = CircleShape,
                        ),
                )
                Text(
                    text = stringResource(preset.label()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AccentHexField(text: String, showsError: Boolean, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = text,
        onValueChange = onValueChange,
        label = { Text(text = stringResource(R.string.settings_accent_custom_hex_label)) },
        prefix = { Text(text = "#") },
        supportingText = if (showsError) {
            { Text(text = stringResource(R.string.settings_accent_custom_hex_error)) }
        } else {
            null
        },
        isError = showsError,
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
    )
}

private fun sameRgb(color: Color, argb: Int): Boolean =
    (color.toArgb() and RGB_MASK) == (argb and RGB_MASK)

private fun Color.toOpaqueArgb(): Int = (toArgb() and RGB_MASK) or OPAQUE

private const val RGB_MASK = 0xFFFFFF
private const val OPAQUE = 0xFF000000.toInt()

@Preview
@Composable
private fun CustomAccentDialogPreview() {
    DastLauncherTheme { CustomAccentDialog(currentArgb = 0xFF1E88E5.toInt(), onSave = {}, onDismiss = {}) }
}
