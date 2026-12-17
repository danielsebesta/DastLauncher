package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.BackupTheme
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.data.settings.SummaryTime
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import dev.sebesta.dastlauncher.feature.settings.ui.AccentHex

/**
 * The one translation between the live settings stores and the settings of a backup.
 *
 * Only the values a live store holds are written here; the codec resolves the rest of its catalog to defaults on
 * export, so a value this version has no store for (the glance search button and weather package, the search
 * sources, the included-usage switch, ...) reads back as its default instead of travelling. Reversing the
 * translation writes only the values
 * with a setter; the rest of a file's settings are ignored on import. The theme travels as the legacy-consistent
 * pair [BackupTheme] defines, and the dim under its canonical key [SettingKey.HOME_DIM_PERCENT], the one the live
 * appearance settings expose.
 */
@Suppress("TooManyFunctions")
internal object BackupSettingsMapping {
    /** The backup settings holding the live values, before the codec resolves them. */
    fun fromLive(
        appearance: AppearanceSettings,
        home: HomeSettings,
        gestures: GestureBindings,
        iconPacks: List<String>,
        respectDoNotDisturb: Boolean,
        launchSingleMatch: Boolean,
        clockTapAction: GlanceTapAction = GlanceTapAction.ClockDefault,
        dateTapAction: GlanceTapAction = GlanceTapAction.DateDefault,
        clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
        nextEvent: Boolean = false,
        nextAlarm: Boolean = true,
        batteryMode: BatteryMode = BatteryMode.Smart,
        showRunningTimer: Boolean = true,
        weather: Boolean = false,
        musicAppPackages: List<String> = emptyList(),
        usageBreakerPauseSeconds: Int = UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH.inWholeSeconds.toInt(),
        summarySchedule: SummarySchedule = SummarySchedule(),
    ): BackupSettings {
        val choices = mutableMapOf<String, String>()
        val texts = mutableMapOf<String, String>()
        choices[SettingKey.HOME_ROTATION] = when (home.rotation) {
            HomeRotation.FollowSystem -> SettingKey.ROTATION_FOLLOW_SYSTEM
            HomeRotation.PortraitOnly -> SettingKey.ROTATION_PORTRAIT_ONLY
        }
        choices[SettingKey.THUMB_SIDE] = when (home.thumbSide) {
            ThumbSide.Left -> SettingKey.THUMB_LEFT
            ThumbSide.Right -> SettingKey.THUMB_RIGHT
        }
        texts[SettingKey.ICON_SHAPE] = appearance.iconShape.key
        texts[SettingKey.FONT] = when {
            // The file itself never travels; "custom" only marks that this install has one (parity C8).
            appearance.customFont != null -> FONT_CUSTOM

            // The family's stable key is the backup name: "bundled" for Allo, "plus_jakarta_sans", "system".
            else -> appearance.font.key
        }
        choices[SettingKey.FONT_SIZE] = appearance.fontSize.key
        choices[SettingKey.UNKNOWN_APP_ICON_FALLBACK] = appearance.unknownAppIconFallback.storageKey
        accentAndGestureEntries(appearance.accent, gestures, choices, texts)
        GlanceTapBackupMapping.entries(clockTapAction, dateTapAction, choices, texts)
        choices[SettingKey.GLANCE_CLOCK_STYLE] = GlanceClockStyleBackupMapping.toWire(clockStyle)
        choices[SettingKey.GLANCE_BATTERY] = GlanceBatteryBackupMapping.toWire(batteryMode)
        val flags = mutableMapOf<String, Boolean>()
        DastButtonBackupMapping.entries(home.dastButton, flags, choices, texts)
        val base = BackupSettings(
            flags = flags + mapOf(
                SettingKey.SHOW_LABELS to home.showFavouriteLabels,
                SettingKey.RAIL_HAPTIC_TICK to home.tickPerLetter,
                SettingKey.THEMED_ICONS to appearance.themedIcons,
                SettingKey.ICON_DERIVE_GLYPH to appearance.iconTweaks.deriveGlyph,
                SettingKey.ICON_INVERT to appearance.iconTweaks.invert,
                SettingKey.MATERIAL_SYMBOLS_DEFAULT to appearance.materialSymbolsDefault,
                SettingKey.NOTIFICATION_RESPECT_DND to respectDoNotDisturb,
                SettingKey.NOTIFICATION_SUMMARY_ENABLED to summarySchedule.enabled,
                SettingKey.SEARCH_LAUNCH_SINGLE_MATCH to launchSingleMatch,
                SettingKey.HIDE_STATUS_BAR to home.hideStatusBar,
                SettingKey.GLANCE_NEXT_EVENT to nextEvent,
                SettingKey.GLANCE_NEXT_ALARM to nextAlarm,
                SettingKey.GLANCE_SHOW_TIMER to showRunningTimer,
                SettingKey.GLANCE_WEATHER to weather,
            ),
            numbers = mapOf(
                SettingKey.HOME_DIM_PERCENT to appearance.homeDimPercent,
                SettingKey.ICON_CONTRAST to appearance.iconTweaks.contrastPercent,
                SettingKey.HOME_BLOCK_OFFSET_DP to home.blockOffsetDp,
                SettingKey.USAGE_BREAKER_PAUSE_SECONDS to usageBreakerPauseSeconds,
            ),
            texts = texts,
            choices = choices,
            lists = mapOf(
                SettingKey.ICON_PACK_PACKAGES to iconPacks,
                SettingKey.MUSIC_APP_PACKAGES to musicAppPackages,
                SettingKey.NOTIFICATION_SUMMARY_TIMES to summarySchedule.times.map(SummaryTime::format),
            ),
        )
        return BackupTheme.withChoice(base, themeWire(appearance.theme))
    }

