package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.PrivateSpace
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
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind

/**
 * The wiring between what the listener hands over and what a row or the Row popup reads. The listener's Android parts
 * are replaced by plain records here; the visibility rules themselves live in `core/inbox` and `core/notices`.
 */
class InMemoryRowNotificationsSourceTest {
    private val chat = NotificationAppKey("com.example.chat", PERSONAL_SERIAL)
    private val settings = FakeLauncherSettingsStore()
    private val appIndex = FakeAppIndexRepository()
    private val source = InMemoryRowNotificationsSource(
        NotificationStore(OWN_PACKAGE),
        settings,
        appIndex,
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

    private fun message(
        key: String = "chat-1",
        packageName: String = "com.example.chat",
        serial: Long = PERSONAL_SERIAL,
        profileKind: ProfileKind = ProfileKind.PERSONAL,
        postedAt: Long = 1_000L,
        title: String = "",
        // A normal notification carries text; the inbox drops empty ones before they can badge a row.
        body: String = "On my way",
        messages: List<ConversationLine> = emptyList(),
        importance: NotificationImportance = NotificationImportance.DEFAULT,
        matchesInterruptionFilter: Boolean = true,
        flags: NotificationFlags = NotificationFlags(),
    ) = IncomingNotification(
        key = key,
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
