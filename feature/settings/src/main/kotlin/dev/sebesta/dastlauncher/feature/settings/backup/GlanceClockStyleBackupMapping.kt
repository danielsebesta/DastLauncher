package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle

/**
 * The translation between the live glance clock style and its backup choice. The glance preferences persist the
 * style under the same enum name; the wire names are stable backup keys, so a renamed style never rewrites files.
 * A file without the choice, or with a value this version does not know, reads as the default face.
 */
internal object GlanceClockStyleBackupMapping {
    /** The wire name [style] travels under. */
    fun toWire(style: GlanceClockStyle): String = when (style) {
        GlanceClockStyle.Default -> SettingKey.CLOCK_STYLE_DEFAULT
        GlanceClockStyle.BoldTwoLine -> SettingKey.CLOCK_STYLE_BOLD_TWO_LINE
    }

    /** The style the wire choice in [settings] names; anything unrecognised is the default. */
    fun fromWire(settings: BackupSettings): GlanceClockStyle = when (
        settings.choices[SettingKey.GLANCE_CLOCK_STYLE]
    ) {
        SettingKey.CLOCK_STYLE_BOLD_TWO_LINE -> GlanceClockStyle.BoldTwoLine
        else -> GlanceClockStyle.Default
    }
}
