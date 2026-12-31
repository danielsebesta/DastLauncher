package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.feature.settings.AppVersionSource
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessDecision
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.LauncherAccess
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardEvent
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardFlow
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardProgress
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardProgressStore
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.progress
import dev.sebesta.dastlauncher.feature.settings.whatsnew.SeenChangelog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

@HiltViewModel
class OnboardingViewModel @Inject internal constructor(
    private val homeRole: HomeRoleRepository,
    private val preferences: OnboardingPreferences,
    private val progressStore: WizardProgressStore,
    private val access: LauncherAccess,
    private val seenChangelog: SeenChangelog,
    private val version: AppVersionSource,
) : ViewModel() {
    private val wizard = MutableStateFlow<WizardState?>(null)
    private val leaving = MutableStateFlow(false)

    internal val uiState: StateFlow<OnboardingUiState> = combine(
        wizard,
        preferences.isFinished,
        leaving,
    ) { state, finished, leaving ->
        when {
            state == null -> OnboardingUiState.Loading
            finished && !state.revisit && !leaving -> OnboardingUiState.Settings
            else -> OnboardingUiState.Wizard(state)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
        initialValue = OnboardingUiState.Loading,
    )

    private val firstStart = viewModelScope.launch {
        wizard.value = started(progressStore.read(), revisit = false)
    }

    init {
        viewModelScope.launch {
            firstStart.join()
            homeRole.isHomeApp.collect { apply(WizardEvent.HomeChecked(it)) }
        }
    }

    internal fun onEvent(event: WizardEvent) {
        apply(event)
        if (event is WizardEvent.AccessPutOff) viewModelScope.launch { access.turnOff(event.kind) }
    }

    fun refresh() {
        homeRole.refresh()
        viewModelScope.launch {
            val before = wizard.value ?: return@launch
            val granted = access.granted()
            apply(WizardEvent.AccessChecked(granted))
            before.access
                .filter { it.waiting && it.kind in granted }
                .forEach { access.turnOn(it.kind) }
        }
    }

    internal fun homeRequestAnswered() {
        homeRole.refresh()
        viewModelScope.launch { if (!homeRole.isHomeApp.first()) apply(WizardEvent.HomeDeclined) }
    }

    fun revisit() {
        viewModelScope.launch {
            firstStart.join()
            wizard.value = started(WizardProgress(), revisit = true)
        }
    }

    fun finish() {
        val state = wizard.value ?: return
        if (!state.revisit) {
            leaving.value = true
            SetupCard.entries.forEach(preferences::dismissSetupCard)
            preferences.markFinished()
            viewModelScope.launch { seenChangelog.markSeen(version.versionCode()) }
            progressStore.clear()
        }
        wizard.value = state.copy(revisit = false)
    }

    private fun apply(event: WizardEvent) {
        val current = wizard.value ?: return
        val next = WizardFlow.on(current, event)
        wizard.value = next
        if (!next.revisit && next.progress != current.progress) progressStore.write(next.progress)
    }

    private suspend fun started(saved: WizardProgress, revisit: Boolean): WizardState {
        val granted = access.granted()
        return WizardState(
            step = saved.step,
            origin = saved.origin,
            isHomeApp = homeRole.isHomeApp.first(),
            homeDeclines = saved.homeDeclines,
            access = access.kinds.map { kind ->
                AccessState(
                    kind = kind,
                    granted = kind in granted,
                    decision = saved.decisions[kind] ?: AccessDecision.Undecided,
                    guide = access.guide(kind),
                )
            },
            revisit = revisit,
            triesFirst = saved.triesFirst,
        )
    }
}
