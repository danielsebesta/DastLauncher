package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.BackupTheme
import dev.sebesta.dastlauncher.data.backup.SettingKey

internal sealed interface SettingDef {
    val key: String
}

internal data class FlagDef(override val key: String, val default: Boolean) : SettingDef

internal data class NumberDef(
    override val key: String,
    val default: Int,
    val range: IntRange,
) : SettingDef

internal data class TextDef(override val key: String, val default: String) : SettingDef

internal data class ChoiceDef(
    override val key: String,
    val default: String,
    val allowed: Set<String>,
) : SettingDef

internal data class ListDef(override val key: String) : SettingDef

internal object SettingCatalog {
    val definitions: List<SettingDef> = buildDefinitions()

    fun definition(key: String): SettingDef? = byKey[key]

    private val byKey: Map<String, SettingDef> = definitions.associateBy { it.key }
}

internal fun BackupSettings.resolved(): BackupSettings {
    val flags = linkedMapOf<String, Boolean>()
    val numbers = linkedMapOf<String, Int>()
    val texts = linkedMapOf<String, String>()
    val choices = linkedMapOf<String, String>()
    val lists = linkedMapOf<String, List<String>>()
    for (definition in SettingCatalog.definitions) {
        when (definition) {
            is FlagDef -> flags[definition.key] = this.flags[definition.key] ?: definition.default
            is NumberDef -> numbers[definition.key] = wholeOrDefault(definition)
            is TextDef -> texts[definition.key] = this.texts[definition.key] ?: definition.default
            is ChoiceDef -> choices[definition.key] = choiceOrDefault(definition)
            is ListDef -> lists[definition.key] = this.lists[definition.key].orEmpty().filter { it.isNotBlank() }
        }
    }
    migrateLegacyDim(numbers)
    val resolved = BackupSettings(flags, numbers, texts, choices, lists)
    // One canonical theme pair on the way through: export, encode and decode all resolve, so a legacy backup and a
    // pure-black one land on the same fields whatever wrote them.
    return BackupTheme.withChoice(resolved, BackupTheme.effectiveChoice(this))
}

/**
 * One-way migration of the legacy dim wire key onto the canonical one: a backup written before the rename carries
 * only [SettingKey.LEGACY_WALLPAPER_DIM_PERCENT], so its value (clamped to the canonical range) becomes the dim.
 * When the canonical key is present it wins and the legacy value is dropped; the legacy key is never in
 * [SettingCatalog.definitions], so it is never written back out.
 */
private fun BackupSettings.migrateLegacyDim(numbers: MutableMap<String, Int>) {
    if (SettingKey.HOME_DIM_PERCENT in this.numbers) return
    val legacy = this.numbers[SettingKey.LEGACY_WALLPAPER_DIM_PERCENT] ?: return
    numbers[SettingKey.HOME_DIM_PERCENT] = legacy.coerceIn(0, HOME_DIM_MAX)
}

private fun BackupSettings.wholeOrDefault(definition: NumberDef): Int {
    val raw = numbers[definition.key]
    return if (raw != null && raw in definition.range) raw else definition.default
}

private fun BackupSettings.choiceOrDefault(definition: ChoiceDef): String {
    val raw = choices[definition.key]
    if (definition.key in GESTURE_WIRE_KEYS) {
        // The deleted payload-less enum entry named no app, so it migrates to unbound, never to a default
        // that invents an action; an app action without its payload texts is unbound for the same reason.
        if (raw == SettingKey.OPEN_AN_APP || raw == "OpenAnApp") return SettingKey.NOTHING
        if (raw == SettingKey.OPEN_APP && !gestureAppPayloadPresent(definition.key)) return SettingKey.NOTHING
    }
    return if (raw != null && raw in definition.allowed) raw else definition.default
}

private fun BackupSettings.gestureAppPayloadPresent(wireKey: String): Boolean =
    gesturePayloadKeys(wireKey).any { !texts[it].isNullOrBlank() }

/** The seven gesture wire keys, in binding order; an app target adds its three texts under each key. */
internal val GESTURE_WIRE_KEYS: List<String> = listOf(
    SettingKey.GESTURE_SWIPE_UP,
    SettingKey.GESTURE_SWIPE_DOWN,
    SettingKey.GESTURE_DOUBLE_TAP,
    SettingKey.GESTURE_LONG_PRESS,
    SettingKey.GESTURE_ROW_SWIPE_TOWARD_THUMB,
    SettingKey.GESTURE_ROW_SWIPE_TOWARD_OTHER,
    SettingKey.GESTURE_HOME_WHILE_HOME,
)

private fun gesturePayloadKeys(wireKey: String): List<String> = listOf(
    "${wireKey}_app_package",
    "${wireKey}_app_activity",
    "${wireKey}_app_profile",
)

