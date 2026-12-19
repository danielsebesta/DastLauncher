package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/**
 * The stable names the settings are stored under: the ones of the backup format, plus the Private Space switch,
 * which a backup must never carry (app index spec rules 54 and 56). The theme choice is not here because
 * `:core:datastore` keeps it.
 */
internal object StoredKeys {
    val AccentSource = stringPreferencesKey("accent_source")
    val PresetAccent = stringPreferencesKey("preset_accent")
    val CustomAccent = intPreferencesKey("custom_accent")
    val ThumbSide = stringPreferencesKey("thumb_side")
    val ShowLabels = booleanPreferencesKey("show_labels")
    val ShowRail = booleanPreferencesKey("rail_on_home")
    val TickPerLetter = booleanPreferencesKey("rail_haptic_tick")
    val ShowSuggestions = booleanPreferencesKey("show_suggested_apps")
    val SortWithinSectionByUsage = booleanPreferencesKey("sort_within_section_by_usage")
    val HideStatusBar = booleanPreferencesKey("hide_status_bar")
    val HomeRotation = stringPreferencesKey("home_rotation")
    val DastButtonEnabled = booleanPreferencesKey("dast_button_enabled")
    val DastButtonTap = stringPreferencesKey("dast_button_tap")
    val DastButtonSwipeUp = stringPreferencesKey("dast_button_swipe_up")
    val DastButtonUseLogo = booleanPreferencesKey("dast_button_use_logo")

    /** The corner quick-action switch (parity X5) before the Dast Button replaced it; read once, never written. */
    val LegacyCornerActionEnabled = booleanPreferencesKey("corner_action_enabled")

    /** The search button's actions as `:core:datastore` kept them before the Dast Button; read, never written. */
    val LegacyActionButtonTap = stringPreferencesKey("home_action_button_tap")
    val LegacyActionButtonSwipeUp = stringPreferencesKey("home_action_button_swipe_up")
    val ThemedIcons = booleanPreferencesKey("themed_icons")
    val IconDeriveGlyph = booleanPreferencesKey("icon_derive_glyph")
    val IconContrast = intPreferencesKey("icon_contrast")
    val IconInvert = booleanPreferencesKey("icon_invert")
    val FontSize = stringPreferencesKey("font_size")
    val FontFamily = stringPreferencesKey("font_family")
    val CustomFontFile = stringPreferencesKey("custom_font_file")
    val CustomFontName = stringPreferencesKey("custom_font_name")
    val NotificationSummaryEnabled = booleanPreferencesKey("notification_summary_enabled")

    /** The summary times as `HH:mm` joined by commas; the backup carries the same strings as a list. */
    val NotificationSummaryTimes = stringPreferencesKey("notification_summary_times")

    /**
     * The manually pinned launcher mode, or absent for automatic (NFC, then schedule). Deliberately absent
     * from the backup catalog: a restored phone starts automatic, never silently pinned to a mode. The
     * wallpaper reference and NFC tag id of a mode likewise never enter a backup (codec boundary).
     */
    val ModesManualId = stringPreferencesKey("modes_manual_id")

    /** Android 15's hide-when-locked switch; deliberately absent from the backup catalog. */
    val PrivateSpaceHideWhenLocked = booleanPreferencesKey("private_space_hide_when_locked")

    // The seven gesture bindings (gestures spec section 7), under the backup wire names.
    val GestureSwipeUp = stringPreferencesKey("gesture_swipe_up")
    val GestureSwipeDown = stringPreferencesKey("gesture_swipe_down")
    val GestureDoubleTap = stringPreferencesKey("gesture_double_tap")
    val GestureLongPress = stringPreferencesKey("gesture_long_press")
    val GestureRowSwipeTowardThumb = stringPreferencesKey("gesture_row_swipe_toward_thumb")
    val GestureRowSwipeTowardOther = stringPreferencesKey("gesture_row_swipe_toward_other")
    val GestureHomeWhileHome = stringPreferencesKey("gesture_home_while_home")
}
