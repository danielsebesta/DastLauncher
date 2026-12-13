package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

/**
 * A setting with a range. The value is shown beside the title, and the slider moves in whole steps of [step]; the
 * new value is stored when the finger lifts, so dragging does not write on every frame.
 *
 * @param valueLabel how a value reads, with its unit.
 */
@Composable
fun SettingsSliderRow(
    title: String,
    value: Int,
    valueRange: IntRange,
    step: Int,
    valueLabel: @Composable (Int) -> String,
    onValueChangeFinished: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var dragged by remember(value) { mutableFloatStateOf(value.toFloat()) }
    val shown = dragged.toInt()
    ListItem(
        modifier = modifier,
        enabled = enabled,
        trailingContent = { Text(text = valueLabel(shown), style = MaterialTheme.typography.labelLarge) },
        supportingContent = {
            Slider(
                value = dragged,
                onValueChange = { dragged = it },
                onValueChangeFinished = { onValueChangeFinished(dragged.toInt()) },
                modifier = Modifier.semantics { contentDescription = title },
                enabled = enabled,
                valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
                steps = (valueRange.last - valueRange.first) / step - 1,
            )
        },
        colors = calmListItemColors(),
    ) {
        Text(text = title)
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsSliderRowPreview() {
    DastLauncherTheme {
        SettingsSliderRow(
            title = "Wallpaper dim",
            value = 30,
            valueRange = 0..80,
            step = 5,
            valueLabel = { "$it %" },
            onValueChangeFinished = {},
        )
    }
}
