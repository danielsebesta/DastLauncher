package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.BackupTheme
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.data.settings.SummaryTime
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode

@Suppress("TooManyFunctions")
internal object BackupSettingsMapping {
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
            appearance.customFont != null -> FONT_CUSTOM
            else -> appearance.font.key
        }
        choices[SettingKey.LIST_DENSITY] = appearance.listDensity.key
        choices[SettingKey.FONT_SIZE] = appearance.fontSize.key
        gestureEntries(gestures, choices, texts)
        GlanceTapBackupMapping.entries(clockTapAction, dateTapAction, choices, texts)
        choices[SettingKey.GLANCE_CLOCK_STYLE] = GlanceClockStyleBackupMapping.toWire(clockStyle)
        choices[SettingKey.GLANCE_BATTERY] = GlanceBatteryBackupMapping.toWire(batteryMode)
        val flags = mutableMapOf<String, Boolean>()
        DastButtonBackupMapping.entries(home.dastButton, flags, choices, texts)
        val base = BackupSettings(
            flags = flags + mapOf(
                SettingKey.SHOW_LABELS to home.showFavouriteLabels,
                SettingKey.RAIL_HAPTIC_TICK to home.tickPerLetter,
                SettingKey.ICON_INVERT to appearance.iconTweaks.invert,
                SettingKey.ORIGINAL_ICONS to appearance.originalIcons,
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
                SettingKey.RAIL_LETTER_SP to home.railLook.letterSp,
                SettingKey.RAIL_SPACING_PERCENT to home.railLook.spacingPercent,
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
        return BackupTheme.with(base, themeWire(appearance.theme), appearance.pitchBlack)
    }

    fun originalIconsOf(settings: BackupSettings): Boolean = settings.flags[SettingKey.ORIGINAL_ICONS] ?: false

    fun themeOf(settings: BackupSettings): ThemeMode = when (BackupTheme.choice(settings)) {
        SettingKey.THEME_LIGHT -> ThemeMode.Light
        SettingKey.THEME_DARK -> ThemeMode.Dark
        else -> ThemeMode.System
    }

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

    fun fontOf(settings: BackupSettings): LauncherFont = LauncherFont.fromKey(settings.texts[SettingKey.FONT])

    fun fontIsCustom(settings: BackupSettings): Boolean = settings.texts[SettingKey.FONT] == FONT_CUSTOM

    fun listDensityOf(settings: BackupSettings): ListDensity = ListDensity.fromKey(
        settings.choices[SettingKey.LIST_DENSITY],
    )

    fun fontSizeOf(settings: BackupSettings): FontSize = FontSize.fromKey(settings.choices[SettingKey.FONT_SIZE])

    fun summaryScheduleOf(settings: BackupSettings): SummarySchedule = SummarySchedule.fromStored(
        enabled = settings.flags[SettingKey.NOTIFICATION_SUMMARY_ENABLED],
        times = settings.lists[SettingKey.NOTIFICATION_SUMMARY_TIMES],
    )

    fun railLookOf(settings: BackupSettings): RailLook = RailLook(
        letterSp = settings.numbers[SettingKey.RAIL_LETTER_SP] ?: RailLook.DEFAULT_LETTER_SP,
        spacingPercent = settings.numbers[SettingKey.RAIL_SPACING_PERCENT] ?: RailLook.DEFAULT_SPACING_PERCENT,
    )

    fun iconTweaksOf(settings: BackupSettings): IconTweaks = IconTweaks(
        contrastPercent = (settings.numbers[SettingKey.ICON_CONTRAST] ?: 0).coerceIn(
            0,
            IconTweaks.MAX_CONTRAST_PERCENT,
        ),
        invert = settings.flags[SettingKey.ICON_INVERT] ?: false,
    )

    private fun gestureEntries(
        gestures: GestureBindings,
        choices: MutableMap<String, String>,
        texts: MutableMap<String, String>,
    ) {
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
    }

    private const val FONT_CUSTOM: String = "custom"
}
