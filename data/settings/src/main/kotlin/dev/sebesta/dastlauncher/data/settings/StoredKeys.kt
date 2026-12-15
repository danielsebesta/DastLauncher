package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/**
 * The stable names the settings are stored under: the ones of the backup format. The theme choice is not here
 * because `:core:datastore` keeps it.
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
    val CornerActionEnabled = booleanPreferencesKey("corner_action_enabled")
    val ThemedIcons = booleanPreferencesKey("themed_icons")
    val FontSize = stringPreferencesKey("font_size")
    val CustomFontFile = stringPreferencesKey("custom_font_file")
    val CustomFontName = stringPreferencesKey("custom_font_name")

    // The seven gesture bindings (gestures spec section 7), under the backup wire names.
    val GestureSwipeUp = stringPreferencesKey("gesture_swipe_up")
    val GestureSwipeDown = stringPreferencesKey("gesture_swipe_down")
    val GestureDoubleTap = stringPreferencesKey("gesture_double_tap")
    val GestureLongPress = stringPreferencesKey("gesture_long_press")
    val GestureRowSwipeTowardThumb = stringPreferencesKey("gesture_row_swipe_toward_thumb")
    val GestureRowSwipeTowardOther = stringPreferencesKey("gesture_row_swipe_toward_other")
    val GestureHomeWhileHome = stringPreferencesKey("gesture_home_while_home")
}
