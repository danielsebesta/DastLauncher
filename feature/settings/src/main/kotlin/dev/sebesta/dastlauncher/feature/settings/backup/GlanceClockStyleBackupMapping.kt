package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle

/**
 * The translation between the live glance clock style and its backup choice. The wire name is the style's own stable
 * id, which never changes once released. A file without the choice, or with a value this version does not know,
 * reads as the default face.
 */
internal object GlanceClockStyleBackupMapping {
    /** The wire name [style] travels under. */
    fun toWire(style: GlanceClockStyle): String = style.id

    /** The style the wire choice in [settings] names; anything unrecognised is the default. */
    fun fromWire(settings: BackupSettings): GlanceClockStyle =
        GlanceClockStyle.fromId(settings.choices[SettingKey.GLANCE_CLOCK_STYLE])
}
