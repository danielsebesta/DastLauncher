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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The one-time screen after DastLauncher becomes the home app (onboarding spec rules 7 and 8).
 *
 * Rule 7 offers "Pick favourites", "Restore from a backup file" and "Start empty". The import flow does not exist
 * yet, so the screen offers the picker and starting empty, and pressing Home counts as starting empty as well.
 */
@Composable
internal fun ReadyScreen(onEvent: (OnboardingEvent) -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .safeDrawingPadding()
                .padding(Spacing.ExtraLarge),
            verticalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            Text(
                text = stringResource(R.string.onboarding_ready_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                text = stringResource(R.string.onboarding_ready_message),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = stringResource(R.string.onboarding_ready_pressing_home),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.onboarding_ready_later),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Spacing.Small))
            Button(
                onClick = { onEvent(OnboardingEvent.PickFavouritesRequested) },
                modifier = Modifier.fillMaxWidth().heightIn(min = Sizes.MinTouchTarget),
            ) {
                Text(stringResource(R.string.onboarding_ready_pick_favourites))
            }
            TextButton(
                onClick = { onEvent(OnboardingEvent.ReadyPassed) },
                modifier = Modifier.fillMaxWidth().heightIn(min = Sizes.MinTouchTarget),
            ) {
                Text(stringResource(R.string.onboarding_ready_start_empty))
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun ReadyScreenPreview() {
    DastLauncherTheme { ReadyScreen(onEvent = {}) }
}
