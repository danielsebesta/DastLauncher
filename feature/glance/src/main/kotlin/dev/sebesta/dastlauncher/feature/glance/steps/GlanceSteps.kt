package dev.sebesta.dastlauncher.feature.glance.steps

import dev.sebesta.dastlauncher.feature.glance.GlanceEvent
import dev.sebesta.dastlauncher.feature.glance.GlanceLauncher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.time.LocalDate

internal class GlanceSteps(
    private val source: StepsSource,
    private val preferences: StepsPreferences,
    private val launcher: GlanceLauncher,
    private val scope: CoroutineScope,
    private val today: () -> LocalDate,
    private val onChanged: () -> Unit,
) {
    private var access = StepsAccess.Unavailable
    private var latest: DailySteps? = null
    private var reading: Job? = null
    private var resumed = false

    var permissionToAsk = false
        private set

    val state: StepsState
        get() = StepsState(
            available = access != StepsAccess.Unavailable,
            on = preferences.enabled.value && access == StepsAccess.Granted,
            count = todays()?.count,
        )

    fun watch() {
        scope.launch { preferences.enabled.collect { refresh() } }
    }

    fun resume() {
        resumed = true
        refresh()
    }

    fun pause() {
        resumed = false
        reading?.cancel()
    }

    fun refresh() {
        if (!resumed) return
        reading?.cancel()
        reading = scope.launch {
            access = source.access()
            val shown = preferences.enabled.value && access == StepsAccess.Granted
            latest = if (shown) source.today() ?: latest else null
            onChanged()
        }
    }

    fun handle(event: GlanceEvent): Boolean {
        when (event) {
            is GlanceEvent.StepsEnabledChanged -> changeEnabled(event.enabled)
            is GlanceEvent.StepsPermissionAnswered -> answer(event)
            GlanceEvent.StepsTapped -> launcher.openSteps(todays()?.sourcePackage)
            else -> return false
        }
        onChanged()
        return true
    }

    private fun todays(): DailySteps? = latest?.takeIf { it.date == today() }

    private fun changeEnabled(enabled: Boolean) {
        permissionToAsk = enabled && access != StepsAccess.Granted
        scope.launch { preferences.setEnabled(enabled) }
    }

    private fun answer(event: GlanceEvent.StepsPermissionAnswered) {
        permissionToAsk = false
        if (!event.granted && !event.dialogShown) launcher.openStepsAccess()
        refresh()
    }
}
