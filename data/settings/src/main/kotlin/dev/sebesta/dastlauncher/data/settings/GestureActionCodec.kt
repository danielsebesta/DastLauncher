package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction

/**
 * The stored form of a bound action: a stable name, with an "Open an app" payload as
 * `open_app|<package>|<activity>|<profile>` (package and activity names never contain `|`).
 *
 * Reading accepts the wire names written here and the names of the deleted payload-less enum in
 * `data/settings` ("OpenSearch" and friends), so a value written by that model still reads. Its
 * `OpenAnApp` entry named no app, so it has no valid sealed equivalent: it reads as
 * [GestureAction.Nothing] (unbound) rather than inventing a package. An unknown or damaged value
 * falls back to the gesture's default, like every other stored setting.
 */
internal object GestureActionCodec {
    fun encode(action: GestureAction): String = when (action) {
        GestureAction.Nothing -> "nothing"

        GestureAction.OpenSearch -> "open_search"

        GestureAction.OpenAppList -> "open_app_list"

        GestureAction.OpenWidgetPage -> "open_widget_page"

        GestureAction.OpenHomeMenu -> "home_menu"

        GestureAction.NotificationShade -> "notification_shade"

        GestureAction.QuickSettings -> "quick_settings"

        GestureAction.LockScreen -> "lock_screen"

        GestureAction.OpenSettings -> "open_settings"

        GestureAction.OpenAppSheet -> "open_app_sheet"

        GestureAction.OpenAppInfo -> "open_app_info"

        is GestureAction.OpenApp ->
            listOf("open_app", action.packageName, action.activityName, action.profile.name).joinToString("|")
    }

    fun decode(raw: String?, default: GestureAction): GestureAction {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return default
        if (value.startsWith("open_app|")) return decodeOpenApp(value) ?: default
        return BY_NAME[value.lowercase()] ?: default
    }

    private fun decodeOpenApp(value: String): GestureAction.OpenApp? {
        val parts = value.split("|")
        if (parts.size != OPEN_APP_PARTS) return null
        val profile = BoundAppProfile.entries.firstOrNull { it.name == parts[PROFILE_PART] } ?: return null
        if (parts[PACKAGE_PART].isBlank() || parts[ACTIVITY_PART].isBlank()) return null
        return GestureAction.OpenApp(
            packageName = parts[PACKAGE_PART],
            activityName = parts[ACTIVITY_PART],
            profile = profile,
        )
    }

    private val BY_NAME: Map<String, GestureAction> = mapOf(
        "nothing" to GestureAction.Nothing,
        "open_search" to GestureAction.OpenSearch,
        "opensearch" to GestureAction.OpenSearch,
        "open_app_list" to GestureAction.OpenAppList,
        "openapplist" to GestureAction.OpenAppList,
        "open_widget_page" to GestureAction.OpenWidgetPage,
        "openwidgetpage" to GestureAction.OpenWidgetPage,
        "home_menu" to GestureAction.OpenHomeMenu,
        "openhomemenu" to GestureAction.OpenHomeMenu,
        "notification_shade" to GestureAction.NotificationShade,
        "notificationshade" to GestureAction.NotificationShade,
        "quick_settings" to GestureAction.QuickSettings,
        "quicksettings" to GestureAction.QuickSettings,
        "lock_screen" to GestureAction.LockScreen,
        "lockscreen" to GestureAction.LockScreen,
        "open_settings" to GestureAction.OpenSettings,
        "opensettings" to GestureAction.OpenSettings,
        "open_app_sheet" to GestureAction.OpenAppSheet,
        "openappsheet" to GestureAction.OpenAppSheet,
        "open_app_info" to GestureAction.OpenAppInfo,
        "openappinfo" to GestureAction.OpenAppInfo,

        // The deleted payload-less enum entry: no app was ever stored with it, so it is unbound.
        "open_an_app" to GestureAction.Nothing,
        "openanapp" to GestureAction.Nothing,
    )
}

private const val OPEN_APP_PARTS: Int = 4
private const val PACKAGE_PART: Int = 1
private const val ACTIVITY_PART: Int = 2
private const val PROFILE_PART: Int = 3

internal fun String?.toBoundGesture(default: GestureAction): GestureAction =
    GestureActionCodec.decode(this, default)

internal fun GestureAction.toStoredValue(): String = GestureActionCodec.encode(this)