    /** The live theme [settings] effectively holds, read back through the codec's one theme mapping. */
    fun themeOf(settings: BackupSettings): ThemeMode = when (BackupTheme.effectiveChoice(settings)) {
        SettingKey.THEME_LIGHT -> ThemeMode.Light
        SettingKey.THEME_DARK -> ThemeMode.Dark
        SettingKey.THEME_PURE_BLACK -> ThemeMode.PureBlack
        else -> ThemeMode.System
    }

    /** The live accent [settings] holds; an unreadable custom colour falls back to the wallpaper accent. */
    fun accentOf(settings: BackupSettings): AccentSource = when (settings.choices[SettingKey.ACCENT_SOURCE]) {
        SettingKey.ACCENT_PRESET ->
            AccentSource.Preset(
                settings.texts[SettingKey.PRESET_ACCENT]?.takeIf { it.isNotBlank() }
                    ?: AccentPreset.entries.first().name,
            )

        SettingKey.ACCENT_CUSTOM ->
            settings.texts[SettingKey.CUSTOM_ACCENT]
                ?.let { AccentHex.parse(it) }
                ?.let { AccentSource.Custom(it) }
                ?: AccentSource.Wallpaper

        else -> AccentSource.Wallpaper
    }

    /** The seven live bindings [settings] holds, gesture by gesture. */
    fun gesturesOf(settings: BackupSettings): GestureBindings {
        val defaults = GestureBindings.Defaults
        return GestureBindings(
            swipeUp = action(settings, SettingKey.GESTURE_SWIPE_UP, defaults.swipeUp),
            swipeDown = action(settings, SettingKey.GESTURE_SWIPE_DOWN, defaults.swipeDown),
            doubleTap = action(settings, SettingKey.GESTURE_DOUBLE_TAP, defaults.doubleTap),
            longPress = action(settings, SettingKey.GESTURE_LONG_PRESS, defaults.longPress),
            rowSwipeTowardThumb =
            action(settings, SettingKey.GESTURE_ROW_SWIPE_TOWARD_THUMB, defaults.rowSwipeTowardThumb),
            rowSwipeTowardOther =
            action(settings, SettingKey.GESTURE_ROW_SWIPE_TOWARD_OTHER, defaults.rowSwipeTowardOther),
            homeWhileHome = action(settings, SettingKey.GESTURE_HOME_WHILE_HOME, defaults.homeWhileHome),
        )
    }

    /**
     * The font family [settings] holds; a name this version does not know reads as the bundled default, and "custom"
     * reads as the default too because the file it marks is applied apart from this.
     */
    fun fontOf(settings: BackupSettings): LauncherFont = LauncherFont.fromKey(settings.texts[SettingKey.FONT])

    /**
     * Whether [settings] asks for the picked font file. The file itself is never in a backup, so this only says
     * the choice should stay custom while this install still has its file.
     */
    fun fontIsCustom(settings: BackupSettings): Boolean = settings.texts[SettingKey.FONT] == FONT_CUSTOM

