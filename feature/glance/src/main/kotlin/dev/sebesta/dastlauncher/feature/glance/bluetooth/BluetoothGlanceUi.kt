package dev.sebesta.dastlauncher.feature.glance.bluetooth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Earbuds
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Headset
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Mouse
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.feature.glance.R
import androidx.compose.material.icons.filled.Watch as FilledWatch

/** The Material glyph for one picker icon; earbuds and headphones stay apart, as do watch and smartwatch. */
internal fun BluetoothDeviceIcon.imageVector(): ImageVector = when (this) {
    BluetoothDeviceIcon.Earbuds -> Icons.Outlined.Earbuds

    BluetoothDeviceIcon.Headphones -> Icons.Outlined.Headphones

    BluetoothDeviceIcon.Headset -> Icons.Outlined.Headset

    BluetoothDeviceIcon.Speaker -> Icons.Outlined.Speaker

    BluetoothDeviceIcon.Watch -> Icons.Outlined.Watch

    // material-icons-extended has no Smartwatch glyph; the filled watch reads as the smart one beside the outlined.
    BluetoothDeviceIcon.Smartwatch -> Icons.Filled.FilledWatch

    BluetoothDeviceIcon.Phone -> Icons.Outlined.Smartphone

    BluetoothDeviceIcon.Computer -> Icons.Outlined.Computer

    BluetoothDeviceIcon.Keyboard -> Icons.Outlined.Keyboard

    BluetoothDeviceIcon.Mouse -> Icons.Outlined.Mouse

    BluetoothDeviceIcon.Gamepad -> Icons.Outlined.SportsEsports

    BluetoothDeviceIcon.Car -> Icons.Outlined.DirectionsCar

    BluetoothDeviceIcon.Generic -> Icons.Outlined.Bluetooth
}

/** The spoken and written name of one picker icon, for TalkBack and the chip label. */
@Composable
internal fun BluetoothDeviceIcon.label(): String = stringResource(
    when (this) {
        BluetoothDeviceIcon.Earbuds -> R.string.glance_bluetooth_icon_earbuds
        BluetoothDeviceIcon.Headphones -> R.string.glance_bluetooth_icon_headphones
        BluetoothDeviceIcon.Headset -> R.string.glance_bluetooth_icon_headset
        BluetoothDeviceIcon.Speaker -> R.string.glance_bluetooth_icon_speaker
        BluetoothDeviceIcon.Watch -> R.string.glance_bluetooth_icon_watch
        BluetoothDeviceIcon.Smartwatch -> R.string.glance_bluetooth_icon_smartwatch
        BluetoothDeviceIcon.Phone -> R.string.glance_bluetooth_icon_phone
        BluetoothDeviceIcon.Computer -> R.string.glance_bluetooth_icon_computer
        BluetoothDeviceIcon.Keyboard -> R.string.glance_bluetooth_icon_keyboard
        BluetoothDeviceIcon.Mouse -> R.string.glance_bluetooth_icon_mouse
        BluetoothDeviceIcon.Gamepad -> R.string.glance_bluetooth_icon_gamepad
        BluetoothDeviceIcon.Car -> R.string.glance_bluetooth_icon_car
        BluetoothDeviceIcon.Generic -> R.string.glance_bluetooth_icon_generic
    },
)

