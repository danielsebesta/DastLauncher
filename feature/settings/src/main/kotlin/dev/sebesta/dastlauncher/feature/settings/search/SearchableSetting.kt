package dev.sebesta.dastlauncher.feature.settings.search

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.feature.glance.clockstyle.labelRes
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsPage
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle as ClockStyle

/**
 * Every setting the search can find, in the order the pages list them. This is the one index: a row on a settings page
 * names its entry here (`SettingsCardGroupScope.setting`), so a row cannot be added without being findable.
 *
 * @param page the page the row is on.
 * @param title the row's title.
 * @param details what else the row says: its summary and the values it offers.
 * @param synonyms comma separated words people may type instead.
 * @param requiresAndroid15 the row exists only on Android 15+, where the Private space rows live (app index
 *   spec rules 48 and 54); below that the device must not find them.
 */
enum class SearchableSetting(
    val page: SettingsPage,
    @param:StringRes val title: Int,
    val details: List<Int> = emptyList(),
    @param:StringRes val synonyms: Int? = null,
    val requiresAndroid15: Boolean = false,
) {
    Theme(
        SettingsPage.Appearance,
        R.string.settings_theme_title,
        listOf(R.string.settings_theme_system, R.string.settings_theme_light, R.string.settings_theme_dark),
        R.string.settings_search_synonyms_theme,
    ),
    PitchBlack(
        SettingsPage.Appearance,
        R.string.settings_pitch_black_title,
        listOf(R.string.settings_pitch_black_summary),
        R.string.settings_search_synonyms_pitch_black,
    ),
    AccentSource(
        SettingsPage.Appearance,
        R.string.settings_accent_source_title,
        listOf(
            R.string.settings_accent_source_wallpaper,
            R.string.settings_accent_source_preset,
            R.string.settings_accent_source_custom,
        ),
        R.string.settings_search_synonyms_accent,
    ),
    PresetAccent(
        SettingsPage.Appearance,
        R.string.settings_accent_preset_title,
        synonyms = R.string.settings_search_synonyms_colour,
    ),
    CustomAccent(
        SettingsPage.Appearance,
        R.string.settings_accent_custom_title,
        synonyms = R.string.settings_search_synonyms_custom_accent,
    ),
    WallpaperDim(
        SettingsPage.Appearance,
        R.string.settings_wallpaper_dim_title,
        synonyms = R.string.settings_search_synonyms_wallpaper_dim,
    ),
    ThemePresets(
        SettingsPage.Appearance,
        R.string.settings_themes_title,
        listOf(
            R.string.settings_themes_summary,
            R.string.settings_theme_preset_calm,
            R.string.settings_theme_preset_midnight,
            R.string.settings_theme_preset_paper,
            R.string.settings_theme_preset_sunset,
            R.string.settings_theme_preset_forest,
            R.string.settings_theme_preset_mono,
        ),
        R.string.settings_search_synonyms_themes,
    ),
    Language(
        SettingsPage.Appearance,
        R.string.settings_language_title,
        synonyms = R.string.settings_search_synonyms_language,
    ),
    Font(
        SettingsPage.Appearance,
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
        SettingsPage.Appearance,
        R.string.settings_font_size_title,
        listOf(
            R.string.settings_font_size_small,
            R.string.settings_font_size_default,
            R.string.settings_font_size_large,
            R.string.settings_font_size_larger,
        ),
        R.string.settings_search_synonyms_font_size,
    ),
    ThemedIcons(
        SettingsPage.Appearance,
        R.string.settings_themed_icons_title,
        listOf(R.string.settings_themed_icons_summary),
        R.string.settings_search_synonyms_themed_icons,
    ),
    IconDeriveGlyph(
        SettingsPage.Appearance,
        R.string.settings_icon_derive_title,
        listOf(R.string.settings_icon_derive_summary),
        R.string.settings_search_synonyms_icon_derive,
    ),
    IconContrast(
        SettingsPage.Appearance,
        R.string.settings_icon_contrast_title,
        synonyms = R.string.settings_search_synonyms_icon_contrast,
    ),
    IconInvert(
        SettingsPage.Appearance,
        R.string.settings_icon_invert_title,
        listOf(R.string.settings_icon_invert_summary),
        R.string.settings_search_synonyms_icon_invert,
    ),
    IconShape(
        SettingsPage.Appearance,
        R.string.settings_icon_shape_title,
        synonyms = R.string.settings_search_synonyms_icon_shape,
    ),
    IconPack(
        SettingsPage.Appearance,
        R.string.settings_icon_packs_title,
        synonyms = R.string.settings_search_synonyms_icon_pack,
    ),
    IconsSystem(
        SettingsPage.IconPacks,
        IconSourcePreset.System.labelRes,
        listOf(R.string.settings_icon_pack_system_summary),
    ),
    IconsMaterialYou(
        SettingsPage.IconPacks,
        IconSourcePreset.MaterialYou.labelRes,
        listOf(R.string.settings_icon_pack_preset_material_you_summary),
        R.string.settings_search_synonyms_themed_icons,
    ),
    IconsMaterialSymbols(
        SettingsPage.IconPacks,
        IconSourcePreset.MaterialSymbols.labelRes,
        listOf(R.string.settings_icon_pack_preset_material_symbols_summary),
    ),
    UnknownAppOwnIcon(
        SettingsPage.IconPacks,
        R.string.settings_unknown_app_icon_own,
        listOf(R.string.settings_unknown_app_icons_heading, R.string.settings_unknown_app_icon_own_summary),
    ),
    UnknownAppMonogram(
        SettingsPage.IconPacks,
        R.string.settings_unknown_app_icon_monogram,
        listOf(R.string.settings_unknown_app_icons_heading, R.string.settings_unknown_app_icon_monogram_summary),
    ),
    UnknownAppRing(
        SettingsPage.IconPacks,
        R.string.settings_unknown_app_icon_ring,
        listOf(R.string.settings_unknown_app_icons_heading, R.string.settings_unknown_app_icon_ring_summary),
    ),
    HomeScreenApp(
        SettingsPage.Home,
        R.string.settings_home_app_title,
        synonyms = R.string.settings_search_synonyms_default_launcher,
    ),
    ThumbSide(
        SettingsPage.Home,
        R.string.settings_thumb_side_title,
        listOf(R.string.settings_thumb_side_left, R.string.settings_thumb_side_right),
        R.string.settings_search_synonyms_thumb_side,
    ),
    GlanceClockStyle(
        SettingsPage.Home,
        R.string.settings_clock_style_title,
        ClockStyle.entries.map { it.labelRes() },
        R.string.settings_search_synonyms_clock_style,
    ),
    ClockTap(
        SettingsPage.Home,
        R.string.settings_clock_tap_title,
        synonyms = R.string.settings_search_synonyms_clock_tap,
    ),
    DateTap(
        SettingsPage.Home,
        R.string.settings_date_tap_title,
        synonyms = R.string.settings_search_synonyms_date_tap,
    ),
    HomeRotation(
        SettingsPage.Home,
        R.string.settings_rotation_title,
        listOf(R.string.settings_rotation_follow_system, R.string.settings_rotation_portrait_only),
        R.string.settings_search_synonyms_rotation,
    ),
    FavouriteNames(
        SettingsPage.Home,
        R.string.settings_favourite_labels_title,
        listOf(R.string.settings_favourite_labels_summary),
        R.string.settings_search_synonyms_favourite_names,
    ),
    ShowRail(
        SettingsPage.Home,
        R.string.settings_rail_title,
        listOf(R.string.settings_rail_summary),
        R.string.settings_search_synonyms_rail,
    ),
    TickPerLetter(
        SettingsPage.Home,
        R.string.settings_tick_title,
        listOf(R.string.settings_tick_summary),
        R.string.settings_search_synonyms_tick,
    ),
    Suggestions(
        SettingsPage.Home,
        R.string.settings_suggestions_title,
        listOf(R.string.settings_suggestions_summary),
        R.string.settings_search_synonyms_suggestions,
    ),
    SortByUsage(
        SettingsPage.Home,
        R.string.settings_sort_by_usage_title,
        listOf(R.string.settings_sort_by_usage_summary),
        R.string.settings_search_synonyms_sort,
    ),
    HideStatusBar(
        SettingsPage.Home,
        R.string.settings_hide_status_bar_title,
        listOf(R.string.settings_hide_status_bar_summary),
        R.string.settings_search_synonyms_hide_status_bar,
    ),
    DastButton(
        SettingsPage.Home,
        R.string.settings_dast_button_title,
        listOf(R.string.settings_dast_button_group, R.string.settings_dast_button_summary),
        R.string.settings_search_synonyms_dast_button,
    ),
    DastButtonLogo(
        SettingsPage.Home,
        R.string.settings_dast_button_logo_title,
        listOf(R.string.settings_dast_button_group, R.string.settings_dast_button_logo_summary),
        R.string.settings_search_synonyms_dast_button_logo,
    ),
    DastButtonTap(
        SettingsPage.Home,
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
        SettingsPage.Home,
        R.string.settings_dast_button_swipe_title,
        listOf(R.string.settings_dast_button_group, R.string.settings_dast_action_nothing),
        R.string.settings_search_synonyms_dast_button_swipe,
    ),

    // Modes (SettingSection.Modes, after Home): the list rows, then the editor rows. An editor row
    // opened from search lands on the Modes page; ModesNavigation points the highlight at Add mode
    // when no mode exists yet and at the first mode's editor row otherwise, so a result never
    // points at a row that is not shown. No entry is Android-15-gated: modes never name Private
    // Space, and the picker behind the editor rows does not offer it (fail-closed).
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
        R.string.settings_modes_automatic,
        listOf(R.string.settings_modes_active, R.string.settings_modes_manual_only),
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
        R.string.settings_mode_wallpaper,
        listOf(R.string.settings_mode_wallpaper_none, R.string.settings_mode_wallpaper_set),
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
        listOf(R.string.settings_notifications_dnd_summary),
        R.string.settings_search_synonyms_do_not_disturb,
    ),
    NotificationSummary(
        SettingsPage.Notifications,
        R.string.settings_summary_enabled_title,
        listOf(R.string.settings_summary_enabled_summary),
        R.string.settings_search_synonyms_notification_summary,
    ),
    NotificationSummaryTimes(
        SettingsPage.Notifications,
        R.string.settings_summary_times_title,
        synonyms = R.string.settings_search_synonyms_notification_summary_times,
    ),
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
    RowSwipeTowardThumb(SettingsPage.Gestures, R.string.settings_gesture_row_swipe_toward_thumb),
    RowSwipeTowardOther(SettingsPage.Gestures, R.string.settings_gesture_row_swipe_toward_other),
    LockService(
        SettingsPage.Gestures,
        R.string.settings_gesture_lock_service_title,
        listOf(R.string.settings_gesture_lock_service_summary_off),
        R.string.settings_search_synonyms_lock,
    ),
    ResetGestures(
        SettingsPage.Gestures,
        R.string.settings_gestures_reset,
        listOf(R.string.settings_gestures_reset_summary),
    ),
    PrivateSpace(
        SettingsPage.Privacy,
        R.string.settings_private_space_title,
        listOf(
            R.string.settings_private_space_summary,
            R.string.settings_private_space_needs_home,
        ),
        R.string.settings_search_synonyms_private_space,
        requiresAndroid15 = true,
    ),
    PrivateSpaceHideWhenLocked(
        SettingsPage.Privacy,
        R.string.settings_private_space_hide_title,
        listOf(
            R.string.settings_private_space_hide_summary,
            R.string.settings_private_space_title,
        ),
        R.string.settings_search_synonyms_private_space,
        requiresAndroid15 = true,
    ),
    Export(
        SettingsPage.Backup,
        R.string.backup_export_title,
        listOf(R.string.backup_export_summary),
        R.string.settings_search_synonyms_export,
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
    Version(SettingsPage.About, R.string.settings_about_version),
    AppInfo(SettingsPage.About, R.string.settings_about_app_info),
    DefaultLauncher(
        SettingsPage.About,
        R.string.settings_about_default_launcher,
        listOf(R.string.settings_about_default_launcher_summary),
        R.string.settings_search_synonyms_default_launcher,
    ),
    Changelog(
        SettingsPage.About,
        R.string.settings_about_changelog,
        synonyms = R.string.settings_search_synonyms_changelog,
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
