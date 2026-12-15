package dev.sebesta.dastlauncher.feature.glance

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.CalendarContract
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowApplication
import org.robolectric.shadows.ShadowContentResolver

/**
 * The header reads the calendar on every tick, so a provider that refuses the query has to read as no events instead of
 * throwing into the glance collector: a `READ_CALENDAR` revoked between the permission check and the query, an OEM
 * provider that raises `SecurityException`, or a provider that dropped a column.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB")
internal class PlatformNextCalendarSourceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val shadow: ShadowApplication =
        shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>())
    private val source = PlatformNextCalendarSource(context)
    private val provider: CalendarStubProvider =
        Robolectric.buildContentProvider(CalendarStubProvider::class.java).create().get()

    @Before
    fun registerTheProvider() {
        shadow.grantPermissions(CalendarAccess.PERMISSION)
        ShadowContentResolver.registerProviderInternal(CalendarContract.AUTHORITY, provider)
    }

    @Test
    fun `a refused query reads as no events instead of throwing`() {
        provider.onQuery = { throw SecurityException("READ_CALENDAR was revoked") }

        assertEquals(emptyList<CalendarEventSnapshot>(), source.upcoming(0L, 1L))
    }

    @Test
    fun `a calendar cursor without the id column reads as no events instead of throwing`() {
        provider.onQuery = { MatrixCursor(arrayOf("something_else")) }

        assertEquals(emptyList<CalendarEventSnapshot>(), source.upcoming(0L, 1L))
    }

    @Test
    fun `a revoked permission reads as no events without touching the provider`() {
        var queries = 0
        provider.onQuery = {
            queries++
            MatrixCursor(arrayOf(CalendarContract.Calendars._ID))
        }
        shadow.denyPermissions(CalendarAccess.PERMISSION)

        assertEquals(emptyList<CalendarEventSnapshot>(), source.upcoming(0L, 1L))
        assertEquals(0, queries)
    }

    @Test
    fun `the visible calendars' events are read as snapshots`() {
        provider.onQuery = { uri -> if (uri.calendars()) calendarIds(7L, 9L) else instances(calendarId = 7L) }

        val events = source.upcoming(0L, 1L)

        assertEquals(1, events.size)
        assertEquals(7L, events.single().eventId)
        assertEquals(3L, events.single().beginMillis)
        assertEquals(4L, events.single().endMillis)
        assertFalse(events.single().allDay)
    }

    private companion object {
        fun Uri.calendars(): Boolean = pathSegments.firstOrNull() == "calendars"

        fun calendarIds(vararg ids: Long): Cursor = MatrixCursor(arrayOf(CalendarContract.Calendars._ID)).apply {
            ids.forEach { addRow(arrayOf(it)) }
        }

        /** One event on [calendarId], plus one on a calendar the user hid, which must not be read. */
        fun instances(calendarId: Long): Cursor {
            val projection = arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.CALENDAR_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END,
                CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.STATUS,
                CalendarContract.Instances.SELF_ATTENDEE_STATUS,
            )
            return MatrixCursor(projection).apply {
                addRow(arrayOf<Any?>(7L, calendarId, "Standup", 3L, 4L, 0, 0, 0))
                addRow(arrayOf<Any?>(8L, calendarId + 1, "Hidden", 5L, 6L, 0, 0, 0))
            }
        }
    }
}

/** A calendar provider whose answers each test writes, so a refusal and a missing column can be exercised. */
internal class CalendarStubProvider : ContentProvider() {
    var onQuery: (Uri) -> Cursor? = { null }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? = onQuery(uri)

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