/**
 * The Bluetooth line under the adaptive slot: device icon, name and, only when known, the battery
 * percent. It collapses to nothing when no device qualifies and changes on the expressive spatial
 * spring with an effects crossfade, like the slot; with animations off the scheme snaps (reduced motion).
 * A tap opens the device picker, a long-press the home menu, and TalkBack reads the whole line as one
 * stop: "Headphones, 80 percent" rather than a glyph, a name and a number apart.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun BluetoothGlanceRow(
    device: BluetoothGlanceDevice?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveMotion {
        val spatial: FiniteAnimationSpec<IntSize> = MaterialTheme.motionScheme.defaultSpatialSpec()
        val effects: FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.defaultEffectsSpec()
        AnimatedContent(
            targetState = device,
            modifier = modifier,
            transitionSpec = {
                val fade = fadeIn(effects) togetherWith fadeOut(effects)
                fade.using(SizeTransform(clip = false) { _, _ -> spatial })
            },
            label = "glance bluetooth",
        ) { current ->
            if (current != null) {
                val name = current.displayName ?: stringResource(R.string.glance_bluetooth_device)
                val text = current.batteryPercent?.let {
                    stringResource(R.string.glance_bluetooth_with_battery, name, it)
                } ?: name
                val spoken = current.batteryPercent?.let {
                    stringResource(R.string.glance_bluetooth_spoken_battery, name, it)
                } ?: stringResource(R.string.glance_bluetooth_spoken, name)
                Row(
                    modifier = Modifier
                        .combinedClickable(
                            onClickLabel = stringResource(R.string.glance_bluetooth_action_choose),
                            role = Role.Button,
                            onClick = onClick,
                            onLongClick = onLongClick,
                        )
                        .semantics { contentDescription = spoken }
                        .padding(horizontal = Spacing.Small, vertical = Spacing.Small)
                        .defaultMinSize(minHeight = Sizes.MinTouchTarget),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = current.icon.imageVector(),
                        contentDescription = null,
                        tint = DastTheme.onWallpaperColors.onWallpaperVariant,
                        modifier = Modifier.size(Sizes.RowIcon),
                    )
                    Text(
                        text = text,
                        modifier = Modifier.padding(start = Spacing.Small),
                        style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.bodyLarge),
                        color = DastTheme.onWallpaperColors.onWallpaperVariant,
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

/** What the device picker can ask for; the view model persists each one. */
internal sealed interface BluetoothPickerEvent {
    /** Pin [address] for the glance row, or null back to automatic choice. */
    data class Pinned(val address: String?) : BluetoothPickerEvent

    /** Save the alias and manual icon for [address]; an empty override clears both. */
    data class OverrideSaved(val address: String, val override: BluetoothDeviceOverride) : BluetoothPickerEvent
}

