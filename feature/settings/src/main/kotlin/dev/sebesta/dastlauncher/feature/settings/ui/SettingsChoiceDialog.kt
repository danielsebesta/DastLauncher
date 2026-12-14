package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * One of several exclusive choices, as settings spec rule 27's list picker draws them: a dialog of radio buttons that
 * applies on tap, so a button group whose labels do not fit at 200 % is handled the same way.
 */
@Composable
internal fun <T> SettingsChoiceDialog(
    title: String,
    choices: List<SettingsChoice<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                choices.forEach { choice ->
                    val isSelected = choice.value == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(choice.value) }
                            .heightIn(min = Sizes.MinTouchTarget)
                            .padding(vertical = Spacing.Small),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
                    ) {
                        RadioButton(selected = isSelected, onClick = null)
                        choice.swatch?.let { Swatch(it) }
                        Column {
                            Text(text = choice.label, style = MaterialTheme.typography.bodyLarge)
                            choice.summary?.let { summary ->
                                Text(
                                    text = summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.settings_choice_cancel)) }
        },
    )
}

/** The colour of a choice that is a colour; its name is read beside it, so the colour is never the only identifier. */
@Composable
private fun Swatch(color: Color) {
    Box(Modifier.size(Sizes.RowIcon).clip(CircleShape).background(color))
}

@Preview
@Composable
private fun SettingsChoiceDialogPreview() {
    DastLauncherTheme {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_theme_title),
            choices = ThemeMode.entries.map { SettingsChoice(it, it.name) },
            selected = ThemeMode.System,
            onSelect = {},
            onDismiss = {},
        )
    }
}
