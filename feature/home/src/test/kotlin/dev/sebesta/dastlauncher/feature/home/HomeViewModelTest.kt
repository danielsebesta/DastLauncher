package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.media.MediaCardContent
import dev.sebesta.dastlauncher.data.media.MediaTrackIdentity
import dev.sebesta.dastlauncher.data.media.MediaTransportButtons
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerRepository
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.home.data.FakeAppShortcuts
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.FakeLaunchHistory
import dev.sebesta.dastlauncher.feature.home.data.FakeSuggestionDismissalSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.toHomeSections
import dev.sebesta.dastlauncher.feature.home.popup.FakeShortcutRepository
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupData
import dev.sebesta.dastlauncher.feature.home.suggestions.SuggestedAppsHolder
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardEvent
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardMotion
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource as PopupNotificationsSource

@Suppress("LargeClass")
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val index = FakeAppIndexRepository()
    private val library = FakeHomeLibrarySource()
    private val folderSource = FakeHomeFolderSource(library)
    private val launcher = RecordingAppLauncher()
    private val usageBreaker = FakeUsageBreakerRepository()
    private val shortcuts = FakeAppShortcuts()
    private val homeRole = MutableStateFlow(true)
    private val notificationRows = MutableStateFlow<Map<NotificationAppKey, AppNotifications>>(emptyMap())
    private val notificationAccess = RecordingNotificationAccess()
    private val media = FakeMediaPlaybackRepository()
    private val gestureSettings = FakeSettingsRepository()

    private val maps = PreviewData.apps.first { it.label == "Maps" }
    private val teams = PreviewData.apps.first { it.label == "Teams" }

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
            override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = notificationRows

            override val sheets: Flow<Map<NotificationAppKey, AppSheet>> = flowOf(emptyMap())
        },
        notificationAccess = notificationAccess,
        usageBreakerRepository = usageBreaker,
        appShortcuts = shortcuts,
        rowPopupData = RowPopupData(FakeShortcutRepository(), PopupNotificationsSource.None),
        mediaPlayback = media,
        suggestedAppsHolder = SuggestedAppsHolder(FakeLaunchHistory(), FakeSuggestionDismissalSource()),
        settings = gestureSettings,
        derivationDispatcher = mainDispatcherRule.testDispatcher,
    )

    private fun favourite(entries: List<AppEntry>) = runBlocking {
        entries.forEach { library.addFavourite(it) }
    }

    private fun withHiddenLevels(vararg levels: Pair<String, HiddenLevel>) = PreviewData.index.copy(
        sections = PreviewData.sections.map { section ->
            section.copy(
                entries = section.entries.map { entry ->
                    entry.copy(
                        hiddenLevel = levels.firstOrNull {
                            it.first == entry.label
                        }?.second ?: entry.hiddenLevel,
                    )
                },
            )
        },
    )

    private fun withoutEntry(entry: AppEntry) = PreviewData.index.copy(
        sections = PreviewData.sections.map { section -> section.copy(entries = section.entries - entry) },
    )

    private fun withWorkPaused(paused: Boolean) {
        index.current.value = PreviewData.index.copy(
            sections = PreviewData.sections.map { section ->
                section.copy(
                    entries = section.entries.map {
                        if (it.profileKind == ProfileKind.Work) it.copy(isProfilePaused = paused) else it
                    },
                )
            },
            profiles = PreviewData.index.profiles.map {
                if (it.kind == ProfileKind.Work) it.copy(isPaused = paused) else it
            },
        )
    }

    private fun privateSpace(locked: Boolean, hiddenWhenLocked: Boolean? = null): AppIndex {
        val entry = PreviewData.entry("Bank vault", "B", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
        return PreviewData.index.copy(
            privateSpace = PrivateSpace(
                serial = PreviewData.PRIVATE_SERIAL,
                isLocked = locked,
                isHiddenWhenLocked = hiddenWhenLocked,
                entries = if (locked) emptyList() else listOf(entry),
            ),
        )
    }

    @Test
    fun showsLoadingUntilTheIndexIsReady() = runTest {
        index.current.value = AppIndex.Loading

        viewModel().uiState.test {
            assertEquals(HomeUiState.Loading, awaitItem())
            index.current.value = PreviewData.index
            assertTrue(awaitItem() is HomeUiState.Ready)
        }
    }

    @Test
    fun showsUnavailableWhenTheIndexCannotBeRead() = runTest {
        index.current.value = AppIndex.Loading.copy(status = AppIndexStatus.Unavailable)

        viewModel().uiState.test {
            assertEquals(HomeUiState.Unavailable, awaitItem())
        }
    }

    @Test
    fun theColumnHoldsTheResolvedFavouritesAndTheIndexSections() = runTest {
        favourite(PreviewData.favourites)

        viewModel().uiState.test {
            val ready = awaitReady()
            assertEquals(PreviewData.favourites, ready.favourites)
            assertEquals(PreviewData.sections.toHomeSections(), ready.sections)
        }
    }

    @Test
    fun withoutFavouritesTheColumnStillHoldsEverySection() = runTest {
        viewModel().uiState.test {
            val ready = awaitReady()
            assertTrue(ready.favourites.isEmpty())
            assertEquals(PreviewData.sections.toHomeSections(), ready.sections)
        }
    }

    @Test
    fun anAppTheIndexLeftOutIsNotShownAsAFavouriteEither() = runTest {
        favourite(listOf(maps, teams))
        index.current.value = withoutEntry(teams)

        viewModel().uiState.test {
            val ready = awaitReady()
            assertEquals(listOf(maps), ready.favourites)
            assertTrue(ready.sections.flatMap { it.entries }.none { it == teams })
        }
    }

    @Test
    fun anAppIsInTheColumnTwiceWhenItIsAFavouriteAndInItsSection() = runTest {
        favourite(listOf(maps))

        viewModel().uiState.test {
            val ready = awaitReady()
            assertTrue(maps in ready.favourites)
            assertTrue(maps in ready.sections.flatMap { it.entries })
        }
    }

    @Test
    fun theSectionsAreTheIndexsNotOurOwn() = runTest {
        val czech = AppSection("Č", listOf(PreviewData.entry("Čtečka", "Č")))
        val chat = AppSection("Ch", listOf(PreviewData.entry("Chat", "Ch")))
        index.current.value = PreviewData.index.copy(sections = listOf(czech, chat))

        viewModel().uiState.test {
            assertEquals(listOf("Č", "Ch"), awaitReady().sections.map { it.label })
        }
    }

    @Test
    fun favouritesKeepTheirOrderAndSkipEntriesTheIndexDoesNotHave() = runTest {
        val gone = AppKey("preview.gone", "Main", LibraryProfileKind.Personal)
        val phone = PreviewData.favourites.first()
        favourite(listOf(maps, phone))
        library.rows.value = library.rows.value + FavouriteItem.App(gone)

        viewModel().uiState.test {
            assertEquals(listOf(maps, phone), awaitReady().favourites)
        }
    }

    @Test
    fun aFavouriteComesBackWhenItsAppReturnsToTheIndex() = runTest {
        favourite(listOf(maps))
        index.current.value = withoutEntry(maps)

        viewModel().uiState.test {
            assertTrue(awaitReady().favourites.isEmpty())

            index.current.value = PreviewData.index

            assertEquals(listOf(maps), awaitReady().favourites)
        }
    }

    @Test
    fun theColumnIsToldToReturnToRestWhenHomeIsPressedAndWhenItStops() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(0, awaitReady().restRequests)

            viewModel.onEvent(HomeEvent.HomePressed)
            assertEquals(1, awaitReady().restRequests)

            viewModel.onEvent(HomeEvent.Stopped)
            assertEquals(2, awaitReady().restRequests)
        }
    }

    @Test
    fun aSettledHomePressWithTheListOpenClosesTheListInsteadOfOpeningSearch() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.Started)
            viewModel.onEvent(HomeEvent.AppListOpenChanged(open = true))
            Thread.sleep(PAST_SETTLE_MS)

            viewModel.onEvent(HomeEvent.HomePressed)

            val ready = awaitReady()
            assertEquals(1, ready.restRequests)
            assertNull(ready.homePressRequest.event)
        }
    }

    @Test
    fun aSettledHomePressWithTheListClosedOpensSearch() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.Started)
            viewModel.onEvent(HomeEvent.AppListOpenChanged(open = false))
            Thread.sleep(PAST_SETTLE_MS)

            viewModel.onEvent(HomeEvent.HomePressed)

            val ready = awaitReady()
            assertEquals(0, ready.restRequests)
            assertEquals(HomePressRequest(1, HomeEvent.OpenSearchRequested), ready.homePressRequest)
        }
    }

    @Test
    fun aSettledHomePressWaitsForTheUsageBreakerBeforeLaunchingTheBoundApp() = runTest {
        val action = GestureAction.OpenApp(maps.id.packageName, maps.id.activityName, BoundAppProfile.Personal)
        gestureSettings.setGestures(GestureBindings(homeWhileHome = action))
        usageBreaker.flagged.value = setOf(maps.id)
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(action, awaitReady().gestures.homeWhileHome)
            viewModel.onEvent(HomeEvent.Started)
            Thread.sleep(PAST_SETTLE_MS)

            viewModel.onEvent(HomeEvent.HomePressed)

            assertEquals(maps.label, awaitReady().breakerPause?.appLabel)
            assertTrue(launcher.launched.isEmpty())
            viewModel.onEvent(HomeEvent.UsageBreakerOpenAnyway)
            assertNull(awaitReady().breakerPause)
            assertEquals(listOf(maps.id), launcher.launched.map { it.first })
            assertEquals(listOf(maps.id), index.launched)
        }
    }

    @Test
    fun aCameraThatCannotOpenShowsAMessage() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.CameraUnavailable)

            assertEquals(HomeMessage.CameraUnavailable, awaitReady().message)
        }
    }

    @Test
    fun stoppingClosesWhatWasOpenButKeepsCountingRestRequests() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.HomePressed)
            awaitReady()
            viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
            assertEquals(maps, awaitReady().optionsFor?.app)

            viewModel.onEvent(HomeEvent.Stopped)

            val ready = awaitReady()
            assertNull(ready.optionsFor)
            assertEquals(2, ready.restRequests)
        }
    }

    @Test
    fun startingAndRetryingAskTheIndexToRefresh() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(HomeEvent.Started)
        viewModel.onEvent(HomeEvent.RetryRequested)

        assertEquals(2, index.refreshCount)
    }

    @Test
    fun startingRefreshesNotificationAccessAndAsksForARebind() = runTest {
        viewModel().onEvent(HomeEvent.Started)

        assertEquals(1, notificationAccess.refreshCount)
        assertEquals(1, notificationAccess.rebindCount)
    }

    @Test
    fun rowNotificationsReachTheReadyStateOnlyWhileAccessIsGranted() = runTest {
        val key = NotificationAppKey(maps.id.packageName, maps.id.profileSerial)
        val indicator = AppNotifications(key, count = 2, exceedsCap = false, preview = null)
        notificationRows.value = mapOf(key to indicator)

        viewModel().uiState.test {
            assertEquals(indicator, awaitReady().notifications[key])

            notificationAccess.grantedState.value = false

            val ready = awaitReady()
            assertFalse(ready.notificationAccessGranted)
            assertTrue(ready.notifications.isEmpty())
        }
    }

    @Test
    fun launchingAnAppOpensItsIndexEntryWithTheSourceBoundsAndMarksItLaunched() = runTest {
        val viewModel = viewModel()
        val bounds = SourceBounds(1, 2, 3, 4)

        viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds))

        assertEquals(listOf(maps.id to bounds), launcher.launched)
        assertEquals(listOf(maps.id), index.launched)
    }

    @Test
    fun aWorkAppLaunchesInTheWorkProfile() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(HomeEvent.AppLaunchRequested(teams, bounds = null))

        assertEquals(PreviewData.WORK_SERIAL, launcher.launched.single().first.profileSerial)
    }

    @Test
    fun aFailedLaunchShowsAMessageAndAsksTheIndexToCheckThatPackage() = runTest {
        launcher.canLaunch = false
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))

            assertEquals(HomeMessage.AppUnavailable("Maps"), awaitReady().message)
            assertEquals(listOf(maps.id.packageName to maps.id.profileSerial), index.rechecked)
            assertTrue(index.launched.isEmpty())

            viewModel.onEvent(HomeEvent.MessageShown)
            assertNull(awaitReady().message)
        }
    }

    @Test
    fun anAppThatLeftTheIndexIsNotLaunched() = runTest {
        index.current.value = withoutEntry(maps)
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))

            assertEquals(HomeMessage.AppUnavailable("Maps"), awaitReady().message)
            assertTrue(launcher.launched.isEmpty())
        }
    }

    @Test
    fun optionsOpenAndCloseForOneApp() = runTest {
        favourite(listOf(maps))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
            val options = awaitReady().optionsFor!!
            assertEquals(maps, options.app)
            assertTrue(options.content.isFavourite)

            viewModel.onEvent(HomeEvent.AppOptionsDismissed)
            assertNull(awaitReady().optionsFor)
        }
    }

    @Test
    fun changingAFavouriteUpdatesTheListAndTheSheetFollowsIt() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
            assertFalse(awaitReady().optionsFor!!.content.isFavourite)

            viewModel.onEvent(HomeEvent.AddFavourite(maps))

            val ready = expectMostRecentItem().asReady()
            assertEquals(listOf(maps), ready.favourites)
            assertTrue(ready.optionsFor!!.content.isFavourite)
        }
    }

    @Test
    fun openingAppInfoClosesTheOptionsAndAsksTheLauncherForTheEntry() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
            awaitReady()

            viewModel.onEvent(HomeEvent.AppInfoRequested(maps))

            assertNull(awaitReady().optionsFor)
            assertEquals(listOf(maps.id), launcher.infoOpened)
        }
    }

    @Test
    fun theNotHomeCardShowsWhileAnotherAppIsHome() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertFalse(awaitReady().showNotHomeCard)

            homeRole.value = false

            assertTrue(awaitReady().showNotHomeCard)
        }
    }

    @Test
    fun notNowKeepsTheCardAwayUntilTheNextStart() = runTest {
        homeRole.value = false
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertTrue(awaitReady().showNotHomeCard)

            viewModel.onEvent(HomeEvent.NotHomeCardDismissed)

            assertFalse(awaitReady().showNotHomeCard)

            viewModel.onEvent(HomeEvent.Stopped)
            viewModel.onEvent(HomeEvent.Started)

            assertFalse(awaitReady().showNotHomeCard)
            expectNoEvents()
        }
    }

    @Test
    fun theWorkRowFollowsTheWorkProfileAndOnlyExistsWithOne() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(WorkApps(isPaused = false, canPause = true), awaitReady().workApps)

            withWorkPaused(true)
            assertEquals(WorkApps(isPaused = true, canPause = true), awaitReady().workApps)

            index.current.value = PreviewData.index.copy(profiles = PreviewData.index.profiles.take(1))
            assertNull(awaitReady().workApps)
        }
    }

    @Test
    fun theWorkSwitchPausesTheWorkProfile() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(HomeEvent.WorkAppsPausedChanged(paused = true))
        advanceUntilIdle()

        assertEquals(listOf(PreviewData.WORK_SERIAL to true), index.pauseRequests)
    }

    @Test
    fun tappingAPausedWorkAppAsksBeforeOpeningIt() = runTest {
        withWorkPaused(true)
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.AppLaunchRequested(teams, bounds = null))

            assertEquals(teams.copy(isProfilePaused = true), awaitReady().pausedPrompt)
            assertTrue(launcher.launched.isEmpty())

            viewModel.onEvent(HomeEvent.PausedPromptDismissed)
            assertNull(awaitReady().pausedPrompt)
            assertTrue(index.pauseRequests.isEmpty())
        }
    }

    @Test
    fun turningOnFromThePromptResumesTheProfileThenOpensTheApp() = runTest {
        withWorkPaused(true)
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        viewModel.onEvent(HomeEvent.AppLaunchRequested(teams, bounds = null))

        viewModel.onEvent(HomeEvent.PausedPromptConfirmed)
        runCurrent()
        assertEquals(listOf(PreviewData.WORK_SERIAL to false), index.pauseRequests)
        assertTrue(launcher.launched.isEmpty())

        withWorkPaused(false)
        runCurrent()

        assertEquals(listOf(teams.id), launcher.launched.map { it.first })
        assertEquals(listOf(teams.id), index.launched)
    }

    @Test
    fun nothingOpensWhenTheProfileDoesNotResumeWithinTenSeconds() = runTest {
        withWorkPaused(true)
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        viewModel.onEvent(HomeEvent.AppLaunchRequested(teams, bounds = null))
        viewModel.onEvent(HomeEvent.PausedPromptConfirmed)

        advanceTimeBy(RESUME_TIMEOUT_MILLIS + 1)
        withWorkPaused(false)
        advanceUntilIdle()

        assertTrue(launcher.launched.isEmpty())
    }

    @Test
    fun nothingOpensWhenTheSystemRefusesToResumeTheProfile() = runTest {
        withWorkPaused(true)
        index.pauseResult = ProfilePauseResult.NotHomeApp
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        viewModel.onEvent(HomeEvent.AppLaunchRequested(teams, bounds = null))
        viewModel.onEvent(HomeEvent.PausedPromptConfirmed)

        withWorkPaused(false)
        advanceUntilIdle()

        assertTrue(launcher.launched.isEmpty())
    }

    @Test
    fun withoutTheHomeRoleAPausedWorkAppIsOpenedAtOnceAndTheSystemExplains() = runTest {
        withWorkPaused(true)
        index.current.value = index.current.value.copy(canPauseProfiles = false)
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(WorkApps(isPaused = true, canPause = false), awaitReady().workApps)

            viewModel.onEvent(HomeEvent.AppLaunchRequested(teams, bounds = null))

            assertEquals(listOf(teams.id), launcher.launched.map { it.first })
            expectNoEvents()
        }
    }

    @Test
    fun aLockedPrivateSpaceHasNoAppsToShow() = runTest {
        index.current.value = privateSpace(locked = true)

        viewModel().uiState.test {
            val space = awaitReady().privateSpace!!
            assertTrue(space.isLocked)
            assertTrue(space.entries.isEmpty())
        }
    }

    @Test
    fun anUnlockedPrivateSpaceListsItsApps() = runTest {
        index.current.value = privateSpace(locked = false)

        viewModel().uiState.test {
            assertEquals(listOf("Bank vault"), awaitReady().privateSpace!!.entries.map { it.label })
        }
    }

    @Test
    fun aLockedPrivateSpaceTheSystemHidesIsNotShownAtAll() = runTest {
        index.current.value = privateSpace(locked = true, hiddenWhenLocked = true)

        viewModel().uiState.test {
            assertNull(awaitReady().privateSpace)
        }
    }

    @Test
    fun theLockButtonLocksAndUnlocksThePrivateSpace() = runTest {
        index.current.value = privateSpace(locked = true)
        val viewModel = viewModel()

        viewModel.onEvent(HomeEvent.PrivateSpaceLockChanged(locked = false))
        viewModel.onEvent(HomeEvent.PrivateSpaceLockChanged(locked = true))
        advanceUntilIdle()

        assertEquals(
            listOf(PreviewData.PRIVATE_SERIAL to false, PreviewData.PRIVATE_SERIAL to true),
            index.pauseRequests,
        )
    }

    @Test
    fun privateAppsCannotBeFavouritedAndTheirSheetClosesWhenTheSpaceLocks() = runTest {
        index.current.value = privateSpace(locked = false)
        val vault = index.current.value.privateSpace!!.entries.single()
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.AppOptionsRequested(vault))
            assertEquals(ProfileKind.Private, awaitReady().optionsFor!!.content.profile)

            index.current.value = privateSpace(locked = true)

            var ready = awaitReady()
            while (ready.privateSpace!!.entries.isNotEmpty()) ready = awaitReady()
            assertNull(ready.optionsFor)
        }
    }

    @Test
    fun aPrivateAppLaunchesInThePrivateProfile() = runTest {
        index.current.value = privateSpace(locked = false)
        val vault = index.current.value.privateSpace!!.entries.single()
        val viewModel = viewModel()

        viewModel.onEvent(HomeEvent.AppLaunchRequested(vault, bounds = null))

        assertEquals(PreviewData.PRIVATE_SERIAL, launcher.launched.single().first.profileSerial)
    }

    @Test
    fun aFlaggedAppWaitsBehindThePauseUntilOpenedAnyway() = runTest {
        usageBreaker.flagged.value = setOf(maps.id)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))

            val waiting = awaitReady()
            assertEquals(maps.label, waiting.breakerPause?.appLabel)
            assertTrue(launcher.launched.isEmpty())

            viewModel.onEvent(HomeEvent.UsageBreakerOpenAnyway)

            val opened = awaitReady()
            assertNull(opened.breakerPause)
            assertEquals(listOf(maps.id), launcher.launched.map { it.first })
            assertEquals(listOf(maps.id), index.launched)
        }
    }

    @Test
    fun notNowKeepsAFlaggedAppClosed() = runTest {
        usageBreaker.flagged.value = setOf(maps.id)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))
            assertEquals(maps.label, awaitReady().breakerPause?.appLabel)

            viewModel.onEvent(HomeEvent.UsageBreakerNotNow)

            assertNull(awaitReady().breakerPause)
            assertTrue(launcher.launched.isEmpty())
        }
    }

    @Test
    fun anUnflaggedAppLaunchesWithoutAPause() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))

            assertEquals(listOf(maps.id), launcher.launched.map { it.first })
            assertNull((viewModel.uiState.value as HomeUiState.Ready).breakerPause)
        }
    }

    @Test
    fun theMediaCardReachesReadyStateAndForwardsItsActions() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertNull(awaitReady().mediaCard)

            media.cardFlow.value = mediaContent("Song")
            val card = awaitReady().mediaCard!!
            assertEquals("Song", card.content.title)
            assertEquals(MediaCardMotion.Appearing, card.motion)

            media.cardFlow.value = mediaContent("Other")
            assertEquals(MediaCardMotion.ChangingTrack, awaitReady().mediaCard!!.motion)

            media.cardFlow.value = null
            assertEquals(MediaCardMotion.Collapsing, awaitReady().mediaCard!!.motion)

            listOf(
                MediaCardEvent.Previous to "previous",
                MediaCardEvent.PlayPause to "playPause",
                MediaCardEvent.Next to "next",
                MediaCardEvent.Stop to "stop",
                MediaCardEvent.OpenSession to "openSession",
                MediaCardEvent.Dismiss to "dismissCard",
            ).forEach { (event, command) ->
                viewModel.onEvent(HomeEvent.MediaCardAction(event))
                assertEquals(command, media.commands.last())
            }
        }
    }

    private fun mediaContent(title: String) = MediaCardContent(
        packageName = "music.app",
        appLabel = "Music",
        title = title,
        artist = "Artist",
        track = MediaTrackIdentity("1", title, "Artist"),
        artwork = null,
        positionMs = 0,
        durationMs = 1_000,
        transport = MediaTransportButtons(
            previousEnabled = true,
            playPauseEnabled = true,
            isPlaying = true,
            nextEnabled = true,
            stopIncluded = false,
            stopEnabled = false,
        ),
    )

    @Test
    fun removingAListedShortcutFromFavouritesKeepsItInTheList() = runTest {
        val pwa = ShortcutKey("com.android.chrome", "pwa", LibraryProfileKind.Personal)
        library.listed.value = listOf(pwa)
        library.rows.value = listOf(FavouriteItem.Shortcut(pwa))
        val viewModel = viewModel()
        viewModel.uiState.test {
            val listed = awaitListed()
            viewModel.onEvent(HomeEvent.ShortcutOptionsRequested(listed))
            awaitReady()
            viewModel.onEvent(HomeEvent.ShortcutSheetActionChosen(ShortcutSheetActionName.RemoveFromFavourites))
            runCurrent()
            var ready = awaitReady()
            while (ready.favouriteItems.any { it is HomeFavourite.Shortcut && it.shortcut.key == pwa }) {
                ready = awaitReady()
            }
            assertEquals(pwa, ready.listedShortcut().key)
            assertTrue(library.listed.value.contains(pwa))
        }
    }

    @Test
    fun removingAListedShortcutFromTheListTakesItOutEverywhere() = runTest {
        val pwa = ShortcutKey("com.android.chrome", "pwa", LibraryProfileKind.Personal)
        library.listed.value = listOf(pwa)
        library.rows.value = listOf(FavouriteItem.Shortcut(pwa))
        val viewModel = viewModel()
        viewModel.uiState.test {
            val listed = awaitListed()
            viewModel.onEvent(HomeEvent.ShortcutOptionsRequested(listed))
            awaitReady()
            viewModel.onEvent(HomeEvent.ShortcutSheetActionChosen(ShortcutSheetActionName.RemoveFromList))
            runCurrent()
            var ready = awaitReady()
            while (ready.sections.flatMap { it.rows }.any { it is HomeListRow.Shortcut && it.shortcut.key == pwa }) {
                ready = awaitReady()
            }
            assertTrue(ready.favouriteItems.none { it is HomeFavourite.Shortcut && it.shortcut.key == pwa })
            assertTrue(library.listed.value.isEmpty())
            assertEquals(listOf(pwa), library.removedListed)
        }
    }

    private class RecordingNotificationAccess : NotificationAccess {
        val grantedState = MutableStateFlow(true)
        var refreshCount = 0
        var rebindCount = 0

        override val granted: Flow<Boolean> = grantedState

        override fun refresh() {
            refreshCount++
        }

        override fun rebind() {
            rebindCount++
        }
    }

    private companion object {
        const val RESUME_TIMEOUT_MILLIS = 10_000L
    }
}

private const val PAST_SETTLE_MS = 1_700L
