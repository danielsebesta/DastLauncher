package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun OnboardingRoute(
    onOpenHome: () -> Unit,
    homeDemo: @Composable (description: String, modifier: Modifier) -> Unit,
    settings: @Composable (onOpenGuide: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    when (val shown = uiState) {
        OnboardingUiState.Loading -> Unit

        OnboardingUiState.Settings -> settings(viewModel::revisit)

        is OnboardingUiState.Wizard -> WizardRoute(
            state = shown.state,
            onEvent = viewModel::onEvent,
            onRefresh = viewModel::refresh,
            onHomeAnswer = viewModel::homeRequestAnswered,
            homeDemo = homeDemo,
            onFinish = {
                val firstRun = !shown.state.revisit
                viewModel.finish()
                if (firstRun) onOpenHome()
            },
            modifier = modifier,
        )
    }
}
