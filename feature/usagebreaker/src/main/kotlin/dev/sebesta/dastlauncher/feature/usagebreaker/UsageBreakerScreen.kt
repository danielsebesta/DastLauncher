package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreathPhase

@Composable
fun UsageBreakerScreen(
    state: UsageBreakerUiState,
    onEvent: (UsageBreakerEvent) -> Unit,
    modifier: Modifier = Modifier,
    motion: BreathMotion = BreathMotion.Still(openness = 0f),
) {
    BackHandler { onEvent(UsageBreakerEvent.NotNow) }
    ExpressiveMotion {
        Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.ExtraLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PauseTitle(state)
                Spacer(Modifier.weight(1f))
                BreathBloom(
                    motion = motion,
                    finished = state.isFinished,
                    modifier = Modifier
                        .padding(vertical = Spacing.Large)
                        .widthIn(max = UsageBreakerTokens.BloomMaxSize)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .testTag(UsageBreakerTestTags.BLOOM),
                )
                BreathGuide(state)
                Spacer(Modifier.weight(1f))
                PauseActions(state, motion, onEvent)
            }
        }
    }
}

@Composable
private fun PauseTitle(state: UsageBreakerUiState) {
    Crossfade(
        targetState = state.isFinished,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "pause title",
    ) { finished ->
        Text(
            text = stringResource(if (finished) state.reason.finished else state.reason.title, state.appLabel),
            style = MaterialTheme.typography.headlineMediumEmphasized.copy(lineBreak = LineBreak.Heading),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = Spacing.Large).semantics {
                heading()
                if (finished) liveRegion = LiveRegionMode.Polite
            },
        )
    }
}

@Composable
private fun BreathGuide(state: UsageBreakerUiState) {
    Crossfade(
        targetState = state.breathPhase.takeUnless { state.isFinished },
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
        modifier = Modifier.padding(vertical = Spacing.Large),
        label = "breath guide",
    ) { phase ->
        Text(
            text = when (phase) {
                BreathPhase.Inhale -> stringResource(R.string.usagebreaker_breathe_in)
                BreathPhase.Exhale -> stringResource(R.string.usagebreaker_breathe_out)
                null -> ""
            },
            style = MaterialTheme.typography.headlineSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().semantics {
                if (phase != null) liveRegion = LiveRegionMode.Polite
            },
        )
    }
}

@Composable
private fun PauseActions(state: UsageBreakerUiState, motion: BreathMotion, onEvent: (UsageBreakerEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        WaitingButton(
            text = stringResource(state.reason.goOn),
            remainingSeconds = state.remainingSeconds,
            enabled = state.isFinished,
            progress = motion::progress,
            onClick = { onEvent(UsageBreakerEvent.OpenAnyway) },
        )
        TextButton(
            onClick = { onEvent(UsageBreakerEvent.NotNow) },
            modifier = Modifier.fillMaxWidth().heightIn(min = UsageBreakerTokens.ActionHeight),
        ) {
            Text(
                text = stringResource(state.reason.stay),
                style = MaterialTheme.typography.titleMediumEmphasized,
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
                isFinished = false,
                breathPhase = BreathPhase.Inhale,
            ),
            onEvent = {},
            motion = BreathMotion.Still(openness = 1f, progress = 0.4f),
        )
    }
}
