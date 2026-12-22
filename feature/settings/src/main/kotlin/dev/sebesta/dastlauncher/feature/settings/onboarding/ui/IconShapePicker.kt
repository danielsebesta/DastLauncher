package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.ui.label

@Composable
internal fun IconShapePicker(
    selected: AppIconShape,
    onSelect: (AppIconShape) -> Unit,
    modifier: Modifier = Modifier,
) {
    val step = with(LocalDensity.current) { (Sizes.AppRowMinHeight + Spacing.Small).roundToPx() }
    val scroll = rememberScrollState(initial = step * (selected.ordinal - SHAPES_BEFORE_SELECTED).coerceAtLeast(0))
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        Row(
            modifier = Modifier.horizontalScroll(scroll).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            AppIconShape.entries.forEach { shape -> ShapeOption(shape, shape == selected) { onSelect(shape) } }
        }
        Text(
            text = stringResource(selected.label()),
            modifier = Modifier.clearAndSetSemantics { },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private const val SHAPES_BEFORE_SELECTED = 2

@Composable
private fun ShapeOption(shape: AppIconShape, selected: Boolean, onClick: () -> Unit) {
    val name = stringResource(shape.label())
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(Sizes.AppRowMinHeight)
            .clip(CircleShape)
            .border(Sizes.StrokeThick, if (selected) scheme.primary else Color.Transparent, CircleShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(Sizes.AppIconSmall)
                .background(if (selected) scheme.primary else scheme.onSurfaceVariant, shape.toShape()),
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun IconShapePickerPreview() {
    DastLauncherTheme { IconShapePicker(AppIconShape.Cookie7, onSelect = {}) }
}
