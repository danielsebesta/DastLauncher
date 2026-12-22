package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.util.Consumer
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.data.homerole.openHomeAppSettings
import dev.sebesta.dastlauncher.data.homerole.rememberHomeRoleRequest

@Composable
fun OnboardingRoute(
    onOpenHome: () -> Unit,
    settings: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val requestHomeRole = rememberHomeRoleRequest(
        onReturn = { viewModel.onEvent(OnboardingEvent.HomeRoleRequestAnswered) },
    )
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.refreshHomeRole() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshHomeRole() }
    HomeButtonLeavesReady(enabled = uiState == OnboardingUiState.Ready) {
        viewModel.onEvent(OnboardingEvent.ReadyPassed)
    }

    OnboardingStepTransition(uiState) { state ->
        when (state) {
            OnboardingUiState.Loading -> Unit

            OnboardingUiState.Settings -> settings()

            OnboardingUiState.Ready -> ReadyScreen(
                onEvent = { event ->
                    viewModel.onEvent(event)
                    if (event == OnboardingEvent.ReadyPassed) onOpenHome()
                },
                modifier = modifier,
            )

            OnboardingUiState.Picker -> FavouritePickerRoute(
                modifier = modifier,
                onDone = {
                    viewModel.onEvent(OnboardingEvent.ReadyPassed)
                    onOpenHome()
                },
                onCancel = { viewModel.onEvent(OnboardingEvent.PickerDismissed) },
            )

            is OnboardingUiState.Welcome -> OnboardingRestoreRoute(
                state = state,
                onEvent = { event ->
                    when (event) {
                        OnboardingEvent.HomeRoleRequested ->
                            if (state.opensHomeSettings) context.openHomeAppSettings() else requestHomeRole()

                        OnboardingEvent.LookAroundRequested -> onOpenHome()

                        else -> viewModel.onEvent(event)
                    }
                },
                onOpenHome = onOpenHome,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun HomeButtonLeavesReady(enabled: Boolean, onPassReady: () -> Unit) {
    val activity = LocalActivity.current as? ComponentActivity
    val currentOnPassReady by rememberUpdatedState(onPassReady)
    DisposableEffect(activity, enabled) {
        val listener = Consumer<Intent> { intent ->
            if (intent.hasCategory(Intent.CATEGORY_HOME)) currentOnPassReady()
        }
        if (enabled) activity?.addOnNewIntentListener(listener)
        onDispose { activity?.removeOnNewIntentListener(listener) }
    }
}
