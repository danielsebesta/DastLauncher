package dev.sebesta.dastlauncher.feature.home.popup

import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.apps.storedProfile
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestResult
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerRepository
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationAction
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource
import dev.sebesta.dastlauncher.feature.home.FakeMediaPlaybackRepository
import dev.sebesta.dastlauncher.feature.home.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.home.FakeUsageBreakerRepository
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeMessage
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.HomeViewModel
import dev.sebesta.dastlauncher.feature.home.RecordingAppLauncher
import dev.sebesta.dastlauncher.feature.home.ShortcutPins
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.home.data.FakeAppShortcuts
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.FakeLaunchHistory
import dev.sebesta.dastlauncher.feature.home.data.FakeSuggestionDismissalSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.popup.FakeShortcutRepository.Companion.shortcut
import dev.sebesta.dastlauncher.feature.home.suggestions.SuggestedAppsHolder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource as StoreNotifications

@OptIn(ExperimentalCoroutinesApi::class)
class RowPopupViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val index = FakeAppIndexRepository()
    private val library = FakeHomeLibrarySource()
    private val shortcuts = FakeShortcutRepository()
    private val notifications = RecordingNotifications()
    private val launcher = RecordingAppLauncher()
    private val homeRole = MutableStateFlow(true)
    private val bounds = SourceBounds(left = 0, top = 400, right = 1080, bottom = 560)

    private val maps = PreviewData.apps.first { it.label == "Maps" }
    private val teams = PreviewData.apps.first { it.label == "Teams" }

    private fun viewModel(pins: ShortcutPins? = null) = HomeViewModel(
        appIndex = index,
        library = library,
        homeFolders = FakeHomeFolderSource(library),
        preferencesSource = object : HomePreferencesSource {
            override val preferences: Flow<HomePreferences> = flowOf(HomePreferences())
        },
        homeRoleRepository = object : HomeRoleRepository {
            override val isHomeApp: StateFlow<Boolean> = homeRole

            override fun refresh() = Unit
        },
        appLauncher = launcher,
        rowNotifications = object : StoreNotifications {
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
        rowPopupData = RowPopupData(shortcuts, notifications, pins),
        mediaPlayback = FakeMediaPlaybackRepository(),
        suggestedAppsHolder = SuggestedAppsHolder(FakeLaunchHistory(), FakeSuggestionDismissalSource()),
        settings = FakeSettingsRepository(),
        derivationDispatcher = mainDispatcherRule.testDispatcher,
    )

    private fun HomeUiState.popup() = (this as HomeUiState.Ready).rowPopup

    @Test
    fun swipingARowOpensItsPopupOutOfTheRowsBounds() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))

            val popup = expectMostRecentItem().popup()!!
            assertEquals(maps, popup.app)
            assertEquals(400, popup.ui.anchor.top)
            assertEquals(listOf("navigate"), popup.ui.content.shortcuts.map { it.id })
            assertEquals(maps.label, popup.ui.content.shownName)
            assertFalse(popup.ui.content.capabilities.changeIcon)
        }
    }

    @Test
    fun anAppWithNothingToShowWaitsForTheFingerToLift() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds, held = true))
            runCurrent()
            val held = viewModel.uiState.value
            assertNull(held.popup())
            assertNull((held as HomeUiState.Ready).optionsFor)

            viewModel.onEvent(HomeEvent.RowPopupReleased)
            runCurrent()
            assertEquals(maps, (viewModel.uiState.value as HomeUiState.Ready).optionsFor?.app)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun aFoldedPopupOpensNothingWhenTheFingerLifts() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds, held = true))
            runCurrent()
            viewModel.onEvent(HomeEvent.RowPopupDismissed)
            viewModel.onEvent(HomeEvent.RowPopupReleased)
            runCurrent()

            assertNull((viewModel.uiState.value as HomeUiState.Ready).optionsFor)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun aColdShortcutCacheWaitsAtMost150msThenAddsTheShortcutsWithoutClosing() = runTest {
        shortcuts.read = listOf(shortcut("navigate"))
        shortcuts.readTime = 1_000
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            runCurrent()
            expectNoEvents()

            advanceTimeBy(150)
            runCurrent()
            assertTrue(expectMostRecentItem().popup()!!.ui.content.shortcuts.isEmpty())

            advanceTimeBy(1_000)
            runCurrent()
            assertEquals(listOf("navigate"), expectMostRecentItem().popup()!!.ui.content.shortcuts.map { it.id })
        }
    }

    @Test
    fun aFastReadOpensThePopupWithItsShortcutsAlreadyThere() = runTest {
        shortcuts.read = listOf(shortcut("navigate"))
        shortcuts.readTime = 100
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            advanceTimeBy(100)
            runCurrent()

            assertEquals(listOf("navigate"), expectMostRecentItem().popup()!!.ui.content.shortcuts.map { it.id })
        }
    }

    @Test
    fun withoutTheHomeRoleThePopupHasTheHomeRoleLineAndNothingIsRead() = runTest {
        homeRole.value = false
        shortcuts.host = false
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))

            val popup = expectMostRecentItem().popup()!!
            assertTrue(!popup.ui.content.isHome)
            assertTrue(popup.ui.content.shortcuts.isEmpty())
            assertTrue(shortcuts.reads.isEmpty())
        }
    }

    @Test
    fun dismissingStoppingAndPressingHomeEachCloseIt() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            for (closing in listOf(HomeEvent.RowPopupDismissed, HomeEvent.Stopped, HomeEvent.HomePressed)) {
                viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
                assertNotNull(expectMostRecentItem().popup())

                viewModel.onEvent(closing)
                assertNull(expectMostRecentItem().popup())
            }
        }
    }

    @Test
    fun moreOptionsReplacesThePopupWithTheAppSheet() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            expectMostRecentItem()

            viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

            val ready = expectMostRecentItem() as HomeUiState.Ready
            assertNull(ready.rowPopup)
            assertEquals(maps, ready.optionsFor!!.app)
        }
    }

    @Test
    fun launchingFromThePopupClosesIt() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            expectMostRecentItem()

            viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds))

            assertNull(expectMostRecentItem().popup())
        }
    }

    @Test
    fun startingAShortcutClosesThePopupAndAFailureKeepsItWithANotice() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            expectMostRecentItem()

            shortcuts.startResult = false
            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.LaunchShortcut("navigate")))
            assertEquals(PopupNotice.ShortcutDisabled(null), expectMostRecentItem().popup()!!.ui.notice)

            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.DismissNotice))
            assertNull(expectMostRecentItem().popup()!!.ui.notice)

            shortcuts.startResult = true
            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.LaunchShortcut("navigate")))
            assertNull(expectMostRecentItem().popup())
            assertEquals(listOf(maps.id to "navigate", maps.id to "navigate"), shortcuts.started)
        }
    }

    @Test
    fun pinningFromThePopupWritesTheFavouriteAndFlipsTheStar() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        val repository = FakeShortcutRepository()
        val viewModel = viewModel(pins = ShortcutPins(library, repository))
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            expectMostRecentItem().popup()

            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.PinShortcut("navigate", pinned = true)))
            runCurrent()

            val popup = expectMostRecentItem().popup()!!
            assertTrue(popup.ui.content.shortcuts.single().pinned)
            assertNull(popup.ui.notice)
            assertEquals(listOf(Triple(maps, "navigate", true)), library.shortcutPins)
            assertEquals(listOf(maps.id to "navigate"), repository.pinRequests)
            assertEquals(listOf(maps.id to listOf("navigate")), repository.reportedSets)
        }
    }

    @Test
    fun unpinningFromThePopupOffersUndoWhichPinsItAgain() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        library.rows.value = listOf(pinnedRow(maps, "navigate"))
        val repository = FakeShortcutRepository()
        val viewModel = viewModel(pins = ShortcutPins(library, repository))
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            runCurrent()
            assertTrue(expectMostRecentItem().popup()!!.ui.content.shortcuts.single().pinned)

            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.PinShortcut("navigate", pinned = false)))
            runCurrent()

            val unpinned = expectMostRecentItem().popup()!!
            assertFalse(unpinned.ui.content.shortcuts.single().pinned)
            assertEquals(PopupNotice.RemovedFromFavourites, unpinned.ui.notice)
            assertEquals(maps.id to emptyList<String>(), repository.reportedSets.single())

            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.Undo))
            runCurrent()

            val repinned = expectMostRecentItem().popup()!!
            assertTrue(repinned.ui.content.shortcuts.single().pinned)
            assertNull(repinned.ui.notice)
            assertEquals(maps.id to listOf("navigate"), repository.reportedSets.last())
        }
    }

    @Test
    fun aPinTheSystemRefusesKeepsThePopupWithAFailureNotice() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        val repository = FakeShortcutRepository().apply { pinResult = PinRequestResult.Gone }
        val viewModel = viewModel(pins = ShortcutPins(library, repository))
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            expectMostRecentItem().popup()

            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.PinShortcut("navigate", pinned = true)))
            runCurrent()

            val popup = expectMostRecentItem().popup()!!
            assertEquals(PopupNotice.PinFailed, popup.ui.notice)
            assertFalse(popup.ui.content.shortcuts.single().pinned)
            assertTrue(library.shortcutPins.isEmpty())
        }
    }

    @Test
    fun aPinWithoutAPinWriterShowsTheFailureNotice() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            expectMostRecentItem().popup()

            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.PinShortcut("navigate", pinned = true)))
            runCurrent()

            assertEquals(PopupNotice.PinFailed, expectMostRecentItem().popup()!!.ui.notice)
        }
    }

    private fun pinnedRow(app: AppEntry, shortcutId: String) = FavouriteItem.Shortcut(
        ShortcutKey(app.id.packageName, shortcutId, app.profileKind.storedProfile()),
    )

    @Test
    fun notificationsAppearWhenTheSourceHasThemAndGoToTheSourceWhenUsed() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        val card = RowNotification(key = "k", title = "Alice", body = "On my way", postedAtMillis = 0)
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            assertTrue(expectMostRecentItem().popup()!!.ui.notifications.isEmpty())

            notifications.cards.value = listOf(card)
            assertEquals(listOf(card), expectMostRecentItem().popup()!!.ui.notifications)

            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.DismissNotification("k")))
            assertEquals(listOf("dismiss:k"), notifications.calls)

            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.OpenNotification("k")))
            assertEquals(listOf("dismiss:k", "open:k"), notifications.calls)
            assertNull(expectMostRecentItem().popup())
        }
    }

    @Test
    fun aNotificationThatOpensNothingOpensItsAppInstead() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        notifications.openResult = false
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            notifications.cards.value =
                listOf(RowNotification(key = "k", title = "Alice", body = "", postedAtMillis = 0))
            expectMostRecentItem().popup()

            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.OpenNotification("k")))

            assertEquals(listOf(maps.id), launcher.launched.map { it.first })
            assertNull(expectMostRecentItem().popup())
        }
    }

    @Test
    fun aSentReplyIsConfirmedInThePopupAndARefusedOneKeepsItWithANotice() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        val card = RowNotification(key = "k", title = "Alice", body = "On my way", postedAtMillis = 0)
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            notifications.cards.value = listOf(card)
            expectMostRecentItem().popup()

            notifications.replyResult = false
            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.ReplyNotification("k", "0", "On my way")))
            assertEquals(PopupNotice.ReplyFailed, expectMostRecentItem().popup()!!.ui.notice)

            notifications.replyResult = true
            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.ReplyNotification("k", "0", "Still typing")))
            assertEquals(mapOf("k" to ReplyStatus.Sent), expectMostRecentItem().popup()!!.ui.content.replies)

            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.ReplyNotification("k", "0", "Still typing")))
            advanceTimeBy(2_000)
            assertTrue(expectMostRecentItem().popup()!!.ui.content.replies.isEmpty())
            assertEquals(listOf("reply:k:0:9", "reply:k:0:12"), notifications.calls)
        }
    }

    @Test
    fun anActionKeepsThePopupUnlessItOpensTheAppAndAnExpiredOneSaysSo() = runTest {
        shortcuts.cache = listOf(shortcut("navigate"))
        val card = RowNotification(
            key = "k",
            title = "Alice",
            body = "On my way",
            postedAtMillis = 0,
            actions = listOf(
                RowNotificationAction("0", "Like"),
                RowNotificationAction("1", "Call back", opensApp = true),
            ),
        )
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            notifications.cards.value = listOf(card)

            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.NotificationAction("k", "0")))
            assertNotNull(expectMostRecentItem().popup())

            advanceTimeBy(2_000)
            notifications.performResult = false
            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.NotificationAction("k", "0")))
            assertEquals(PopupNotice.ActionFailed, expectMostRecentItem().popup()!!.ui.notice)

            notifications.performResult = true
            viewModel.onEvent(HomeEvent.RowPopupEvent(AppPopupEvent.NotificationAction("k", "1")))
            assertNull(expectMostRecentItem().popup())
        }
    }

    @Test
    fun thePopupKnowsWhenItsLastCardLeft() = runTest {
        notifications.cards.value = listOf(RowNotification(key = "k", title = "A", body = "B", postedAtMillis = 0))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            runCurrent()
            assertNotNull(expectMostRecentItem().popup())

            notifications.cards.value = emptyList()
            runCurrent()

            assertTrue(expectMostRecentItem().popup()!!.ui.outOfNotifications)
        }
    }

    @Test
    fun aPausedWorkAppsPopupCarriesThePausedStateAndFillsInWhenTheProfileResumes() = runTest {
        index.current.value = pausedWork(true)
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(teams.copy(isProfilePaused = true), bounds))
            assertTrue(expectMostRecentItem().popup()!!.ui.content.workPaused)

            index.current.value = pausedWork(false)

            assertTrue(!expectMostRecentItem().popup()!!.ui.content.workPaused)
        }
    }

    @Test
    fun anAppUninstalledUnderItsPopupIsNamedInAMessage() = runTest {
        shortcuts.cache = listOf(shortcut("one"))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            runCurrent()
            index.current.value = PreviewData.index.copy(
                sections = PreviewData.sections.map { section ->
                    AppSection(section.label, section.entries.filter { it.id != maps.id })
                },
            )
            runCurrent()

            val state = expectMostRecentItem()
            assertNull(state.popup())
            assertEquals(HomeMessage.AppUnavailable(maps.label), (state as HomeUiState.Ready).message)
        }
    }

    @Test
    fun aPrivateSpaceAppsPopupClosesWhenTheSpaceLocksAndKeepsNothingBehind() = runTest {
        val vault = PreviewData.entry("Bank vault", "B", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
        index.current.value = privateSpace(locked = false, vault)
        shortcuts.read = listOf(shortcut("pay"))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(vault, bounds))
            val popup = expectMostRecentItem().popup()!!
            assertEquals(ProfileKind.Private, popup.ui.content.profile)
            assertEquals(false, popup.ui.content.capabilities.pinShortcuts)

            index.current.value = privateSpace(locked = true, vault)

            assertNull(expectMostRecentItem().popup())
        }
    }

    @Test
    fun anAppWithNothingToShowOpensItsAppSheetInsteadAndTicksOnce() = runTest {
        shortcuts.cache = listOf(shortcut("off", enabled = false))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            runCurrent()

            val ready = expectMostRecentItem() as HomeUiState.Ready
            assertNull(ready.rowPopup)
            assertEquals(maps, ready.optionsFor!!.app)
            assertEquals(1, ready.popupFallbacks)
        }
    }

    @Test
    fun aSwipeThatAlreadyTickedDoesNotTickAgainWhenTheSheetOpensInstead() = runTest {
        shortcuts.cache = listOf(shortcut("off", enabled = false))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds, held = true))
            runCurrent()
            viewModel.onEvent(HomeEvent.RowPopupReleased)
            runCurrent()

            val ready = expectMostRecentItem() as HomeUiState.Ready
            assertEquals(maps, ready.optionsFor!!.app)
            assertEquals(0, ready.popupFallbacks)
        }
    }

    @Test
    fun anAppWithNotificationsButNoShortcutsStillOpensItsPopup() = runTest {
        notifications.cards.value = listOf(RowNotification(key = "k", title = "A", body = "B", postedAtMillis = 0))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            runCurrent()

            val ready = expectMostRecentItem() as HomeUiState.Ready
            assertEquals(listOf("k"), ready.rowPopup!!.ui.notifications.map { it.key })
            assertNull(ready.optionsFor)
            assertEquals(0, ready.popupFallbacks)
        }
    }

    @Test
    fun aColdCacheThatFindsNothingLateKeepsThePopupOpen() = runTest {
        shortcuts.readTime = 1_000
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.RowPopupRequested(maps, bounds))
            advanceTimeBy(1_200)
            runCurrent()

            val ready = expectMostRecentItem() as HomeUiState.Ready
            assertNotNull(ready.rowPopup)
            assertNull(ready.optionsFor)
        }
    }

    private fun pausedWork(paused: Boolean): AppIndex = PreviewData.index.copy(
        sections = PreviewData.sections.map { section ->
            section.copy(
                entries = section.entries.map {
                    if (it.profileKind == ProfileKind.Work) it.copy(isProfilePaused = paused) else it
                },
            )
        },
    )

    private fun privateSpace(locked: Boolean, entry: AppEntry): AppIndex =
        PreviewData.index.copy(
            privateSpace = PrivateSpace(
                serial = PreviewData.PRIVATE_SERIAL,
                isLocked = locked,
                isHiddenWhenLocked = null,
                entries = if (locked) emptyList() else listOf(entry),
            ),
        )

    private class RecordingNotifications : RowNotificationsSource {
        val cards = MutableStateFlow<List<RowNotification>>(emptyList())
        val calls = mutableListOf<String>()
        var replyResult = true
        var performResult = true
        var openResult = true

        override fun perform(key: String, actionId: String): Boolean {
            calls += "perform:$key:$actionId"
            return performResult
        }

        override fun notifications(packageName: String, profileSerial: Long): Flow<List<RowNotification>> = cards

        override fun open(key: String): Boolean {
            calls += "open:$key"
            return openResult
        }

        override fun dismiss(key: String) {
            calls += "dismiss:$key"
        }

        override fun reply(key: String, actionId: String, text: String): Boolean {
            calls += "reply:$key:$actionId:${text.length}"
            return replyResult
        }
    }
}
