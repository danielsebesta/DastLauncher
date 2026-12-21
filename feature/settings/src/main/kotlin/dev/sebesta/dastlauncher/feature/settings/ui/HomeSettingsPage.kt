package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.get
import dev.sebesta.dastlauncher.data.settings.with
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.clockstyle.labelRes
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

@Composable
internal fun HomeSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
    clockTapAction: GlanceTapAction = GlanceTapAction.ClockDefault,
    dateTapAction: GlanceTapAction = GlanceTapAction.DateDefault,
) {
    var choosingThumbSide by rememberSaveable { mutableStateOf(false) }
    var choosingClockStyle by rememberSaveable { mutableStateOf(false) }
    var choosingTap by rememberSaveable { mutableStateOf<TapTarget?>(null) }
    var pickingAppFor by rememberSaveable { mutableStateOf<TapTarget?>(null) }
    var choosingRotation by rememberSaveable { mutableStateOf(false) }
    var choosingButton by rememberSaveable { mutableStateOf<DastButtonSlot?>(null) }
    SettingsPageColumn(modifier = modifier) {
        SettingsGroup(stringResource(R.string.settings_home_group_screen)) {
            HomeSettingsGroup(
                state = state,
                onEvent = onEvent,
                enabled = !state.isLoading,
                onChooseThumbSide = { choosingThumbSide = true },
                clockStyle = clockStyle,
                onChooseClockStyle = { choosingClockStyle = true },
                clockTapAction = clockTapAction,
                onChooseClockTap = { choosingTap = TapTarget.Clock },
                dateTapAction = dateTapAction,
                onChooseDateTap = { choosingTap = TapTarget.Date },
                onChooseRotation = { choosingRotation = true },
            )
        }
        DastButtonSettingsGroup(
            state = state,
            onEvent = onEvent,
            enabled = !state.isLoading,
            onChoose = { choosingButton = it },
        )
    }
    DastButtonDialogs(
        state = state,
        choosing = choosingButton,
        onChoosing = { choosingButton = it },
        onEvent = onEvent,
    )
    TapActionDialogs(
        state = state,
        choosing = choosingTap,
        pickingAppFor = pickingAppFor,
        onChoosing = { choosingTap = it },
        onPickingAppFor = { pickingAppFor = it },
        clockTapAction = clockTapAction,
        dateTapAction = dateTapAction,
        onEvent = onEvent,
    )
    HomeChoiceDialogs(
        state = state,
        clockStyle = clockStyle,
        choosingThumbSide = choosingThumbSide,
        onThumbSideChoosing = { choosingThumbSide = it },
        choosingClockStyle = choosingClockStyle,
        onClockStyleChoosing = { choosingClockStyle = it },
        choosingRotation = choosingRotation,
        onRotationChoosing = { choosingRotation = it },
        onEvent = onEvent,
    )
}

@Composable
private fun HomeChoiceDialogs(
    state: SettingsUiState,
    clockStyle: GlanceClockStyle,
    choosingThumbSide: Boolean,
    onThumbSideChoosing: (Boolean) -> Unit,
    choosingClockStyle: Boolean,
    onClockStyleChoosing: (Boolean) -> Unit,
    choosingRotation: Boolean,
    onRotationChoosing: (Boolean) -> Unit,
    onEvent: (SettingsEvent) -> Unit,
) {
    if (choosingThumbSide) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_thumb_side_title),
            choices = ThumbSide.entries.map { SettingsChoice(it, stringResource(it.label())) },
            selected = state.home.thumbSide,
            onSelect = { side ->
                onThumbSideChoosing(false)
                onEvent(SettingsEvent.ThumbSideSelected(side))
            },
            onDismiss = { onThumbSideChoosing(false) },
        )
    }
    if (choosingClockStyle) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_clock_style_title),
            choices = GlanceClockStyle.entries.map { SettingsChoice(it, stringResource(it.labelRes())) },
            selected = clockStyle,
            onSelect = { style ->
                onClockStyleChoosing(false)
                onEvent(SettingsEvent.GlanceClockStyleSelected(style))
            },
            onDismiss = { onClockStyleChoosing(false) },
        )
    }
    if (choosingRotation) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_rotation_title),
            choices = HomeRotation.entries.map { SettingsChoice(it, stringResource(it.label())) },
            selected = state.home.rotation,
            onSelect = { rotation ->
                onRotationChoosing(false)
                onEvent(SettingsEvent.HomeRotationSelected(rotation))
            },
            onDismiss = { onRotationChoosing(false) },
        )
    }
}

