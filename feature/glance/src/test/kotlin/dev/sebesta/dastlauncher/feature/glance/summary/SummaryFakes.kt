package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.PackageChange
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.InstallSource
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.CustomFont
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.feature.glance.GlanceClock
import dev.sebesta.dastlauncher.feature.glance.summary.digest.DigestCounts
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryAlarms
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryClock
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryNotifier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import java.time.ZonedDateTime

internal class FakeNotificationAccess(granted: Boolean = true) : NotificationAccess {
    val state = MutableStateFlow(granted)
    var refreshes = 0

    override val granted: Flow<Boolean> = state

    override fun refresh() {
        refreshes++
    }

    override fun rebind() = Unit
}

internal class FakeRowNotificationsSource : RowNotificationsSource {
    val sheetState = MutableStateFlow<Map<NotificationAppKey, AppSheet>>(emptyMap())
    val openable = mutableSetOf<String>()
    val opened = mutableListOf<String>()
    val dismissed = mutableListOf<String>()
    val clearedCollected = mutableListOf<Set<String>>()
    val ruleChanges = mutableListOf<NoticeRuleChange>()

    override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = MutableStateFlow(emptyMap())

    override val sheets: Flow<Map<NotificationAppKey, AppSheet>> = sheetState

    override fun open(key: String): Boolean {
        opened += key
        return key in openable
    }

    override fun dismiss(key: String) {
        dismissed += key
    }

    override fun changeRule(change: NoticeRuleChange) {
        ruleChanges += change
    }

    override fun clearCollected(keys: Set<String>) {
        clearedCollected += keys
        sheetState.value = sheetState.value.mapValues { (_, sheet) ->
            sheet.copy(primary = sheet.primary.filterNot { it.collected && it.key in keys })
        }
    }

    fun show(vararg sheets: AppSheet) {
        sheetState.value = sheets.associateBy { NotificationAppKey(it.packageName, it.profile.id.toLong()) }
    }

    override fun snooze(key: String, duration: NoticeSnooze) = Unit

    override fun markSummaryRead(key: String) = Unit

    override fun dismissAll(keys: List<String>) = Unit

    override fun perform(key: String, actionId: String): Boolean = false

    override fun reply(key: String, actionId: String, text: String): Boolean = false
}

internal class FakeAppIndexRepository(initial: AppIndex) : AppIndexRepository {
    val marked = mutableListOf<AppEntryId>()

    override val index = MutableStateFlow(initial)

    override val packageChanges: Flow<PackageChange> = emptyFlow()

    override fun refresh() = Unit

    override fun recheckPackage(packageName: String, profileSerial: Long) = Unit

    override fun markLaunched(id: AppEntryId) {
        marked += id
    }

    override suspend fun setProfilePaused(profileSerial: Long, paused: Boolean): ProfilePauseResult =
        ProfilePauseResult.Failed
}

internal class FakeAppLauncher(var succeeds: Boolean = true) : AppLauncher {
    val launched = mutableListOf<AppEntryId>()

    override fun launch(id: AppEntryId, sourceBounds: SourceBounds?): Boolean {
        launched += id
        return succeeds
    }

    override fun openAppInfo(id: AppEntryId, sourceBounds: SourceBounds?): Boolean = false

    override fun uninstall(id: AppEntryId): Boolean = false
}

internal class FakeInstallSource(var outside: Boolean = false) : InstallSource {
    override fun isOutsideStore(): Boolean = outside
}

internal class FakeSummaryClock(var moment: Long = 0L) : GlanceClock {
    private val ticks = MutableStateFlow(0)

    override val changes: Flow<Unit> = ticks.map { }

    override fun nowMillis(): Long = moment

    override fun clockText(millis: Long): String = ""

    override fun dateText(millis: Long): String = ""

    override fun dateDotsText(millis: Long): String = ""

    override fun timeText(millis: Long): String = ""

    fun tick() {
        ticks.value += 1
    }
}

internal class FakeSettingsRepository : SettingsRepository {
    private val scheduleState = MutableStateFlow(SummarySchedule())

    override val summarySchedule: StateFlow<SummarySchedule> = scheduleState

    override suspend fun setSummarySchedule(schedule: SummarySchedule) {
        store(schedule)
    }

    fun store(schedule: SummarySchedule) {
        scheduleState.value = schedule.normalized()
    }

    override val appearance: Flow<AppearanceSettings> get() = error(NOT_USED)

    override val home: Flow<HomeSettings> get() = error(NOT_USED)

    override val gestures: Flow<GestureBindings> get() = error(NOT_USED)

    override suspend fun setTheme(theme: ThemeMode) = error(NOT_USED)

    override suspend fun setPitchBlack(on: Boolean) = error(NOT_USED)

    override suspend fun setWallpaperDim(percent: Int) = error(NOT_USED)

    override suspend fun setIconShape(shape: AppIconShape) = error(NOT_USED)

    override suspend fun setFont(font: LauncherFont) = error(NOT_USED)

    override suspend fun setThumbSide(side: ThumbSide) = error(NOT_USED)

    override suspend fun setShowFavouriteLabels(on: Boolean) = error(NOT_USED)

    override suspend fun setShowRail(on: Boolean) = error(NOT_USED)

    override suspend fun setTickPerLetter(on: Boolean) = error(NOT_USED)

    override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) =
        error(NOT_USED)

    override suspend fun setGestures(bindings: GestureBindings) = error(NOT_USED)

    private companion object {
        const val NOT_USED: String = "Not used in this test"
    }

    override suspend fun setFontSize(size: FontSize) = Unit

    override suspend fun setListDensity(density: ListDensity) = Unit

    override suspend fun setCustomFont(font: CustomFont?) = Unit

    override suspend fun setCustomFontActive(active: Boolean) = Unit

    override suspend fun setIconTweaks(tweaks: IconTweaks) = Unit

    override suspend fun setOriginalIcons(on: Boolean) = Unit

    override suspend fun setHomeBlockOffset(offsetDp: Int) = Unit

    override suspend fun setHideStatusBar(on: Boolean) = Unit

    override suspend fun setHomeRotation(rotation: HomeRotation) = Unit

    override suspend fun setDastButton(button: DastButtonSettings) = Unit

    override suspend fun setPrivateSpaceHideWhenLocked(on: Boolean) = Unit

    override suspend fun setRailLook(look: RailLook) = Unit

    override suspend fun setShowRailLettersOnHome(on: Boolean) = Unit
}

internal class FakeSummaryAlarms : SummaryAlarms {
    var armedAtMillis: Long? = null
    var cancels: Int = 0

    override fun setAt(triggerAtMillis: Long) {
        armedAtMillis = triggerAtMillis
    }

    override fun cancel() {
        cancels++
        armedAtMillis = null
    }
}

internal class FakeDigestClock(var at: ZonedDateTime) : SummaryClock {
    override fun now(): ZonedDateTime = at
}

internal class FakeSummaryNotifier : SummaryNotifier {
    val posted = mutableListOf<DigestCounts>()

    override fun post(counts: DigestCounts) {
        posted += counts
    }
}
