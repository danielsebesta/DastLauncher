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

/**
 * Which setup cards still show. Dismissing one writes the choice to [OnboardingPreferences] (the already
 * registered onboarding store), so the card stays gone across starts; opening settings changes nothing here.
 */
@HiltViewModel
internal class SetupCardsViewModel @Inject internal constructor(
    private val preferences: OnboardingPreferences,
) : ViewModel() {
    val uiState: StateFlow<SetupCardsUiState> = preferences.dismissedSetupCards
        .map { dismissed -> SetupCardsUiState(cards = SetupCard.entries.filter { it !in dismissed }) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
            initialValue = SetupCardsUiState(),
        )

    fun onEvent(event: SetupCardsEvent) {
        when (event) {
            is SetupCardsEvent.Dismissed -> preferences.dismissSetupCard(event.card)

            // The host route intercepts this and opens settings; the view model has nothing to store.
            is SetupCardsEvent.OpenRequested -> Unit
        }
    }
}
