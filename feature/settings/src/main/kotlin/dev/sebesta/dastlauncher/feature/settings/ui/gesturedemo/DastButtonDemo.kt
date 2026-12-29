package dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.WallpaperSample
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.feature.settings.GestureAppOption
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.ui.label

@Composable
internal fun DastButtonDemo(
    button: DastButtonSettings,
    apps: List<GestureAppOption>,
    lockServiceEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    var tried by rememberSaveable { mutableStateOf<DastDemoInput?>(null) }
    val haptics = rememberDastHaptics()
    Column(
        modifier = modifier.fillMaxWidth().padding(Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        WallpaperSample(Modifier.fillMaxWidth().height(PaneHeight)) {
            DastButtonSample(
                button = button,
                apps = apps,
                onInput = { input ->
                    tried = input
                    if (input == DastDemoInput.SwipeUp && button.swipeUp != DastButtonAction.Nothing) {
                        haptics.perform(DastHaptic.GestureThreshold)
                    }
                },
                modifier = Modifier.align(Alignment.Center),
            )
        }
        DemoOutcome(
            hint = stringResource(R.string.settings_dast_demo_hint),
            outcome = tried?.outcome(button, apps, lockServiceEnabled),
        )
    }
}

@Composable
private fun DastDemoInput.outcome(
    button: DastButtonSettings,
    apps: List<GestureAppOption>,
    lockServiceEnabled: Boolean,
): DemoOutcomeText = when (this) {
    DastDemoInput.Tap ->
        button.tap.outcome(stringResource(R.string.settings_dast_button_tap_title), apps, lockServiceEnabled)

    DastDemoInput.SwipeUp ->
        button.swipeUp.outcome(stringResource(R.string.settings_dast_button_swipe_title), apps, lockServiceEnabled)

    DastDemoInput.Hold -> DemoOutcomeText(
        title = stringResource(R.string.wizard_gesture_hold),
        result = stringResource(
            R.string.settings_gesture_demo_would_run,
            stringResource(R.string.settings_dast_demo_choose),
        ),
    )
}

@Composable
private fun DastButtonAction.outcome(
    title: String,
    apps: List<GestureAppOption>,
    lockServiceEnabled: Boolean,
): DemoOutcomeText = DemoOutcomeText(
    title = title,
    result = if (this == DastButtonAction.Nothing) {
        stringResource(R.string.settings_gesture_demo_no_action)
    } else {
        stringResource(R.string.settings_gesture_demo_would_run, label(apps))
    },
    note = if (this == DastButtonAction.LockScreen && !lockServiceEnabled) {
        stringResource(R.string.settings_gesture_needs_lock_service)
    } else {
        null
    },
)

private val PaneHeight = 136.dp

@Preview(widthDp = 360)
@Composable
private fun DastButtonDemoPreview() {
    DastLauncherTheme {
        DastButtonDemo(button = DastButtonSettings(), apps = emptyList(), lockServiceEnabled = false)
    }
}
