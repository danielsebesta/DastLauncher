package dev.sebesta.dastlauncher.data.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.data.notifications.inbox.AppTarget
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingAction
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.InterruptionFilter
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationContent
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationFlags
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The intents behind a preview tap and the Row popup's buttons, recorded at the handler seam the listener
 * service fills in production. Real `PendingIntent`s are made only so the store can hold and hand back the very
 * instance it was given; nothing here sends one.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NotificationActionsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val handler = RecordingHandler()
    private val source = InMemoryRowNotificationsSource(
        NotificationStore(OWN_PACKAGE),
        FakeSettingsStore(),
        CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
    ).also { it.intentHandlers.register(handler) }

    @Test
    fun `opening fires the content intent and drops an auto-cancel notification`() = runTest {
        val intent = pendingIntent(1)
        source.replaceAll(
            listOf(message(key = "chat-1", flags = NotificationFlags(autoCancel = true), contentIntent = intent)),
            InterruptionFilter.ALL,
        )

        assertTrue(source.open("chat-1"))

        assertEquals(listOf(intent), handler.fired)
        assertTrue(source.rows.first().isEmpty())
        assertTrue(source.sheets.first().isEmpty())
    }

    @Test
    fun `opening keeps a notification that is not auto-cancel`() = runTest {
        val intent = pendingIntent(2)
        source.replaceAll(listOf(message(key = "chat-1", contentIntent = intent)), InterruptionFilter.ALL)

        assertTrue(source.open("chat-1"))

        assertEquals(listOf(intent), handler.fired)
        assertEquals(listOf("chat-1"), source.sheets.first()[CHAT]?.primary?.map { it.key })
    }

    @Test
    fun `opening without a content intent fires nothing and keeps the notification`() = runTest {
        source.replaceAll(listOf(message(key = "chat-1")), InterruptionFilter.ALL)

        assertFalse(source.open("chat-1"))
        assertFalse(source.open("missing"))

        assertTrue(handler.fired.isEmpty())
        assertEquals(1, source.rows.first()[CHAT]?.count)
    }

    @Test
    fun `a refused fire keeps the notification and reports false`() = runTest {
        handler.fireResult = false
        source.replaceAll(
            listOf(
                message(
                    key = "chat-1",
                    flags = NotificationFlags(autoCancel = true),
                    contentIntent = pendingIntent(3),
                ),
            ),
            InterruptionFilter.ALL,
        )

        assertFalse(source.open("chat-1"))

        assertEquals(1, handler.fired.size)
        assertEquals(listOf("chat-1"), source.sheets.first()[CHAT]?.primary?.map { it.key })
    }

    @Test
    fun `dismissing cancels through the handler and removes the notification from every flow`() = runTest {
        source.replaceAll(listOf(message(key = "chat-1"), message(key = "chat-2")), InterruptionFilter.ALL)

        source.dismiss("chat-1")

        assertEquals(listOf("chat-1"), handler.cancelled)
        assertEquals(1, source.rows.first()[CHAT]?.count)
        assertEquals(listOf("chat-2"), source.sheets.first()[CHAT]?.primary?.map { it.key })
    }

    @Test
    fun `a notification that cannot be cleared is not cancelled or dropped`() = runTest {
        source.replaceAll(
            listOf(message(key = "chat-1", flags = NotificationFlags(clearable = false))),
            InterruptionFilter.ALL,
        )

        source.dismiss("chat-1")

        assertTrue(handler.cancelled.isEmpty())
        assertEquals(listOf("chat-1"), source.sheets.first()[CHAT]?.primary?.map { it.key })
    }

    @Test
    fun `clearing all cancels only the clearable keys of the app`() = runTest {
        source.replaceAll(
            listOf(
                message(key = "chat-1"),
                message(key = "chat-2"),
                message(key = "chat-3", flags = NotificationFlags(clearable = false)),
            ),
            InterruptionFilter.ALL,
        )

        source.dismissAll(listOf("chat-1", "chat-2", "chat-3", "missing"))

        assertEquals(listOf(listOf("chat-1", "chat-2")), handler.cancelledAll)
        assertEquals(listOf("chat-3"), source.sheets.first()[CHAT]?.primary?.map { it.key })
    }

    @Test
    fun `performing an action fires that action's intent`() = runTest {
        val mute = pendingIntent(4)
        val archive = pendingIntent(5)
        source.replaceAll(
            listOf(
                message(
                    key = "chat-1",
                    actions = listOf(
                        IncomingAction(id = "0", label = "Mute", intent = mute),
                        IncomingAction(id = "1", label = "Archive", intent = archive),
                    ),
                ),
            ),
            InterruptionFilter.ALL,
        )

        assertTrue(source.perform("chat-1", "1"))
        assertFalse(source.perform("chat-1", "9"))
        assertFalse(source.perform("missing", "0"))

        assertEquals(listOf(archive), handler.fired)
    }

    private fun pendingIntent(requestCode: Int): PendingIntent = PendingIntent.getActivity(
        context,
        requestCode,
        Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com/$requestCode")),
        PendingIntent.FLAG_IMMUTABLE,
    )

    private fun message(
        key: String,
        flags: NotificationFlags = NotificationFlags(),
        contentIntent: PendingIntent? = null,
        actions: List<IncomingAction> = emptyList(),
    ) = IncomingNotification(
        key = key,
        app = AppTarget(
            packageName = "com.example.chat",
            label = "Chat",
            profile = ProfileRef(id = PERSONAL_SERIAL.toString(), kind = ProfileKind.PERSONAL),
        ),
        postedAtMillis = 1_000L,
        content = NotificationContent(title = "Anna", body = "On my way"),
        ranking = NotificationRanking(NotificationImportance.DEFAULT, matchesInterruptionFilter = true),
        flags = flags,
        contentIntent = contentIntent,
        actions = actions,
    )

    private class RecordingHandler : NotificationIntentHandler {
        var fireResult = true
        val fired = mutableListOf<PendingIntent>()
        val cancelled = mutableListOf<String>()
        val cancelledAll = mutableListOf<List<String>>()

        override fun fire(intent: PendingIntent): Boolean {
            fired += intent
            return fireResult
        }

        override fun cancel(key: String) {
            cancelled += key
        }

        override fun cancelAll(keys: List<String>) {
            cancelledAll += keys
        }
    }

    private companion object {
        const val OWN_PACKAGE = "dev.sebesta.dastlauncher"
        const val PERSONAL_SERIAL = 0L
        val CHAT = NotificationAppKey("com.example.chat", PERSONAL_SERIAL)
    }
}

private class FakeSettingsStore : LauncherSettingsStore {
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
        this.systemFont.value = value
    }
}
