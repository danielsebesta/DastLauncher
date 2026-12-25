package dev.sebesta.dastlauncher.feature.widgets

import android.app.Activity
import android.content.ComponentName
import androidx.lifecycle.SavedStateHandle
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.widgets.bind.PlacedWidgetActions
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetActivityResults
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetBindCoordinator
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProviderLookup
import dev.sebesta.dastlauncher.feature.widgets.data.RoomWidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetDatabase
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostLifecycle
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetOrphanSweeper
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetCatalog
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WidgetRecoveryViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var database: WidgetDatabase
    private val host = FakeWidgetHostGateway()
    private val manager = FakeWidgetManagerGateway()
    private val results = WidgetActivityResults()
    private val needsSetup = providerInfo(configure = ComponentName("dev.example", "dev.example.Configure"))

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        database = inMemoryDatabase()
    }

    @After
    fun tearDown() {
        database.close()
        Dispatchers.resetMain()
    }

    private val store get() = RoomWidgetPlacementStore(database)

    @Test
    fun `setting up a restored widget keeps its place, height, width and stack order`() = runTest(dispatcher) {
        manager.offer(providerInfo())
        bound("a", appWidgetId = 101, sortOrder = 0)
        store.save(placement(uuid = "b", appWidgetId = null).copy(sortOrder = 1, heightDp = 200, fullWidth = true))
        bound("c", appWidgetId = 103, sortOrder = 2)
        val stackId = store.createStack(listOf("b", "c"))
        val sortOrderBefore = store.get("b")?.sortOrder

        setUp("b")

        val placed = store.list().single { it.uuid !in setOf("a", "c") }
        assertEquals(3, store.list().size)
        assertNotNull(placed.appWidgetId)
        assertFalse(placed.isPendingConfig)
        assertEquals(200, placed.heightDp)
        assertTrue(placed.fullWidth)
        assertEquals(stackId, placed.stackId)
        assertEquals(sortOrderBefore, placed.sortOrder)
        assertEquals(listOf(placed.uuid, "c"), store.stacks().single().memberUuids)
    }

    @Test
    fun `setting up a widget that needs configuration places it in the same slot`() = runTest(dispatcher) {
        manager.offer(needsSetup)
        store.save(placement(uuid = "b", appWidgetId = null).copy(heightDp = 200))

        val viewModel = setUp("b")
        assertTrue(viewModel.effects.first() is WidgetsEffect.OpenConfigure)
        results.dispatch(WidgetHostIds.REQUEST_CONFIGURE, Activity.RESULT_OK)
        advanceUntilIdle()

        val placed = store.list().single()
        assertEquals(host.getAppWidgetIds().single(), placed.appWidgetId)
        assertEquals(200, placed.heightDp)
    }

    @Test
    fun `cancelling the configuration of a set up leaves the card as it was`() = runTest(dispatcher) {
        manager.offer(needsSetup)
        store.save(placement(uuid = "b", appWidgetId = null).copy(heightDp = 200))
        val before = store.list()

        val viewModel = setUp("b")
        assertTrue(viewModel.effects.first() is WidgetsEffect.OpenConfigure)
        results.dispatch(WidgetHostIds.REQUEST_CONFIGURE, Activity.RESULT_CANCELED)
        advanceUntilIdle()

        assertEquals(before, store.list())
        assertTrue(host.getAppWidgetIds().isEmpty())
    }

    @Test
    fun `declining the bind consent of a set up leaves the card as it was`() = runTest(dispatcher) {
        manager.offer(providerInfo())
        manager.bindAllowed = false
        store.save(placement(uuid = "b", appWidgetId = null))
        val before = store.list()

        val viewModel = setUp("b")
        assertTrue(viewModel.effects.first() is WidgetsEffect.OpenBindConsent)
        results.dispatch(WidgetHostIds.REQUEST_BIND, Activity.RESULT_CANCELED)
        advanceUntilIdle()

        assertEquals(before, store.list())
        assertTrue(host.getAppWidgetIds().isEmpty())
    }

    @Test
    fun `a stale id is rebound silently when the provider may be bound`() = runTest(dispatcher) {
        manager.offer(providerInfo())
        host.hold(105)
        store.save(placement(uuid = "s", appWidgetId = 105))

        viewModel()
        advanceUntilIdle()

        val rebound = store.get("s")?.appWidgetId
        assertNotNull(rebound)
        assertEquals(setOf(rebound), host.getAppWidgetIds())
        assertNotNull(manager.getAppWidgetInfo(checkNotNull(rebound)))
    }

    @Test
    fun `a stale id that needs consent becomes a set up card`() = runTest(dispatcher) {
        manager.offer(providerInfo())
        manager.bindAllowed = false
        host.hold(105)
        store.save(placement(uuid = "s", appWidgetId = 105))

        viewModel()
        advanceUntilIdle()

        assertNull(store.get("s")?.appWidgetId)
        assertTrue(host.getAppWidgetIds().isEmpty())
    }

    private suspend fun bound(uuid: String, appWidgetId: Int, sortOrder: Int) {
        manager.infos[appWidgetId] = providerInfo()
        host.hold(appWidgetId)
        store.save(placement(uuid = uuid, appWidgetId = appWidgetId).copy(sortOrder = sortOrder))
    }

    private fun TestScope.setUp(uuid: String): WidgetsViewModel {
        val viewModel = viewModel()
        advanceUntilIdle()
        viewModel.onEvent(WidgetsEvent.SetUpRequested(uuid))
        advanceUntilIdle()
        return viewModel
    }

    private fun viewModel() = WidgetsViewModel(
        store = store,
        coordinator = WidgetBindCoordinator(host, manager, store, FakeWidgetProfiles()),
        actions = PlacedWidgetActions(manager, store),
        catalog = object : WidgetCatalog {
            override fun groups(safeWindowHeightDp: Int, query: String): List<WidgetProviderGroup> = emptyList()

            override fun popupGroups(
                owner: PopupWidgetOwner,
                safeWindowHeightDp: Int,
                query: String,
            ): List<WidgetProviderGroup> = emptyList()

            override fun publishingOwnerKeys(): Set<String> = emptySet()

            override fun preview(selection: ProviderSelection): WidgetPreview = WidgetPreview.None
        },
        session = WidgetHostSession(
            host = host,
            manager = manager,
            lifecycle = WidgetHostLifecycle(host),
            sweeper = WidgetOrphanSweeper(host),
            lookup = WidgetProviderLookup(manager, FakeWidgetProfiles()),
        ),
        results = results,
        dispatcher = dispatcher,
        savedState = SavedStateHandle(),
    )
}
