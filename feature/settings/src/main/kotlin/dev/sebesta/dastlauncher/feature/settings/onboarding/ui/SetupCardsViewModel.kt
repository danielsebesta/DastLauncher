package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

@HiltViewModel
internal class SetupCardsViewModel @Inject internal constructor(
    private val preferences: OnboardingPreferences,
) : ViewModel() {
    val uiState: StateFlow<SetupCardsUiState> = preferences.dismissedSetupCards
        .map { dismissed -> SetupCardsUiState(cards = SetupCard.entries.filter { it !in dismissed }, loaded = true) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
            initialValue = SetupCardsUiState(),
        )

    fun onEvent(event: SetupCardsEvent) {
        when (event) {
            is SetupCardsEvent.Dismissed -> preferences.dismissSetupCard(event.card)
            is SetupCardsEvent.OpenRequested -> Unit
        }
    }
}
