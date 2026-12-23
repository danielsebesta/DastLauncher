package dev.sebesta.dastlauncher.data.notifications

import android.app.PendingIntent
import android.app.RemoteInput
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingReplyAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29, 33, 34, 36])
class ReplyDeliveryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val received = mutableListOf<Intent>()
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            received += intent
        }
    }

    @Test
    fun `the app receives the typed text without holding any permission of the launcher`() {
        context.registerReceiver(receiver, IntentFilter(ACTION), Context.RECEIVER_EXPORTED)

        assertTrue(firePendingIntentReply(context, reply(), "On my way"))
        shadowOf(Looper.getMainLooper()).idle()

        val intent = received.single()
        assertEquals("On my way", RemoteInput.getResultsFromIntent(intent)?.getCharSequence(KEY)?.toString())
        assertEquals(RemoteInput.SOURCE_FREE_FORM_INPUT, RemoteInput.getResultsSource(intent))
    }

    @Test
    fun `a chosen reply is marked as a choice`() {
        val fillIn = replyFillInIntent(reply(choices = listOf("Yes")), "Yes")

        assertEquals(RemoteInput.SOURCE_CHOICE, RemoteInput.getResultsSource(fillIn))
    }

    @Test
    fun `an expired reply reports that it was not sent`() {
        val reply = reply()
        reply.intent.cancel()

        assertFalse(firePendingIntentReply(context, reply, "On my way"))
    }

    @Test
    fun `an expired action reports that it did not run`() {
        val intent = pendingIntent().also { it.cancel() }

        assertFalse(firePendingIntent(intent))
    }

    private fun reply(choices: List<String> = emptyList()) = IncomingReplyAction(
        id = "0",
        label = "Reply",
        intent = pendingIntent(),
        remoteInput = RemoteInput.Builder(KEY).build(),
        choices = choices,
    )

    private fun pendingIntent(): PendingIntent =
        PendingIntent.getBroadcast(context, 1, Intent(ACTION), PendingIntent.FLAG_MUTABLE)

    private companion object {
        const val ACTION = "fixture.reply"
        const val KEY = "reply"
    }
}
