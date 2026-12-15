package dev.sebesta.dastlauncher.feature.home.dastbutton

import android.content.Intent
import android.provider.AlarmClock
import dev.sebesta.dastlauncher.data.settings.DastButtonAction

/**
 * The plain system intents behind the Dast Button's system-app actions: the default calculator and calendar by
 * their app category, the clock app's alarm list and the voice assistant. Null for every other action.
 *
 * [forLaunch] wraps a category in a main selector, which reaches a launcher activity that does not declare the
 * default category; [forQuery] is the bare intent, which `PackageManager` can match against the manifest queries.
 */
internal object SystemAppIntents {
    fun forLaunch(action: DastButtonAction): Intent? = when (action) {
        DastButtonAction.Calculator -> Intent.makeMainSelectorActivity(
            Intent.ACTION_MAIN,
            Intent.CATEGORY_APP_CALCULATOR,
        )

        DastButtonAction.Calendar -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)

        DastButtonAction.Alarms -> Intent(AlarmClock.ACTION_SHOW_ALARMS)

        else -> null
    }

    fun forQuery(action: DastButtonAction): Intent? = when (action) {
        DastButtonAction.Calculator -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALCULATOR)
        DastButtonAction.Calendar -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR)
        DastButtonAction.Alarms -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
        DastButtonAction.VoiceAssistant -> Intent(Intent.ACTION_VOICE_COMMAND)
        else -> null
    }

    val actions: List<DastButtonAction> =
        listOf(
            DastButtonAction.Calculator,
            DastButtonAction.Alarms,
            DastButtonAction.Calendar,
            DastButtonAction.VoiceAssistant,
        )
}
