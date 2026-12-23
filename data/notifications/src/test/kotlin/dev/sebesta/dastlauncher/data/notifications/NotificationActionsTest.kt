package dev.sebesta.dastlauncher.data.notifications

import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.data.notifications.inbox.AppTarget
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingAction
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingReplyAction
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NotificationActionsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val handler = RecordingHandler()
    private val source = InMemoryRowNotificationsSource(
        NotificationStore(OWN_PACKAGE),
        FakeSettingsStore(),
        FakeAppIndexRepository(),
        NotificationPictureCache(),
        NotificationIntentHandlerRegistration(),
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
        assertEquals(listOf("chat-1"), handler.cancelled)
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
    fun `the last child takes the summary of its group along`() = runTest {
        source.replaceAll(group("mail-1", "mail-2"), InterruptionFilter.ALL)

        source.dismiss("mail-1")
        assertEquals(listOf("mail-1"), handler.cancelled)

        source.dismiss("mail-2")
        assertEquals(listOf("mail-1", "mail-2", "mail-summary"), handler.cancelled)
    }

    @Test
    fun `clearing all takes the summary along only when no child is left`() = runTest {
        source.replaceAll(group("mail-1", "mail-2"), InterruptionFilter.ALL)
        source.dismissAll(listOf("mail-1"))
        source.dismissAll(listOf("mail-2"))

        assertEquals(listOf(listOf("mail-1"), listOf("mail-2", "mail-summary")), handler.cancelledAll)
    }

    private fun group(vararg children: String) =
        listOf(message(key = "mail-summary", flags = NotificationFlags(group = NotificationGroup("mail", true)))) +
            children.map { message(key = it, flags = NotificationFlags(group = NotificationGroup("mail"))) }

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

    @Test
    fun `replying fires the reply intent with the captured input and leaves the card to the app`() = runTest {
        val intent = pendingIntent(6)
        val input = replyInput()
        source.replaceAll(
            listOf(
                message(
                    key = "chat-1",
                    flags = NotificationFlags(autoCancel = true),
                    replyAction = IncomingReplyAction(id = "0", label = "Reply", intent = intent, remoteInput = input),
                ),
            ),
            InterruptionFilter.ALL,
        )

        assertTrue(source.reply("chat-1", "0", SENTINEL_REPLY_TEXT))

        assertEquals(listOf(RecordedReply(intent, input, SENTINEL_REPLY_TEXT)), handler.replies)
        assertEquals(listOf("chat-1"), source.sheets.first()[CHAT]?.primary?.map { it.key })
    }

    @Test
    fun `a blank reply is never sent`() = runTest {
        source.replaceAll(
            listOf(
                message(
                    key = "chat-1",
                    replyAction = IncomingReplyAction("0", "Reply", pendingIntent(20), replyInput()),
                ),
            ),
            InterruptionFilter.ALL,
        )

        assertFalse(source.reply("chat-1", "0", "  \n"))
        assertTrue(handler.replies.isEmpty())
    }

    @Test
    fun `replying keeps a notification that is not auto-cancel`() = runTest {
        val intent = pendingIntent(7)
        source.replaceAll(
            listOf(
                message(
                    key = "chat-1",
                    replyAction = IncomingReplyAction(
                        id = "0",
                        label = "Reply",
                        intent = intent,
                        remoteInput = replyInput(),
                    ),
                ),
            ),
            InterruptionFilter.ALL,
        )

        assertTrue(source.reply("chat-1", "0", SENTINEL_REPLY_TEXT))

        assertEquals(1, handler.replies.size)
        assertEquals(listOf("chat-1"), source.sheets.first()[CHAT]?.primary?.map { it.key })
    }

    @Test
    fun `a refused reply keeps the notification`() = runTest {
        handler.replyResult = false
        source.replaceAll(
            listOf(
                message(
                    key = "chat-1",
                    flags = NotificationFlags(autoCancel = true),
                    replyAction = IncomingReplyAction(
                        id = "0",
                        label = "Reply",
                        intent = pendingIntent(8),
                        remoteInput = replyInput(),
                    ),
                ),
            ),
            InterruptionFilter.ALL,
        )

        assertFalse(source.reply("chat-1", "0", SENTINEL_REPLY_TEXT))

        assertEquals(1, handler.replies.size)
        assertEquals(listOf("chat-1"), source.sheets.first()[CHAT]?.primary?.map { it.key })
    }

    @Test
    fun `replying to a missing notification or action fires nothing`() = runTest {
        source.replaceAll(
            listOf(
                message(
                    key = "chat-1",
                    replyAction = IncomingReplyAction(
                        id = "0",
                        label = "Reply",
                        intent = pendingIntent(9),
                        remoteInput = replyInput(),
                    ),
                ),
            ),
            InterruptionFilter.ALL,
        )

        assertFalse(source.reply("chat-1", "9", SENTINEL_REPLY_TEXT))
        assertFalse(source.reply("missing", "0", SENTINEL_REPLY_TEXT))
        assertFalse(source.perform("chat-1", "0"))

        assertTrue(handler.replies.isEmpty())
        assertTrue(handler.fired.isEmpty())
    }

    @Test
    fun `replying without a handler fires nothing and keeps the notification`() = runTest {
        val unhandled = InMemoryRowNotificationsSource(
            NotificationStore(OWN_PACKAGE),
            FakeSettingsStore(),
            FakeAppIndexRepository(),
            NotificationPictureCache(),
            NotificationIntentHandlerRegistration(),
            CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
        )
        unhandled.replaceAll(
            listOf(
                message(
                    key = "chat-1",
                    replyAction = IncomingReplyAction(
                        id = "0",
                        label = "Reply",
                        intent = pendingIntent(10),
                        remoteInput = replyInput(),
                    ),
                ),
            ),
            InterruptionFilter.ALL,
        )

        assertFalse(unhandled.reply("chat-1", "0", SENTINEL_REPLY_TEXT))
        assertEquals(listOf("chat-1"), unhandled.sheets.first()[CHAT]?.primary?.map { it.key })
    }

    @Test
    fun `the quick-reply choices of a reply input reach the popup card`() = runTest {
        val input = RemoteInput.Builder(SENTINEL_REPLY_KEY)
            .setLabel("Reply")
            .setChoices(arrayOf<CharSequence>(SENTINEL_CHOICE_A, SENTINEL_CHOICE_B))
            .setAllowFreeFormInput(true)
            .build()
        source.replaceAll(
            listOf(
                message(
                    key = "chat-1",
                    replyAction = IncomingReplyAction(
                        id = "0",
                        label = "Reply",
                        intent = pendingIntent(18),
                        remoteInput = input,
                    ),
                ),
            ),
            InterruptionFilter.ALL,
        )

        val card = source.sheets.first()[CHAT]?.primary?.single()

        assertEquals(listOf(SENTINEL_CHOICE_A, SENTINEL_CHOICE_B), card?.reply?.choices)
    }

    @Test
    fun `the reply fill-in carries the text under the input's own key`() {
        val intent = replyFillInIntent(
            IncomingReplyAction("0", "Reply", pendingIntent(21), replyInput()),
            SENTINEL_REPLY_TEXT,
        )

        val results = RemoteInput.getResultsFromIntent(intent)
        assertEquals(SENTINEL_REPLY_TEXT, results.getCharSequence(SENTINEL_REPLY_KEY)?.toString())
        assertFalse(results.containsKey("some-other-key"))
    }

    private fun replyInput(): RemoteInput = RemoteInput.Builder(SENTINEL_REPLY_KEY)
        .setLabel("Reply")
        .setAllowFreeFormInput(true)
        .build()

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
        replyAction: IncomingReplyAction? = null,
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
        replyAction = replyAction,
    )

    private data class RecordedReply(val intent: PendingIntent, val remoteInput: RemoteInput, val text: String)

    private class RecordingHandler : NotificationIntentHandler {
        var fireResult = true
        var replyResult = true
        val fired = mutableListOf<PendingIntent>()
        val replies = mutableListOf<RecordedReply>()
        val cancelled = mutableListOf<String>()
        val cancelledAll = mutableListOf<List<String>>()

        override fun fire(intent: PendingIntent): Boolean {
            fired += intent
            return fireResult
        }

        override fun fireReply(reply: IncomingReplyAction, text: String): Boolean {
            replies += RecordedReply(reply.intent, reply.remoteInput, text)
            return replyResult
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
        const val SENTINEL_REPLY_KEY = "sentinel-reply-key-7c2e"
        const val SENTINEL_REPLY_TEXT = "sentinel-reply-text-3b9c"
        const val SENTINEL_CHOICE_A = "sentinel-choice-a-1a2b"
        const val SENTINEL_CHOICE_B = "sentinel-choice-b-3c4d"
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
