package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardStep

@Composable
internal fun WizardFrame(
    state: WizardState,
    onBack: () -> Unit,
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable (WizardStep) -> Unit,
) {
    ExpressiveMotion {
        Surface(modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding()) {
                WizardTopBar(
                    position = state.position,
                    count = state.steps.size,
                    onBack = onBack.takeIf { state.position > 0 },
                    onClose = onClose,
                )
                WizardStepTransition(state.step, Modifier.weight(1f), content)
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 760)
@Composable
private fun WizardFramePreview() {
    DastLauncherTheme { WizardFrame(WizardState(step = WizardStep.Look), {}, {}) { Text(it.name) } }
}
