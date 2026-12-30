package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.os.Process
import android.service.notification.StatusBarNotification
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRule
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.data.library.ActiveFocusMode
import dev.sebesta.dastlauncher.data.notifications.inbox.AppTarget
import dev.sebesta.dastlauncher.data.notifications.inbox.ConversationLine
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.InterruptionFilter
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationContent
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationFlags
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationGroup
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationRanking
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationStore
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class InMemoryRowNotificationsSourceTest {
    private val chat = NotificationAppKey("com.example.chat", PERSONAL_SERIAL)
    private val settings = FakeLauncherSettingsStore()
    private val appIndex = FakeAppIndexRepository()
    private val source = InMemoryRowNotificationsSource(
        NotificationStore(OWN_PACKAGE),
        settings,
        appIndex,
        NotificationPictureCache(),
        NotificationIntentHandlerRegistration(),
        CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
    )

    @Test
    fun `a normal notification counts once and previews its text`() = runTest {
        source.replaceAll(listOf(message(key = "chat-1", body = "On my way")), InterruptionFilter.ALL)

        val row = requireNotNull(source.rows.first()[chat])
        assertEquals(1, row.count)
        assertEquals("On my way", row.preview?.text)
        assertNull(source.sheets.first()[chat]?.silent?.firstOrNull())
    }

    @Test
    fun `the newest notification is the one under the row`() = runTest {
        source.replaceAll(
            listOf(
                message(key = "chat-1", body = "First", postedAt = 1_000L),
                message(key = "chat-2", body = "Second", postedAt = 2_000L),
            ),
            InterruptionFilter.ALL,
        )

        val row = requireNotNull(source.rows.first()[chat])
        assertEquals(2, row.count)
        assertEquals("chat-2", row.preview?.key)
        assertEquals("Second", row.preview?.text)
    }

    @Test
    fun `a silent notification stays off the row and shows in the popup`() = runTest {
        source.replaceAll(
            listOf(message(key = "chat-1", body = "Quiet", importance = NotificationImportance.LOW)),
            InterruptionFilter.ALL,
        )

        assertNull(source.rows.first()[chat])
        val sheet = requireNotNull(source.sheets.first()[chat])
        assertEquals(listOf("chat-1"), sheet.silent.map { it.key })
        assertTrue(sheet.primary.isEmpty())
    }

    @Test
    fun `an ongoing notification is kept out of the row and listed in the popup`() = runTest {
        source.replaceAll(
            listOf(
                message(
                    key = "chat-1",
                    body = "Downloading",
                    flags = NotificationFlags(ongoingEvent = true, clearable = false),
                ),
            ),
            InterruptionFilter.ALL,
        )

        assertNull(source.rows.first()[chat])
        assertEquals(listOf("chat-1"), source.sheets.first()[chat]?.primary?.map { it.key })
    }

    @Test
    fun `do not disturb hides what the system filtered, and the popup still lists it`() = runTest {
        source.replaceAll(
            listOf(message(key = "chat-1", body = "Muted", matchesInterruptionFilter = false)),
            InterruptionFilter.PRIORITY,
        )

        assertNull(source.rows.first()[chat])
        assertEquals(listOf("chat-1"), source.sheets.first()[chat]?.primary?.map { it.key })
    }

    @Test
    fun `turning respect do not disturb off badges a suppressed notification again`() = runTest {
        source.replaceAll(
            listOf(message(key = "chat-1", body = "Muted", matchesInterruptionFilter = false)),
            InterruptionFilter.PRIORITY,
        )
        assertNull(source.rows.first()[chat])

        settings.setRespectDoNotDisturb(false)

        val row = requireNotNull(source.rows.first()[chat])
        assertEquals(1, row.count)
        assertEquals("Muted", row.preview?.text)
        assertEquals(listOf("chat-1"), source.sheets.first()[chat]?.primary?.map { it.key })
    }

    @Test
    fun `a work notification belongs to its own profile`() = runTest {
        source.replaceAll(
            listOf(
                message(key = "chat-1"),
                message(key = "chat-2", profileKind = ProfileKind.WORK, serial = WORK_SERIAL),
            ),
            InterruptionFilter.ALL,
        )

        val rows = source.rows.first()
        assertEquals(setOf(chat, NotificationAppKey("com.example.chat", WORK_SERIAL)), rows.keys)
    }

    @Test
    fun `a group summary gives way to its child`() = runTest {
        source.replaceAll(
            listOf(
                message(key = "chat-summary", flags = NotificationFlags(group = NotificationGroup("chat", true))),
                message(key = "chat-1", flags = NotificationFlags(group = NotificationGroup("chat"))),
            ),
            InterruptionFilter.ALL,
        )

        assertEquals("chat-1", source.rows.first()[chat]?.preview?.key)
        assertEquals(listOf("chat-1"), source.sheets.first()[chat]?.primary?.map { it.key })
    }

    @Test
    fun `a snapshot without a key drops it`() = runTest {
        source.replaceAll(listOf(message(key = "chat-1"), message(key = "chat-2")), InterruptionFilter.ALL)
        source.replaceAll(listOf(message(key = "chat-2")), InterruptionFilter.ALL)

        assertEquals(1, source.rows.first()[chat]?.count)
        assertEquals(listOf("chat-2"), source.sheets.first()[chat]?.primary?.map { it.key })
    }

    @Test
    fun `the launcher's own notifications never reach a row`() = runTest {
        source.replaceAll(listOf(message(key = "own-1", packageName = OWN_PACKAGE)), InterruptionFilter.ALL)

        assertTrue(source.rows.first().isEmpty())
        assertTrue(source.sheets.first().isEmpty())
    }

    @Test
    fun `a private notification badges its own row without a home preview`() = runTest {
        source.replaceAll(
            listOf(message(key = "chat-1", serial = PRIVATE_SERIAL, profileKind = ProfileKind.PRIVATE)),
            InterruptionFilter.ALL,
        )

        val key = NotificationAppKey("com.example.chat", PRIVATE_SERIAL)
        val row = requireNotNull(source.rows.first()[key])
        assertEquals(1, row.count)
        assertNull(row.preview)
        assertEquals(listOf("chat-1"), source.sheets.first()[key]?.primary?.map { it.key })
    }

    @Test
    fun `locking a profile drops only its notifications`() = runTest {
        source.replaceAll(
            listOf(
                message(key = "chat-1"),
                message(key = "chat-2", serial = PRIVATE_SERIAL, profileKind = ProfileKind.PRIVATE),
            ),
            InterruptionFilter.ALL,
        )
        source.setProfileAvailable(PRIVATE_SERIAL, available = false)

        assertEquals(setOf(chat), source.rows.first().keys)
        assertEquals(setOf(chat), source.sheets.first().keys)
    }

    @Test
    fun `a locked private notification reaches neither rows nor sheets once the index is ready`() = runTest {
        appIndex.state.value = readyIndex(privateLocked = true)
        source.replaceAll(
            listOf(
                message(key = "chat-1"),
                message(key = "secret-1", serial = PRIVATE_SERIAL, profileKind = ProfileKind.PRIVATE),
            ),
            InterruptionFilter.ALL,
        )

        assertEquals(setOf(chat), source.rows.first().keys)
        assertEquals(setOf(chat), source.sheets.first().keys)
        assertEquals(1, source.rows.first()[chat]?.count)
    }

    @Test
    fun `an unlocked private notification badges its row and sheet without a home preview`() = runTest {
        appIndex.state.value = readyIndex(privateLocked = false)
        source.replaceAll(
            listOf(message(key = "secret-1", serial = PRIVATE_SERIAL, profileKind = ProfileKind.PRIVATE)),
            InterruptionFilter.ALL,
        )

        val key = NotificationAppKey("com.example.chat", PRIVATE_SERIAL)
        val row = requireNotNull(source.rows.first()[key])
        assertEquals(1, row.count)
        assertNull(row.preview)
        assertEquals(listOf("secret-1"), source.sheets.first()[key]?.primary?.map { it.key })
    }

    @Test
    fun `a serial no profile of a ready index knows is dropped as locked private`() = runTest {
        appIndex.state.value = readyIndex(privateLocked = false)
        source.replaceAll(
            listOf(message(key = "ghost-1", serial = UNKNOWN_SERIAL, profileKind = ProfileKind.CLONE)),
            InterruptionFilter.ALL,
        )

        assertTrue(source.rows.first().isEmpty())
        assertTrue(source.sheets.first().isEmpty())
    }

    @Test
    fun `locking the space in the index purges its stored notifications`() = runTest {
        appIndex.state.value = readyIndex(privateLocked = false)
        val key = NotificationAppKey("com.example.chat", PRIVATE_SERIAL)
        source.replaceAll(
            listOf(message(key = "secret-1", serial = PRIVATE_SERIAL, profileKind = ProfileKind.PRIVATE)),
            InterruptionFilter.ALL,
        )
        assertEquals(1, source.rows.first()[key]?.count)

        source.applyIndex(readyIndex(privateLocked = true))

        assertTrue(source.rows.first().isEmpty())
        assertTrue(source.sheets.first().isEmpty())
    }

    private fun readyIndex(privateLocked: Boolean) = AppIndex(
        status = AppIndexStatus.Ready,
        sections = emptyList(),
        profiles = listOf(AppProfile(PERSONAL_SERIAL, ModelProfileKind.Personal, isPaused = false)),
        canPauseProfiles = true,
        privateSpace = PrivateSpace(PRIVATE_SERIAL, privateLocked, null, emptyList()),
    )

    @Test
    fun `revoking access empties every surface`() = runTest {
        source.replaceAll(listOf(message(key = "chat-1")), InterruptionFilter.ALL)
        source.clear()

        assertTrue(source.rows.first().isEmpty())
        assertTrue(source.sheets.first().isEmpty())
    }

    @Test
    fun snoozeWaitsForTheSystemAndIgnoresMissingAndOngoingItems() = runTest {
        val requests = mutableListOf<Pair<String, Long>>()
        source.intentHandlers.register(
            object : NotificationIntentHandler {
                override fun fire(intent: android.app.PendingIntent) = false

                override fun cancel(key: String) = error("Unexpected cancellation")

                override fun cancelAll(keys: List<String>) = error("Unexpected cancellation")

                override fun snooze(key: String, durationMillis: Long) {
                    requests += key to durationMillis
                }
            },
        )
        val active = message("a")
        val ongoing = message("b", flags = NotificationFlags(ongoingEvent = true))
        source.replaceAll(listOf(active, ongoing), InterruptionFilter.ALL)
        source.snooze("a", NoticeSnooze.QuarterHour)
        source.snooze("b", NoticeSnooze.QuarterHour)
        source.snooze("gone", NoticeSnooze.Hour)
        assertEquals(listOf("a" to 900_000L), requests)
        assertTrue(source.sheets.first().values.any { sheet -> sheet.primary.any { it.key == "a" } })
    }

    @Test
    fun channelRulesAreScopedRedactedAndResettable() {
        val target = NoticeOptions(chat.packageName, "Chat", "private-id", "News")
        val stored = NoticePolicy().changed(NoticeRuleChange(target, NoticeRule.Summary, false))
        val selected = NoticePolicy(stored)
        assertTrue(stored.none { "private-id" in it || "News" in it })
        assertEquals(NoticeRule.Summary, selected.apply(target).effective)
        assertEquals(NoticeRule.Default, selected.apply(target.copy(channelId = "other")).effective)
        assertEquals(NoticeRule.Default, selected.apply(target.copy(packageName = "another")).effective)
        val protected = NoticePolicy(selected.changed(NoticeRuleChange(target, NoticeRule.Normal, true)))
        assertEquals(NoticeRule.Normal, protected.apply(target).effective)
        assertTrue(protected.changed(NoticeRuleChange(target, NoticeRule.Default, true, true)).isEmpty())
    }

    @Test
    fun hidingOneChannelUpdatesHomeWithoutDismissingAnything() = runTest {
        val target = NoticeOptions(chat.packageName, "Chat", "news")
        val first = message(key = "one", postedAt = 1).copy(options = target.copy(channelId = "chat"))
        val second = message(key = "two", postedAt = 2).copy(options = target)
        source.replaceAll(listOf(first, second), InterruptionFilter.ALL)
        source.applyPolicy(NoticePolicy(NoticePolicy().changed(NoticeRuleChange(target, NoticeRule.Hide, false))))
        assertEquals("one", source.rows.first()[chat]?.preview?.key)
        assertEquals(1, source.rows.first()[chat]?.count)
        assertEquals(2, source.sheets.first()[chat]?.primary?.size)
        source.applyPolicy(NoticePolicy.Default)
        assertEquals(2, source.rows.first()[chat]?.count)
    }

    @Test
    fun anAppExceptionWinsEvenWhenAQuietChannelIsSelected() {
        val routing = quietRouter(FakeDelivery())
        val target = NoticeOptions(chat.packageName, "Chat", "news")
        val rule = NoticeRuleChange(target, NoticeRule.Normal, true)
        source.applyPolicy(NoticePolicy(NoticePolicy().changed(rule)))
        val post = posted(chat.packageName)
        val low = message(key = post.key, importance = NotificationImportance.LOW).copy(options = target)
        routing.posted(post, OWN_PACKAGE)
        val moved = routing.route(listOf(low), listOf(post), OWN_PACKAGE) { error("Protected") }
        assertTrue(moved.isEmpty())
        assertTrue(!low.canBundle(appIndex.index.value, NoticeRule.Normal))
        assertTrue(message().canBundle(appIndex.index.value, NoticeRule.Summary))
        assertTrue(
            !message(importance = NotificationImportance.HIGH).canBundle(appIndex.index.value, NoticeRule.Summary),
        )
    }

    @Test
    fun missingMetadataNeverStartsAQuietDelivery() {
        val delivery = FakeDelivery()
        val routing = quietRouter(delivery)
        val post = posted(chat.packageName)
        val low = message(key = post.key, importance = NotificationImportance.LOW)
        val unranked = low.copy(ranking = low.ranking.copy(ranked = false))
        for (record in listOf(unranked, low.copy(options = null))) {
            routing.posted(post, OWN_PACKAGE)
            routing.route(listOf(record), listOf(post), OWN_PACKAGE) { error("Missing metadata") }
        }
        assertEquals(0L, delivery.ticket)
    }

    @Test
    fun focusRoutesHiddenAppsEvenWhenGeneralGroupingIsOff() {
        val delivery = FakeDelivery().also { it.enabled.value = false }
        val hidden = ModeEntry(chat.packageName, "Main", ModelProfileKind.Personal)
        val selected = LauncherMode("focus", "Focus", hidden = listOf(hidden))
        val focus = object : ActiveFocusMode {
            override val mode = MutableStateFlow<LauncherMode?>(selected)
        }
        val routing = quietRouter(delivery, focus)
        val post = posted(chat.packageName)
        val record = message(key = post.key)
        val cancelled = mutableListOf<String>()
        routing.posted(post, OWN_PACKAGE)
        routing.route(listOf(record), listOf(post), OWN_PACKAGE) { cancelled.add(it) }
        assertTrue(delivery.ticket != 0L)
        assertTrue(cancelled.isEmpty())

        val receipt = posted(OWN_PACKAGE)
        receipt.notification.extras.putLong(QuietSummaryDelivery.RECEIPT, delivery.ticket)
        val moved = routing.route(listOf(record), listOf(post, receipt), OWN_PACKAGE) { cancelled.add(it) }
        assertEquals(setOf(record.key), moved)
        assertEquals(listOf(record.key), cancelled)
    }

    @Test
    fun quietNoticesMoveOnlyAfterAndroidConfirmsTheSummary() = runTest {
        val delivery = FakeDelivery()
        val routing = quietRouter(delivery)
        val post = posted(chat.packageName)
        val record = message(
            key = post.key,
            importance = NotificationImportance.LOW,
            flags = NotificationFlags(group = NotificationGroup("system-autogroup")),
        )
        val cancelled = mutableListOf<String>()
        routing.posted(post, OWN_PACKAGE)
        routing.route(listOf(record), listOf(post), OWN_PACKAGE) { cancelled.add(it) }
        assertTrue(delivery.ticket != 0L)
        assertTrue(cancelled.isEmpty())
        val receipt = posted(OWN_PACKAGE)
        receipt.notification.extras.putLong(QuietSummaryDelivery.RECEIPT, delivery.ticket)
        val moved = routing.route(listOf(record), listOf(post, receipt), OWN_PACKAGE) { cancelled.add(it) }
        assertEquals(setOf(record.key), moved)
        assertEquals(listOf(record.key), cancelled)
        source.replaceAll(emptyList(), InterruptionFilter.ALL)
        assertTrue(source.rows.first().isEmpty())
        assertTrue(source.sheets.first().isEmpty())
        val collected = requireNotNull(source.summarySheets.first()[chat]).primary.single()
        assertEquals("On my way", collected.summary.text)
        assertTrue(!collected.toString().contains("On my way"))
        source.dismiss(collected.key)
        assertTrue(source.summarySheets.first().isEmpty())
        assertTrue(delivery.cleared)
    }

    @Test
    fun blockedOrMissingSummaryNeverCancelsOriginals() {
        val delivery = FakeDelivery()
        val routing = quietRouter(delivery)
        val post = posted(chat.packageName)
        val record = message(key = post.key, importance = NotificationImportance.MIN)
        val cancelled = mutableListOf<String>()
        delivery.allowed = false
        routing.posted(post, OWN_PACKAGE)
        routing.route(listOf(record), listOf(post), OWN_PACKAGE) { cancelled.add(it) }
        delivery.allowed = true
        routing.posted(post, OWN_PACKAGE)
        repeat(2) { routing.route(listOf(record), listOf(post), OWN_PACKAGE) { cancelled.add(it) } }
        assertTrue(cancelled.isEmpty())
        assertTrue(source.quiet.sheets.value.isEmpty())
    }

    @Test
    fun disablingCollectionWhileTheCardIsInFlightKeepsTheOriginal() {
        val delivery = FakeDelivery()
        val routing = quietRouter(delivery)
        val post = posted(chat.packageName)
        val record = message(key = post.key, importance = NotificationImportance.LOW)
        routing.posted(post, OWN_PACKAGE)
        routing.route(listOf(record), listOf(post), OWN_PACKAGE) { error("Premature dismissal") }
        val receipt = posted(OWN_PACKAGE)
        receipt.notification.extras.putLong(QuietSummaryDelivery.RECEIPT, delivery.ticket)
        delivery.enabled.value = false
        val cancelled = mutableListOf<String>()
        routing.route(listOf(record), listOf(post, receipt), OWN_PACKAGE) { cancelled.add(it) }
        assertTrue(cancelled.isEmpty())
        assertTrue(delivery.cleared)
        assertTrue(source.quiet.sheets.value.isEmpty())
    }

    @Test
    fun importantProtectedOrUnrequestedNotificationsStayInAndroid() {
        val delivery = FakeDelivery()
        val routing = quietRouter(delivery)
        val post = posted(chat.packageName)
        val record = message(key = post.key, importance = NotificationImportance.LOW)
        val cancelled = mutableListOf<String>()
        routing.route(listOf(record), listOf(post), OWN_PACKAGE) { cancelled.add(it) }
        listOf(
            message(key = post.key),
            record.copy(flags = NotificationFlags(clearable = false)),
            record.copy(flags = NotificationFlags(ongoingEvent = true)),
            record.copy(flags = NotificationFlags(mediaSession = true)),
            record.copy(flags = NotificationFlags(secret = true)),
            record.copy(flags = NotificationFlags(group = NotificationGroup("summary", summary = true))),
            record.copy(content = NotificationContent(body = "Hidden", systemRedacted = true)),
            record.copy(app = record.app.copy(profile = ProfileRef("0", ProfileKind.PRIVATE))),
            record.copy(app = record.app.copy(profile = ProfileRef("0", ProfileKind.WORK))),
        ).forEach {
            routing.posted(post, OWN_PACKAGE)
            routing.route(listOf(it), listOf(post), OWN_PACKAGE) { key -> cancelled.add(key) }
        }
        listOf(Notification.CATEGORY_CALL, Notification.CATEGORY_ALARM, Notification.CATEGORY_MESSAGE).forEach {
            post.notification.category = it
            routing.posted(post, OWN_PACKAGE)
            routing.route(listOf(record), listOf(post), OWN_PACKAGE) { key -> cancelled.add(key) }
        }
        assertTrue(cancelled.isEmpty())
        assertEquals(0L, delivery.ticket)
    }

    @Test
    fun clearingAccessDropsTheCollectedListAndItsIntents() = runTest {
        val record = message(importance = NotificationImportance.LOW)
        source.quiet.collect(record) {}
        source.replaceAll(listOf(message(key = "regular")), InterruptionFilter.ALL)
        assertEquals(2, source.summarySheets.first()[chat]?.primary?.size)
        source.clear()
        assertTrue(source.summarySheets.first().isEmpty())
    }

    private fun quietRouter(delivery: FakeDelivery, focus: ActiveFocusMode? = null): QuietRouting {
        val entry = AppEntry(AppEntryId(chat.packageName, "Main", 0), "Chat", ModelProfileKind.Personal, "C")
        appIndex.state.value = readyIndex(false).copy(sections = listOf(AppSection("C", listOf(entry))))
        return QuietRouting(delivery, appIndex, source, CoroutineScope(SupervisorJob() + Dispatchers.Unconfined), focus)
    }

    private class FakeDelivery : QuietSummaryDelivery {
        override val enabled = MutableStateFlow(true)
        var ticket = 0L
        var allowed = true
        var cleared = false

        override fun show(count: Int, apps: Int, ticket: Long): Boolean {
            this.ticket = ticket
            return allowed
        }

        override fun clear() {
            cleared = true
        }
    }

    @Suppress("DEPRECATION")
    private fun posted(pkg: String) = StatusBarNotification(
        pkg, pkg, 1, null, 10_000, 10_000, 0, Notification(), Process.myUserHandle(), 1_000L,
    )

    private fun message(
        key: String = "chat-1",
        packageName: String = "com.example.chat",
        serial: Long = PERSONAL_SERIAL,
        profileKind: ProfileKind = ProfileKind.PERSONAL,
        postedAt: Long = 1_000L,
        title: String = "",
        body: String = "On my way",
        messages: List<ConversationLine> = emptyList(),
        importance: NotificationImportance = NotificationImportance.DEFAULT,
        matchesInterruptionFilter: Boolean = true,
        flags: NotificationFlags = NotificationFlags(),
    ) = IncomingNotification(
        key = key,
        options = if (profileKind == ProfileKind.PERSONAL) NoticeOptions(packageName, "Chat", "general") else null,
        app = AppTarget(
            packageName = packageName,
            label = "Chat",
            profile = ProfileRef(id = serial.toString(), kind = profileKind),
        ),
        postedAtMillis = postedAt,
        content = NotificationContent(title = title, body = body, messages = messages),
        ranking = NotificationRanking(importance, matchesInterruptionFilter),
        flags = flags,
    )

    private companion object {
        const val OWN_PACKAGE = "dev.sebesta.dastlauncher"
        const val PERSONAL_SERIAL = 0L
        const val WORK_SERIAL = 10L
        const val PRIVATE_SERIAL = 20L
        const val UNKNOWN_SERIAL = 99L
    }
}

private class FakeLauncherSettingsStore : LauncherSettingsStore {
    private val respect = MutableStateFlow(true)
    private val systemFont = MutableStateFlow(false)

    override val iconPacks: Flow<List<String>> = MutableStateFlow(emptyList())

    override suspend fun setIconPacks(ordered: List<String>) = Unit

    override val respectDoNotDisturb: Flow<Boolean> = respect

    override suspend fun setRespectDoNotDisturb(respect: Boolean) {
        this.respect.value = respect
    }

    override val themeMode: Flow<ThemeMode> = MutableStateFlow(ThemeMode.System)

    override suspend fun setThemeMode(mode: ThemeMode) = Unit

    override val iconShape: Flow<String?> = MutableStateFlow(null)

    override suspend fun setIconShape(key: String) = Unit

    override val useSystemFont: Flow<Boolean> = systemFont

    override suspend fun setUseSystemFont(value: Boolean) {
        systemFont.value = value
    }
}
