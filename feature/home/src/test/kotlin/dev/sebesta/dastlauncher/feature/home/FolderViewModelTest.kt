package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.usage.ResumedApps
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.home.data.FakeAppShortcuts
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.FakeLaunchHistory
import dev.sebesta.dastlauncher.feature.home.data.FakeSuggestionDismissalSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.popup.FakeShortcutRepository
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupData
import dev.sebesta.dastlauncher.feature.home.returning.ClosingApp
import dev.sebesta.dastlauncher.feature.home.returning.LaunchReturnPolicy
import dev.sebesta.dastlauncher.feature.home.returning.ReturnLayer
import dev.sebesta.dastlauncher.feature.home.suggestions.SuggestedAppsHolder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfile
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource as PopupNotificationsSource

@OptIn(ExperimentalCoroutinesApi::class)
class FolderViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val index = FakeAppIndexRepository()
    private val library = FakeHomeLibrarySource()
    private val folderSource = FakeHomeFolderSource(library)
    private val launcher = RecordingAppLauncher()
    private val homeRole = MutableStateFlow(true)
    private var elapsed = 0L
    private val shortcuts = FakeShortcutRepository()

    private val phone = app("Phone")
    private val maps = app("Maps")
    private val music = app("Music")
    private val notes = app("Notes")
    private val goneApp = FolderMember.App(AppKey("com.example.gone", "Main", LibraryProfile.Personal))
    private val vault = PreviewData.entry("Vault", "V", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)

    private fun app(label: String) = PreviewData.apps.first { it.label == label }

    private fun viewModel() = HomeViewModel(
        appIndex = index,
        library = library,
        homeFolders = folderSource,
        preferencesSource = object : HomePreferencesSource {
            override val preferences: Flow<HomePreferences> = flowOf(HomePreferences())
        },
        homeRoleRepository = object : HomeRoleRepository {
            override val isHomeApp: StateFlow<Boolean> = homeRole

            override fun refresh() = Unit
        },
        appLauncher = launcher,
        rowNotifications = object : RowNotificationsSource {
            override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = flowOf(emptyMap())

            override val sheets: Flow<Map<NotificationAppKey, AppSheet>> = flowOf(emptyMap())
        },
        notificationAccess = object : NotificationAccess {
            override val granted: Flow<Boolean> = flowOf(true)

            override fun refresh() = Unit

            override fun rebind() = Unit
        },
        usageBreakerRepository = FakeUsageBreakerRepository(),
        appShortcuts = FakeAppShortcuts(),
        rowPopupData = RowPopupData(shortcuts, PopupNotificationsSource.None),
        mediaPlayback = FakeMediaPlaybackRepository(),
        suggestedAppsHolder = SuggestedAppsHolder(FakeLaunchHistory(), FakeSuggestionDismissalSource()),
        settings = FakeSettingsRepository(),
        derivationDispatcher = mainDispatcherRule.testDispatcher,
        returnPolicy = LaunchReturnPolicy(ResumedApps.None, elapsedClock = { elapsed }, wallClock = { elapsed }),
    )

    private fun TestScope.started(): HomeViewModel = viewModel().also { viewModel ->
        backgroundScope.launch { viewModel.uiState.collect {} }
        runCurrent()
    }

    private fun HomeViewModel.ready(): HomeUiState.Ready = uiState.value as HomeUiState.Ready

    private fun HomeViewModel.sheetEvent(event: AppPopupEvent) = onEvent(HomeFolderEvent.Sheet(event))

    private fun HomeViewModel.folderNames(): List<String> =
        ready().favouriteItems.filterIsInstance<HomeFavourite.Folder>().map { it.name }

    private fun HomeViewModel.memberLabels(): List<String> =
        ready().folderSheet!!.members.map { it.name }

    private suspend fun TestScope.withFolder(vararg members: AppEntry): Pair<HomeViewModel, Long> {
        val viewModel = started()
        folderSource.createFolder("Travel", members.first())
        members.drop(1).forEach { member -> folderSource.addMember(1L, member) }
        runCurrent()
        return viewModel to 1L
    }

    @Test
    fun aFolderIsARowAmongTheFavouritesInTheUsersOrder() = runTest {
        val (viewModel, _) = withFolder(maps, music)
        library.addFavourite(phone)
        runCurrent()

        val items = viewModel.ready().favouriteItems
        assertEquals(
            listOf(
                HomeFavourite.Folder(1L, "Travel", listOf(HomeFolderMember.App(maps), HomeFolderMember.App(music))),
                HomeFavourite.App(phone),
            ),
            items,
        )
        assertEquals(listOf(phone), viewModel.ready().favourites)
    }

    @Test
    fun aFolderWithNoAppToShowIsNotARowButStaysStored() = runTest {
        val (viewModel, _) = withFolder(maps)
        index.current.value = PreviewData.index.copy(
            sections = PreviewData.sections.map { it.copy(entries = it.entries - maps) },
        )
        runCurrent()

        assertTrue(viewModel.folderNames().isEmpty())
        assertEquals(1, folderSource.stored.value.size)
    }

    @Test
    fun openingAFolderShowsItsSheetWithItsAppsInOrder() = runTest {
        val (viewModel, id) = withFolder(maps, music)

        viewModel.onEvent(HomeFolderEvent.Opened(id))

        val sheet = viewModel.ready().folderSheet!!
        assertEquals("Travel", sheet.name)
        assertEquals(listOf("Maps", "Music"), viewModel.memberLabels())
        assertTrue(viewModel.ready().folderApps.any { section -> notes in section.entries })
    }

    @Test
    fun closingTheSheetOrPressingHomeClosesIt() = runTest {
        val (viewModel, id) = withFolder(maps)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.sheetEvent(AppPopupEvent.Close)
        assertNull(viewModel.ready().folderSheet)

        viewModel.onEvent(HomeFolderEvent.Opened(id))
        viewModel.onEvent(HomeEvent.HomePressed)
        assertNull(viewModel.ready().folderSheet)
    }

    @Test
    fun anAppOpenedFromAFolderLeavesItOpenForTheWayBack() = runTest {
        val (viewModel, id) = withFolder(maps)
        viewModel.onEvent(HomeEvent.Started)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.sheetEvent(AppPopupEvent.LaunchMember("${maps.id.packageName}/Main/0"))
        assertEquals("Travel", viewModel.ready().folderSheet?.name)
        viewModel.onEvent(HomeEvent.Stopped)
        elapsed += 30_000
        viewModel.onEvent(HomeEvent.Started)
        viewModel.onEvent(HomeEvent.Resumed)
        runCurrent()

        assertEquals("Travel", viewModel.ready().folderSheet?.name)
    }

    @Test
    fun aCoverThatNeverStopsHomeLeavesTheFolderOpen() = runTest {
        val (viewModel, id) = withFolder(maps)
        viewModel.onEvent(HomeEvent.Started)
        viewModel.onEvent(HomeEvent.Resumed)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.onEvent(HomeEvent.Resumed)
        runCurrent()

        assertEquals("Travel", viewModel.ready().folderSheet?.name)
    }

    @Test
    fun anAppOpenedAfterTheFolderWasClosedReturnsToItsOwnLayer() = runTest {
        val (viewModel, id) = withFolder(maps)
        viewModel.onEvent(HomeEvent.Started)
        viewModel.onEvent(HomeFolderEvent.Opened(id))
        viewModel.sheetEvent(AppPopupEvent.LaunchMember("${maps.id.packageName}/Main/0"))
        viewModel.onEvent(HomeEvent.Stopped)
        viewModel.onEvent(HomeEvent.Started)
        viewModel.onEvent(HomeEvent.Resumed)
        assertEquals(ReturnLayer.Folder, viewModel.returnLayer())

        viewModel.sheetEvent(AppPopupEvent.Close)
        viewModel.onEvent(HomeEvent.AppListOpenChanged(open = true))
        viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))
        viewModel.onEvent(HomeEvent.Stopped)
        viewModel.onEvent(HomeEvent.Resumed)

        assertEquals(ReturnLayer.AppList, viewModel.returnLayer())
    }

    @Test
    fun aFolderClosesOnTheWayBackFromAnotherApp() = runTest {
        val (viewModel, id) = withFolder(maps)
        viewModel.onEvent(HomeEvent.Started)
        viewModel.onEvent(HomeFolderEvent.Opened(id))
        viewModel.sheetEvent(AppPopupEvent.LaunchMember("${maps.id.packageName}/Main/0"))
        viewModel.onEvent(HomeEvent.Stopped)

        viewModel.onEvent(HomeEvent.Started)
        viewModel.onHomePressed(ClosingApp("com.example.chat", "com.example.chat.Main", 0L))
        viewModel.onEvent(HomeEvent.Resumed)
        runCurrent()

        assertNull(viewModel.ready().folderSheet)
    }

    @Test
    fun renamingTrimsAndRefusesABlankName() = runTest {
        val (viewModel, id) = withFolder(maps)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.sheetEvent(AppPopupEvent.Rename("  Trips  "))
        runCurrent()
        assertEquals("Trips", viewModel.ready().folderSheet!!.name)

        viewModel.sheetEvent(AppPopupEvent.Rename("   "))
        runCurrent()
        assertEquals("Trips", viewModel.ready().folderSheet!!.name)
    }

    private fun sheetId(app: AppEntry) = "${app.id.packageName}/Main/0"

    @Test
    fun aMemberTakesThePlaceOfAnother() = runTest {
        val (viewModel, id) = withFolder(maps, music, notes)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.sheetEvent(AppPopupEvent.MoveMember(sheetId(notes), ontoId = sheetId(music)))
        runCurrent()
        assertEquals(listOf("Maps", "Notes", "Music"), viewModel.memberLabels())

        viewModel.sheetEvent(AppPopupEvent.MoveMember(sheetId(maps), ontoId = sheetId(music)))
        runCurrent()
        assertEquals(listOf("Notes", "Music", "Maps"), viewModel.memberLabels())
    }

    @Test
    fun aMemberMovesPastOneThatIsNotShown() = runTest {
        val (viewModel, id) = withFolder(maps, music)
        folderSource.stored.update { folders ->
            folders.map { folder -> folder.copy(members = folder.members.toMutableList().apply { add(1, goneApp) }) }
        }
        viewModel.onEvent(HomeFolderEvent.Opened(id))
        runCurrent()

        viewModel.sheetEvent(AppPopupEvent.MoveMember(sheetId(maps), ontoId = sheetId(music)))
        runCurrent()

        assertEquals(listOf("Music", "Maps"), viewModel.memberLabels())
        assertTrue(goneApp in folderSource.stored.value.single().members)
    }

    @Test
    fun addingAndRemovingAppsApplyAtOnceAndTheLastRemovalDeletesTheFolder() = runTest {
        val (viewModel, id) = withFolder(maps)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.sheetEvent(AppPopupEvent.CandidateMembership("${music.id.packageName}/Main/0", member = true))
        runCurrent()
        assertEquals(listOf("Maps", "Music"), viewModel.memberLabels())

        viewModel.sheetEvent(AppPopupEvent.RemoveMember("${maps.id.packageName}/Main/0"))
        runCurrent()
        assertEquals(listOf("Music"), viewModel.memberLabels())

        viewModel.sheetEvent(AppPopupEvent.RemoveMember("${music.id.packageName}/Main/0"))
        runCurrent()
        assertNull(viewModel.ready().folderSheet)
        assertTrue(folderSource.stored.value.isEmpty())
        assertTrue(viewModel.folderNames().isEmpty())
    }

    @Test
    fun deletingAFolderKeepsItsAppsInTheListAndClosesTheSheet() = runTest {
        val (viewModel, id) = withFolder(maps, music)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.sheetEvent(AppPopupEvent.ConfirmDeleteFolder)
        runCurrent()

        assertNull(viewModel.ready().folderSheet)
        assertTrue(viewModel.folderNames().isEmpty())
        assertTrue(viewModel.ready().sections.flatMap { it.entries }.containsAll(listOf(maps, music)))
    }

    @Test
    fun tappingAMemberLaunchesItAndLeavesTheSheetUntilTheAppCoversHome() = runTest {
        val (viewModel, id) = withFolder(maps, music)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.sheetEvent(AppPopupEvent.LaunchMember("${music.id.packageName}/Main/0"))
        runCurrent()

        assertEquals("Travel", viewModel.ready().folderSheet?.name)
        assertEquals(listOf(music.id), launcher.launched.map { it.first })
    }

    @Test
    fun longPressingAMemberOpensItsAppSheetOverTheFolderSheet() = runTest {
        val (viewModel, id) = withFolder(maps, music)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.sheetEvent(AppPopupEvent.OpenMember("${music.id.packageName}/Main/0"))
        runCurrent()
        assertEquals(music, viewModel.ready().optionsFor!!.app)
        assertEquals("Travel", viewModel.ready().folderSheet!!.name)

        viewModel.onEvent(HomeEvent.AppOptionsDismissed)
        assertNull(viewModel.ready().optionsFor)
        assertEquals("Travel", viewModel.ready().folderSheet!!.name)
    }

    @Test
    fun theAppSheetListsFoldersAndChecksTheOnesTheAppIsIn() = runTest {
        val (viewModel, _) = withFolder(maps)

        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
        val inFolder = viewModel.ready().optionsFor!!.content.folders.single()
        assertEquals("Travel", inFolder.name)
        assertTrue(inFolder.containsTarget)

        viewModel.onEvent(HomeEvent.AppOptionsRequested(music))
        assertFalse(viewModel.ready().optionsFor!!.content.folders.single().containsTarget)
    }

    @Test
    fun theAppSheetsPickerAddsAndRemovesMembershipAtOnce() = runTest {
        val (viewModel, id) = withFolder(maps)
        viewModel.onEvent(HomeEvent.AppOptionsRequested(music))

        viewModel.onEvent(HomeFolderEvent.MembershipChanged(music, id, member = true))
        runCurrent()
        assertTrue(viewModel.ready().optionsFor!!.content.folders.single().containsTarget)

        viewModel.onEvent(HomeFolderEvent.MembershipChanged(music, id, member = false))
        runCurrent()
        assertFalse(viewModel.ready().optionsFor!!.content.folders.single().containsTarget)
    }

    @Test
    fun aNewFolderFromTheAppSheetHoldsTheAppAndIsAppendedToTheFavourites() = runTest {
        val viewModel = started()
        library.addFavourite(phone)
        runCurrent()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(music))

        viewModel.onEvent(HomeFolderEvent.Created(music, "  Sounds "))
        runCurrent()

        assertEquals(
            listOf(HomeFavourite.App(phone), HomeFavourite.Folder(1L, "Sounds", listOf(HomeFolderMember.App(music)))),
            viewModel.ready().favouriteItems,
        )
        assertTrue(viewModel.ready().optionsFor!!.content.folders.single().containsTarget)
    }

    @Test
    fun aBlankFolderNameCreatesNothing() = runTest {
        val viewModel = started()

        viewModel.onEvent(HomeFolderEvent.Created(music, "   "))
        runCurrent()

        assertTrue(folderSource.stored.value.isEmpty())
    }

    @Test
    fun aPrivateSpaceAppNeverGetsTheFolderPickerNorBecomesAMember() = runTest {
        index.current.value = PreviewData.index.copy(
            privateSpace = PrivateSpace(
                serial = PreviewData.PRIVATE_SERIAL,
                isLocked = false,
                isHiddenWhenLocked = null,
                entries = listOf(vault),
            ),
        )
        val (viewModel, id) = withFolder(maps)

        viewModel.onEvent(HomeEvent.AppOptionsRequested(vault))
        assertFalse(viewModel.ready().optionsFor!!.content.capabilities.folders)

        viewModel.onEvent(HomeFolderEvent.Created(vault, "Secret"))
        viewModel.onEvent(HomeFolderEvent.MembershipChanged(vault, id, member = true))
        runCurrent()
        assertEquals(1, folderSource.stored.value.size)
        assertEquals(1, folderSource.stored.value.single().members.size)
    }

    @Test
    fun launchingFromTheAppListClosesAnOpenFolderSheet() = runTest {
        val (viewModel, id) = withFolder(maps)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.onEvent(HomeEvent.AppLaunchRequested(phone, bounds = null))
        runCurrent()

        assertNull(viewModel.ready().folderSheet)
    }

    @Test
    fun aMembersSwipeOpensItsRowPopupFromItsRowOverTheOpenFolder() = runTest {
        shortcuts.host = false
        val (viewModel, id) = withFolder(maps, music)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.sheetEvent(AppPopupEvent.OpenMemberPopup(sheetId(music), MemberRow, held = true))
        runCurrent()
        viewModel.sheetEvent(AppPopupEvent.ReleaseMemberPopup)
        runCurrent()

        assertEquals(music, viewModel.ready().rowPopup?.app)
        assertEquals(SourceBounds(0, 400, 1080, 560), viewModel.ready().rowPopup?.bounds)
        assertEquals("Travel", viewModel.ready().folderSheet?.name)

        viewModel.onEvent(HomeEvent.RowPopupDismissed)
        assertNull(viewModel.ready().rowPopup)
        assertEquals("Travel", viewModel.ready().folderSheet?.name)
    }

    @Test
    fun foldingAMembersPopupLeavesTheFolderAsItWas() = runTest {
        shortcuts.host = false
        val (viewModel, id) = withFolder(maps, music)
        viewModel.onEvent(HomeFolderEvent.Opened(id))

        viewModel.sheetEvent(AppPopupEvent.OpenMemberPopup(sheetId(music), MemberRow, held = true))
        runCurrent()
        viewModel.sheetEvent(AppPopupEvent.FoldMemberPopup)
        runCurrent()

        assertNull(viewModel.ready().rowPopup)
        assertEquals(listOf("Maps", "Music"), viewModel.memberLabels())
    }

    @Test
    fun launchingTheAppFromAMembersPopupLeavesThePopupAndTheFolder() = runTest {
        shortcuts.host = false
        val (viewModel, id) = withFolder(maps, music)
        viewModel.onEvent(HomeFolderEvent.Opened(id))
        viewModel.sheetEvent(AppPopupEvent.OpenMemberPopup(sheetId(music), MemberRow))
        runCurrent()

        viewModel.onEvent(HomeEvent.AppLaunchRequested(music, viewModel.ready().rowPopup?.bounds))
        runCurrent()

        assertNull(viewModel.ready().rowPopup)
        assertNull(viewModel.ready().folderSheet)
        assertEquals(listOf(music.id), launcher.launched.map { it.first })
    }

    @Test
    fun aNotificationThatOpensItsAppInsteadLeavesTheFolderToo() = runTest {
        shortcuts.host = false
        val (viewModel, id) = withFolder(maps, music)
        viewModel.onEvent(HomeFolderEvent.Opened(id))
        viewModel.sheetEvent(AppPopupEvent.OpenMemberPopup(sheetId(music), MemberRow))
        runCurrent()

        viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.OpenNotification("gone")))
        runCurrent()

        assertNull(viewModel.ready().rowPopup)
        assertNull(viewModel.ready().folderSheet)
        assertEquals(listOf(music.id), launcher.launched.map { it.first })
    }

    private companion object {
        val MemberRow = RowAnchor(left = 0, top = 400, right = 1080, bottom = 560)
    }
}
