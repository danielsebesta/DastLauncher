package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastLogo
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun WelcomeScreen(
    state: OnboardingUiState.Welcome,
    onEvent: (OnboardingEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    OnboardingPage(
        title = stringResource(R.string.onboarding_welcome_name),
        modifier = modifier,
        actions = {
            if (state.roleWasDeclined) {
                Text(
                    text = stringResource(R.string.onboarding_welcome_later),
                    modifier = Modifier.padding(bottom = Spacing.Small),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (state.restoreStopped) {
                RestoreStoppedLine(Modifier.padding(bottom = Spacing.Small))
            }
            WelcomeActions(state = state, onEvent = onEvent)
        },
    ) {
        WelcomeIntroduction()
    }
}

@Composable
private fun WelcomeIntroduction() {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Large)) {
        Text(
            text = stringResource(R.string.onboarding_welcome_tagline),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = stringResource(R.string.onboarding_welcome_offline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.onboarding_welcome_what_happens),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(R.string.onboarding_welcome_switch_back),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WelcomeActions(state: OnboardingUiState.Welcome, onEvent: (OnboardingEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        Button(
            onClick = { onEvent(OnboardingEvent.HomeRoleRequested) },
            modifier = Modifier.fillMaxWidth().heightIn(min = Sizes.MinTouchTarget),
        ) {
            Text(stringResource(R.string.onboarding_welcome_set_as_home))
        }
        OutlinedButton(
            onClick = { onEvent(OnboardingEvent.RestoreRequested) },
            modifier = Modifier.fillMaxWidth().heightIn(min = Sizes.MinTouchTarget),
            enabled = !state.restoring,
        ) {
            Text(stringResource(R.string.onboarding_welcome_restore))
        }
        TextButton(
            onClick = { onEvent(OnboardingEvent.LookAroundRequested) },
            modifier = Modifier.fillMaxWidth().heightIn(min = Sizes.MinTouchTarget),
            enabled = !state.restoring,
        ) {
            Text(stringResource(R.string.onboarding_welcome_look_around))
        }
    }
}

@Composable
private fun RestoreStoppedLine(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.onboarding_welcome_restore_nothing),
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun WelcomeScreenPreview() {
    DastLauncherTheme { WelcomeScreen(OnboardingUiState.Welcome(), onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun WelcomeScreenAfterDeclinePreview() {
    DastLauncherTheme { WelcomeScreen(OnboardingUiState.Welcome(roleWasDeclined = true), onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun WelcomeScreenRestoreStoppedPreview() {
    DastLauncherTheme { WelcomeScreen(OnboardingUiState.Welcome(restoreStopped = true), onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun WelcomeScreenRestoringPreview() {
    DastLauncherTheme { WelcomeScreen(OnboardingUiState.Welcome(restoring = true), onEvent = {}) }
}
