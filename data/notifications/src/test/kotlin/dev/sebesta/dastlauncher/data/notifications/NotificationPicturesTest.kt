package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.app.PendingIntent
import android.content.ComponentCallbacks2
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.service.notification.StatusBarNotification
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.model.NotificationPictureKind
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingReplyAction
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class NotificationPicturesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val apps = AppNotificationFixtures(context)
    private val cache = NotificationPictureCache()
    private val decoder = NotificationPictureDecoder(context)

    @Test
    fun `an avatar is cut to a square of the size asked for`() {
        val decoded = checkNotNull(
            decoder.decode(
                Icon.createWithBitmap(AppNotificationFixtures.square(Color.RED, width = 300, height = 200)),
                SIZE,
            ),
        )

        assertEquals(SIZE to SIZE, decoded.width to decoded.height)
        assertEquals(Color.RED, decoded.getPixel(SIZE / 2, SIZE / 2))
    }

    @Test
    fun `a small avatar is not blown up`() {
        val decoded = decoder.decode(Icon.createWithBitmap(AppNotificationFixtures.square(Color.RED)), 400)

        assertEquals(96, decoded?.width)
    }

    @Test
    fun `a refused, missing or remote picture falls back quietly`() {
        Robolectric.buildContentProvider(RefusingProvider::class.java).create("refusing.avatars")

        listOf("content://refusing.avatars/1", "content://missing.avatars/1", "https://example.com/a.png", "file:///a")
            .forEach { uri -> assertNull(uri, decoder.decode(Icon.createWithContentUri(uri.toUri()), SIZE)) }
    }

    @Test
    fun `a picture is read once and forgotten with its notification`() = runTest {
        val posted = apps.gmailMessage()
        val picture = largeIconOf(posted)
        val handler = OneNotification(posted)
        val pictures = pictures(handler, StandardTestDispatcher(testScheduler))
        cache.retain(setOf(posted.key))

        val first = pictures.load(picture, SIZE)
        val second = pictures.load(picture, SIZE)

        assertNotNull(first)
        assertSame(first, second)
        assertEquals(1, handler.reads)

        cache.retain(emptySet())
        assertNull(pictures.cached(picture, SIZE))
    }

    @Test
    fun `a picture that arrives after its notification is gone is not kept`() {
        cache.retain(emptySet())
        val picture = NotificationPicture("gone", NotificationPictureKind.Sender, 1L)

        cache.put(picture, SIZE, AppNotificationFixtures.square(Color.RED))

        assertNull(cache.get(picture, SIZE))
    }

    @Test
    fun `the cache is bounded and lets go in the background`() {
        val keys = (1..100).map { "key-$it" }
        val bounded = NotificationPictureCache(maxBytes = 10 * AVATAR_BYTES)
        bounded.retain(keys.toSet())
        keys.forEach { bounded.put(sender(it), SIZE, AppNotificationFixtures.square(Color.RED)) }

        assertEquals(10, keys.count { bounded.get(sender(it), SIZE) != null })

        bounded.trimMemory(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND)
        assertEquals(0, keys.count { bounded.get(sender(it), SIZE) != null })
    }

    @Test
    fun `each picture of a notification is found by its kind`() {
        val chat = apps.messengerChat()
        val alice = NotificationPictureFinder.personIdentity(AppNotificationFixtures.ALICE)

        assertNotNull(NotificationPictureFinder.find(chat.notification, sender(chat.key, alice)))
        assertNull(NotificationPictureFinder.find(chat.notification, sender(chat.key, alice + 1)))
        val activity = apps.instagramActivity()
        val image = NotificationPicture(activity.key, NotificationPictureKind.Image, activity.postTime)
        assertNotNull(NotificationPictureFinder.find(activity.notification, image))
    }

    private fun sender(key: String, identity: Long = 1L) =
        NotificationPicture(key, NotificationPictureKind.Sender, identity)

    private fun largeIconOf(posted: StatusBarNotification) =
        NotificationPicture(posted.key, NotificationPictureKind.LargeIcon, posted.postTime)

    private fun pictures(
        handler: NotificationIntentHandler,
        dispatcher: CoroutineDispatcher,
    ): ListenerNotificationPictures {
        val registration = NotificationIntentHandlerRegistration().apply { register(handler) }
        return ListenerNotificationPictures(registration, cache, decoder, dispatcher)
    }

    private class OneNotification(private val posted: StatusBarNotification) : NotificationIntentHandler {
        var reads = 0

        override fun active(key: String): Notification? {
            reads += 1
            return posted.notification.takeIf { key == posted.key }
        }

        override fun fire(intent: PendingIntent): Boolean = false

        override fun cancel(key: String) = Unit

        override fun cancelAll(keys: List<String>) = Unit

        override fun fireReply(reply: IncomingReplyAction, text: String): Boolean = false

        override fun conversationIcon(key: String): Drawable? = null

        override fun snooze(key: String, durationMillis: Long) = Unit
    }

    private class RefusingProvider : ContentProvider() {
        override fun onCreate(): Boolean = true

        override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor? =
            throw SecurityException("no grant for this picture")

        override fun query(
            uri: Uri,
            projection: Array<out String>?,
            selection: String?,
            selectionArgs: Array<out String>?,
            sortOrder: String?,
        ): Cursor? = null

        override fun getType(uri: Uri): String? = null

        override fun insert(uri: Uri, values: ContentValues?): Uri? = null

        override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

        override fun update(
            uri: Uri,
            values: ContentValues?,
            selection: String?,
            selectionArgs: Array<out String>?,
        ): Int = 0
    }

    private companion object {
        const val SIZE = 120
        const val AVATAR_BYTES = 96 * 96 * 4
    }
}
