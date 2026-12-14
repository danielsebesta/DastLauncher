package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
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
import dev.sebesta.dastlauncher.feature.glance.GlanceClock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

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
    val dismissed = mutableListOf<List<String>>()

    override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = MutableStateFlow(emptyMap())

    override val sheets: Flow<Map<NotificationAppKey, AppSheet>> = sheetState

    override fun open(key: String): Boolean {
        opened += key
        return key in openable
    }

    override fun dismissAll(keys: List<String>) {
        dismissed += keys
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

    override fun timeText(millis: Long): String = ""

    fun tick() {
        ticks.value += 1
    }
}
