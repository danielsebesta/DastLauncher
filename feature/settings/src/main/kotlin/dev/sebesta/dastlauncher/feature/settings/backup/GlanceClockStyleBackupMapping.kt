package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle

internal object GlanceClockStyleBackupMapping {
    fun toWire(style: GlanceClockStyle): String = style.id

    fun fromWire(settings: BackupSettings): GlanceClockStyle =
        GlanceClockStyle.fromId(settings.choices[SettingKey.GLANCE_CLOCK_STYLE])
}
