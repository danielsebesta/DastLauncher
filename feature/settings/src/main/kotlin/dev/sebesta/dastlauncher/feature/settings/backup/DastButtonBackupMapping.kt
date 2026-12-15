package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings

/**
 * The translation between the live Dast Button (parity L7, X5) and its four backup values. An app action adds its
 * package, activity and profile under the action's own key, exactly as a gesture binding does; a shortcut adds its
 * id as well.
 */
internal object DastButtonBackupMapping {
    /** Adds [button]'s values to the backup maps. */
    fun entries(
        button: DastButtonSettings,
        flags: MutableMap<String, Boolean>,
        choices: MutableMap<String, String>,
        texts: MutableMap<String, String>,
    ) {
        flags[SettingKey.DAST_BUTTON_ENABLED] = button.enabled
        flags[SettingKey.DAST_BUTTON_USE_LOGO] = button.useLogo
        for ((wireKey, action) in listOf(
            SettingKey.DAST_BUTTON_TAP to button.tap,
            SettingKey.DAST_BUTTON_SWIPE_UP to button.swipeUp,
        )) {
            choices[wireKey] = toWire(action)
            when (action) {
                is DastButtonAction.OpenApp -> texts.putAll(GestureBackupMapping.payloadTexts(wireKey, action.target))

                is DastButtonAction.Shortcut -> {
                    texts.putAll(GestureBackupMapping.payloadTexts(wireKey, action.app))
                    texts["${wireKey}_shortcut_id"] = action.shortcutId
                }

                else -> Unit
            }
        }
    }

    /** The live button [settings] holds; anything missing or unknown reads as the button's default. */
    fun fromBackup(settings: BackupSettings): DastButtonSettings {
        val defaults = DastButtonSettings()
        val tap = action(settings, SettingKey.DAST_BUTTON_TAP, defaults.tap)
        return DastButtonSettings(
            enabled = settings.flags[SettingKey.DAST_BUTTON_ENABLED] ?: defaults.enabled,
            tap = if (tap == DastButtonAction.Nothing) defaults.tap else tap,
            swipeUp = action(settings, SettingKey.DAST_BUTTON_SWIPE_UP, defaults.swipeUp),
            useLogo = settings.flags[SettingKey.DAST_BUTTON_USE_LOGO] ?: defaults.useLogo,
        )
    }

    private fun action(settings: BackupSettings, wireKey: String, default: DastButtonAction): DastButtonAction {
        val wire = settings.choices[wireKey]
        val app = GestureBackupMapping.fromWire(SettingKey.OPEN_APP, settings.texts, wireKey, GestureAction.Nothing)
            as? GestureAction.OpenApp
        val shortcutId = settings.texts["${wireKey}_shortcut_id"]?.takeIf { it.isNotBlank() }
        val target = when (wire) {
            SettingKey.DAST_ACTION_OPEN_APP -> app?.let(DastButtonAction::OpenApp)

            SettingKey.DAST_ACTION_SHORTCUT -> if (app != null && shortcutId != null) {
                DastButtonAction.Shortcut(app, shortcutId)
            } else {
                null
            }

            else -> BY_WIRE[wire]
        }
        return target ?: default
    }

    private fun toWire(action: DastButtonAction): String = when (action) {
        is DastButtonAction.OpenApp -> SettingKey.DAST_ACTION_OPEN_APP
        is DastButtonAction.Shortcut -> SettingKey.DAST_ACTION_SHORTCUT
        else -> WIRE.getValue(action)
    }

    private val WIRE: Map<DastButtonAction, String> = mapOf(
        DastButtonAction.Search to SettingKey.DAST_ACTION_SEARCH,
        DastButtonAction.Flashlight to SettingKey.DAST_ACTION_FLASHLIGHT,
        DastButtonAction.Camera to SettingKey.DAST_ACTION_CAMERA,
        DastButtonAction.NotificationSummary to SettingKey.DAST_ACTION_NOTIFICATION_SUMMARY,
        DastButtonAction.QuickActions to SettingKey.DAST_ACTION_QUICK_ACTIONS,
        DastButtonAction.LockScreen to SettingKey.DAST_ACTION_LOCK_SCREEN,
        DastButtonAction.NotificationShade to SettingKey.DAST_ACTION_NOTIFICATION_SHADE,
        DastButtonAction.AddWidget to SettingKey.DAST_ACTION_ADD_WIDGET,
        DastButtonAction.OpenSettings to SettingKey.DAST_ACTION_OPEN_SETTINGS,
        DastButtonAction.Calculator to SettingKey.DAST_ACTION_CALCULATOR,
        DastButtonAction.Alarms to SettingKey.DAST_ACTION_ALARMS,
        DastButtonAction.Calendar to SettingKey.DAST_ACTION_CALENDAR,
        DastButtonAction.VoiceAssistant to SettingKey.DAST_ACTION_VOICE_ASSISTANT,
        DastButtonAction.Nothing to SettingKey.DAST_ACTION_NOTHING,
    )

    private val BY_WIRE: Map<String, DastButtonAction> = WIRE.entries.associate { (action, wire) -> wire to action }
}
