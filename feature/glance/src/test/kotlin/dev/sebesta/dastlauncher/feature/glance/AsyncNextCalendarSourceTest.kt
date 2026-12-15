package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import android.database.MatrixCursor
import android.net.Uri
import android.provider.CalendarContract
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
 * The slot rules call [AsyncNextCalendarSource.upcoming] synchronously on the main thread, so the provider query
 * itself has to run elsewhere: answers come from the last completed fetch, bursts of requests fold into the newest
 * window, and [AsyncNextCalendarSource.changes] is what tells the header a landed fetch may show something new.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB")
internal class AsyncNextCalendarSourceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val shadow: ShadowApplication =
        shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>())
    private val provider: CalendarStubProvider =
        Robolectric.buildContentProvider(CalendarStubProvider::class.java).create().get()

    @Before
    fun registerTheProvider() {
        shadow.grantPermissions(CalendarAccess.PERMISSION)
        ShadowContentResolver.registerProviderInternal(CalendarContract.AUTHORITY, provider)
        provider.onQuery = { uri ->
            if (uri.pathSegments.firstOrNull() == "calendars") {
                MatrixCursor(arrayOf(CalendarContract.Calendars._ID)).apply { addRow(arrayOf(7L)) }
            } else {
                MatrixCursor(instancesProjection).apply {
                    addRow(
                        arrayOf<Any?>(
                            7L,
                            7L,
                            "Standup",
                            3L,
                            4L,
                            0,
                            0,
                            0,
                        ),
                    )
                }
            }
        }
    }

    private fun source(dispatcher: CoroutineDispatcher): AsyncNextCalendarSource =
        AsyncNextCalendarSource(
            PlatformNextCalendarSource(context),
            CoroutineScope(SupervisorJob() + dispatcher),
        )

    @Test
    fun `upcoming answers from the last completed fetch, not the provider`() = runTest {
        val async = source(StandardTestDispatcher(testScheduler))

        assertTrue(async.upcoming(0L, 1L).isEmpty())

        testScheduler.advanceUntilIdle()

        val events = async.upcoming(0L, 1L)
        assertEquals(1, events.size)
        assertEquals(7L, events.single().eventId)
    }

    @Test
    fun `a burst of requests is coalesced into the newest window`() = runTest {
        var queries = 0
        provider.onQuery = { uri ->
            queries++
            if (uri.pathSegments.firstOrNull() == "calendars") {
                MatrixCursor(arrayOf(CalendarContract.Calendars._ID)).apply { addRow(arrayOf(7L)) }
            } else {
                MatrixCursor(instancesProjection)
            }
        }
        val async = source(StandardTestDispatcher(testScheduler))

        repeat(10) { index -> async.upcoming(index * 1_000L, index * 1_000L + 1L) }
        testScheduler.advanceUntilIdle()

        // One calendars query plus one instances query for the single fetch the burst became.
        assertEquals(2, queries)
    }

    @Test
    fun `changes emits the fetch that lands new events`() = runTest {
        val async = source(StandardTestDispatcher(testScheduler))
        val emissions = mutableListOf<Unit>()
        val collector = launch { async.changes.toList(emissions) }

        async.upcoming(0L, 1L)
        testScheduler.advanceUntilIdle()
        collector.cancel()

        // The initial empty list, then the fetched events.
        assertEquals(2, emissions.size)
    }

    private companion object {
        val instancesProjection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.CALENDAR_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.STATUS,
            CalendarContract.Instances.SELF_ATTENDEE_STATUS,
        )
    }
}
