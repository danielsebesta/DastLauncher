package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreathPhase

/**
 * The full-screen pause before a flagged app opens: a breathing circle, the seconds left, and the ways out.
 * "Open anyway" stays disabled until the countdown finishes, while "Skip the pause" opens the app at once (a
 * full-screen gate is never inescapable) and "Not now" cancels the launch; all three are visible 48 dp buttons.
 * The countdown is a polite live region and the progress bar carries its range, so TalkBack follows the pause
 * without a gesture. System Back is "Not now". With reduced motion the circle does not move, but the seconds and
 * the progress bar still count the pause down.
 */
@Composable
fun UsageBreakerScreen(
    state: UsageBreakerUiState,
    onEvent: (UsageBreakerEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onEvent(UsageBreakerEvent.NotNow) }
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
                val progressDescription = stringResource(R.string.usagebreaker_progress, state.appLabel)
                val secondsDescription = stringResource(R.string.usagebreaker_seconds_remaining, state.remainingSeconds)
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Spacing.Large)
                        .semantics {
                            contentDescription = progressDescription
                            stateDescription = secondsDescription
                            progressBarRangeInfo = ProgressBarRangeInfo(state.progress, 0f..1f)
                        },
                )
                Text(
                    text = stringResource(R.string.usagebreaker_progress, state.appLabel),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacing.Small),
                )
                Spacer(modifier = Modifier.weight(1f))
                // The weighted spacer is zero once a large font makes the column scroll; this keeps the actions apart.
                Spacer(modifier = Modifier.height(Spacing.ExtraLarge))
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
    val waitingDescription = stringResource(R.string.usagebreaker_open_anyway_waiting, state.remainingSeconds)
    Column {
        Button(
            onClick = { onEvent(UsageBreakerEvent.OpenAnyway) },
            enabled = state.canOpenAnyway,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.MinTouchTarget)
                .semantics {
                    if (!state.canOpenAnyway) {
                        stateDescription = waitingDescription
                    }
                },
        ) {
            Text(text = stringResource(R.string.usagebreaker_open_anyway))
        }
        // The skip: a full-screen gate is never inescapable, so "Skip the pause" opens the app at once while the
        // countdown still runs; once it has finished, "Open anyway" takes over and the skip disappears.
        if (!state.canOpenAnyway) {
            TextButton(
                onClick = { onEvent(UsageBreakerEvent.OpenAnyway) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Sizes.MinTouchTarget)
                    .padding(top = Spacing.Small),
            ) {
                Text(text = stringResource(R.string.usagebreaker_skip_pause))
            }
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
                .testTag(UsageBreakerTestTags.BREATH_CIRCLE)
                .sizeIn(minWidth = UsageBreakerTokens.BreathCircle, minHeight = UsageBreakerTokens.BreathCircle)
                .squareAtLeast()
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
                modifier = Modifier
                    .padding(Spacing.Large)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/**
 * Keeps the circle round when its text outgrows [UsageBreakerTokens.BreathCircle], as it does at 200 % font scale:
 * the side becomes the larger of the content's width and height.
 */
private fun Modifier.squareAtLeast(): Modifier = layout { measurable, constraints ->
    val natural = measurable.measure(constraints)
    val side = maxOf(natural.width, natural.height).coerceAtMost(minOf(constraints.maxWidth, constraints.maxHeight))
    val placeable = measurable.measure(constraints.copy(minWidth = side, minHeight = side))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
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
