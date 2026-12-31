package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardStep

@Composable
internal fun HomeAppStep(
    state: WizardState,
    onRequestHome: () -> Unit,
    onTryFirst: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val refused = !state.isHomeApp && state.homeDeclines > 0
    WizardPage(
        title = stringResource(if (state.isHomeApp) R.string.wizard_home_done_title else R.string.wizard_home_title),
        text = stringResource(if (state.isHomeApp) R.string.wizard_home_done_text else R.string.wizard_home_text),
        modifier = modifier,
        picture = if (state.isHomeApp) Illustration.HomeAppDone else Illustration.HomeApp,
        centerContent = true,
        actions = {
            if (state.isHomeApp) {
                WizardPrimaryAction(stringResource(R.string.wizard_continue), onContinue)
            } else {
                WizardPrimaryAction(
                    stringResource(
                        if (state.opensHomeSettings) R.string.wizard_home_settings else R.string.wizard_home_set,
                    ),
                    onRequestHome,
                )
                if (state.revisit) {
                    WizardSecondaryAction(stringResource(R.string.wizard_continue), onContinue)
                } else {
                    WizardSecondaryAction(stringResource(R.string.wizard_home_try), onTryFirst)
                }
            }
        },
    ) {
        if (refused) HomeHelp()
    }
}

@Composable
private fun HomeHelp() {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Column(
            Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
        ) {
            Text(stringResource(R.string.wizard_home_help_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.wizard_home_help_text), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(widthDp = 360, heightDp = 760)
@Composable
private fun HomeAppStepPreview() {
    DastLauncherTheme {
        Surface { HomeAppStep(WizardState(step = WizardStep.HomeApp, homeDeclines = 1), {}, {}, {}) }
    }
}

@Preview(widthDp = 360, heightDp = 760)
@Composable
private fun HomeAppStepDonePreview() {
    DastLauncherTheme {
        Surface { HomeAppStep(WizardState(step = WizardStep.HomeApp, isHomeApp = true), {}, {}, {}) }
    }
}
