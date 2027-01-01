package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationCommandsTest {
    private val source = RecordingSource()
    private val statuses = mutableListOf<ReplyStatus?>()
    private val performed = mutableListOf<String?>()
    private val reply = AppPopupEvent.ReplyNotification("k", "0", "On my way")
    private val like = AppPopupEvent.NotificationAction("k", "1")

    @Test
    fun aDoubleTapSendsOneReply() = runTest {
        val commands = commands()

        commands.reply(reply)
        commands.reply(reply)
        advanceUntilIdle()

        assertEquals(1, source.replies)
        assertEquals(listOf(ReplyStatus.Sending, ReplyStatus.Sent, null), statuses)
    }

    @Test
    fun aReplyThatThrowsFailsInsteadOfHanging() = runTest {
        source.onReply = { error("the app is gone") }
        val commands = commands()

        commands.reply(reply)
        advanceUntilIdle()
        source.onReply = { true }
        commands.reply(reply)
        advanceUntilIdle()

        assertEquals(
            listOf(ReplyStatus.Sending, ReplyStatus.Failed, ReplyStatus.Sending, ReplyStatus.Sent, null),
            statuses,
        )
    }

    @Test
    fun anActionIsConfirmedOnlyWhenItRan() = runTest {
        val commands = commands()

        assertTrue(commands.perform(like))
        assertTrue(commands.perform(like))
        advanceUntilIdle()
        assertEquals(1, source.actions)
        assertEquals(listOf("1", null), performed)

        source.performs = false
        assertFalse(commands.perform(like))
        assertEquals(listOf("1", null), performed)
    }

    private fun TestScope.commands() = NotificationCommands(
        source = source,
        scope = this,
        onReply = { _, status -> statuses += status },
        onPerformed = { _, actionId -> performed += actionId },
    )

    private class RecordingSource : RowNotificationsSource {
        var replies = 0
        var actions = 0
        var performs = true
        var onReply: () -> Boolean = { true }

        override fun notifications(packageName: String, profileSerial: Long): Flow<List<RowNotification>> =
            flowOf(emptyList())

        override fun reply(key: String, actionId: String, text: String): Boolean {
            replies += 1
            return onReply()
        }

        override fun perform(key: String, actionId: String): Boolean {
            if (performs) actions += 1
            return performs
        }

        override fun snooze(key: String, duration: NoticeSnooze) = Unit

        override fun changeRule(change: NoticeRuleChange) = Unit

        override fun open(key: String): Boolean = false

        override fun dismiss(key: String) = Unit

        override fun dismissAll(keys: List<String>) = Unit
    }
}
