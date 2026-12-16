package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.theme.glanceClockAutoSize
import dev.sebesta.dastlauncher.core.designsystem.theme.glanceClockTextStyle
import dev.sebesta.dastlauncher.feature.glance.clock.quietMarker

/**
 * The glance header: the clock, the date and at most one contextual item, drawn straight on the wallpaper
 * (glance spec 2.1).
 *
 * Stateless: the clock, the date and the slot all arrive in [state], and each tap leaves as a [GlanceEvent], so the
 * same header can be previewed, recorded and driven by a fake.
 *
 * @param onEvent called for a tap on the clock, on the date and on the slot.
 * @param clockReplacement drawn in the clock's place while a widget replaces it (parity W3); the date stays below.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlanceHeader(
    state: GlanceUiState,
    onEvent: (GlanceEvent) -> Unit,
    modifier: Modifier = Modifier,
    clockReplacement: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.padding(vertical = Spacing.ExtraSmall),
        horizontalAlignment = Alignment.Start,
    ) {
        val onLongPress = { onEvent(GlanceEvent.HeaderLongPressed) }
        if (clockReplacement != null) {
            ClockReplacementBox(onLongPress = onLongPress) { clockReplacement() }
        } else if (state.clockStyle != GlanceClockStyle.Default) {
            StyledClock(state.clock, state.clockStyle, state.clockTapAction, {
                onEvent(GlanceEvent.ClockTapped)
            }, onLongPress)
        } else {
            Clock(state.clock, state.clockTapAction, { onEvent(GlanceEvent.ClockTapped) }, onLongPress)
        }
        val inlineBattery = state.clockStyle.stacked && state.slot is GlanceSlot.Battery
        if (inlineBattery) {
            // Flows rather than sits in a row: at a 200 % font the date alone can fill the line, and the battery then
            // moves under it instead of being pushed off the screen.
            FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
                Date(
                    date = state.date,
                    action = state.dateTapAction,
                    onClick = { onEvent(GlanceEvent.DateTapped) },
                    onLongClick = onLongPress,
                )
                SlotItem(
                    slot = state.slot,
                    doNotDisturbOn = false,
                    onClick = { onEvent(GlanceEvent.SlotTapped) },
                    onLongClick = onLongPress,
                )
            }
        } else {
            Date(
                date = state.date,
                action = state.dateTapAction,
                onClick = { onEvent(GlanceEvent.DateTapped) },
                onLongClick = onLongPress,
            )
        }
        Slot(
            slot = if (inlineBattery) null else state.slot,
            doNotDisturbOn = state.doNotDisturbOn,
            onClick = { onEvent(GlanceEvent.SlotTapped) },
            onLongClick = onLongPress,
        )
        if (state.slot == null && state.doNotDisturbOn) DoNotDisturbMoonRow()
        if (state.mediaControlsAvailable) {
            MediaVisibilityToggle(
                hidden = state.mediaControlsHidden,
                onClick = { onEvent(GlanceEvent.MediaVisibilityToggled) },
            )
        }
    }
}

/**
 * The header's media switch: hides the playing card without pausing it, and brings it back. It is there only
 * while a session qualifies, shown or hidden by the user, and its label says which way it switches.
 */
@Composable
private fun MediaVisibilityToggle(hidden: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label =
        stringResource(if (hidden) R.string.glance_action_show_media else R.string.glance_action_hide_media)
    IconButton(
        onClick = onClick,
        modifier = modifier.size(Sizes.MinTouchTarget),
    ) {
        Icon(
            imageVector = Icons.Outlined.MusicNote,
            contentDescription = label,
            tint = DastTheme.onWallpaperColors.onWallpaperVariant,
            // The end gap shifts the centred glyph to 8 dp from the target's start, the slot icons' axis, while the
            // 48 dp target stays inside the header.
            modifier = Modifier.padding(end = Spacing.Small).size(Sizes.RowIcon),
        )
    }
}

/**
 * The clock: emphasised type on one line, stepping down inside the emphasised scale when a large font scale would
 * wrap it. A time keeps its left-to-right digit order in a right-to-left layout, as formatted text already does.
 */
@Composable
private fun Clock(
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
            .combinedClickable(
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

/** The date: baseline type, one phrase, and a second line rather than a clipped one at a large font scale. */
@Composable
private fun Date(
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
            .combinedClickable(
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

/**
 * The adaptive slot. It collapses to nothing when no rule qualifies, and it changes with the expressive motion
 * scheme: the bounds settle on the expressive spatial spring while the text crossfades on the effects spec, so
 * nothing overshoots. With the system's animations off that scheme snaps and the change is instant (spec 2.3, 5).
 */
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
        val effects: FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.defaultEffectsSpec()
        AnimatedContent(
            targetState = slot,
            modifier = modifier,
            transitionSpec = {
                val fade = fadeIn(effects) togetherWith fadeOut(effects)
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
private fun SlotItem(
    slot: GlanceSlot,
    doNotDisturbOn: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val menuLabel = stringResource(R.string.glance_action_open_menu)
    Row(
        modifier = modifier
            .combinedClickable(
                onClickLabel = slotActionLabel(slot),
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics { customActions = menuActions(menuLabel, onLongClick) }
            .padding(horizontal = Spacing.Small, vertical = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (doNotDisturbOn) DoNotDisturbMoon()
        Icon(
            painter = painterResource(slotIcon(slot)),
            contentDescription = null,
            tint = DastTheme.onWallpaperColors.onWallpaperVariant,
            // The gap goes before the size, or it eats into the 24 dp icon and squashes it next to the moon.
            modifier = Modifier
                .then(if (doNotDisturbOn) Modifier.padding(start = Spacing.Small) else Modifier)
                .size(Sizes.RowIcon),
        )
        Text(
            text = slotText(slot),
            modifier = Modifier.padding(start = Spacing.Small),
            style = MaterialTheme.typography.bodyLarge,
            color = DastTheme.onWallpaperColors.onWallpaperVariant,
            maxLines = 2,
        )
    }
}

/** The moon for Do Not Disturb, drawn ahead of the slot's own icon in the same line. */
@Composable
private fun DoNotDisturbMoon(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Outlined.DarkMode,
        contentDescription = stringResource(R.string.glance_do_not_disturb_on),
        tint = DastTheme.onWallpaperColors.onWallpaperVariant,
        modifier = modifier.size(Sizes.RowIcon),
    )
}

/** The moon alone, when no slot qualifies but Do Not Disturb is on: the context line still shows. */
@Composable
private fun DoNotDisturbMoonRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(horizontal = Spacing.Small, vertical = Spacing.Small),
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
