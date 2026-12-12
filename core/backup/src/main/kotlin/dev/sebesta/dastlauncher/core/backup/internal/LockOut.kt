package dev.sebesta.dastlauncher.core.backup.internal

import dev.sebesta.dastlauncher.core.backup.BackupCodec
import dev.sebesta.dastlauncher.core.backup.BackupSettings
import dev.sebesta.dastlauncher.core.backup.SettingKey

internal fun repairLockOut(settings: BackupSettings): Pair<BackupSettings, List<String>> {
    val flags = settings.flags.toMutableMap()
    val repairs = mutableListOf<String>()
    if (!searchReachable(settings)) {
        flags[SettingKey.GLANCE_SEARCH_BUTTON] = true
        repairs += BackupCodec.REPAIR_SEARCH_BUTTON
    }
    val icons = flags.getValue(SettingKey.SHOW_ICONS)
    val labels = flags.getValue(SettingKey.SHOW_LABELS)
    if (!icons && !labels) {
        flags[SettingKey.SHOW_LABELS] = true
        repairs += BackupCodec.REPAIR_LABELS
    }
    return settings.copy(flags = flags) to repairs
}

private fun searchReachable(settings: BackupSettings): Boolean {
    val gestures = listOf(
        settings.choices.getValue(SettingKey.GESTURE_SWIPE_UP),
        settings.choices.getValue(SettingKey.GESTURE_SWIPE_DOWN),
        settings.choices.getValue(SettingKey.GESTURE_DOUBLE_TAP),
        settings.choices.getValue(SettingKey.GESTURE_LONG_PRESS),
    )
    val gestureOpensSearch = gestures.any { it == SettingKey.OPEN_SEARCH }
    return gestureOpensSearch || settings.flags.getValue(SettingKey.GLANCE_SEARCH_BUTTON)
}
