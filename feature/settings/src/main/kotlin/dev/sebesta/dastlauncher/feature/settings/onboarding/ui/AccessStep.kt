package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessKind
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardStep

@Composable
internal fun AccessStep(
    state: WizardState,
    onAllow: (AccessState) -> Unit,
    onPutOff: (AccessKind) -> Unit,
    onOpenAppInfo: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WizardPage(
        title = stringResource(R.string.wizard_access_title),
        text = stringResource(R.string.wizard_access_text),
        modifier = modifier,
        picture = Illustration.Permissions,
        actions = {
            if (state.undecided > 0) {
                Text(
                    text = pluralStringResource(R.plurals.wizard_access_undecided, state.undecided, state.undecided),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = Spacing.ExtraSmall)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            WizardPrimaryAction(
                label = stringResource(if (state.isLast) R.string.wizard_finish else R.string.wizard_continue),
                onClick = onContinue,
                enabled = state.canContinue,
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            state.access.forEach { access ->
                AccessCard(
                    state = access,
                    onAllow = { onAllow(access) },
                    onPutOff = { onPutOff(access.kind) },
                    onOpenAppInfo = onOpenAppInfo,
                )
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 760)
@Composable
private fun AccessStepPreview() {
    DastLauncherTheme {
        Surface {
            AccessStep(
                state = WizardState(step = WizardStep.Access, access = AccessKind.entries.map { AccessState(it) }),
                onAllow = {},
                onPutOff = {},
                onOpenAppInfo = {},
                onContinue = {},
            )
        }
    }
}
