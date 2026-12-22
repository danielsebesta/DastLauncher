package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

@Composable
internal fun WizardPrimaryAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = Sizes.AppRowMinHeight),
        enabled = enabled,
    ) {
        Text(label, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun WizardSecondaryAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier.fillMaxWidth().heightIn(min = Sizes.AppRowMinHeight)) {
        Text(label, textAlign = TextAlign.Center)
    }
}

@Preview(widthDp = 360)
@Composable
private fun WizardActionsPreview() {
    DastLauncherTheme {
        Column {
            WizardPrimaryAction("Continue", onClick = {})
            WizardSecondaryAction("Not now", onClick = {})
        }
    }
}
