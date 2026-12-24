package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.theme.customFontFamily
import dev.sebesta.dastlauncher.core.designsystem.theme.launcherFontFamily
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.CustomFont
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun FontChoiceDialog(
    appearance: AppearanceSettings,
    onSelect: (FontChoice) -> Unit,
    onAddFile: () -> Unit,
    onRemoveFile: () -> Unit,
    onDismiss: () -> Unit,
) {
    val selected = when {
        appearance.customFont != null -> FontChoice.Custom
        else -> FontChoice.entries.first { it.font == appearance.font }
    }
    val options = buildList {
        add(FontChoice.Allo)
        add(FontChoice.PlusJakartaSans)
        add(FontChoice.System)
        if (appearance.importedFont != null) add(FontChoice.Custom)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_font_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                options.forEach { option ->
                    FontOptionRow(option, appearance, option == selected) { onSelect(option) }
                }
                HorizontalDivider()
                FontActionRow(stringResource(R.string.settings_font_add_file), onAddFile)
                if (appearance.importedFont != null) {
                    FontActionRow(
                        label = stringResource(R.string.settings_font_remove_file),
                        color = MaterialTheme.colorScheme.error,
                        onClick = onRemoveFile,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.settings_choice_cancel)) }
        },
    )
}

@Composable
private fun FontOptionRow(
    option: FontChoice,
    appearance: AppearanceSettings,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .heightIn(min = Sizes.MinTouchTarget)
            .padding(vertical = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        RadioButton(selected = selected, onClick = null)
        val family = option.font?.let(::launcherFontFamily) ?: customFontFamily()
        Column {
            Text(
                text = fontChoiceLabel(option, appearance),
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = family),
            )
            fontChoiceSummary(option)?.let { summary ->
                Text(
                    text = stringResource(summary),
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = family),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun fontChoiceLabel(option: FontChoice, appearance: AppearanceSettings): String = when (option) {
    FontChoice.Allo -> stringResource(R.string.settings_font_bundled)

    FontChoice.PlusJakartaSans -> stringResource(R.string.settings_font_plus_jakarta_sans)

    FontChoice.System -> stringResource(R.string.settings_system_font_title)

    FontChoice.Custom ->
        appearance.importedFont?.displayName
            ?: stringResource(R.string.settings_font_custom_fallback)
}

@StringRes
private fun fontChoiceSummary(option: FontChoice): Int? = when (option) {
    FontChoice.Allo -> R.string.settings_font_bundled_summary
    FontChoice.PlusJakartaSans -> R.string.settings_font_plus_jakarta_sans_summary
    FontChoice.System -> R.string.settings_system_font_summary
    FontChoice.Custom -> null
}

@Composable
private fun FontActionRow(label: String, onClick: () -> Unit, color: Color = Color.Unspecified) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = Sizes.MinTouchTarget)
            .padding(vertical = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = color)
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun FontChoiceDialogPreview() {
    DastLauncherTheme {
        FontChoiceDialog(
            appearance = AppearanceSettings(customFont = CustomFont("font-1", "Inter")),
            onSelect = {},
            onAddFile = {},
            onRemoveFile = {},
            onDismiss = {},
        )
    }
}
