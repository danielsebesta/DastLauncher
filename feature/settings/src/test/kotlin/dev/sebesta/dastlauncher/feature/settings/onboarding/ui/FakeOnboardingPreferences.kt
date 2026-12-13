package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeOnboardingPreferences(private val finished: Boolean = false) : OnboardingPreferences {
    private val marked = MutableStateFlow(finished)
    private val dismissed = MutableStateFlow<Set<SetupCard>>(emptySet())

    override val isFinished: Flow<Boolean> = marked.asStateFlow()

    override val dismissedSetupCards: Flow<Set<SetupCard>> = dismissed.asStateFlow()

    /** Whether [markFinished] ran, so a test can check that nothing else finishes onboarding. */
    val isFinishedNow: Boolean get() = marked.value

    override fun markFinished() {
        marked.value = true
    }

    override fun dismissSetupCard(card: SetupCard) {
        dismissed.value = dismissed.value + card
    }
}
