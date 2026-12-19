package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.GlanceTapActionCodec

internal object GlanceTapBackupMapping {
    fun payloadTexts(packageKey: String, activityKey: String, action: GlanceTapAction): Map<String, String> {
        if (action !is GlanceTapAction.OpenApp) return emptyMap()
        return mapOf(
            packageKey to action.packageName,
            activityKey to action.activityName.orEmpty(),
        )
    }

    fun toWire(action: GlanceTapAction): String = when (action) {
        is GlanceTapAction.OpenApp -> SettingKey.OPEN_APP
        else -> GlanceTapActionCodec.encode(action)
    }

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

    fun clockTapActionOf(settings: BackupSettings): GlanceTapAction = fromWire(
        wire = settings.choices[SettingKey.CLOCK_TAP_ACTION],
        texts = settings.texts,
        packageKey = SettingKey.CLOCK_TAP_PACKAGE,
        activityKey = SettingKey.CLOCK_TAP_ACTIVITY,
        default = GlanceTapAction.ClockDefault,
    )

    fun dateTapActionOf(settings: BackupSettings): GlanceTapAction = fromWire(
        wire = settings.choices[SettingKey.DATE_TAP_ACTION],
        texts = settings.texts,
        packageKey = SettingKey.DATE_TAP_PACKAGE,
        activityKey = SettingKey.DATE_TAP_ACTIVITY,
        default = GlanceTapAction.DateDefault,
    )
}
