package dev.sebesta.dastlauncher.feature.glance.bluetooth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.feature.glance.R

private const val MAX_ALIAS_INPUT = 40

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun BluetoothOverrideEditor(
    device: BluetoothGlanceDevice,
    onSave: (BluetoothDeviceOverride) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var alias by remember(device.address, device.alias) { mutableStateOf(device.alias.orEmpty()) }
    var icon by remember(device.address, device.manualIcon) { mutableStateOf(device.manualIcon) }
    BackHandler(onBack = onCancel)
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Text(
            text = stringResource(R.string.glance_bluetooth_edit_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        device.displayName?.let { name ->
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        OutlinedTextField(
            value = alias,
            onValueChange = { alias = it.take(MAX_ALIAS_INPUT) },
            label = { Text(stringResource(R.string.glance_bluetooth_alias)) },
            supportingText = { Text(stringResource(R.string.glance_bluetooth_alias_summary)) },
            trailingIcon = if (alias.isEmpty()) {
                null
            } else {
                { ClearNameButton(onClick = { alias = "" }) }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.glance_bluetooth_icon),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        BluetoothIconPicker(icon, onSelect = { icon = it })
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.End),
        ) {
            TextButton(onClick = onCancel) { Text(stringResource(R.string.glance_schedule_cancel)) }
            Button(onClick = { onSave(BluetoothDeviceOverride(alias = alias, icon = icon)) }) {
                Text(stringResource(R.string.glance_bluetooth_save))
            }
        }
    }
}

@Composable
private fun ClearNameButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(imageVector = Icons.Outlined.Close, contentDescription = stringResource(R.string.glance_bluetooth_clear))
    }
}

@Composable
private fun BluetoothIconPicker(
    selected: BluetoothDeviceIcon?,
    onSelect: (BluetoothDeviceIcon?) -> Unit,
) {
    val offered = remember { (BluetoothDeviceIcon.pickerOrder + listOfNotNull(selected)).distinct() }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text(stringResource(R.string.glance_bluetooth_icon_automatic)) },
            modifier = Modifier.defaultMinSize(minHeight = Sizes.MinTouchTarget),
        )
        offered.forEach { candidate ->
            FilterChip(
                selected = selected == candidate,
                onClick = { onSelect(candidate) },
                label = { Text(candidate.label()) },
                leadingIcon = {
                    Icon(
                        imageVector = candidate.imageVector(),
                        contentDescription = null,
                        modifier = Modifier.size(Sizes.RowIcon),
                    )
                },
                modifier = Modifier.defaultMinSize(minHeight = Sizes.MinTouchTarget),
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun BluetoothOverrideEditorPreview() {
    DastLauncherTheme {
        BluetoothOverrideEditor(
            device = BluetoothGlanceDevice(
                address = "00:11:22:33:44:55",
                displayName = "Media Nav",
                icon = BluetoothDeviceIcon.Car,
                batteryPercent = null,
                alias = null,
                manualIcon = null,
                pinned = false,
            ),
            onSave = {},
            onCancel = {},
        )
    }
}
