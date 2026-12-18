package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey

internal fun repairLockOut(settings: BackupSettings): Pair<BackupSettings, List<String>> {
    val flags = settings.flags.toMutableMap()
    val choices = settings.choices.toMutableMap()
    val repairs = mutableListOf<String>()
    if (!searchReachable(settings)) {
        // The glance search button has no live store the applier can write, so a repair that only set
        // its flag would report a fix that never lands. Swipe up is the gesture whose default opens
        // search, and gesture bindings are applied, so the repair goes through it.
        flags[SettingKey.GLANCE_SEARCH_BUTTON] = true
        choices[SettingKey.GESTURE_SWIPE_UP] = SettingKey.OPEN_SEARCH
        repairs += BackupCodec.REPAIR_SEARCH_BUTTON
    }
    val icons = flags.getValue(SettingKey.SHOW_ICONS)
    val labels = flags.getValue(SettingKey.SHOW_LABELS)
    if (!icons && !labels) {
        flags[SettingKey.SHOW_LABELS] = true
        repairs += BackupCodec.REPAIR_LABELS
    }
    return settings.copy(flags = flags, choices = choices) to repairs
}

private fun searchReachable(settings: BackupSettings): Boolean {
    val gestures = GESTURE_WIRE_KEYS.map { wireKey -> settings.choices.getValue(wireKey) }
    val gestureOpensSearch = gestures.any { it == SettingKey.OPEN_SEARCH }
    return gestureOpensSearch || settings.flags.getValue(SettingKey.GLANCE_SEARCH_BUTTON)
}
