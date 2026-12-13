package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreathPhase

/**
 * The full-screen pause before a flagged app opens: a breathing circle, the seconds left, and the two ways out.
 * "Open anyway" stays disabled until the countdown finishes; "Not now" always works. With reduced motion the
 * circle does not move, but the seconds and the progress bar still count the pause down.
 */
@Composable
fun UsageBreakerScreen(
    state: UsageBreakerUiState,
    onEvent: (UsageBreakerEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveMotion {
        Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(Spacing.ExtraLarge)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PauseHeading(state)
                BreathCircle(state)
                Text(
                    text = stringResource(
                        if (state.breathPhase == BreathPhase.Inhale) {
                            R.string.usagebreaker_breathe_in
                        } else {
                            R.string.usagebreaker_breathe_out
                        },
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Spacing.Large),
                )
                Text(
                    text = stringResource(R.string.usagebreaker_progress, state.appLabel),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacing.Small),
                )
                Spacer(modifier = Modifier.weight(1f))
                PauseActions(state, onEvent)
            }
        }
    }
}

@Composable
private fun PauseHeading(state: UsageBreakerUiState) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.usagebreaker_title, state.appLabel),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.usagebreaker_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.Small),
        )
    }
}

@Composable
private fun PauseActions(state: UsageBreakerUiState, onEvent: (UsageBreakerEvent) -> Unit) {
    Column {
        Button(
            onClick = { onEvent(UsageBreakerEvent.OpenAnyway) },
            enabled = state.canOpenAnyway,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.MinTouchTarget),
        ) {
            Text(text = stringResource(R.string.usagebreaker_open_anyway))
        }
        TextButton(
            onClick = { onEvent(UsageBreakerEvent.NotNow) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.MinTouchTarget)
                .padding(top = Spacing.Small),
        ) {
            Text(text = stringResource(R.string.usagebreaker_not_now))
        }
    }
}

@Composable
private fun BreathCircle(state: UsageBreakerUiState) {
    Box(
        modifier = Modifier
            .padding(vertical = Spacing.ExtraExtraLarge)
            .heightIn(min = UsageBreakerTokens.BreathCircleMinHeight)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(UsageBreakerTokens.BreathCircle)
                .graphicsLayer {
                    scaleX = state.breathScale
                    scaleY = state.breathScale
                }
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.usagebreaker_seconds_remaining, state.remainingSeconds),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun UsageBreakerScreenPreview() {
    DastLauncherTheme {
        UsageBreakerScreen(
            state = UsageBreakerUiState(
                appLabel = "News",
                remainingSeconds = 3,
                progress = 0.4f,
                canOpenAnyway = false,
                breathPhase = BreathPhase.Inhale,
                breathScale = 1.05f,
            ),
            onEvent = {},
        )
    }
}
