package dev.sebesta.dastlauncher.feature.widgets

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.data.RoomWidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomWidgetPlacementStoreTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `a pending placement is saved but not shown until it is committed`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)

        store.save(placement(uuid = "a", pending = true))
        assertNull(store.observeHomeInline().first())

        val commit = checkNotNull(store.commit("a"))
        assertEquals(placement(uuid = "a"), commit.placed)
        assertEquals(commit.placed, store.observeHomeInline().first())
        database.close()
    }

    @Test
    fun `committing pushes the earlier widget out of the slot`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "old", appWidgetId = 1))
        store.save(placement(uuid = "new", appWidgetId = 2, pending = true))

        val commit = checkNotNull(store.commit("new"))

        assertEquals(listOf("old"), commit.replaced.map { it.uuid })
        assertEquals(listOf("new"), store.list().map { it.uuid })
        database.close()
    }

    @Test
    fun `a commit for something that is not pending changes nothing`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "a"))

        assertNull(store.commit("a"))
        assertNull(store.commit("missing"))
        assertNotNull(store.get("a"))
        database.close()
    }

    @Test
    fun `placements survive closing and reopening the database`() = runTest {
        fun open() = Room.databaseBuilder<WidgetDatabase>(context, "widgets-test.db")
            .setQueryCoroutineContext(Dispatchers.Unconfined)
            .build()
        val first = open()
        RoomWidgetPlacementStore(first).save(placement(uuid = "a", appWidgetId = 5).copy(profileSerial = 10L))
        first.close()

        val second = open()
        val saved = RoomWidgetPlacementStore(second).list().single()

        assertEquals(5, saved.appWidgetId)
        assertEquals(10L, saved.profileSerial)
        assertEquals(WidgetProfileKind.Personal, saved.profileKind)
        second.close()
        context.deleteDatabase("widgets-test.db")
    }

    @Test
    fun `a resized height persists across closing and reopening the database`() = runTest {
        fun open() = Room.databaseBuilder<WidgetDatabase>(context, "widgets-resize-test.db")
            .setQueryCoroutineContext(Dispatchers.Unconfined)
            .build()
        val first = open()
        RoomWidgetPlacementStore(first).save(placement(uuid = "a", appWidgetId = 5))
        RoomWidgetPlacementStore(first).resize("a", 180)
        first.close()

        val second = open()
        assertEquals(180, RoomWidgetPlacementStore(second).list().single().heightDp)
        second.close()
        context.deleteDatabase("widgets-resize-test.db")
    }

    @Test
    fun `resizing an unknown placement stores nothing`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)

        store.resize("missing", 180)

        assertTrue(store.list().isEmpty())
        database.close()
    }

    @Test
    fun `private space is never written`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)

        assertThrows(IllegalArgumentException::class.java) {
            kotlinx.coroutines.runBlocking {
                store.save(placement().copy(profileKind = WidgetProfileKind.PrivateSpace))
            }
        }
        database.close()
    }
}
