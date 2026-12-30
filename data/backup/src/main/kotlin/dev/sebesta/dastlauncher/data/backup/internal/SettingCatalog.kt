package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.BackupTheme
import dev.sebesta.dastlauncher.data.backup.SettingKey

internal sealed interface SettingDef {
    val key: String
    val keepWhenMissing: Boolean get() = false
}

internal data class FlagDef(
    override val key: String,
    val default: Boolean,
    override val keepWhenMissing: Boolean = false,
) : SettingDef

internal data class NumberDef(
    override val key: String,
    val default: Int,
    val range: IntRange,
    override val keepWhenMissing: Boolean = false,
) : SettingDef

internal data class TextDef(override val key: String, val default: String) : SettingDef

internal data class ChoiceDef(
    override val key: String,
    val default: String,
    val allowed: Set<String>,
    override val keepWhenMissing: Boolean = false,
) : SettingDef

internal data class ListDef(override val key: String, override val keepWhenMissing: Boolean = false) : SettingDef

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
        if (definition.keepWhenMissing && !has(definition)) continue
        when (definition) {
            is FlagDef -> flags[definition.key] = this.flags[definition.key] ?: definition.default

            is NumberDef -> numbers[definition.key] = wholeOrDefault(definition)

            is TextDef -> texts[definition.key] = this.texts[definition.key] ?: definition.default

            is ChoiceDef -> choices[definition.key] = choiceOrDefault(definition)

            is ListDef -> lists[definition.key] = this.lists[definition.key].orEmpty()
                .filter { it.isNotBlank() }.distinct().take(MAX_LIST_ENTRIES)
        }
    }
    migrateLegacyDim(numbers)
    migrateLegacyRailSize(numbers)
    migrateLegacyCornerActions(choices)
    val resolved = BackupSettings(flags, numbers, texts, choices, lists)
    return BackupTheme.with(resolved, BackupTheme.choice(this), BackupTheme.blackBackground(this))
}

internal fun BackupSettings.has(definition: SettingDef): Boolean = when (definition) {
    is FlagDef -> definition.key in flags
    is NumberDef -> definition.key in numbers
    is TextDef -> definition.key in texts
    is ChoiceDef -> definition.key in choices
    is ListDef -> definition.key in lists
}

private fun BackupSettings.wholeOrDefault(definition: NumberDef): Int {
    val raw = numbers[definition.key]
    return if (raw != null && raw in definition.range) raw else definition.default
}

private fun BackupSettings.choiceOrDefault(definition: ChoiceDef): String {
    val raw = choices[definition.key]
    if (definition.key in GESTURE_WIRE_KEYS) {
        if (raw == SettingKey.OPEN_AN_APP || raw == "OpenAnApp") return SettingKey.NOTHING
        if (raw == SettingKey.OPEN_APP && !gestureAppPayloadPresent(definition.key)) return SettingKey.NOTHING
    }
    return dastButtonChoice(definition, raw)
        ?: if (raw != null && raw in definition.allowed) raw else definition.default
}

internal fun BackupSettings.gestureAppPayloadPresent(wireKey: String): Boolean =
    gesturePayloadKeys(wireKey).any { !texts[it].isNullOrBlank() }

internal val GESTURE_WIRE_KEYS: List<String> = listOf(
    SettingKey.GESTURE_SWIPE_UP,
    SettingKey.GESTURE_SWIPE_DOWN,
    SettingKey.GESTURE_DOUBLE_TAP,
    SettingKey.GESTURE_LONG_PRESS,
    SettingKey.GESTURE_ROW_SWIPE_TOWARD_THUMB,
    SettingKey.GESTURE_ROW_SWIPE_TOWARD_OTHER,
    SettingKey.GESTURE_HOME_WHILE_HOME,
)

