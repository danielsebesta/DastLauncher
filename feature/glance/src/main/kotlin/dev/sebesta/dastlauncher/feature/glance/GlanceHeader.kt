package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeIn
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeOut
import dev.sebesta.dastlauncher.core.designsystem.motion.topStartOrigin
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.theme.glanceClockAutoSize
import dev.sebesta.dastlauncher.core.designsystem.theme.glanceClockTextStyle
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothAccessLine
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceRow
import dev.sebesta.dastlauncher.feature.glance.clock.quietMarker

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlanceHeader(
    state: GlanceUiState,
    onEvent: (GlanceEvent) -> Unit,
    modifier: Modifier = Modifier,
    clockReplacement: (@Composable () -> Unit)? = null,
    dotMatrixSecondOverride: Int? = null,
) {
    Column(
        modifier = modifier.padding(vertical = Spacing.ExtraSmall),
        horizontalAlignment = Alignment.Start,
    ) {
        val onLongPress = { onEvent(GlanceEvent.HeaderLongPressed) }
        GlanceClockAndDate(
            state,
            onEvent,
            onLongPress,
            clockReplacement,
            dotMatrixSecondOverride,
        )
        Slot(
            slot = state.slot.takeIf { state.batteryBesideDate == null },
            doNotDisturbOn = state.doNotDisturbOn,
            onClick = { onEvent(GlanceEvent.SlotTapped) },
            onLongClick = onLongPress,
        )
        if (state.slot == null && state.doNotDisturbOn) {
            DoNotDisturbMoonRow(
                onClick = { onEvent(GlanceEvent.DoNotDisturbTapped) },
                onLongClick = onLongPress,
            )
        }
        BluetoothGlanceRow(
            device = state.bluetoothDevice,
            onClick = { onEvent(GlanceEvent.BluetoothTapped) },
            onChoose = { onEvent(GlanceEvent.BluetoothSheetOpened) },
            onLongClick = onLongPress,
        )
        if (state.bluetoothAccessNeeded) {
            BluetoothAccessLine(
                onClick = { onEvent(GlanceEvent.BluetoothAccessRequested) },
                onLongClick = onLongPress,
            )
        }
    }
}

@Composable
internal fun Clock(
    clock: String,
    action: GlanceTapAction,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = tapActionLabel(action)
    val menuLabel = stringResource(R.string.glance_action_open_menu)
    Text(
        text = quietMarker(clock),
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                interactionSource = null,
                indication = ripple(color = DastTheme.onWallpaperColors.onWallpaper),
                onClickLabel = label,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics { customActions = menuActions(menuLabel, onLongClick) }
            .padding(horizontal = Spacing.Small, vertical = Spacing.ExtraSmall)
            .defaultMinSize(minHeight = Sizes.MinTouchTarget),
        style = DastTheme.onWallpaperColors.shadowed(glanceClockTextStyle()),
        color = DastTheme.onWallpaperColors.onWallpaper,
        maxLines = 1,
        autoSize = glanceClockAutoSize(),
    )
}

@Composable
internal fun Date(
    date: String,
    action: GlanceTapAction,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = tapActionLabel(action)
    val menuLabel = stringResource(R.string.glance_action_open_menu)
    Text(
        text = date,
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                interactionSource = null,
                indication = ripple(color = DastTheme.onWallpaperColors.onWallpaper),
                onClickLabel = label,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics { customActions = menuActions(menuLabel, onLongClick) }
            .padding(horizontal = Spacing.Small, vertical = Spacing.ExtraSmall),
        style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.titleMedium),
        color = DastTheme.onWallpaperColors.onWallpaperVariant,
        maxLines = 2,
    )
}

