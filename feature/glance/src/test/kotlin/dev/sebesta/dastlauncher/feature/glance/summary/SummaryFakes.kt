package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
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
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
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

/** Notifications as a test sets them; open fires only for the keys in [openable]. */
internal class FakeRowNotificationsSource : RowNotificationsSource {
    val sheetState = MutableStateFlow<Map<NotificationAppKey, AppSheet>>(emptyMap())
    val openable = mutableSetOf<String>()
    val opened = mutableListOf<String>()
    val dismissed = mutableListOf<String>()

    override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = MutableStateFlow(emptyMap())

    override val sheets: Flow<Map<NotificationAppKey, AppSheet>> = sheetState

    override fun open(key: String): Boolean {
        opened += key
        return key in openable
    }

    override fun dismiss(key: String) {
        dismissed += key
    }

    fun show(vararg sheets: AppSheet) {
        sheetState.value = sheets.associateBy { NotificationAppKey(it.packageName, it.profile.id.toLong()) }
    }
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

/** Only the wall time matters to the summary; [tick] stands for the system's minute tick. */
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

/** Only the schedule matters to the summary and its digest; every other setting is out of reach here. */
internal class FakeSettingsRepository : SettingsRepository {
    private val scheduleState = MutableStateFlow(SummarySchedule())

    override val summarySchedule: StateFlow<SummarySchedule> = scheduleState

    override suspend fun setSummarySchedule(schedule: SummarySchedule) {
        store(schedule)
    }

    /** Sets the stored schedule as the settings screen would, without a coroutine. */
    fun store(schedule: SummarySchedule) {
        scheduleState.value = schedule.normalized()
    }

    override val appearance: Flow<AppearanceSettings> get() = error(NOT_USED)

    override val home: Flow<HomeSettings> get() = error(NOT_USED)

    override val gestures: Flow<GestureBindings> get() = error(NOT_USED)

    override suspend fun setTheme(theme: ThemeMode) = error(NOT_USED)

    override suspend fun setAccent(accent: AccentSource) = error(NOT_USED)

    override suspend fun setPitchBlack(on: Boolean) = error(NOT_USED)

    override suspend fun setWallpaperDim(percent: Int) = error(NOT_USED)

    override suspend fun setIconShape(shape: AppIconShape) = error(NOT_USED)

    override suspend fun setFont(font: LauncherFont) = error(NOT_USED)

    override suspend fun setThemedIcons(on: Boolean) = error(NOT_USED)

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
}

/** The one alarm, as a test sees it: the last time armed, and whether it was cancelled. */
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

/** A wall clock a test sets, in a zone it chooses, so the next summary time is the same on every machine. */
internal class FakeDigestClock(var at: ZonedDateTime) : SummaryClock {
    override fun now(): ZonedDateTime = at
}

/** The scheduled summary's notification, as a test sees it: what was posted, and how often. */
internal class FakeSummaryNotifier : SummaryNotifier {
    val posted = mutableListOf<DigestCounts>()

    override fun post(counts: DigestCounts) {
        posted += counts
    }
}