/**
 * The device picker sheet: automatic or pinned choice among the connected devices, then the selected
 * device's alias and icon. Reached from the glance row and from the home menu, so neither depends on
 * a gesture alone.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BluetoothDeviceSheet(
    devices: List<BluetoothGlanceDevice>,
    pinnedAddress: String?,
    permissionGranted: Boolean,
    onEvent: (BluetoothPickerEvent) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        properties = sheetPropertiesOverScreen(),
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
    ) {
        BluetoothDeviceSheetContent(
            devices = devices,
            pinnedAddress = pinnedAddress,
            permissionGranted = permissionGranted,
            onEvent = onEvent,
        )
    }
}

/** The sheet body without the modal wrapper, for previews and goldens. */
@Composable
internal fun BluetoothDeviceSheetContent(
    devices: List<BluetoothGlanceDevice>,
    pinnedAddress: String?,
    permissionGranted: Boolean,
    onEvent: (BluetoothPickerEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingAddress by remember { mutableStateOf<String?>(null) }
    val editing = devices.firstOrNull { it.address == editingAddress }
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(
            text = stringResource(R.string.glance_bluetooth_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        BluetoothDeviceChoices(
            devices = devices,
            pinnedAddress = pinnedAddress,
            permissionGranted = permissionGranted,
            editing = editing,
            onSelect = { editingAddress = it.address },
            onEvent = onEvent,
        )
    }
}

@Composable
private fun BluetoothDeviceChoices(
    devices: List<BluetoothGlanceDevice>,
    pinnedAddress: String?,
    permissionGranted: Boolean,
    editing: BluetoothGlanceDevice?,
    onSelect: (BluetoothGlanceDevice) -> Unit,
    onEvent: (BluetoothPickerEvent) -> Unit,
) {
    when {
        !permissionGranted -> BluetoothChoiceMessage(R.string.glance_bluetooth_permission_needed)

        devices.isEmpty() -> BluetoothChoiceMessage(R.string.glance_bluetooth_none_connected)

        else -> {
            BluetoothDeviceRows(devices, pinnedAddress, onSelect, onEvent)
            editing?.let { device ->
                BluetoothOverrideEditor(
                    device = device,
                    onSave = { onEvent(BluetoothPickerEvent.OverrideSaved(device.address, it)) },
                )
            }
        }
    }
}

@Composable
private fun BluetoothChoiceMessage(message: Int) {
    Text(
        text = stringResource(message),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun BluetoothDeviceRows(
    devices: List<BluetoothGlanceDevice>,
    pinnedAddress: String?,
    onSelect: (BluetoothGlanceDevice) -> Unit,
    onEvent: (BluetoothPickerEvent) -> Unit,
) {
    SegmentedCardGroup {
        item {
            SettingsNavigationRow(
                title = stringResource(R.string.glance_bluetooth_automatic),
                summary = stringResource(R.string.glance_bluetooth_automatic_summary),
                onClick = { onEvent(BluetoothPickerEvent.Pinned(null)) },
                icon = rememberVectorPainter(Icons.Outlined.Bluetooth),
                showChevron = false,
                highlighted = pinnedAddress == null,
            )
        }
        devices.forEach { device ->
            item {
                val name = device.displayName ?: stringResource(R.string.glance_bluetooth_device)
                SettingsNavigationRow(
                    title = name,
                    summary = device.batteryPercent?.let {
                        stringResource(R.string.glance_bluetooth_battery_percent, it)
                    },
                    onClick = {
                        onEvent(BluetoothPickerEvent.Pinned(device.address))
                        onSelect(device)
                    },
                    icon = rememberVectorPainter(device.icon.imageVector()),
                    showChevron = false,
                    highlighted = device.pinned,
                )
            }
        }
    }
}

/**
 * Alias and icon for one device. The alias is the user's own name for it and replaces the advertised
 * name in the glance; clearing it and choosing Automatic icon removes the override entirely.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BluetoothOverrideEditor(
    device: BluetoothGlanceDevice,
    onSave: (BluetoothDeviceOverride) -> Unit,
    modifier: Modifier = Modifier,
) {
    var alias by remember(device.address, device.alias) { mutableStateOf(device.alias.orEmpty()) }
    var icon by remember(device.address, device.manualIcon) { mutableStateOf(device.manualIcon) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
        Text(
            text = stringResource(R.string.glance_bluetooth_edit_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        OutlinedTextField(
            value = alias,
            onValueChange = { alias = it.take(MAX_ALIAS_INPUT) },
            label = { Text(stringResource(R.string.glance_bluetooth_alias)) },
            supportingText = { Text(stringResource(R.string.glance_bluetooth_alias_summary)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.glance_bluetooth_icon),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // Chips flow instead of sitting in one row: at a 200 % font each label is wide, and the picker
        // must wrap rather than push the last icons off the sheet.
        BluetoothIconPicker(icon, onSelect = { icon = it })
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            Button(onClick = { onSave(BluetoothDeviceOverride(alias = alias, icon = icon)) }) {
                Text(stringResource(R.string.glance_bluetooth_save))
            }
            TextButton(
                onClick = {
                    alias = ""
                    icon = null
                    onSave(BluetoothDeviceOverride())
                },
            ) {
                Text(stringResource(R.string.glance_bluetooth_clear))
            }
        }
    }
}

@Composable
private fun BluetoothIconPicker(
    selected: BluetoothDeviceIcon?,
    onSelect: (BluetoothDeviceIcon?) -> Unit,
) {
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
        BluetoothDeviceIcon.pickerOrder.forEach { candidate ->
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

private const val MAX_ALIAS_INPUT = 40

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun BluetoothDeviceSheetContentPreview() {
    DastLauncherTheme {
        BluetoothDeviceSheetContent(
            devices = listOf(
                BluetoothGlanceDevice(
                    address = "00:11:22:33:44:55",
                    displayName = "Headphones",
                    icon = BluetoothDeviceIcon.Headphones,
                    batteryPercent = 80,
                    alias = null,
                    manualIcon = null,
                    pinned = true,
                ),
                BluetoothGlanceDevice(
                    address = "66:77:88:99:AA:BB",
                    displayName = "Watch",
                    icon = BluetoothDeviceIcon.Smartwatch,
                    batteryPercent = null,
                    alias = null,
                    manualIcon = null,
                    pinned = false,
                ),
            ),
            pinnedAddress = "00:11:22:33:44:55",
            permissionGranted = true,
            onEvent = {},
        )
    }
}
