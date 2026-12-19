package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey

internal val DAST_BUTTON_WIRE_KEYS: List<String> = listOf(SettingKey.DAST_BUTTON_TAP, SettingKey.DAST_BUTTON_SWIPE_UP)

private val DAST_TAP_ACTIONS: Set<String> = setOf(
    SettingKey.DAST_ACTION_SEARCH,
    SettingKey.DAST_ACTION_FLASHLIGHT,
    SettingKey.DAST_ACTION_CAMERA,
    SettingKey.DAST_ACTION_NOTIFICATION_SUMMARY,
    SettingKey.DAST_ACTION_QUICK_ACTIONS,
    SettingKey.DAST_ACTION_LOCK_SCREEN,
    SettingKey.DAST_ACTION_NOTIFICATION_SHADE,
    SettingKey.DAST_ACTION_ADD_WIDGET,
    SettingKey.DAST_ACTION_OPEN_SETTINGS,
    SettingKey.DAST_ACTION_CALCULATOR,
    SettingKey.DAST_ACTION_ALARMS,
    SettingKey.DAST_ACTION_CALENDAR,
    SettingKey.DAST_ACTION_VOICE_ASSISTANT,
    SettingKey.DAST_ACTION_OPEN_APP,
    SettingKey.DAST_ACTION_SHORTCUT,
)

internal fun dastShortcutIdKey(wireKey: String): String = "${wireKey}_shortcut_id"

internal fun dastButtonDefinitions(): List<SettingDef> = listOf(
    FlagDef(SettingKey.DAST_BUTTON_ENABLED, true),
    FlagDef(SettingKey.DAST_BUTTON_USE_LOGO, false),
    ChoiceDef(SettingKey.DAST_BUTTON_TAP, SettingKey.DAST_ACTION_SEARCH, DAST_TAP_ACTIONS),
    ChoiceDef(
        SettingKey.DAST_BUTTON_SWIPE_UP,
        SettingKey.DAST_ACTION_CAMERA,
        DAST_TAP_ACTIONS + SettingKey.DAST_ACTION_NOTHING,
    ),
) + DAST_BUTTON_WIRE_KEYS.flatMap { wireKey ->
    (gesturePayloadKeys(wireKey) + dastShortcutIdKey(wireKey)).map { payloadKey -> TextDef(payloadKey, "") }
}

internal fun BackupSettings.dastButtonChoice(definition: ChoiceDef, raw: String?): String? {
    if (definition.key !in DAST_BUTTON_WIRE_KEYS) return null
    val complete = when (raw) {
        SettingKey.DAST_ACTION_OPEN_APP -> gestureAppPayloadPresent(definition.key)

        SettingKey.DAST_ACTION_SHORTCUT ->
            gestureAppPayloadPresent(definition.key) && !texts[dastShortcutIdKey(definition.key)].isNullOrBlank()

        else -> true
    }
    return when {
        complete -> null
        definition.key == SettingKey.DAST_BUTTON_TAP -> definition.default
        else -> SettingKey.DAST_ACTION_NOTHING
    }
}

internal fun BackupSettings.migrateLegacyCornerActions(choices: MutableMap<String, String>) {
    if (SettingKey.DAST_BUTTON_TAP in this.choices) return
    if (flags[SettingKey.CORNER_ACTION_ENABLED] != true) return
    choices[SettingKey.DAST_BUTTON_TAP] = SettingKey.DAST_ACTION_QUICK_ACTIONS
}