private fun gesturePayloadDefinitions(): List<SettingDef> = GESTURE_WIRE_KEYS.flatMap { wireKey ->
    gesturePayloadKeys(wireKey).map { payloadKey -> TextDef(payloadKey, "") }
}

private fun buildDefinitions(): List<SettingDef> {
    val gestures = setOf(
        SettingKey.OPEN_SEARCH,
        SettingKey.OPEN_APP_LIST,
        SettingKey.OPEN_WIDGET_PAGE,
        SettingKey.NOTIFICATION_SHADE,
        SettingKey.QUICK_SETTINGS,
        SettingKey.LOCK_SCREEN,
        SettingKey.OPEN_SETTINGS,
        SettingKey.OPEN_APP_SHEET,
        SettingKey.OPEN_APP_INFO,
        SettingKey.OPEN_APP,
        SettingKey.NOTHING,
        SettingKey.HOME_MENU,
    )
    return homeDefinitions() + searchDefinitions() + systemDefinitions(gestures)
}

private fun homeDefinitions(): List<SettingDef> = listOf(
    ChoiceDef(
        SettingKey.THEME,
        SettingKey.THEME_SYSTEM,
        setOf(
            SettingKey.THEME_SYSTEM,
            SettingKey.THEME_LIGHT,
            SettingKey.THEME_DARK,
            SettingKey.THEME_PURE_BLACK,
        ),
    ),
    FlagDef(SettingKey.BLACK_BACKGROUND, false),
    ChoiceDef(
        SettingKey.ACCENT_SOURCE,
        SettingKey.ACCENT_WALLPAPER,
        setOf(SettingKey.ACCENT_WALLPAPER, SettingKey.ACCENT_PRESET, SettingKey.ACCENT_CUSTOM),
    ),
    TextDef(SettingKey.PRESET_ACCENT, "first"),
    TextDef(SettingKey.CUSTOM_ACCENT, ""),
    NumberDef(SettingKey.HOME_DIM_PERCENT, 0, 0..HOME_DIM_MAX),
    TextDef(SettingKey.FONT, "bundled"),
    ListDef(SettingKey.ICON_PACK_PACKAGES),
    FlagDef(SettingKey.THEMED_ICONS, false),
    FlagDef(SettingKey.MATERIAL_SYMBOLS_DEFAULT, false),
    TextDef(SettingKey.ICON_SHAPE, "system"),
    ChoiceDef(
        SettingKey.UNKNOWN_APP_ICON_FALLBACK,
        SettingKey.UNKNOWN_APP_ICON_OWN,
        setOf(
            SettingKey.UNKNOWN_APP_ICON_OWN,
            SettingKey.UNKNOWN_APP_ICON_MONOGRAM,
            SettingKey.UNKNOWN_APP_ICON_RING,
        ),
    ),
    FlagDef(SettingKey.SHOW_ICONS, true),
    FlagDef(SettingKey.SHOW_LABELS, true),
    ChoiceDef(SettingKey.THUMB_SIDE, SettingKey.THUMB_RIGHT, setOf(SettingKey.THUMB_LEFT, SettingKey.THUMB_RIGHT)),
    FlagDef(SettingKey.GLANCE_NEXT_EVENT, false),
    FlagDef(SettingKey.GLANCE_NEXT_ALARM, true),
    ChoiceDef(
        SettingKey.GLANCE_BATTERY,
        SettingKey.BATTERY_SMART,
        setOf(SettingKey.BATTERY_SMART, SettingKey.BATTERY_ALWAYS, SettingKey.BATTERY_OFF),
    ),
    // Calendar id lists are device-specific, so the only stored value is the portable default.
    ChoiceDef(
        SettingKey.GLANCE_CALENDARS,
        SettingKey.CALENDARS_FOLLOW_SYSTEM,
        setOf(SettingKey.CALENDARS_FOLLOW_SYSTEM),
    ),
    FlagDef(SettingKey.GLANCE_SHOW_TIMER, true),
    FlagDef(SettingKey.GLANCE_WEATHER, false),
    TextDef(SettingKey.GLANCE_WEATHER_PACKAGE, ""),
    TextDef(SettingKey.CLOCK_TAP_PACKAGE, ""),
    TextDef(SettingKey.CLOCK_TAP_ACTIVITY, ""),
    TextDef(SettingKey.DATE_TAP_PACKAGE, ""),
    TextDef(SettingKey.DATE_TAP_ACTIVITY, ""),
    FlagDef(SettingKey.GLANCE_SEARCH_BUTTON, true),
    FlagDef(SettingKey.ONBOARDING_FINISHED, false),
)

