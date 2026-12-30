package dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.settings.GestureAppOption
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.ui.label

@Composable
internal fun GestureSandbox(
    bindings: GestureBindings,
    apps: List<GestureAppOption>,
    thumbSide: ThumbSide,
    lockServiceEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    var tried by rememberSaveable { mutableStateOf<ConfigurableGesture?>(null) }
    val haptics = rememberDastHaptics()
    fun preview(gesture: ConfigurableGesture) {
        tried = gesture
        if (bindings[gesture] != GestureAction.Nothing) {
            haptics.perform(
                if (gesture == ConfigurableGesture.LongPress) DastHaptic.LongPress else DastHaptic.GestureThreshold,
            )
        }
    }
    Column(
        modifier = modifier.fillMaxWidth().padding(Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        GestureSandboxPane(thumbSide = thumbSide, onGesture = ::preview)
        DemoOutcome(
            hint = stringResource(R.string.settings_gesture_demo_hint),
            outcome = tried?.let { gesture ->
                bindings[gesture].outcome(stringResource(gesture.label(thumbSide)), apps, lockServiceEnabled)
            },
        )
        OutlinedButton(onClick = { preview(ConfigurableGesture.HomeWhileHome) }) {
            Text(stringResource(R.string.settings_gesture_demo_press_home))
        }
    }
}

@Composable
private fun GestureAction.outcome(
    title: String,
    apps: List<GestureAppOption>,
    lockServiceEnabled: Boolean,
): DemoOutcomeText = DemoOutcomeText(
    title = title,
    result = if (this == GestureAction.Nothing) {
        stringResource(R.string.settings_gesture_demo_no_action)
    } else {
        stringResource(R.string.settings_gesture_demo_would_run, label(apps))
    },
    note = if (this == GestureAction.LockScreen && !lockServiceEnabled) {
        stringResource(R.string.settings_gesture_needs_lock_service)
    } else {
        null
    },
)

@Preview(widthDp = 360)
@Composable
private fun GestureSandboxPreview() {
    DastLauncherTheme {
        GestureSandbox(
            bindings = GestureBindings.Defaults,
            apps = emptyList(),
            thumbSide = ThumbSide.Right,
            lockServiceEnabled = false,
        )
    }
}
