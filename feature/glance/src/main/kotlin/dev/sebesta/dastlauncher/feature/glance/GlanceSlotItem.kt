package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeIn
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeOut
import dev.sebesta.dastlauncher.core.designsystem.motion.topStartOrigin
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

@Composable
internal fun GlanceSlotLine(
    slot: GlanceSlot?,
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
            contentKey = { it?.itemKey() },
            label = "glance slot",
        ) { current ->
            if (current != null) {
                SlotItem(
                    slot = current,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
            }
        }
    }
}

private fun GlanceSlot.itemKey(): Any = when (this) {
    is GlanceSlot.CalendarEvent -> eventId to beginMillis
    GlanceSlot.CalendarPrompt -> this
    is GlanceSlot.Alarm -> GlanceSlot.Alarm::class
    is GlanceSlot.Battery -> kind
}

@Composable
internal fun SlotItem(
    slot: GlanceSlot,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val event = slot as? GlanceSlot.CalendarEvent
    GlanceItem(
        text = event?.title ?: slotText(slot),
        tap = glanceTap(slotActionLabel(slot), onClick, onLongClick),
        modifier = modifier,
        icon = slotIcon(slot),
        ending = event?.timeText,
        description = event?.let { slotText(it) },
    )
}

@Composable
private fun slotText(slot: GlanceSlot): String = when (slot) {
    is GlanceSlot.CalendarEvent ->
        slot.timeText
            ?.let { stringResource(R.string.glance_slot_calendar_event, slot.title, it) }
            ?: slot.title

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

@Composable
private fun slotIcon(slot: GlanceSlot): Painter = when (slot) {
    is GlanceSlot.CalendarEvent, GlanceSlot.CalendarPrompt -> rememberVectorPainter(Icons.Outlined.CalendarToday)
    is GlanceSlot.Alarm -> rememberVectorPainter(Icons.Outlined.Alarm)
    is GlanceSlot.Battery -> painterResource(batteryIcon(slot.percent))
}

@Preview
@Composable
private fun SlotItemPreview() {
    DastLauncherTheme { SlotItem(slot = GlanceSlot.Alarm("07:00"), onClick = {}, onLongClick = {}) }
}