    /**
     * The launcher's own text size [settings] holds; a file without it, or with a value this version does not
     * know, reads as the default.
     */
    fun fontSizeOf(settings: BackupSettings): FontSize = FontSize.fromKey(settings.choices[SettingKey.FONT_SIZE])

    /** The unknown-app icon [settings] holds; a missing or unrecognised value reads as the default. */
    fun unknownAppIconFallbackOf(settings: BackupSettings): UnknownAppIconFallback =
        UnknownAppIconFallback.fromStorageKey(settings.choices[SettingKey.UNKNOWN_APP_ICON_FALLBACK])

    /**
     * The scheduled summary [settings] holds; a time that does not read is dropped and a file with none falls back
     * to the default times, so a damaged list never switches the schedule off or breaks it.
     */
    fun summaryScheduleOf(settings: BackupSettings): SummarySchedule = SummarySchedule.fromStored(
        enabled = settings.flags[SettingKey.NOTIFICATION_SUMMARY_ENABLED],
        times = settings.lists[SettingKey.NOTIFICATION_SUMMARY_TIMES],
    )

    /** The icon rework [settings] asks for; a file without it holds the neutral default. */
    fun iconTweaksOf(settings: BackupSettings): IconTweaks = IconTweaks(
        deriveGlyph = settings.flags[SettingKey.ICON_DERIVE_GLYPH] ?: false,
        contrastPercent = (settings.numbers[SettingKey.ICON_CONTRAST] ?: 0).coerceIn(
            0,
            IconTweaks.MAX_CONTRAST_PERCENT,
        ),
        invert = settings.flags[SettingKey.ICON_INVERT] ?: false,
    )

    /** Whether [settings] asks for themed icons; a file without the flag holds the off default. */
    fun themedIconsOf(settings: BackupSettings): Boolean = settings.flags[SettingKey.THEMED_ICONS] ?: false

    private fun accentAndGestureEntries(
        accent: AccentSource,
        gestures: GestureBindings,
        choices: MutableMap<String, String>,
        texts: MutableMap<String, String>,
    ) {
        when (accent) {
            AccentSource.Wallpaper -> choices[SettingKey.ACCENT_SOURCE] = SettingKey.ACCENT_WALLPAPER

            is AccentSource.Preset -> {
                choices[SettingKey.ACCENT_SOURCE] = SettingKey.ACCENT_PRESET
                texts[SettingKey.PRESET_ACCENT] = accent.name
            }

            is AccentSource.Custom -> {
                choices[SettingKey.ACCENT_SOURCE] = SettingKey.ACCENT_CUSTOM
                texts[SettingKey.CUSTOM_ACCENT] = AccentHex.format(accent.argb)
            }
        }
        val wired = listOf(
            SettingKey.GESTURE_SWIPE_UP to gestures.swipeUp,
            SettingKey.GESTURE_SWIPE_DOWN to gestures.swipeDown,
            SettingKey.GESTURE_DOUBLE_TAP to gestures.doubleTap,
            SettingKey.GESTURE_LONG_PRESS to gestures.longPress,
            SettingKey.GESTURE_ROW_SWIPE_TOWARD_THUMB to gestures.rowSwipeTowardThumb,
            SettingKey.GESTURE_ROW_SWIPE_TOWARD_OTHER to gestures.rowSwipeTowardOther,
            SettingKey.GESTURE_HOME_WHILE_HOME to gestures.homeWhileHome,
        )
        for ((wireKey, action) in wired) {
            choices[wireKey] = GestureBackupMapping.toWire(action)
            texts.putAll(GestureBackupMapping.payloadTexts(wireKey, action))
        }
    }

    private fun action(settings: BackupSettings, wireKey: String, default: GestureAction) =
        GestureBackupMapping.fromWire(settings.choices[wireKey], settings.texts, wireKey, default)

    private fun themeWire(theme: ThemeMode): String = when (theme) {
        ThemeMode.System -> SettingKey.THEME_SYSTEM
        ThemeMode.Light -> SettingKey.THEME_LIGHT
        ThemeMode.Dark -> SettingKey.THEME_DARK
        ThemeMode.PureBlack -> SettingKey.THEME_PURE_BLACK
    }

    private const val FONT_CUSTOM: String = "custom"
}
