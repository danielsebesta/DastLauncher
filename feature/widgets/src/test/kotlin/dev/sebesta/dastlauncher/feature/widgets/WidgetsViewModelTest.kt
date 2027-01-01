package dev.sebesta.dastlauncher.feature.widgets

import android.app.Activity
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import androidx.lifecycle.SavedStateHandle
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.widgets.bind.PlacedWidgetActions
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetActivityResults
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetBindCoordinator
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetBindStep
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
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
class WidgetsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var database: WidgetDatabase
    private val host = FakeWidgetHostGateway()
    private val manager = FakeWidgetManagerGateway()
    private val results = WidgetActivityResults()
    private val configure = ComponentName("dev.example", "dev.example.Configure")
    private val needsSetup = providerInfo(configure = configure)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        database = inMemoryDatabase()
        manager.offer(needsSetup)
    }

    @After
    fun tearDown() {
        database.close()
        Dispatchers.resetMain()
    }

    private val store get() = RoomWidgetPlacementStore(database)

    private fun viewModel(
        saved: SavedStateHandle = SavedStateHandle(),
        catalog: WidgetCatalog = object : WidgetCatalog {
            override fun groups(safeWindowHeightDp: Int, query: String): List<WidgetProviderGroup> = emptyList()

            override fun popupGroups(
                owner: PopupWidgetOwner,
                safeWindowHeightDp: Int,
                query: String,
            ): List<WidgetProviderGroup> = emptyList()

            override fun publishingOwnerKeys(): Set<String> = emptySet()

            override fun preview(selection: ProviderSelection): WidgetPreview = WidgetPreview.None
        },
    ) = WidgetsViewModel(
        store = store,
        coordinator = WidgetBindCoordinator(host, manager, store, FakeWidgetProfiles()),
        actions = PlacedWidgetActions(manager, store),
        catalog = catalog,
        session = WidgetHostSession(
            host = host,
            manager = manager,
            lifecycle = WidgetHostLifecycle(host),
            sweeper = WidgetOrphanSweeper(host),
            lookup = WidgetProviderLookup(manager, FakeWidgetProfiles()),
        ),
        results = results,
        dispatcher = dispatcher,
        savedState = saved,
    )

    private suspend fun leftWhileConfiguring(): WidgetBindStep.Configure =
        WidgetBindCoordinator(host, manager, store, FakeWidgetProfiles()).begin(selection(needsSetup), widthDp = 360)
            as WidgetBindStep.Configure

    @Test
    fun `a cold start with nothing on its way frees a half added widget and a stray id`() = runTest(dispatcher) {
        leftWhileConfiguring()
        host.hold(99)

        viewModel()
        advanceUntilIdle()

        assertTrue(store.list().isEmpty())
        assertTrue(host.getAppWidgetIds().isEmpty())
    }

    @Test
    fun `after process death the configure result finishes the add`() = runTest(dispatcher) {
        val step = leftWhileConfiguring()
        val saved = SavedStateHandle(mapOf(WidgetsViewModel.KEY_PENDING to step.uuid))
        results.dispatch(WidgetHostIds.REQUEST_CONFIGURE, Activity.RESULT_OK)

        val viewModel = viewModel(saved)
        advanceUntilIdle()

        assertEquals(step.appWidgetId, viewModel.uiState.value.homeInline?.appWidgetId)
        assertEquals(setOf(step.appWidgetId), host.getAppWidgetIds())
        assertNull(saved.get<String>(WidgetsViewModel.KEY_PENDING))
    }

    @Test
    fun `after process death a cancelled configure result frees the id and says so`() = runTest(dispatcher) {
        val step = leftWhileConfiguring()
        val saved = SavedStateHandle(mapOf(WidgetsViewModel.KEY_PENDING to step.uuid))
        results.dispatch(WidgetHostIds.REQUEST_CONFIGURE, Activity.RESULT_CANCELED)

        val viewModel = viewModel(saved)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.homeInline)
        assertEquals(WidgetsMessage.NotAdded, viewModel.uiState.value.message)
        assertTrue(host.getAppWidgetIds().isEmpty())
        assertTrue(store.list().isEmpty())
    }

    @Test
    fun `a result that arrives before anything listens is still delivered`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(needsSetup)))
        advanceUntilIdle()

        results.dispatch(WidgetHostIds.REQUEST_CONFIGURE, Activity.RESULT_OK)
        advanceUntilIdle()

        assertEquals(host.getAppWidgetIds().single(), viewModel.uiState.value.homeInline?.appWidgetId)
    }

    @Test
    fun `a result with no add in progress is ignored`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        results.dispatch(WidgetHostIds.REQUEST_CONFIGURE, Activity.RESULT_CANCELED)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.message)
        assertNull(results.pending.value)
    }

    @Test
    fun `picking a widget that needs setup asks the activity to open the configure screen`() =
        runTest(dispatcher) {
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(needsSetup)))
            advanceUntilIdle()

            val effect = viewModel.effects.first() as WidgetsEffect.OpenConfigure
            assertEquals(host.getAppWidgetIds().single(), effect.appWidgetId)
        }

    @Test
    fun `picking a widget that needs consent asks the activity to open the bind screen`() = runTest(dispatcher) {
        manager.bindAllowed = false
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(needsSetup)))
        advanceUntilIdle()

        assertTrue(viewModel.effects.first() is WidgetsEffect.OpenBindConsent)
    }

    @Test
    fun `the picker opens, searches and closes`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onEvent(WidgetsEvent.PickerOpened)
        viewModel.onEvent(WidgetsEvent.QueryChanged("clock"))
        advanceUntilIdle()
        assertEquals("clock", viewModel.uiState.value.picker?.query)

        viewModel.onEvent(WidgetsEvent.PickerGroupToggled("com.clock:Personal:0"))
        assertEquals("com.clock:Personal:0", viewModel.uiState.value.picker?.expandedGroupKey)
        viewModel.onEvent(WidgetsEvent.PickerGroupToggled("com.clock:Personal:0"))
        assertNull(viewModel.uiState.value.picker?.expandedGroupKey)

        viewModel.onEvent(WidgetsEvent.PickerClosed)
        assertNull(viewModel.uiState.value.picker)
    }

    @Test
    fun `options open only when there is a widget`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onEvent(WidgetsEvent.OptionsOpened)

        assertEquals(false, viewModel.uiState.value.optionsOpen)
    }

    @Test
    fun `options advertise resize and reconfigure only when the provider supports them`() = runTest(dispatcher) {
        val info = providerInfo(
            configure = configure,
            features = android.appwidget.AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL,
            resizeMode = android.appwidget.AppWidgetProviderInfo.RESIZE_BOTH,
            minResizeHeight = 96,
            maxResizeHeight = 200,
        )
        val viewModel = viewModel()
        advanceUntilIdle()
        manager.offer(info)
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(info)))
        advanceUntilIdle()

        viewModel.onEvent(WidgetsEvent.OptionsOpened)

        assertTrue(viewModel.uiState.value.canResize)
        assertTrue(viewModel.uiState.value.canReconfigure)
        assertEquals(96, viewModel.uiState.value.resizeBounds?.minDp)
    }

    @Test
    fun `a fixed height provider without a configure screen advertises neither`() = runTest(dispatcher) {
        val info = providerInfo(resizeMode = android.appwidget.AppWidgetProviderInfo.RESIZE_NONE)
        val viewModel = viewModel()
        advanceUntilIdle()
        manager.offer(info)
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(info)))
        advanceUntilIdle()

        viewModel.onEvent(WidgetsEvent.OptionsOpened)
        viewModel.onEvent(WidgetsEvent.ResizeRequested)

        assertEquals(false, viewModel.uiState.value.canResize)
        assertEquals(false, viewModel.uiState.value.canReconfigure)
        assertEquals(false, viewModel.uiState.value.resizing)
    }

    @Test
    fun `resize mode persists the height clamped to the provider bounds`() = runTest(dispatcher) {
        val info = providerInfo(
            resizeMode = android.appwidget.AppWidgetProviderInfo.RESIZE_BOTH,
            minResizeHeight = 96,
            maxResizeHeight = 200,
        )
        val viewModel = viewModel()
        advanceUntilIdle()
        viewModel.onEvent(WidgetsEvent.WindowSized(360, 800, 1f))
        manager.offer(info)
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(info)))
        advanceUntilIdle()

        viewModel.onEvent(WidgetsEvent.OptionsOpened)
        viewModel.onEvent(WidgetsEvent.ResizeRequested)
        assertTrue(viewModel.uiState.value.resizing)

        viewModel.onEvent(WidgetsEvent.HeightChanged(999))
        advanceUntilIdle()

        assertEquals(200, viewModel.uiState.value.homeInline?.heightDp)
        assertEquals(200, store.get(requireNotNull(viewModel.uiState.value.homeInline?.uuid))?.heightDp)

        viewModel.onEvent(WidgetsEvent.ResizeFinished)
        assertEquals(false, viewModel.uiState.value.resizing)
    }

    @Test
    fun `reconfigure asks to open the configure screen and backing out keeps the widget`() = runTest(dispatcher) {
        val info = providerInfo(
            configure = configure,
            features = android.appwidget.AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL,
            resizeMode = android.appwidget.AppWidgetProviderInfo.RESIZE_BOTH,
        )
        val saved = SavedStateHandle()
        val viewModel = viewModel(saved)
        advanceUntilIdle()
        manager.offer(info)
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(info)))
        advanceUntilIdle()
        val placedId = viewModel.uiState.value.homeInline?.appWidgetId

        viewModel.onEvent(WidgetsEvent.OptionsOpened)
        viewModel.onEvent(WidgetsEvent.ReconfigureRequested)
        advanceUntilIdle()

        val effect = viewModel.effects.first() as WidgetsEffect.OpenConfigure
        assertEquals(placedId, effect.appWidgetId)

        results.dispatch(WidgetHostIds.REQUEST_CONFIGURE, Activity.RESULT_CANCELED)
        advanceUntilIdle()

        assertEquals(placedId, viewModel.uiState.value.homeInline?.appWidgetId)
        assertNull(viewModel.uiState.value.message)
        assertNull(saved.get<String>(WidgetsViewModel.KEY_RECONFIGURE))
        assertEquals(setOf(placedId), host.getAppWidgetIds())
    }

    @Test
    fun `starting and stopping home starts and stops listening`() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.onEvent(WidgetsEvent.Started)
        assertTrue(host.listening)
        viewModel.onEvent(WidgetsEvent.Stopped)
        assertEquals(false, host.listening)
    }

    @Test
    fun `widget settings opens the configure screen and backing out keeps the widget`() = runTest(dispatcher) {
        val info = providerInfo(
            configure = configure,
            features = android.appwidget.AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL,
        )
        val viewModel = viewModel()
        advanceUntilIdle()
        manager.offer(info)
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(info)))
        advanceUntilIdle()
        val placedId = viewModel.uiState.value.homeInline?.appWidgetId

        viewModel.onEvent(WidgetsEvent.OptionsOpened)
        assertEquals(true, viewModel.uiState.value.options?.canOpenSettings)
        viewModel.onEvent(WidgetsEvent.SettingsRequested)
        advanceUntilIdle()

        val effect = viewModel.effects.first() as WidgetsEffect.OpenConfigure
        assertEquals(placedId, effect.appWidgetId)

        results.dispatch(WidgetHostIds.REQUEST_CONFIGURE, Activity.RESULT_CANCELED)
        advanceUntilIdle()
        assertEquals(placedId, viewModel.uiState.value.homeInline?.appWidgetId)
    }

    @Test
    fun `full width toggle persists per widget and updates open options state`() = runTest(dispatcher) {
        val info = providerInfo()
        val viewModel = viewModel()
        advanceUntilIdle()
        manager.offer(info)
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(info)))
        advanceUntilIdle()

        viewModel.onEvent(WidgetsEvent.OptionsOpened)
        assertEquals(false, viewModel.uiState.value.options?.fullWidth)

        viewModel.onEvent(WidgetsEvent.FullWidthChanged(true))
        advanceUntilIdle()

        assertEquals(true, viewModel.uiState.value.homeInline?.fullWidth)
        assertEquals(true, viewModel.uiState.value.options?.fullWidth)
        assertEquals(true, store.get(requireNotNull(viewModel.uiState.value.homeInline?.uuid))?.fullWidth)
    }

    @Test
    fun `add another appends a second widget and move up down reorders them`() = runTest(dispatcher) {
        val firstInfo = providerInfo(ComponentName("dev.example", "dev.example.First"))
        val secondInfo = providerInfo(ComponentName("dev.example", "dev.example.Second"))
        val viewModel = viewModel()
        advanceUntilIdle()
        manager.offer(firstInfo)
        manager.offer(secondInfo)

        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(firstInfo).copy(label = "First")))
        advanceUntilIdle()
        val firstUuid = requireNotNull(viewModel.uiState.value.homeInline?.uuid)

        viewModel.onEvent(WidgetsEvent.WidgetOptionsOpened(firstUuid))
        assertEquals(false, viewModel.uiState.value.options?.canMove)

        viewModel.onEvent(WidgetsEvent.AddAnotherRequested)
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(secondInfo).copy(label = "Second")))
        advanceUntilIdle()

        assertEquals(listOf("First", "Second"), viewModel.uiState.value.homeWidgets.map { it.savedLabel })

        val secondUuid = viewModel.uiState.value.homeWidgets[1].uuid
        viewModel.onEvent(WidgetsEvent.WidgetOptionsOpened(secondUuid))
        assertEquals(true, viewModel.uiState.value.options?.canMoveUp)
        assertEquals(false, viewModel.uiState.value.options?.canMoveDown)

        viewModel.onEvent(WidgetsEvent.MoveUpRequested)
        advanceUntilIdle()

        assertEquals(listOf("Second", "First"), viewModel.uiState.value.homeWidgets.map { it.savedLabel })
        assertEquals(false, viewModel.uiState.value.options?.canMoveUp)
        assertEquals(true, viewModel.uiState.value.options?.canMoveDown)

        viewModel.onEvent(WidgetsEvent.MoveDownRequested)
        advanceUntilIdle()

        assertEquals(listOf("First", "Second"), viewModel.uiState.value.homeWidgets.map { it.savedLabel })
    }

    @Test
    fun `replace swaps only the selected widget`() = runTest(dispatcher) {
        val firstInfo = providerInfo(ComponentName("dev.example", "dev.example.First"))
        val secondInfo = providerInfo(ComponentName("dev.example", "dev.example.Second"))
        val thirdInfo = providerInfo(ComponentName("dev.example", "dev.example.Third"))
        val viewModel = viewModel()
        advanceUntilIdle()
        manager.offer(firstInfo)
        manager.offer(secondInfo)
        manager.offer(thirdInfo)

        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(firstInfo).copy(label = "First")))
        advanceUntilIdle()
        viewModel.onEvent(WidgetsEvent.AddAnotherRequested)
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(secondInfo).copy(label = "Second")))
        advanceUntilIdle()

        val firstUuid = viewModel.uiState.value.homeWidgets[0].uuid
        viewModel.onEvent(WidgetsEvent.WidgetOptionsOpened(firstUuid))
        viewModel.onEvent(WidgetsEvent.ReplaceRequested)
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(thirdInfo).copy(label = "Third")))
        advanceUntilIdle()

        assertEquals(listOf("Third", "Second"), viewModel.uiState.value.homeWidgets.map { it.savedLabel })
    }

    @Test
    fun `the stack editor takes a widget picked for it, moves pages and outlives its first page`() =
        runTest(dispatcher) {
            val firstInfo = providerInfo(ComponentName("dev.example", "dev.example.First"))
            val secondInfo = providerInfo(ComponentName("dev.example", "dev.example.Second"))
            val thirdInfo = providerInfo(ComponentName("dev.example", "dev.example.Third"))
            val viewModel = viewModel()
            advanceUntilIdle()
            listOf(firstInfo, secondInfo, thirdInfo).forEach(manager::offer)
            fun pages() = viewModel.uiState.value.stackEditor?.pages?.map { it.savedLabel }

            viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(firstInfo).copy(label = "First")))
            advanceUntilIdle()
            val first = viewModel.uiState.value.homeWidgets.single().uuid
            viewModel.onEvent(WidgetsEvent.WidgetOptionsOpened(first))
            viewModel.onEvent(WidgetsEvent.StackEditorRequested)
            assertNull(viewModel.uiState.value.options)
            assertEquals(listOf("First"), pages())

            listOf(secondInfo to "Second", thirdInfo to "Third").forEach { (info, label) ->
                viewModel.onEvent(WidgetsEvent.StackWidgetPickerOpened)
                viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(info).copy(label = label)))
                advanceUntilIdle()
            }
            assertEquals(listOf("First", "Second", "Third"), pages())

            viewModel.onEvent(WidgetsEvent.StackPageMoved(first, 1))
            advanceUntilIdle()
            assertEquals(listOf("Second", "First", "Third"), pages())

            viewModel.onEvent(WidgetsEvent.WidgetRemoveFromStackRequested(first))
            advanceUntilIdle()
            assertEquals(listOf("Second", "Third"), pages())
            assertEquals(listOf(first), viewModel.uiState.value.stackEditor?.others?.map { it.uuid })

            viewModel.onEvent(WidgetsEvent.StackPageAdded(first))
            advanceUntilIdle()
            assertEquals(listOf("Second", "Third", "First"), pages())
        }

    @Test
    fun `fill screen is exclusive and replace clock add and remove notify the host`() = runTest(dispatcher) {
        val firstInfo = providerInfo(ComponentName("dev.example", "dev.example.First"))
        val secondInfo = providerInfo(ComponentName("dev.example", "dev.example.Second"))
        val viewModel = viewModel()
        val signals = mutableListOf<WidgetHostSignal>()
        backgroundScope.launch { viewModel.hostSignals.collect { signals += it } }
        advanceUntilIdle()
        manager.offer(firstInfo)
        manager.offer(secondInfo)

        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(firstInfo).copy(label = "First")))
        advanceUntilIdle()
        viewModel.onEvent(WidgetsEvent.AddAnotherRequested)
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(secondInfo).copy(label = "Second")))
        advanceUntilIdle()

        val firstUuid = viewModel.uiState.value.homeWidgets[0].uuid
        val secondUuid = viewModel.uiState.value.homeWidgets[1].uuid
        viewModel.onEvent(WidgetsEvent.WidgetOptionsOpened(firstUuid))
        viewModel.onEvent(WidgetsEvent.FillsScreenChanged(true))
        advanceUntilIdle()

        assertEquals(true, store.get(firstUuid)?.fillsScreen)
        assertEquals(false, store.get(secondUuid)?.fillsScreen)
        assertNull(viewModel.uiState.value.options)

        viewModel.onEvent(WidgetsEvent.WidgetFillsScreenRequested(secondUuid, true))
        advanceUntilIdle()
        assertEquals(false, store.get(firstUuid)?.fillsScreen)
        assertEquals(true, store.get(secondUuid)?.fillsScreen)

        viewModel.onEvent(WidgetsEvent.WidgetOptionsOpened(secondUuid))
        viewModel.onEvent(WidgetsEvent.ReplacesClockChanged(true))
        advanceUntilIdle()

        assertEquals(true, store.get(secondUuid)?.replacesClock)
        assertEquals(false, store.get(firstUuid)?.replacesClock)
        assertNull(viewModel.uiState.value.options)

        viewModel.onEvent(WidgetsEvent.WidgetReplacesClockRequested(firstUuid, true))
        advanceUntilIdle()
        assertEquals(false, store.get(secondUuid)?.replacesClock)
        assertEquals(true, store.get(firstUuid)?.replacesClock)

        viewModel.onEvent(WidgetsEvent.WidgetReplacesClockRequested(firstUuid, false))
        advanceUntilIdle()
        assertEquals(false, store.get(firstUuid)?.replacesClock)

        viewModel.onEvent(WidgetsEvent.RemoveWidgetRequested(secondUuid))
        advanceUntilIdle()

        assertTrue(signals.any { it is WidgetHostSignal.AddAnother })
        assertTrue(signals.any { it is WidgetHostSignal.FillScreen && it.fillsScreen && it.uuid == secondUuid })
        assertTrue(
            signals.any {
                it is WidgetHostSignal.ReplaceClock && it.uuid == secondUuid && it.replacesClock
            },
        )
        assertTrue(
            signals.any {
                it is WidgetHostSignal.ReplaceClock && it.uuid == firstUuid && !it.replacesClock
            },
        )
        assertTrue(signals.any { it is WidgetHostSignal.Remove && it.uuid == secondUuid })
    }

    @Test
    fun `the popup picker asks the catalog for the owner's providers and the widget lands under it`() =
        runTest(dispatcher) {
            val asked = mutableListOf<PopupWidgetOwner?>()
            val catalog = object : WidgetCatalog {
                override fun groups(safeWindowHeightDp: Int, query: String) = emptyList<WidgetProviderGroup>()

                override fun popupGroups(
                    owner: PopupWidgetOwner,
                    safeWindowHeightDp: Int,
                    query: String,
                ): List<WidgetProviderGroup> {
                    asked += owner
                    return emptyList()
                }

                override fun publishingOwnerKeys() = emptySet<String>()
                override fun preview(selection: ProviderSelection) = WidgetPreview.None
            }
            val owner = PopupWidgetOwner.App("dev.example", 0L)
            val viewModel = viewModel(catalog = catalog)
            advanceUntilIdle()
            manager.offer(providerInfo())

            viewModel.onEvent(WidgetsEvent.PopupWidgetPickerOpened(owner))
            advanceUntilIdle()
            assertTrue(viewModel.uiState.value.picker != null)
            assertEquals(listOf(owner), asked)

            viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(providerInfo())))
            advanceUntilIdle()

            val popup = viewModel.uiState.value.popupWidgets.single()
            assertEquals(owner.key, popup.hostAppKey)
            assertTrue(viewModel.uiState.value.homeWidgets.isEmpty())
            assertEquals(owner.key, store.get(popup.uuid)?.hostAppKey)
        }

    @Test
    fun `replacing a popup widget keeps the picker scoped to its owner`() = runTest(dispatcher) {
        val asked = mutableListOf<PopupWidgetOwner?>()
        val catalog = object : WidgetCatalog {
            override fun groups(safeWindowHeightDp: Int, query: String) = emptyList<WidgetProviderGroup>()

            override fun popupGroups(
                owner: PopupWidgetOwner,
                safeWindowHeightDp: Int,
                query: String,
            ): List<WidgetProviderGroup> {
                asked += owner
                return emptyList()
            }

            override fun publishingOwnerKeys() = emptySet<String>()
            override fun preview(selection: ProviderSelection) = WidgetPreview.None
        }
        val owner = PopupWidgetOwner.Folder(3L)
        val viewModel = viewModel(catalog = catalog)
        advanceUntilIdle()
        manager.offer(providerInfo())
        viewModel.onEvent(WidgetsEvent.PopupWidgetPickerOpened(owner))
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(providerInfo())))
        advanceUntilIdle()
        val uuid = viewModel.uiState.value.popupWidgets.single().uuid

        viewModel.onEvent(WidgetsEvent.WidgetOptionsOpened(uuid))
        viewModel.onEvent(WidgetsEvent.ReplaceRequested)
        advanceUntilIdle()

        assertEquals(owner, asked.last())
        assertTrue(viewModel.uiState.value.picker != null)
    }

    @Test
    fun `a popup widget is resized within the popup and home changes do not stop it`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        val info = providerInfo().apply { resizeMode = AppWidgetProviderInfo.RESIZE_VERTICAL }
        manager.offer(info)
        viewModel.onEvent(WidgetsEvent.PopupWidgetPickerOpened(PopupWidgetOwner.App("dev.example", 0L)))
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(info)))
        advanceUntilIdle()
        val uuid = viewModel.uiState.value.popupWidgets.single().uuid

        viewModel.onEvent(WidgetsEvent.WindowSized(400, 800, 1f))
        viewModel.onEvent(WidgetsEvent.WidgetOptionsOpened(uuid))
        viewModel.onEvent(WidgetsEvent.ResizeRequested)
        assertEquals(uuid, viewModel.uiState.value.resizingUuid)
        assertEquals(320, viewModel.uiState.value.resizeBounds?.maxDp)

        viewModel.onEvent(WidgetsEvent.HeightChanged(208))
        advanceUntilIdle()
        assertEquals(208, store.get(uuid)?.heightDp)
        assertEquals(uuid, viewModel.uiState.value.resizingUuid)

        viewModel.onEvent(WidgetsEvent.PickerOpened)
        viewModel.onEvent(WidgetsEvent.ProviderSelected(selection(info)))
        advanceUntilIdle()
        viewModel.onEvent(WidgetsEvent.WidgetOptionsOpened(uuid))
        store.resize(viewModel.uiState.value.homeWidgets.single().uuid, 96)
        advanceUntilIdle()
        assertEquals(uuid, viewModel.uiState.value.options?.uuid)
    }

    @Test
    fun `starting home refreshes the owners that publish widgets`() = runTest(dispatcher) {
        val owners = setOf("app:dev.example:0")
        val catalog = object : WidgetCatalog {
            override fun groups(safeWindowHeightDp: Int, query: String) = emptyList<WidgetProviderGroup>()

            override fun popupGroups(
                owner: PopupWidgetOwner,
                safeWindowHeightDp: Int,
                query: String,
            ) = emptyList<WidgetProviderGroup>()

            override fun publishingOwnerKeys() = owners
            override fun preview(selection: ProviderSelection) = WidgetPreview.None
        }
        val viewModel = viewModel(catalog = catalog)
        advanceUntilIdle()

        viewModel.onEvent(WidgetsEvent.Started)
        advanceUntilIdle()

        assertEquals(owners, viewModel.uiState.value.providerOwners)
    }
}
