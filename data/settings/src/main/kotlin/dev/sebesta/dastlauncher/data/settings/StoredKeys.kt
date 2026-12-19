package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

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

    val LegacyCornerActionEnabled = booleanPreferencesKey("corner_action_enabled")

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

    val NotificationSummaryTimes = stringPreferencesKey("notification_summary_times")

    val ModesManualId = stringPreferencesKey("modes_manual_id")

    val PrivateSpaceHideWhenLocked = booleanPreferencesKey("private_space_hide_when_locked")

    val GestureSwipeUp = stringPreferencesKey("gesture_swipe_up")
    val GestureSwipeDown = stringPreferencesKey("gesture_swipe_down")
    val GestureDoubleTap = stringPreferencesKey("gesture_double_tap")
    val GestureLongPress = stringPreferencesKey("gesture_long_press")
    val GestureRowSwipeTowardThumb = stringPreferencesKey("gesture_row_swipe_toward_thumb")
    val GestureRowSwipeTowardOther = stringPreferencesKey("gesture_row_swipe_toward_other")
    val GestureHomeWhileHome = stringPreferencesKey("gesture_home_while_home")
}
