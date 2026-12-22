package dev.sebesta.dastlauncher.feature.settings.whatsnew

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.feature.settings.AppVersionSource
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.OnboardingPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WhatsNewViewModel @Inject internal constructor(
    private val source: ChangelogSource,
    private val seen: SeenChangelog,
    private val version: AppVersionSource,
    private val onboarding: OnboardingPreferences,
) : ViewModel() {
    private val shown = MutableStateFlow<WhatsNewState?>(null)

    internal val state: StateFlow<WhatsNewState?> = shown.asStateFlow()

    internal fun showAfterUpdate() {
        viewModelScope.launch {
            if (!onboarding.isFinished.first()) return@launch
            val current = version.versionCode()
            val unread = WhatsNewPolicy.unread(seen.lastSeen(), current, source.versions())
            shown.value = notes(unread)
            if (shown.value == null) seen.markSeen(current)
        }
    }

    internal fun showAll() {
        viewModelScope.launch {
            val current = version.versionCode()
            shown.value = notes(source.versions().filter { it <= current }) ?: WhatsNewState(version.versionName())
        }
    }

    internal fun close() {
        shown.value = null
        viewModelScope.launch { seen.markSeen(version.versionCode()) }
    }

    private suspend fun notes(versions: List<Int>): WhatsNewState? {
        val texts = versions.mapNotNull { source.text(it) }.map(ChangelogMarkdown::parse).filter { it.isNotEmpty() }
        val latest = texts.firstOrNull() ?: return null
        return WhatsNewState(version.versionName(), latest, texts.drop(1).flatten())
    }
}
