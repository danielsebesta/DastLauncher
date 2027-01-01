package dev.sebesta.dastlauncher.feature.settings.search

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.feature.glance.clockstyle.labelRes
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsPage
import dev.sebesta.dastlauncher.core.ui.R as UiR
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle as ClockStyle
import dev.sebesta.dastlauncher.feature.glance.R as GlanceR

enum class SearchableSetting(
    val page: SettingsPage,
    @param:StringRes val title: Int,
    val details: List<Int> = emptyList(),
    @param:StringRes val synonyms: Int? = null,
    val requiresAndroid15: Boolean = false,
) {
    Theme(
        SettingsPage.Theme,
        R.string.settings_theme_title,
        listOf(R.string.settings_theme_system, R.string.settings_theme_light, R.string.settings_theme_dark),
        R.string.settings_search_synonyms_theme,
    ),
    PitchBlack(
        SettingsPage.Theme,
        R.string.settings_pitch_black_title,
        listOf(R.string.settings_pitch_black_summary),
        R.string.settings_search_synonyms_pitch_black,
    ),
    ListDensity(
        SettingsPage.Theme,
        R.string.settings_list_density_title,
        listOf(R.string.settings_density_compact, R.string.settings_density_normal, R.string.settings_density_large),
    ),
    WallpaperDim(
        SettingsPage.Theme,
        R.string.settings_wallpaper_dim_title,
        synonyms = R.string.settings_search_synonyms_wallpaper_dim,
    ),
    Language(
        SettingsPage.Text,
        R.string.settings_language_title,
        synonyms = R.string.settings_search_synonyms_language,
    ),
    Font(
        SettingsPage.Text,
        R.string.settings_font_title,
        listOf(
            R.string.settings_font_bundled,
            R.string.settings_system_font_title,
            R.string.settings_font_add_file,
            R.string.settings_font_remove_file,
        ),
        R.string.settings_search_synonyms_font,
    ),
    FontSize(
        SettingsPage.Text,
        R.string.settings_font_size_title,
        listOf(
            R.string.settings_font_size_small,
            R.string.settings_font_size_default,
            R.string.settings_font_size_large,
            R.string.settings_font_size_larger,
        ),
        R.string.settings_search_synonyms_font_size,
    ),
    IconContrast(
        SettingsPage.Icons,
        R.string.settings_icon_contrast_title,
        synonyms = R.string.settings_search_synonyms_icon_contrast,
    ),
    IconInvert(
        SettingsPage.Icons,
        R.string.settings_icon_invert_title,
        synonyms = R.string.settings_search_synonyms_icon_invert,
    ),
    IconShape(
        SettingsPage.Icons,
        R.string.settings_icon_shape_title,
        synonyms = R.string.settings_search_synonyms_icon_shape,
    ),
    IconsMaterialYou(
        SettingsPage.Icons,
        IconSourcePreset.MaterialYou.labelRes,
        listOf(R.string.settings_icon_pack_picker_heading, R.string.settings_icon_pack_preset_material_you_summary),
        R.string.settings_search_synonyms_themed_icons,
    ),
    IconsOriginal(
        SettingsPage.Icons,
        IconSourcePreset.Original.labelRes,
        listOf(R.string.settings_icon_pack_preset_original_summary),
    ),
    IconCoverage(SettingsPage.Icons, R.string.settings_icon_coverage_title),
    IconPacks(
        SettingsPage.Icons,
        R.string.settings_icon_packs_heading,
        synonyms = R.string.settings_search_synonyms_icon_pack,
    ),
    SetupGuide(
        SettingsPage.Root,
        R.string.settings_guide_title,
        listOf(R.string.settings_root_guide),
        R.string.settings_search_synonyms_guide,
    ),
    HomeScreenApp(
        SettingsPage.Home,
        R.string.settings_home_app_title,
        synonyms = R.string.settings_search_synonyms_default_launcher,
    ),
    ThumbSide(
        SettingsPage.Rail,
        R.string.settings_thumb_side_title,
        listOf(R.string.settings_thumb_side_left, R.string.settings_thumb_side_right),
        R.string.settings_search_synonyms_thumb_side,
    ),
    GlanceClockStyle(
        SettingsPage.Glance,
        R.string.settings_clock_style_title,
        ClockStyle.entries.map { it.labelRes() },
        R.string.settings_search_synonyms_clock_style,
    ),
    ClockTap(
        SettingsPage.Glance,
        R.string.settings_clock_tap_title,
        synonyms = R.string.settings_search_synonyms_clock_tap,
    ),
    DateTap(
        SettingsPage.Glance,
        R.string.settings_date_tap_title,
        synonyms = R.string.settings_search_synonyms_date_tap,
    ),
    HomeRotation(
        SettingsPage.Home,
        R.string.settings_rotation_title,
        listOf(R.string.settings_rotation_follow_system, R.string.settings_rotation_portrait_only),
        R.string.settings_search_synonyms_rotation,
    ),
    HiddenApps(
        SettingsPage.Home,
        R.string.settings_hidden_apps_title,
        synonyms = R.string.settings_search_synonyms_hidden_apps,
    ),
    FavouriteNames(
        SettingsPage.Home,
        R.string.settings_favourite_labels_title,
        synonyms = R.string.settings_search_synonyms_favourite_names,
    ),
    ShowRail(
        SettingsPage.Rail,
        R.string.settings_rail_title,
        synonyms = R.string.settings_search_synonyms_rail,
    ),
    RailLettersOnHome(
        SettingsPage.Rail,
        R.string.settings_rail_letters_on_home_title,
        listOf(R.string.settings_rail_letters_on_home_summary),
        R.string.settings_search_synonyms_rail,
    ),
    BluetoothDevice(
        SettingsPage.Glance,
        GlanceR.string.glance_menu_bluetooth,
    ),
    NextEvent(
        SettingsPage.Glance,
        GlanceR.string.glance_menu_calendar,
        listOf(GlanceR.string.glance_menu_calendar_summary),
    ),
    BatteryPercentage(
        SettingsPage.Glance,
        GlanceR.string.glance_menu_battery_percentage,
    ),
    Steps(
        SettingsPage.Glance,
        GlanceR.string.glance_menu_steps,
        synonyms = R.string.settings_search_synonyms_steps,
    ),
    Weather(
        SettingsPage.Glance,
        R.string.settings_weather_title,
        listOf(
            R.string.settings_weather_summary,
            R.string.settings_weather_provider_title,
            R.string.settings_weather_token_title,
            R.string.settings_weather_unit_title,
        ),
        R.string.settings_search_synonyms_weather,
    ),
    RailLetterSize(
        SettingsPage.Rail,
        R.string.settings_rail_letter_size_title,
        synonyms = R.string.settings_search_synonyms_rail_size,
    ),
    RailSpacing(
        SettingsPage.Rail,
        R.string.settings_rail_spacing_title,
        synonyms = R.string.settings_search_synonyms_rail_spacing,
    ),
    TickPerLetter(
        SettingsPage.Rail,
        R.string.settings_tick_title,
        synonyms = R.string.settings_search_synonyms_tick,
    ),
    Suggestions(
        SettingsPage.Home,
        R.string.settings_suggestions_title,
        synonyms = R.string.settings_search_synonyms_suggestions,
    ),
    SortByUsage(
        SettingsPage.Rail,
        R.string.settings_sort_by_usage_title,
        synonyms = R.string.settings_search_synonyms_sort,
    ),
    HideStatusBar(
        SettingsPage.Home,
        R.string.settings_hide_status_bar_title,
        synonyms = R.string.settings_search_synonyms_hide_status_bar,
    ),
    DastButton(
        SettingsPage.DastButton,
        R.string.settings_dast_button_title,
        listOf(R.string.settings_dast_button_group),
        R.string.settings_search_synonyms_dast_button,
    ),
    DastButtonDemo(SettingsPage.DastButton, R.string.settings_dast_demo_sample),
    DastButtonLogo(
        SettingsPage.DastButton,
        R.string.settings_dast_button_logo_title,
        listOf(R.string.settings_dast_button_group),
        R.string.settings_search_synonyms_dast_button_logo,
    ),
    DastButtonTap(
        SettingsPage.DastButton,
        R.string.settings_dast_button_tap_title,
        listOf(
            R.string.settings_dast_button_group,
            R.string.settings_dast_action_search,
            R.string.settings_dast_action_flashlight,
            R.string.settings_dast_action_camera,
            R.string.settings_dast_action_notification_summary,
            R.string.settings_dast_action_quick_actions,
            R.string.settings_dast_action_lock_screen,
            R.string.settings_dast_action_calculator,
            R.string.settings_dast_action_alarms,
            R.string.settings_dast_action_calendar,
            R.string.settings_dast_action_app,
        ),
        R.string.settings_search_synonyms_dast_button_tap,
    ),
    DastButtonSwipeUp(
        SettingsPage.DastButton,
        R.string.settings_dast_button_swipe_title,
        listOf(R.string.settings_dast_button_group, R.string.settings_dast_action_nothing),
        R.string.settings_search_synonyms_dast_button_swipe,
    ),

    Modes(
        SettingsPage.Modes,
        R.string.settings_modes_title,
        listOf(
            R.string.settings_modes_empty,
            R.string.settings_modes_automatic,
            R.string.settings_modes_add,
        ),
        R.string.settings_search_synonyms_modes,
    ),
    ModesAutomatic(
        SettingsPage.Modes,
        R.string.settings_modes_none,
        listOf(
            R.string.settings_modes_follow_schedule,
            R.string.settings_modes_follow_dnd,
            R.string.settings_modes_automatic,
            R.string.settings_modes_active,
            R.string.settings_modes_manual_only,
        ),
        R.string.settings_search_synonyms_modes_automatic,
    ),
    ModeAdd(
        SettingsPage.Modes,
        R.string.settings_modes_add,
        listOf(R.string.settings_modes_limit),
        R.string.settings_search_synonyms_mode_add,
    ),
    ModeName(
        SettingsPage.Modes,
        R.string.settings_mode_name,
        synonyms = R.string.settings_search_synonyms_mode_name,
    ),
    ModeFavourites(
        SettingsPage.Modes,
        R.string.settings_mode_favourites,
        synonyms = R.string.settings_search_synonyms_mode_favourites,
    ),
    ModeHidden(
        SettingsPage.Modes,
        R.string.settings_mode_hidden,
        synonyms = R.string.settings_search_synonyms_mode_hidden,
    ),
    ModeWallpaper(
        SettingsPage.Modes,
        R.string.settings_mode_background,
        listOf(R.string.settings_mode_wallpaper, R.string.settings_mode_black, R.string.settings_mode_surface),
        R.string.settings_search_synonyms_mode_wallpaper,
    ),
    ModeSchedule(
        SettingsPage.Modes,
        R.string.settings_mode_schedule,
        listOf(
            R.string.settings_modes_weekdays,
            R.string.settings_modes_weekend,
            R.string.settings_modes_every_day,
            R.string.settings_mode_schedule_start,
            R.string.settings_mode_schedule_end,
        ),
        R.string.settings_search_synonyms_mode_schedule,
    ),
    ModeDoNotDisturb(
        SettingsPage.Modes,
        R.string.settings_mode_dnd_switch,
        synonyms = R.string.settings_search_synonyms_do_not_disturb,
    ),
    ModeNfc(
        SettingsPage.Modes,
        R.string.settings_mode_nfc,
        listOf(R.string.settings_mode_nfc_bind, R.string.settings_mode_nfc_bound),
        R.string.settings_search_synonyms_mode_nfc,
    ),
    ModeDelete(
        SettingsPage.Modes,
        R.string.settings_mode_delete,
        synonyms = R.string.settings_search_synonyms_mode_delete,
    ),
    WebSearchEngine(
        SettingsPage.Search,
        R.string.settings_web_engine_title,
        synonyms = R.string.settings_search_synonyms_web_engine,
    ),
    SearchContacts(
        SettingsPage.Search,
        R.string.settings_search_contacts_title,
    ),
    SearchSuggestions(
        SettingsPage.Search,
        R.string.settings_search_suggestions_title,
    ),
    SearchCalculator(
        SettingsPage.Search,
        R.string.settings_search_calculator_title,
    ),
    NotificationAccess(
        SettingsPage.Notifications,
        R.string.settings_notifications_access_title,
        listOf(R.string.settings_notifications_access_details),
        R.string.settings_search_synonyms_notification_access,
    ),
    RespectDoNotDisturb(
        SettingsPage.Notifications,
        R.string.settings_notifications_dnd_title,
        synonyms = R.string.settings_search_synonyms_do_not_disturb,
    ),
    NotificationSummary(
        SettingsPage.Notifications,
        R.string.settings_summary_enabled_title,
        synonyms = R.string.settings_search_synonyms_notification_summary,
    ),
    QuietNotifications(SettingsPage.Notifications, R.string.settings_summary_quiet_title),
    NotificationRules(SettingsPage.Notifications, UiR.string.ui_rules_title),
    NotificationSummaryTimes(
        SettingsPage.Notifications,
        R.string.settings_summary_times_title,
        synonyms = R.string.settings_search_synonyms_notification_summary_times,
    ),
    GestureDemo(SettingsPage.Gestures, R.string.settings_gesture_demo_title),
    SwipeUp(SettingsPage.Gestures, R.string.settings_gesture_swipe_up),
    SwipeDown(
        SettingsPage.Gestures,
        R.string.settings_gesture_swipe_down,
        synonyms = R.string.settings_search_synonyms_swipe_down,
    ),
    DoubleTap(
        SettingsPage.Gestures,
        R.string.settings_gesture_double_tap,
        synonyms = R.string.settings_search_synonyms_double_tap,
    ),
    LongPress(
        SettingsPage.Gestures,
        R.string.settings_gesture_long_press,
        synonyms = R.string.settings_search_synonyms_long_press,
    ),
    HomeWhileHome(
        SettingsPage.Gestures,
        R.string.settings_gesture_home_while_home,
        synonyms = R.string.settings_search_synonyms_home_button,
    ),
    RowSwipeRight(SettingsPage.Gestures, R.string.settings_gesture_row_swipe_right),
    RowSwipeLeft(SettingsPage.Gestures, R.string.settings_gesture_row_swipe_left),
    LockService(
        SettingsPage.Gestures,
        R.string.settings_gesture_lock_service_title,
        synonyms = R.string.settings_search_synonyms_lock,
    ),
    ResetGestures(
        SettingsPage.Gestures,
        R.string.settings_gestures_reset,
    ),
    PrivateSpace(
        SettingsPage.Privacy,
        R.string.settings_private_space_title,
        listOf(R.string.settings_private_space_needs_home),
        R.string.settings_search_synonyms_private_space,
        requiresAndroid15 = true,
    ),
    PrivateSpaceHideWhenLocked(
        SettingsPage.Privacy,
        R.string.settings_private_space_hide_title,
        listOf(R.string.settings_private_space_title),
        R.string.settings_search_synonyms_private_space,
        requiresAndroid15 = true,
    ),
    Export(
        SettingsPage.Backup,
        R.string.backup_export_title,
        synonyms = R.string.settings_search_synonyms_export,
    ),
    Import(
        SettingsPage.Backup,
        R.string.backup_import_title,
        listOf(R.string.backup_import_summary),
        R.string.settings_search_synonyms_import,
    ),
    ResetAllSettings(
        SettingsPage.Backup,
        R.string.backup_reset_title,
        listOf(R.string.backup_reset_summary),
        R.string.settings_search_synonyms_reset,
    ),
    Restart(
        SettingsPage.About,
        R.string.settings_restart_title,
        synonyms = R.string.settings_search_synonyms_restart,
    ),
    Version(SettingsPage.About, R.string.settings_about_version),
    AppInfo(SettingsPage.About, R.string.settings_about_app_info),
    Changelog(
        SettingsPage.About,
        R.string.whats_new_title,
        synonyms = R.string.settings_search_synonyms_changelog,
    ),
    Wallpapers(
        SettingsPage.About,
        R.string.settings_about_wallpapers,
        listOf(R.string.settings_about_wallpapers_summary),
    ),
    Licence(
        SettingsPage.About,
        R.string.settings_about_licence,
        listOf(R.string.settings_about_licence_summary),
        R.string.settings_search_synonyms_licence,
    ),
    SourceCode(
        SettingsPage.About,
        R.string.settings_about_source,
        synonyms = R.string.settings_search_synonyms_source,
    ),
}
