package dev.sebesta.dastlauncher.feature.home.dastbutton

import android.content.Intent
import android.provider.AlarmClock
import dev.sebesta.dastlauncher.data.settings.DastButtonAction

internal object SystemAppIntents {
    fun forLaunch(action: DastButtonAction): List<Intent> = when (action) {
        DastButtonAction.Calculator -> listOf(
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALCULATOR),
        )

        DastButtonAction.Calendar -> listOf(
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR),
        )

        DastButtonAction.Alarms -> listOf(Intent(AlarmClock.ACTION_SHOW_ALARMS))

        DastButtonAction.VoiceAssistant -> listOf(Intent(Intent.ACTION_ASSIST), Intent(Intent.ACTION_VOICE_COMMAND))

        else -> emptyList()
    }

    fun forQuery(action: DastButtonAction): List<Intent> = when (action) {
        DastButtonAction.Calculator -> listOf(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALCULATOR))
        DastButtonAction.Calendar -> listOf(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR))
        DastButtonAction.Alarms -> listOf(Intent(AlarmClock.ACTION_SHOW_ALARMS))
        DastButtonAction.VoiceAssistant -> listOf(Intent(Intent.ACTION_ASSIST), Intent(Intent.ACTION_VOICE_COMMAND))
        else -> emptyList()
    }

    val actions: List<DastButtonAction> =
        listOf(
            DastButtonAction.Calculator,
            DastButtonAction.Alarms,
            DastButtonAction.Calendar,
            DastButtonAction.VoiceAssistant,
        )
}