internal fun gesturePayloadKeys(wireKey: String): List<String> = listOf(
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
    return homeDefinitions() + dastButtonDefinitions() + glanceSettingDefinitions() + searchDefinitions() +
        systemDefinitions(gestures) + keptSettingDefinitions()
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
    NumberDef(SettingKey.HOME_DIM_PERCENT, 0, 0..HOME_DIM_MAX),
    NumberDef(
        SettingKey.HOME_BLOCK_OFFSET_DP,
        HOME_BLOCK_OFFSET_DEFAULT,
        HOME_BLOCK_OFFSET_MIN..HOME_BLOCK_OFFSET_MAX,
    ),
    FlagDef(SettingKey.HIDE_STATUS_BAR, false),
    ChoiceDef(
        SettingKey.HOME_ROTATION,
        SettingKey.ROTATION_FOLLOW_SYSTEM,
        setOf(SettingKey.ROTATION_FOLLOW_SYSTEM, SettingKey.ROTATION_PORTRAIT_ONLY),
    ),
    TextDef(SettingKey.FONT, "bundled"),
    ChoiceDef(
        SettingKey.FONT_SIZE,
        SettingKey.FONT_SIZE_DEFAULT,
        setOf(
            SettingKey.FONT_SIZE_SMALL,
            SettingKey.FONT_SIZE_DEFAULT,
            SettingKey.FONT_SIZE_LARGE,
            SettingKey.FONT_SIZE_LARGER,
        ),
    ),
    ChoiceDef(SettingKey.LIST_DENSITY, "normal", setOf("compact", "normal", "large")),
    ListDef(SettingKey.ICON_PACK_PACKAGES),
    NumberDef(SettingKey.ICON_CONTRAST, 0, 0..ICON_CONTRAST_MAX),
    FlagDef(SettingKey.ICON_INVERT, false),
    FlagDef(SettingKey.ORIGINAL_ICONS, false),
    TextDef(SettingKey.ICON_SHAPE, "system"),
    FlagDef(SettingKey.SHOW_ICONS, true),
    FlagDef(SettingKey.SHOW_LABELS, true),
    ChoiceDef(SettingKey.THUMB_SIDE, SettingKey.THUMB_RIGHT, setOf(SettingKey.THUMB_LEFT, SettingKey.THUMB_RIGHT)),
)

private fun searchDefinitions(): List<SettingDef> = listOf(
    NumberDef(SettingKey.RAIL_TOUCH_STRIP_WIDTH_DP, TOUCH_STRIP_DEFAULT, TOUCH_STRIP_DEFAULT..TOUCH_STRIP_MAX),
    FlagDef(SettingKey.RAIL_LIFT_OPENS_APP, false),
    FlagDef(SettingKey.RAIL_SHOW_CURRENT_LETTER, true),
    FlagDef(SettingKey.RAIL_HAPTIC_TICK, true),
    NumberDef(SettingKey.RAIL_LETTER_SP, RAIL_LETTER_SP_DEFAULT, RAIL_LETTER_SP_MIN..RAIL_LETTER_SP_MAX),
    NumberDef(SettingKey.RAIL_SPACING_PERCENT, RAIL_SPACING_DEFAULT_PERCENT, 0..RAIL_SPACING_FULL_PERCENT),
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
    FlagDef(SettingKey.NOTIFICATION_SUMMARY_ENABLED, false),
    ListDef(SettingKey.NOTIFICATION_SUMMARY_TIMES),
    FlagDef(SettingKey.MEDIA_CONTROLS, true),
    FlagDef(SettingKey.MEDIA_KEEP_PAUSED_PLAYER, true),
    FlagDef(SettingKey.MEDIA_SHOW_ARTWORK, true),
    ListDef(SettingKey.MUSIC_APP_PACKAGES),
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
    NumberDef(
        SettingKey.USAGE_BREAKER_PAUSE_SECONDS,
        USAGE_BREAKER_PAUSE_DEFAULT_SECONDS,
        USAGE_BREAKER_PAUSE_MIN_SECONDS..USAGE_BREAKER_PAUSE_MAX_SECONDS,
    ),
) + gesturePayloadDefinitions()

private const val MAX_LIST_ENTRIES: Int = 1_000
internal const val HOME_DIM_MAX: Int = 80
private const val ICON_CONTRAST_MAX: Int = 100
internal const val RAIL_LETTER_SP_DEFAULT: Int = 14
private const val RAIL_LETTER_SP_MIN: Int = 10
private const val RAIL_LETTER_SP_MAX: Int = 24
internal const val RAIL_SPACING_FULL_PERCENT: Int = 100
private const val RAIL_SPACING_DEFAULT_PERCENT: Int = 15
private const val HOME_BLOCK_OFFSET_DEFAULT: Int = 80
private const val HOME_BLOCK_OFFSET_MIN: Int = -32
private const val HOME_BLOCK_OFFSET_MAX: Int = 600
private const val TOUCH_STRIP_DEFAULT: Int = 48
private const val TOUCH_STRIP_MAX: Int = 240
private const val USAGE_BREAKER_PAUSE_DEFAULT_SECONDS: Int = 5
private const val USAGE_BREAKER_PAUSE_MIN_SECONDS: Int = 1
private const val USAGE_BREAKER_PAUSE_MAX_SECONDS: Int = 60