@Composable
private fun Slot(
    slot: GlanceSlot?,
    doNotDisturbOn: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveMotion {
        val spatial: FiniteAnimationSpec<IntSize> = MaterialTheme.motionScheme.defaultSpatialSpec()
        val spatialScale: FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.defaultSpatialSpec()
        val effects: FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.defaultEffectsSpec()
        val origin = topStartOrigin(isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl)
        AnimatedContent(
            targetState = slot,
            modifier = modifier,
            transitionSpec = {
                val fade = spatialFadeIn(effects, spatialScale, transformOrigin = origin) togetherWith
                    spatialFadeOut(effects, spatialScale, transformOrigin = origin)
                fade.using(SizeTransform(clip = false) { _, _ -> spatial })
            },
            label = "glance slot",
        ) { current ->
            if (current != null) {
                SlotItem(
                    slot = current,
                    doNotDisturbOn = doNotDisturbOn,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
            }
        }
    }
}

@Composable
internal fun SlotItem(
    slot: GlanceSlot,
    doNotDisturbOn: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlanceItem(
        icon = painterResource(slotIcon(slot)),
        text = slotText(slot),
        onClickLabel = slotActionLabel(slot),
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier,
        doNotDisturbOn = doNotDisturbOn,
    )
}

@Composable
internal fun GlanceItem(
    icon: Painter,
    text: String,
    onClickLabel: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    doNotDisturbOn: Boolean = false,
    verticalPadding: Dp = Spacing.Small,
) {
    val menuLabel = stringResource(R.string.glance_action_open_menu)
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                interactionSource = null,
                indication = ripple(color = DastTheme.onWallpaperColors.onWallpaper),
                onClickLabel = onClickLabel,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics { customActions = menuActions(menuLabel, onLongClick) }
            .padding(horizontal = Spacing.Small, vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (doNotDisturbOn) DoNotDisturbMoon()
        Icon(
            painter = icon,
            contentDescription = null,
            tint = DastTheme.onWallpaperColors.onWallpaperVariant,
            modifier = Modifier
                .then(if (doNotDisturbOn) Modifier.padding(start = Spacing.Small) else Modifier)
                .size(Sizes.RowIcon),
        )
        Text(
            text = text,
            modifier = Modifier.padding(start = Spacing.Small),
            style = MaterialTheme.typography.bodyLarge,
            color = DastTheme.onWallpaperColors.onWallpaperVariant,
            maxLines = 2,
        )
    }
}

@Composable
private fun DoNotDisturbMoon(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Outlined.DarkMode,
        contentDescription = stringResource(R.string.glance_do_not_disturb_on),
        tint = DastTheme.onWallpaperColors.onWallpaperVariant,
        modifier = modifier.size(Sizes.RowIcon),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DoNotDisturbMoonRow(
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val menuLabel = stringResource(R.string.glance_action_open_menu)
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                interactionSource = null,
                indication = ripple(color = DastTheme.onWallpaperColors.onWallpaper),
                onClickLabel = stringResource(R.string.glance_action_open_do_not_disturb),
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics { customActions = menuActions(menuLabel, onLongClick) }
            .padding(horizontal = Spacing.Small, vertical = Spacing.Small)
            .defaultMinSize(minHeight = Sizes.MinTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DoNotDisturbMoon()
    }
}

@Composable
private fun slotText(slot: GlanceSlot): String = when (slot) {
    is GlanceSlot.CalendarEvent -> stringResource(R.string.glance_slot_calendar_event, slot.title, slot.timeText)

    GlanceSlot.CalendarPrompt -> stringResource(R.string.glance_slot_calendar_prompt)

    is GlanceSlot.Alarm -> stringResource(R.string.glance_slot_alarm, slot.time)

    is GlanceSlot.Battery -> when (slot.kind) {
        GlanceSlot.Battery.Kind.Charging -> stringResource(R.string.glance_slot_charging, slot.percent)
        GlanceSlot.Battery.Kind.Low -> stringResource(R.string.glance_slot_low_battery, slot.percent)
        GlanceSlot.Battery.Kind.Saver -> stringResource(R.string.glance_slot_battery_saver, slot.percent)
        GlanceSlot.Battery.Kind.Percent -> stringResource(R.string.glance_slot_battery_percent, slot.percent)
    }
}

@Composable
private fun slotActionLabel(slot: GlanceSlot): String = when (slot) {
    is GlanceSlot.CalendarEvent -> stringResource(R.string.glance_action_open_event)
    GlanceSlot.CalendarPrompt -> stringResource(R.string.glance_action_allow_calendar)
    is GlanceSlot.Alarm -> stringResource(R.string.glance_action_open_alarm)
    is GlanceSlot.Battery -> stringResource(R.string.glance_action_open_battery)
}

private fun slotIcon(slot: GlanceSlot): Int = when (slot) {
    is GlanceSlot.CalendarEvent -> R.drawable.glance_ic_calendar
    GlanceSlot.CalendarPrompt -> R.drawable.glance_ic_calendar
    is GlanceSlot.Alarm -> R.drawable.glance_ic_alarm
    is GlanceSlot.Battery -> R.drawable.glance_ic_battery
}
