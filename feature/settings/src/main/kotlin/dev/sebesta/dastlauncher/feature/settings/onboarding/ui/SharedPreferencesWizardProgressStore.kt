package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessDecision
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessKind
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardOrigin
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardProgress
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardProgressStore
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardStep
import javax.inject.Inject

private const val KEY_STEP = "wizard_step"
private const val KEY_ORIGIN = "wizard_origin"
private const val KEY_HOME_DECLINES = "wizard_home_declines"
private const val KEY_TRIES_FIRST = "wizard_tries_first"

internal class SharedPreferencesWizardProgressStore @Inject constructor(
    @ApplicationContext context: Context,
) : WizardProgressStore {
    private val preferences = context.getSharedPreferences(ONBOARDING_PREFERENCES, Context.MODE_PRIVATE)

    override fun read(): WizardProgress = WizardProgress(
        step = preferences.getString(KEY_STEP, null).named(WizardStep.entries) ?: WizardStep.Welcome,
        origin = preferences.getString(KEY_ORIGIN, null).named(WizardOrigin.entries),
        decisions = AccessKind.entries.mapNotNull { kind ->
            preferences.getString(kind.preferenceKey, null).named(AccessDecision.entries)?.let { kind to it }
        }.toMap(),
        homeDeclines = preferences.getInt(KEY_HOME_DECLINES, 0),
        triesFirst = preferences.getBoolean(KEY_TRIES_FIRST, false),
    )

    override fun write(progress: WizardProgress) = preferences.edit {
        putString(KEY_STEP, progress.step.name)
        putString(KEY_ORIGIN, progress.origin?.name)
        putInt(KEY_HOME_DECLINES, progress.homeDeclines)
        putBoolean(KEY_TRIES_FIRST, progress.triesFirst)
        progress.decisions.forEach { (kind, decision) -> putString(kind.preferenceKey, decision.name) }
    }

    override fun clear() = preferences.edit {
        remove(KEY_STEP)
        remove(KEY_ORIGIN)
        remove(KEY_HOME_DECLINES)
        remove(KEY_TRIES_FIRST)
        AccessKind.entries.forEach { remove(it.preferenceKey) }
    }

    private fun <T : Enum<T>> String?.named(entries: List<T>): T? = entries.firstOrNull { it.name == this }

    private val AccessKind.preferenceKey: String get() = "wizard_access_${name.lowercase()}"
}
