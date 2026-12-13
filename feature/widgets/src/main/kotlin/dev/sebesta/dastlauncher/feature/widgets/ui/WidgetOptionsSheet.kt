package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.widgets.R

/**
 * What a long-press on the widget, or the "Widget options" action, opens: resize (or a fixed-height note when the
 * provider cannot resize vertically), reconfigure when the provider has a configure screen, then replace or remove.
 * The modal sheet is still experimental in Material 3, so the opt-in lives here, as in the home app sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WidgetOptionsSheet(
    label: String,
    canResize: Boolean,
    canReconfigure: Boolean,
    onResize: () -> Unit,
    onReconfigure: () -> Unit,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        WidgetOptionsContent(
            label = label,
            canResize = canResize,
            canReconfigure = canReconfigure,
            onResize = onResize,
            onReconfigure = onReconfigure,
            onReplace = onReplace,
            onRemove = onRemove,
        )
    }
}

/** The sheet's rows without the sheet itself, so previews and screenshot tests draw the same options. */
@Composable
internal fun WidgetOptionsContent(
    label: String,
    canResize: Boolean,
    canReconfigure: Boolean,
    onResize: () -> Unit,
    onReconfigure: () -> Unit,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.navigationBarsPadding()) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        )
        if (canResize) {
            OptionItem(stringResource(R.string.widgets_action_resize), onResize)
        } else {
            FixedHeightItem(stringResource(R.string.widgets_action_fixed_height))
        }
        if (canReconfigure) {
            OptionItem(stringResource(R.string.widgets_action_reconfigure), onReconfigure)
        }
        OptionItem(stringResource(R.string.widgets_action_replace), onReplace)
        OptionItem(stringResource(R.string.widgets_action_remove), onRemove)
    }
}

@Composable
private fun OptionItem(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.Large),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun FixedHeightItem(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .padding(horizontal = Spacing.Large),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun WidgetOptionsSheetPreview() {
    DastLauncherTheme {
        WidgetOptionsSheet(
            label = "Weather",
            canResize = true,
            canReconfigure = true,
            onResize = {},
            onReconfigure = {},
            onReplace = {},
            onRemove = {},
            onDismiss = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun WidgetOptionsContentPreview() {
    DastLauncherTheme {
        WidgetOptionsContent(
            label = "Weather",
            canResize = true,
            canReconfigure = true,
            onResize = {},
            onReconfigure = {},
            onReplace = {},
            onRemove = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun WidgetOptionsFixedHeightPreview() {
    DastLauncherTheme {
        WidgetOptionsContent(
            label = "Clock",
            canResize = false,
            canReconfigure = false,
            onResize = {},
            onReconfigure = {},
            onReplace = {},
            onRemove = {},
        )
    }
}
