package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.SettingKey

/**
 * The translation between the live gesture bindings and the seven gesture choices of the backup format.
 *
 * The sealed action names are the stable wire names of the format ([SettingKey]); an "Open an app" binding adds its
 * package, activity and profile under the gesture's own key (the payload keys the codec's catalog names). Shortcuts
 * and Private Space apps can never be a binding target, so the profile is only personal or work.
 */
internal object GestureBackupMapping {
    /** The picked app's three payload texts under [wireKey], or none for an action that names no app. */
    fun payloadTexts(wireKey: String, action: GestureAction): Map<String, String> {
        if (action !is GestureAction.OpenApp) return emptyMap()
        return mapOf(
            "${wireKey}_app_package" to action.packageName,
            "${wireKey}_app_activity" to action.activityName,
            "${wireKey}_app_profile" to profileWire(action.profile),
        )
    }

    /** The wire choice [action] is stored under. */
    fun toWire(action: GestureAction): String = when (action) {
        GestureAction.Nothing -> SettingKey.NOTHING
        GestureAction.OpenSearch -> SettingKey.OPEN_SEARCH
        GestureAction.OpenAppList -> SettingKey.OPEN_APP_LIST
        GestureAction.OpenWidgetPage -> SettingKey.OPEN_WIDGET_PAGE
        GestureAction.OpenHomeMenu -> SettingKey.HOME_MENU
        GestureAction.NotificationShade -> SettingKey.NOTIFICATION_SHADE
        GestureAction.QuickSettings -> SettingKey.QUICK_SETTINGS
        GestureAction.LockScreen -> SettingKey.LOCK_SCREEN
        GestureAction.OpenSettings -> SettingKey.OPEN_SETTINGS
        GestureAction.OpenAppSheet -> SettingKey.OPEN_APP_SHEET
        GestureAction.OpenAppInfo -> SettingKey.OPEN_APP_INFO
        is GestureAction.OpenApp -> SettingKey.OPEN_APP
    }

    /**
     * The action the wire choice [wire] names for the gesture keyed [wireKey]. An app choice without its payload is
     * unbound, as the codec resolves it; an unknown choice falls back to [default], the gesture's own default.
     */
    fun fromWire(wire: String?, texts: Map<String, String>, wireKey: String, default: GestureAction): GestureAction {
        if (wire == SettingKey.OPEN_APP) return openApp(texts, wireKey) ?: GestureAction.Nothing
        return BY_WIRE[wire] ?: default
    }

    private val BY_WIRE: Map<String, GestureAction> = mapOf(
        SettingKey.NOTHING to GestureAction.Nothing,
        SettingKey.OPEN_SEARCH to GestureAction.OpenSearch,
        SettingKey.OPEN_APP_LIST to GestureAction.OpenAppList,
        SettingKey.OPEN_WIDGET_PAGE to GestureAction.OpenWidgetPage,
        SettingKey.HOME_MENU to GestureAction.OpenHomeMenu,
        SettingKey.NOTIFICATION_SHADE to GestureAction.NotificationShade,
        SettingKey.QUICK_SETTINGS to GestureAction.QuickSettings,
        SettingKey.LOCK_SCREEN to GestureAction.LockScreen,
        SettingKey.OPEN_SETTINGS to GestureAction.OpenSettings,
        SettingKey.OPEN_APP_SHEET to GestureAction.OpenAppSheet,
        SettingKey.OPEN_APP_INFO to GestureAction.OpenAppInfo,
    )

    private fun openApp(texts: Map<String, String>, wireKey: String): GestureAction.OpenApp? {
        val packageName = texts["${wireKey}_app_package"]?.takeIf { it.isNotBlank() } ?: return null
        val activityName = texts["${wireKey}_app_activity"]?.takeIf { it.isNotBlank() } ?: return null
        val profile = profileFromWire(texts["${wireKey}_app_profile"]) ?: return null
        return GestureAction.OpenApp(packageName, activityName, profile)
    }

    private fun profileWire(profile: BoundAppProfile): String = when (profile) {
        BoundAppProfile.Personal -> ProfileKind.PERSONAL.wire
        BoundAppProfile.Work -> ProfileKind.WORK.wire
    }

    private fun profileFromWire(wire: String?): BoundAppProfile? = when (wire) {
        ProfileKind.PERSONAL.wire -> BoundAppProfile.Personal
        ProfileKind.WORK.wire -> BoundAppProfile.Work
        else -> null
    }
}
