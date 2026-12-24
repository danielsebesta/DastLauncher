package dev.sebesta.dastlauncher.feature.widgets

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.data.RoomWidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun `list is ordered by surface then sort order whatever the insertion order`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "c", appWidgetId = 3).copy(sortOrder = 2, fullWidth = true))
        store.save(placement(uuid = "page", appWidgetId = 4, surface = WidgetSurface.WidgetPage).copy(sortOrder = 0))
        store.save(placement(uuid = "a", appWidgetId = 1).copy(sortOrder = 0))
        store.save(placement(uuid = "b", appWidgetId = 2).copy(sortOrder = 1))

        val listed = store.list()

        assertEquals(listOf("a", "b", "c", "page"), listed.map { it.uuid })
        assertEquals(listOf(false, false, true, false), listed.map { it.fullWidth })
        database.close()
    }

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

    @Test
    fun `full width persists across closing and reopening the database`() = runTest {
        fun open() = Room.databaseBuilder<WidgetDatabase>(context, "widgets-full-width-test.db")
            .addMigrations(WidgetDatabase.MIGRATION_1_2, WidgetDatabase.MIGRATION_2_3)
            .setQueryCoroutineContext(Dispatchers.Unconfined)
            .build()
        val first = open()
        RoomWidgetPlacementStore(first).save(placement(uuid = "a", appWidgetId = 5))
        RoomWidgetPlacementStore(first).setFullWidth("a", true)
        first.close()

        val second = open()
        val store = RoomWidgetPlacementStore(second)
        assertEquals(true, store.list().single().fullWidth)
        store.setFullWidth("a", false)
        assertEquals(false, store.get("a")?.fullWidth)
        second.close()
        context.deleteDatabase("widgets-full-width-test.db")
    }

    @Test
    fun `appends and reorders across restarts`() = runTest {
        fun open() = Room.databaseBuilder<WidgetDatabase>(context, "w-order.db")
            .addMigrations(WidgetDatabase.MIGRATION_1_2, WidgetDatabase.MIGRATION_2_3)
            .setQueryCoroutineContext(Dispatchers.Unconfined)
            .build()
        val first = open()
        val store1 = RoomWidgetPlacementStore(first)
        store1.save(placement(uuid = "a", appWidgetId = 1, pending = true))
        store1.commitIncremental("a", replaceTargetUuid = null)
        store1.save(placement(uuid = "b", appWidgetId = 2, pending = true))
        store1.commitIncremental("b", replaceTargetUuid = null)
        store1.save(placement(uuid = "c", appWidgetId = 3, pending = true))
        store1.commitIncremental("c", replaceTargetUuid = null)

        assertEquals(listOf("a", "b", "c"), store1.observeHomeInlineList().first().map { it.uuid })

        store1.moveOrder("b", -1)
        assertEquals(listOf("b", "a", "c"), store1.observeHomeInlineList().first().map { it.uuid })

        store1.moveOrder("b", -1)
        assertEquals(listOf("b", "a", "c"), store1.observeHomeInlineList().first().map { it.uuid })

        store1.moveOrder("a", +1)
        assertEquals(listOf("b", "c", "a"), store1.observeHomeInlineList().first().map { it.uuid })
        first.close()

        val second = open()
        assertEquals(
            listOf("b", "c", "a"),
            RoomWidgetPlacementStore(second).observeHomeInlineList().first().map { it.uuid },
        )
        second.close()
        context.deleteDatabase("w-order.db")
    }

    @Test
    fun `commitReplace swaps only the targeted widget and keeps its position`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "a", appWidgetId = 1, pending = true))
        store.commitIncremental("a", replaceTargetUuid = null)
        store.save(placement(uuid = "b", appWidgetId = 2, pending = true))
        store.commitIncremental("b", replaceTargetUuid = null)
        store.save(placement(uuid = "c", appWidgetId = 3, pending = true))
        store.commitIncremental("c", replaceTargetUuid = null)

        store.save(placement(uuid = "b2", appWidgetId = 4, pending = true))
        val commit = checkNotNull(store.commitIncremental("b2", replaceTargetUuid = "b"))

        assertEquals(listOf("b"), commit.replaced.map { it.uuid })
        assertEquals(listOf("a", "b2", "c"), store.observeHomeInlineList().first().map { it.uuid })
        database.close()
    }

    @Test
    fun `only one widget fills the screen`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "a", appWidgetId = 1))
        store.save(placement(uuid = "b", appWidgetId = 2))

        store.setFillsScreen("a", true)
        assertEquals(true, store.get("a")?.fillsScreen)
        assertEquals(false, store.get("b")?.fillsScreen)

        store.setFillsScreen("b", true)
        assertEquals(false, store.get("a")?.fillsScreen)
        assertEquals(true, store.get("b")?.fillsScreen)

        store.setFillsScreen("missing", true)
        assertEquals(true, store.get("b")?.fillsScreen)
        database.close()
    }

    @Test
    fun `widgets stack together in the order they join`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "a", appWidgetId = 1).copy(sortOrder = 0))
        store.save(placement(uuid = "b", appWidgetId = 2).copy(sortOrder = 1))
        store.save(placement(uuid = "c", appWidgetId = 3).copy(sortOrder = 2))

        assertTrue(store.stackTogether("a", "b"))

        val stack = store.stacks().single()
        assertEquals(listOf("a", "b"), stack.memberUuids)
        assertEquals(0, stack.selectedPage)
        assertEquals(0, store.get("a")?.stackOrder)
        assertEquals(1, store.get("b")?.stackOrder)
        assertEquals(stack.id, store.get("a")?.stackId)

        store.selectStackPage(stack.id, 1)
        assertEquals(1, store.stacks().single().selectedPage)

        assertTrue(store.stackTogether("b", "c"))
        assertEquals(listOf("a", "b", "c"), store.stacks().single().memberUuids)
        database.close()
    }

    @Test
    fun `a page moves inside its stack and stops at the ends`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        listOf("a", "b", "c").forEachIndexed { index, uuid ->
            store.save(placement(uuid = uuid, appWidgetId = index + 1).copy(sortOrder = index))
        }
        store.createStack(listOf("a", "b", "c"))

        assertTrue(store.moveInStack("c", -1))
        assertEquals(listOf("a", "c", "b"), store.stacks().single().memberUuids)
        assertFalse(store.moveInStack("a", -1))
        assertFalse(store.moveInStack("b", 1))
        database.close()
    }

    @Test
    fun `removeFromStack keeps the remaining pages and frees the removed widget`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "a", appWidgetId = 1).copy(sortOrder = 0))
        store.save(placement(uuid = "b", appWidgetId = 2).copy(sortOrder = 1))
        store.save(placement(uuid = "c", appWidgetId = 3).copy(sortOrder = 2))
        store.stackTogether("a", "b")
        store.stackTogether("a", "c")
        assertEquals(listOf("a", "b", "c"), store.stacks().single().memberUuids)

        assertTrue(store.removeFromStack("b"))

        assertEquals(listOf("a", "c"), store.stacks().single().memberUuids)
        assertNull(store.get("b")?.stackId)
        val order = store.observeHomeInlineList().first().map { it.uuid }
        assertEquals(setOf("a", "c"), order.take(2).toSet())
        assertEquals("b", order.last())
        database.close()
    }

    @Test
    fun `an exclusive flag detaches a stacked widget before it takes over`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "a", appWidgetId = 1).copy(sortOrder = 0))
        store.save(placement(uuid = "b", appWidgetId = 2).copy(sortOrder = 1))
        store.stackTogether("a", "b")
        assertEquals(2, store.stacks().single().size)

        store.setFillsScreen("a", true)

        assertEquals(true, store.get("a")?.fillsScreen)
        assertNull(store.get("a")?.stackId)
        assertTrue(store.stacks().isEmpty())
        assertNull(store.get("b")?.stackId)
        database.close()
    }

    @Test
    fun `popup widgets are kept per owner and never join the home list`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        val appA = "app:dev.example.a:0"
        val appB = "app:dev.example.b:0"
        store.save(placement(uuid = "home", appWidgetId = 1))
        store.save(
            placement(uuid = "pa", appWidgetId = 2, surface = WidgetSurface.AppSheet, hostAppKey = appA),
        )
        store.save(
            placement(uuid = "pb", appWidgetId = 3, surface = WidgetSurface.AppSheet, hostAppKey = appB),
        )

        assertEquals(listOf("home"), store.observeHomeInlineList().first().map { it.uuid })
        assertEquals(
            setOf("pa", "pb"),
            store.observePopupWidgets().first().map { it.uuid }.toSet(),
        )
        database.close()
    }

    @Test
    fun `committing a popup widget replaces only its own owner's widget`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        val appA = "app:dev.example.a:0"
        val appB = "app:dev.example.b:0"
        store.save(
            placement(uuid = "old-a", appWidgetId = 1, surface = WidgetSurface.AppSheet, hostAppKey = appA),
        )
        store.save(
            placement(uuid = "b", appWidgetId = 2, surface = WidgetSurface.AppSheet, hostAppKey = appB),
        )
        store.save(
            placement(
                uuid = "new-a",
                appWidgetId = 3,
                pending = true,
                surface = WidgetSurface.AppSheet,
                hostAppKey = appA,
            ),
        )

        val commit = checkNotNull(store.commit("new-a"))

        assertEquals(listOf("old-a"), commit.replaced.map { it.uuid })
        assertEquals(
            setOf("new-a", "b"),
            store.observePopupWidgets().first().map { it.uuid }.toSet(),
        )
        database.close()
    }

    @Test
    fun `popup widgets ignore the home-only flags`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "home", appWidgetId = 1))
        store.save(
            placement(
                uuid = "pop",
                appWidgetId = 2,
                surface = WidgetSurface.AppSheet,
                hostAppKey = "folder:7",
            ),
        )

        store.setFillsScreen("pop", true)
        store.setReplacesClock("pop", true)
        store.moveOrder("pop", -1)

        val popup = checkNotNull(store.get("pop"))
        assertEquals(false, popup.fillsScreen)
        assertEquals(false, popup.replacesClock)
        assertEquals(false, store.get("home")?.fillsScreen)
        database.close()
    }

    @Test
    fun `createStack keeps the given page order and opens on the active index`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "a", appWidgetId = 1).copy(sortOrder = 0))
        store.save(placement(uuid = "b", appWidgetId = 2).copy(sortOrder = 1))
        store.save(placement(uuid = "c", appWidgetId = 3).copy(sortOrder = 2))
        store.save(placement(uuid = "page", appWidgetId = 4, surface = WidgetSurface.WidgetPage).copy(sortOrder = 0))

        val stackId = store.createStack(listOf("c", "a", "b"), activeIndex = 2)

        val stack = store.stacks().single()
        assertEquals(stackId, stack.id)
        assertEquals(WidgetSurface.HomeInline, stack.surface)
        assertEquals(listOf("c", "a", "b"), stack.memberUuids)
        assertEquals(2, stack.selectedPage)
        assertEquals(listOf(0, 1, 2), stack.memberUuids.map { store.get(it)?.stackOrder })
        assertEquals(stackId, store.get("a")?.stackId)
        assertEquals(listOf(0, 0, 0), stack.memberUuids.map { store.get(it)?.sortOrder })
        assertNull(store.get("page")?.stackId)
        database.close()
    }

    @Test
    fun `createStack ignores unknown, pending, popup and clock placements`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "a", appWidgetId = 1).copy(sortOrder = 0))
        store.save(placement(uuid = "pending", appWidgetId = 2, pending = true).copy(sortOrder = 1))
        store.save(placement(uuid = "full", appWidgetId = 3).copy(sortOrder = 1, fillsScreen = true))
        store.save(placement(uuid = "clock", appWidgetId = 4).copy(sortOrder = 1, replacesClock = true))
        store.save(
            placement(uuid = "pop", appWidgetId = 5, surface = WidgetSurface.AppSheet, hostAppKey = "folder:7")
                .copy(sortOrder = 0),
        )
        store.save(placement(uuid = "b", appWidgetId = 6).copy(sortOrder = 2))

        val stackId = checkNotNull(
            store.createStack(listOf("missing", "pending", "full", "clock", "pop", "a", "b")),
        )

        val stack = store.stacks().single()
        assertEquals(stackId, stack.id)
        assertEquals(listOf("a", "b"), stack.memberUuids)
        assertEquals(listOf(0, 1), stack.memberUuids.map { store.get(it)?.stackOrder })
        assertNull(store.get("pending")?.stackId)
        assertNull(store.get("full")?.stackId)
        assertNull(store.get("clock")?.stackId)
        assertNull(store.get("pop")?.stackId)
        database.close()
    }

    @Test
    fun `createStack needs two placements on the surface of the first one`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        store.save(placement(uuid = "a", appWidgetId = 1).copy(sortOrder = 0))
        store.save(placement(uuid = "page", appWidgetId = 2, surface = WidgetSurface.WidgetPage).copy(sortOrder = 0))

        assertNull(store.createStack(listOf("a")))
        assertNull(store.createStack(listOf("missing", "a")))
        assertNull(store.createStack(listOf("a", "page")))
        assertNull(store.createStack(emptyList()))

        assertTrue(store.stacks().isEmpty())
        assertNull(store.get("a")?.stackId)
        assertNull(store.get("page")?.stackId)
        database.close()
    }

    @Test
    fun `createStack stacks at most six pages and leaves the rest alone`() = runTest {
        val database = inMemoryDatabase()
        val store = RoomWidgetPlacementStore(database)
        val uuids = listOf("a", "b", "c", "d", "e", "f", "g")
        uuids.forEachIndexed { index, uuid ->
            store.save(placement(uuid = uuid, appWidgetId = index + 1).copy(sortOrder = index))
        }

        store.createStack(uuids)

        val stack = store.stacks().single()
        assertEquals(uuids.dropLast(1), stack.memberUuids)
        assertNull(store.get("g")?.stackId)
        assertFalse(store.stackTogether("a", "g"))
        database.close()
    }
}