private fun searchDefinitions(): List<SettingDef> = listOf(
    // The rail spec has not landed; 48 dp is the minimum target until it names the slider default.
    NumberDef(SettingKey.RAIL_TOUCH_STRIP_WIDTH_DP, TOUCH_STRIP_DEFAULT, TOUCH_STRIP_DEFAULT..TOUCH_STRIP_MAX),
    FlagDef(SettingKey.RAIL_LIFT_OPENS_APP, false),
    FlagDef(SettingKey.RAIL_SHOW_CURRENT_LETTER, true),
    FlagDef(SettingKey.RAIL_HAPTIC_TICK, true),
    ChoiceDef(
        SettingKey.SEARCH_FIELD_POSITION,
        SettingKey.SEARCH_POSITION_BOTTOM,
        setOf(SettingKey.SEARCH_POSITION_BOTTOM, SettingKey.SEARCH_POSITION_TOP),
    ),
    FlagDef(SettingKey.SEARCH_OPEN_KEYBOARD, true),
    FlagDef(SettingKey.SEARCH_SUGGESTIONS, true),
    FlagDef(SettingKey.SEARCH_SHORTCUTS, true),
    FlagDef(SettingKey.SEARCH_CONTACTS, true),
    FlagDef(SettingKey.SEARCH_CALENDAR, true),
    FlagDef(SettingKey.SEARCH_DEVICE_SETTINGS, true),
    FlagDef(SettingKey.SEARCH_FILES, false),
    FlagDef(SettingKey.SEARCH_CALCULATOR, true),
    FlagDef(SettingKey.SEARCH_UNIT_CONVERTER, true),
    FlagDef(SettingKey.SEARCH_TYPED_VALUES, true),
    FlagDef(SettingKey.SEARCH_WEB, true),
    FlagDef(SettingKey.SEARCH_ENTER_OPENS_BEST, true),
    FlagDef(SettingKey.SEARCH_LAUNCH_SINGLE_MATCH, false),
    ChoiceDef(
        SettingKey.SEARCH_RANKING,
        SettingKey.RANKING_NORMAL,
        setOf(SettingKey.RANKING_OFF, SettingKey.RANKING_SLOWLY, SettingKey.RANKING_NORMAL, SettingKey.RANKING_QUICKLY),
    ),
    ChoiceDef(
        SettingKey.SEARCH_ANGLE_UNIT,
        SettingKey.ANGLE_DEGREES,
        setOf(SettingKey.ANGLE_DEGREES, SettingKey.ANGLE_RADIANS),
    ),
)

private fun systemDefinitions(gestures: Set<String>): List<SettingDef> = listOf(
    FlagDef(SettingKey.NOTIFICATION_PREVIEWS, true),
    ChoiceDef(
        SettingKey.NOTIFICATION_BADGE_STYLE,
        SettingKey.BADGE_COUNT,
        setOf(SettingKey.BADGE_OFF, SettingKey.BADGE_DOT, SettingKey.BADGE_COUNT),
    ),
    FlagDef(SettingKey.NOTIFICATION_PROGRESS_RING, true),
    FlagDef(SettingKey.NOTIFICATION_SHOW_SILENT, false),
    FlagDef(SettingKey.NOTIFICATION_SHOW_ONGOING, false),
    FlagDef(SettingKey.NOTIFICATION_RESPECT_DND, true),
    FlagDef(SettingKey.MEDIA_CONTROLS, true),
    FlagDef(SettingKey.MEDIA_KEEP_PAUSED_PLAYER, true),
    FlagDef(SettingKey.MEDIA_SHOW_ARTWORK, true),
    FlagDef(SettingKey.WIDGET_PAGE, true),
    FlagDef(SettingKey.WIDGET_SHOW_ON_HOME, true),
    ChoiceDef(SettingKey.GESTURE_SWIPE_UP, SettingKey.OPEN_SEARCH, gestures),
    ChoiceDef(SettingKey.GESTURE_SWIPE_DOWN, SettingKey.NOTIFICATION_SHADE, gestures),
    ChoiceDef(SettingKey.GESTURE_DOUBLE_TAP, SettingKey.NOTHING, gestures),
    ChoiceDef(SettingKey.GESTURE_LONG_PRESS, SettingKey.HOME_MENU, gestures),
    ChoiceDef(SettingKey.GESTURE_ROW_SWIPE_TOWARD_THUMB, SettingKey.OPEN_APP_SHEET, gestures),
    ChoiceDef(SettingKey.GESTURE_ROW_SWIPE_TOWARD_OTHER, SettingKey.OPEN_APP_SHEET, gestures),
    ChoiceDef(SettingKey.GESTURE_HOME_WHILE_HOME, SettingKey.OPEN_SEARCH, gestures),
    ChoiceDef(
        SettingKey.WORK_APPS_PLACEMENT,
        SettingKey.WORK_APPS_OWN_SECTION,
        setOf(SettingKey.WORK_APPS_OWN_SECTION),
    ),
    FlagDef(SettingKey.INCLUDE_USAGE_HISTORY, false),
) + gesturePayloadDefinitions()

private const val HOME_DIM_MAX: Int = 80
private const val TOUCH_STRIP_DEFAULT: Int = 48
private const val TOUCH_STRIP_MAX: Int = 240