@Composable
private fun DastButtonDialogs(
    state: SettingsUiState,
    choosing: DastButtonSlot?,
    onChoosing: (DastButtonSlot?) -> Unit,
    onEvent: (SettingsEvent) -> Unit,
) {
    var pickingAppFor by rememberSaveable { mutableStateOf<DastButtonSlot?>(null) }
    var explainingLock by rememberSaveable { mutableStateOf(false) }
    val button = state.home.dastButton
    fun choose(target: DastButtonSlot, action: DastButtonAction) {
        onEvent(SettingsEvent.DastButtonChanged(button.with(target, action)))
    }
    choosing?.let { target ->
        DastButtonActionSheet(
            target = target,
            selected = button[target],
            lockServiceEnabled = state.lockServiceEnabled,
            onSelect = { choice ->
                onChoosing(null)
                when (choice) {
                    DastButtonChoice.App -> pickingAppFor = target

                    is DastButtonChoice.Fixed -> if (choice.needsLockService(state.lockServiceEnabled)) {
                        explainingLock = true
                    } else {
                        choose(target, choice.action)
                    }
                }
            },
            onDismiss = { onChoosing(null) },
        )
    }
    pickingAppFor?.let { target ->
        AppPickerDialog(
            options = state.gestureAppOptions,
            onSelect = { option ->
                pickingAppFor = null
                choose(
                    target,
                    DastButtonAction.OpenApp(
                        GestureAction.OpenApp(option.packageName, option.activityName, option.profile),
                    ),
                )
            },
            onDismiss = { pickingAppFor = null },
        )
    }
    if (explainingLock) {
        ExplanationSheet(onDismiss = { explainingLock = false }) {
            ExplanationContent(
                title = stringResource(R.string.settings_gesture_lock_disclosure_title),
                body = stringResource(R.string.settings_gesture_lock_disclosure_body),
                continueLabel = stringResource(R.string.settings_gesture_lock_disclosure_continue),
                notNowLabel = stringResource(R.string.settings_gesture_lock_disclosure_not_now),
                onContinue = {
                    explainingLock = false
                    onEvent(SettingsEvent.OpenAccessibilitySettingsRequested)
                },
                onNotNow = { explainingLock = false },
            )
        }
    }
}

private enum class TapTarget { Clock, Date }

@Composable
private fun TapActionDialogs(
    state: SettingsUiState,
    choosing: TapTarget?,
    pickingAppFor: TapTarget?,
    onChoosing: (TapTarget?) -> Unit,
    onPickingAppFor: (TapTarget?) -> Unit,
    clockTapAction: GlanceTapAction,
    dateTapAction: GlanceTapAction,
    onEvent: (SettingsEvent) -> Unit,
) {
    choosing?.let { target ->
        TapActionPickerDialog(
            title = stringResource(
                if (target == TapTarget.Clock) R.string.settings_clock_tap_title else R.string.settings_date_tap_title,
            ),
            selected = if (target == TapTarget.Clock) clockTapAction else dateTapAction,
            lockServiceEnabled = state.lockServiceEnabled,
            onSelect = { choice ->
                onChoosing(null)
                when (choice) {
                    TapActionChoice.OpenApp -> onPickingAppFor(target)
                    is TapActionChoice.Fixed -> onEvent(target.actionEvent(choice.action))
                }
            },
            onDismiss = { onChoosing(null) },
        )
    }
    pickingAppFor?.let { target ->
        AppPickerDialog(
            options = state.gestureAppOptions.distinctBy { it.packageName to it.activityName },
            onSelect = { option ->
                onPickingAppFor(null)
                onEvent(
                    target.actionEvent(
                        GlanceTapAction.OpenApp(option.packageName, option.activityName),
                    ),
                )
            },
            onDismiss = { onPickingAppFor(null) },
        )
    }
}

private fun TapTarget.actionEvent(action: GlanceTapAction): SettingsEvent = when (this) {
    TapTarget.Clock -> SettingsEvent.ClockTapActionSelected(action)
    TapTarget.Date -> SettingsEvent.DateTapActionSelected(action)
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeSettingsPagePreview() {
    DastLauncherTheme {
        HomeSettingsPage(state = SettingsUiState(isHomeApp = true, isLoading = false), onEvent = {})
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeSettingsPageNotHomePreview() {
    DastLauncherTheme {
        HomeSettingsPage(
            state = SettingsUiState(
                home = HomeSettings(thumbSide = ThumbSide.Left, showFavouriteLabels = false, showRail = false),
                isHomeApp = false,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

private fun DastButtonChoice.Fixed.needsLockService(lockServiceEnabled: Boolean): Boolean =
    action == DastButtonAction.LockScreen && !lockServiceEnabled
