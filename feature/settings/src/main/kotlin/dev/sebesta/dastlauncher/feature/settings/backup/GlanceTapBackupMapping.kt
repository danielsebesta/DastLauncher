package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.GlanceTapActionCodec

/**
 * The translation between the live glance tap actions and their two backup choices (glance spec section 4).
 *
 * The wire names are the ones [GlanceTapActionCodec] already stores: a named action is its own choice, and an app
 * binding is the `open_app` choice plus the target's package and activity texts, which the codec's import filters
 * already clear when the app is gone. An `open_app` choice without its package reads as the target's default,
 * the same fallback a damaged stored value takes.
 */
internal object GlanceTapBackupMapping {
    /** The picked app's package and activity texts under the target's keys, or none for a named action. */
    fun payloadTexts(packageKey: String, activityKey: String, action: GlanceTapAction): Map<String, String> {
        if (action !is GlanceTapAction.OpenApp) return emptyMap()
        return mapOf(
            packageKey to action.packageName,
            activityKey to action.activityName.orEmpty(),
        )
    }

    /** The wire choice [action] is stored under. */
    fun toWire(action: GlanceTapAction): String = when (action) {
        is GlanceTapAction.OpenApp -> SettingKey.OPEN_APP
        else -> GlanceTapActionCodec.encode(action)
    }

    /**
     * The action the wire choice [wire] names for one target. An app choice without its package is the target's
     * [default]; an unknown or missing choice falls back to it too.
     */
    fun fromWire(
        wire: String?,
        texts: Map<String, String>,
        packageKey: String,
        activityKey: String,
        default: GlanceTapAction,
    ): GlanceTapAction {
        if (wire == SettingKey.OPEN_APP) {
            val packageName = texts[packageKey]?.takeIf { it.isNotBlank() } ?: return default
            val activityName = texts[activityKey]?.takeIf { it.isNotBlank() }
            return GlanceTapAction.OpenApp(packageName, activityName)
        }
        return GlanceTapActionCodec.decode(wire, default)
    }

    /** The two targets' choices and app payload texts, as [BackupSettingsMapping.fromLive] writes them. */
    fun entries(
        clockTapAction: GlanceTapAction,
        dateTapAction: GlanceTapAction,
        choices: MutableMap<String, String>,
        texts: MutableMap<String, String>,
    ) {
        choices[SettingKey.CLOCK_TAP_ACTION] = toWire(clockTapAction)
        choices[SettingKey.DATE_TAP_ACTION] = toWire(dateTapAction)
        texts.putAll(payloadTexts(SettingKey.CLOCK_TAP_PACKAGE, SettingKey.CLOCK_TAP_ACTIVITY, clockTapAction))
        texts.putAll(payloadTexts(SettingKey.DATE_TAP_PACKAGE, SettingKey.DATE_TAP_ACTIVITY, dateTapAction))
    }

    /** The glance "Clock tap opens" action [settings] holds; a missing choice reads as the spec default. */
    fun clockTapActionOf(settings: BackupSettings): GlanceTapAction = fromWire(
        wire = settings.choices[SettingKey.CLOCK_TAP_ACTION],
        texts = settings.texts,
        packageKey = SettingKey.CLOCK_TAP_PACKAGE,
        activityKey = SettingKey.CLOCK_TAP_ACTIVITY,
        default = GlanceTapAction.ClockDefault,
    )

    /** The glance "Date tap opens" action [settings] holds; a missing choice reads as the spec default. */
    fun dateTapActionOf(settings: BackupSettings): GlanceTapAction = fromWire(
        wire = settings.choices[SettingKey.DATE_TAP_ACTION],
        texts = settings.texts,
        packageKey = SettingKey.DATE_TAP_PACKAGE,
        activityKey = SettingKey.DATE_TAP_ACTIVITY,
        default = GlanceTapAction.DateDefault,
    )
}
