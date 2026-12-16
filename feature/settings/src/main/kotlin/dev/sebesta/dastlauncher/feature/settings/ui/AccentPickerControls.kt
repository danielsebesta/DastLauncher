package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import kotlin.math.roundToInt

/** A small section label inside the custom accent picker. */
@Composable
internal fun AccentSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = Spacing.Small, bottom = Spacing.ExtraSmall),
    )
}

/** Lays [content] out as wrapping rows of swatches. */
@Composable
internal fun AccentSwatchRow(content: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
        modifier = Modifier.padding(bottom = Spacing.Small),
    ) { content() }
}

/** One round colour swatch with a ring while it is the picked colour. */
@Composable
internal fun AccentColourSwatch(
    color: Color,
    selected: Boolean,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(Sizes.MinTouchTarget)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) Sizes.StrokeThick else Sizes.Stroke,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description },
    )
}

/** The three HCT sliders; each move reports the whole new coordinate set so one write lands per change. */
@Composable
internal fun AccentHctSliders(hct: AccentHct, onChange: (AccentHct) -> Unit) {
    Column {
        AccentHctSlider(
            label = stringResource(R.string.settings_accent_hue),
            value = hct.hue.toFloat(),
            range = AccentHct.HUE_RANGE,
            onChange = { hue -> onChange(AccentHct(hue.toDouble(), hct.chroma, hct.tone)) },
        )
        AccentHctSlider(
            label = stringResource(R.string.settings_accent_chroma),
            value = hct.chroma.toFloat(),
            range = AccentHct.CHROMA_RANGE,
            onChange = { chroma -> onChange(AccentHct(hct.hue, chroma.toDouble(), hct.tone)) },
        )
        AccentHctSlider(
            label = stringResource(R.string.settings_accent_tone),
            value = hct.tone.toFloat(),
            range = AccentHct.TONE_RANGE,
            onChange = { tone -> onChange(AccentHct(hct.hue, hct.chroma, tone.toDouble())) },
        )
    }
}

@Composable
private fun AccentHctSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.padding(bottom = Spacing.Small)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(text = label, style = MaterialTheme.typography.labelLarge)
            Text(
                text = value.roundToInt().toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = Spacing.Small),
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
}
