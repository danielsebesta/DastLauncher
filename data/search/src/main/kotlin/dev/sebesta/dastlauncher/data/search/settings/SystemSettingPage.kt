package dev.sebesta.dastlauncher.data.search.settings

import android.annotation.SuppressLint
import android.provider.Settings
import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.search.R

/**
 * A device settings screen search offers (search spec rule 11). The list is fixed because Android has no public way to
 * search the Settings app; each page opens through its public `Settings.ACTION_*` intent, and a page whose intent the
 * device does not answer is left out.
 *
 * @property action the intent action from the API level the page was added in
 * @property keywordsRes the synonyms that find the page, in the language of the resource: the accent folding of
 *   [dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer] makes them match without their accents
 */
// The action names are compile-time strings, so the newest one is inlined on every API level and does no harm: an
// Android version that does not know the page simply never answers the intent, and the page is left out.
@SuppressLint("InlinedApi")
internal enum class SystemSettingPage(
    @StringRes val titleRes: Int,
    @StringRes val keywordsRes: Int,
    val action: String,
) {
    Wifi(R.string.search_setting_wifi, R.string.search_setting_wifi_keywords, Settings.ACTION_WIFI_SETTINGS),

    Bluetooth(
        R.string.search_setting_bluetooth,
        R.string.search_setting_bluetooth_keywords,
        Settings.ACTION_BLUETOOTH_SETTINGS,
    ),

    MobileNetwork(
        R.string.search_setting_mobile_network,
        R.string.search_setting_mobile_network_keywords,
        Settings.ACTION_NETWORK_OPERATOR_SETTINGS,
    ),

    DataUsage(
        R.string.search_setting_data_usage,
        R.string.search_setting_data_usage_keywords,
        Settings.ACTION_DATA_USAGE_SETTINGS,
    ),

    AirplaneMode(
        R.string.search_setting_airplane_mode,
        R.string.search_setting_airplane_mode_keywords,
        Settings.ACTION_AIRPLANE_MODE_SETTINGS,
    ),

    Nfc(R.string.search_setting_nfc, R.string.search_setting_nfc_keywords, Settings.ACTION_NFC_SETTINGS),

    Display(
        R.string.search_setting_display,
        R.string.search_setting_display_keywords,
        Settings.ACTION_DISPLAY_SETTINGS,
    ),

    Sound(R.string.search_setting_sound, R.string.search_setting_sound_keywords, Settings.ACTION_SOUND_SETTINGS),

    Battery(
        R.string.search_setting_battery,
        R.string.search_setting_battery_keywords,
        Settings.ACTION_BATTERY_SAVER_SETTINGS,
    ),

    Storage(
        R.string.search_setting_storage,
        R.string.search_setting_storage_keywords,
        Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
    ),

    Apps(R.string.search_setting_apps, R.string.search_setting_apps_keywords, Settings.ACTION_APPLICATION_SETTINGS),

    DefaultApps(
        R.string.search_setting_default_apps,
        R.string.search_setting_default_apps_keywords,
        Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
    ),

    // There is no public action for the top-level notification page before Android 13, so older devices leave it out.
    Notifications(
        R.string.search_setting_notifications,
        R.string.search_setting_notifications_keywords,
        Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS,
    ),

    Location(
        R.string.search_setting_location,
        R.string.search_setting_location_keywords,
        Settings.ACTION_LOCATION_SOURCE_SETTINGS,
    ),

    Security(
        R.string.search_setting_security,
        R.string.search_setting_security_keywords,
        Settings.ACTION_SECURITY_SETTINGS,
    ),

    Privacy(
        R.string.search_setting_privacy,
        R.string.search_setting_privacy_keywords,
        Settings.ACTION_PRIVACY_SETTINGS,
    ),

    Accessibility(
        R.string.search_setting_accessibility,
        R.string.search_setting_accessibility_keywords,
        Settings.ACTION_ACCESSIBILITY_SETTINGS,
    ),

    DateTime(
        R.string.search_setting_date_time,
        R.string.search_setting_date_time_keywords,
        Settings.ACTION_DATE_SETTINGS,
    ),

    Languages(
        R.string.search_setting_languages,
        R.string.search_setting_languages_keywords,
        Settings.ACTION_LOCALE_SETTINGS,
    ),

    Keyboard(
        R.string.search_setting_keyboard,
        R.string.search_setting_keyboard_keywords,
        Settings.ACTION_INPUT_METHOD_SETTINGS,
    ),

    DeveloperOptions(
        R.string.search_setting_developer_options,
        R.string.search_setting_developer_options_keywords,
        Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
    ),

    AboutPhone(
        R.string.search_setting_about_phone,
        R.string.search_setting_about_phone_keywords,
        Settings.ACTION_DEVICE_INFO_SETTINGS,
    ),
    ;

    /** The id of the entry and its usage record: stable, so an opening counts after an update too. */
    val id: String get() = ID_PREFIX + name.lowercase()

    companion object {
        private const val ID_PREFIX = "system-setting:"

        fun fromId(id: String): SystemSettingPage? =
            entries.firstOrNull { it.id == id }
    }
}
