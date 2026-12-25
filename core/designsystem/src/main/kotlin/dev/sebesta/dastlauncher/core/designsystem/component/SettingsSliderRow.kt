package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import kotlin.math.roundToInt

@Composable
fun SettingsSliderRow(
    title: String,
    value: Int,
    valueRange: IntRange,
    step: Int,
    valueLabel: @Composable (Int) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onValueChangeFinished: (Int) -> Unit = {},
    onValueChange: (Int) -> Unit = {},
) {
    val haptics = rememberDastHaptics()
    var dragged by remember(title) { mutableFloatStateOf(value.toFloat()) }
    var held by remember(title) { mutableStateOf(false) }
    var moved by remember(title) { mutableStateOf(false) }
    LaunchedEffect(title, value) { if (!held) dragged = value.toFloat() }
    val shown = dragged.roundToInt()
    val shownLabel = valueLabel(shown)
    ListItem(
        modifier = modifier,
        enabled = enabled,
        supportingContent = {
            Slider(
                value = dragged,
                onValueChange = {
                    val reachesNewStep = it.roundToInt() != dragged.roundToInt()
                    held = true
                    dragged = it
                    if (reachesNewStep) {
                        moved = true
                        haptics.perform(DastHaptic.Snap)
                        onValueChange(it.roundToInt())
                    }
                },
                onValueChangeFinished = {
                    held = false
                    if (moved) onValueChangeFinished(dragged.roundToInt())
                    moved = false
                },
                modifier = Modifier.semantics {
                    contentDescription = title
                    stateDescription = shownLabel
                },
                enabled = enabled,
                valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
                steps = (valueRange.last - valueRange.first) / step - 1,
                colors = SliderDefaults.colors(
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent,
                    disabledActiveTickColor = Color.Transparent,
                    disabledInactiveTickColor = Color.Transparent,
                ),
            )
        },
        colors = calmListItemColors(),
    ) {
        Row(modifier = Modifier.clearAndSetSemantics {}, verticalAlignment = Alignment.CenterVertically) {
            Text(text = title, modifier = Modifier.weight(1f))
            Text(text = shownLabel, style = MaterialTheme.typography.labelLarge)
        }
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
        )
    }
}
