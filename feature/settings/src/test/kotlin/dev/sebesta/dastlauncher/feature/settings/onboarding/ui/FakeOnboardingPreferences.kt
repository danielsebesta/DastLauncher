package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeOnboardingPreferences(private val finished: Boolean = false) : OnboardingPreferences {
    private val marked = MutableStateFlow(finished)

    override val isFinished: Flow<Boolean> = marked.asStateFlow()

    /** Whether [markFinished] ran, so a test can check that nothing else finishes onboarding. */
    val isFinishedNow: Boolean get() = marked.value

    override fun markFinished() {
        marked.value = true
    }
}
