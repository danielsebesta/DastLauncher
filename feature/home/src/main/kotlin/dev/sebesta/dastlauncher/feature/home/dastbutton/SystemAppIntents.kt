package dev.sebesta.dastlauncher.feature.home.dastbutton

import android.content.Intent
import android.provider.AlarmClock
import dev.sebesta.dastlauncher.data.settings.DastButtonAction

/**
 * The plain system intents behind the Dast Button's system-app actions: the default calculator and calendar by
 * their app category, the clock app's alarm list and the voice assistant. Empty for every other action.
 *
 * [forLaunch] wraps a category in a main selector, which reaches a launcher activity that does not declare the
 * default category; [forQuery] is the bare intent, which `PackageManager` can match against the manifest queries.
 * The assistant tries `ACTION_ASSIST`, the default digital assistant, first and falls back to the older voice
 * command intent on devices whose assistant only answers that.
 */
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
