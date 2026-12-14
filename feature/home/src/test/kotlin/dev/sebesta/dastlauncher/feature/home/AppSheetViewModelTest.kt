package dev.sebesta.dastlauncher.feature.home

import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.apps.AppShortcut
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackCatalog
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.IconChoice
import dev.sebesta.dastlauncher.feature.apppopup.IconPickerModel
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.home.data.FakeAppShortcuts
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.FakeLaunchHistory
import dev.sebesta.dastlauncher.feature.home.data.FakeRecentlyInstalledDismissalSource
import dev.sebesta.dastlauncher.feature.home.data.FakeSuggestionDismissalSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.popup.FakeShortcutRepository
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupData
import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledHolder
import dev.sebesta.dastlauncher.feature.home.suggestions.SuggestedAppsHolder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource as PopupNotificationsSource

/** The app sheet: what a long-press opens, and what each of its actions does. */
@OptIn(ExperimentalCoroutinesApi::class)
class AppSheetViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val index = FakeAppIndexRepository()
    private val library = FakeHomeLibrarySource()
    private val launcher = RecordingAppLauncher()
    private val shortcuts = FakeAppShortcuts()
    private val homeRole = MutableStateFlow(true)
    private val notificationAccessGranted = MutableStateFlow(true)

    private val maps = PreviewData.apps.first { it.label == "Maps" }
    private val vault = PreviewData.entry("Vault", "V", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
    private val ownEntry = AppEntry(
        id = AppEntryId(OWN_PACKAGE, "$OWN_PACKAGE.Settings", PreviewData.PERSONAL_SERIAL),
        label = "DastLauncher",
        profileKind = ProfileKind.Personal,
        section = "D",
        isSelf = true,
    )

    private fun viewModel(
        iconChoices: PerAppIconChoiceRepository = IdleIconChoices,
        iconPacks: InstalledIconPackCatalog = IdleIconPacks,
        sheetNotifications: PopupNotificationsSource = PopupNotificationsSource.None,
    ) = HomeViewModel(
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
        rowNotifications = object : RowNotificationsSource {
            override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = flowOf(emptyMap())

            override val sheets: Flow<Map<NotificationAppKey, AppSheet>> = flowOf(emptyMap())
        },
        notificationAccess = object : NotificationAccess {
            override val granted: Flow<Boolean> = notificationAccessGranted

            override fun refresh() = Unit

            override fun rebind() = Unit
        },
        usageBreakerRepository = FakeUsageBreakerRepository(),
        appShortcuts = shortcuts,
        rowPopupData = RowPopupData(FakeShortcutRepository(), sheetNotifications),
        recentlyInstalledHolder = RecentlyInstalledHolder(FakeRecentlyInstalledDismissalSource()),
        mediaPlayback = FakeMediaPlaybackRepository(),
        suggestedAppsHolder = SuggestedAppsHolder(FakeLaunchHistory(), FakeSuggestionDismissalSource()),
        settings = FakeSettingsRepository(),
        iconChoices = iconChoices,
        iconPacks = iconPacks,
    )

    private fun TestScope.started(
        iconChoices: PerAppIconChoiceRepository = IdleIconChoices,
        iconPacks: InstalledIconPackCatalog = IdleIconPacks,
        sheetNotifications: PopupNotificationsSource = PopupNotificationsSource.None,
    ): HomeViewModel = viewModel(iconChoices, iconPacks, sheetNotifications).also { viewModel ->
        backgroundScope.launch { viewModel.uiState.collect {} }
        runCurrent()
    }

    private fun HomeViewModel.options(): AppOptions? = (uiState.value as HomeUiState.Ready).optionsFor

    private fun shortcut(id: String, manifest: Boolean = true, rank: Int = 0) =
        AppShortcut(id, shortLabel = id, longLabel = "", rank = rank, isManifest = manifest, isEnabled = true)

    private class RecordingSheetNotifications : PopupNotificationsSource {
        val cards = MutableStateFlow<Map<Pair<String, Long>, List<RowNotification>>>(emptyMap())
        val requested = mutableListOf<Pair<String, Long>>()
        val calls = mutableListOf<String>()

        override fun notifications(packageName: String, profileSerial: Long): Flow<List<RowNotification>> {
            requested += packageName to profileSerial
            return cards.map { it[packageName to profileSerial].orEmpty() }
        }

        override fun open(key: String) {
            calls += "open:$key"
        }

        override fun dismiss(key: String) {
            calls += "dismiss:$key"
        }

        override fun dismissAll(keys: List<String>) {
            calls += "clear:${keys.joinToString(",")}"
        }

        override fun perform(key: String, actionId: String) {
            calls += "perform:$key:$actionId"
        }

        override fun reply(key: String, actionId: String, text: String): Boolean {
            calls += "reply:$key:$actionId:${text.length}"
            return true
        }
    }

    private fun withOwnEntry() {
        index.current.value = PreviewData.index.copy(
            sections = PreviewData.sections + AppSection("D", listOf(ownEntry)),
        )
    }

    private fun withPrivateVault() {
        index.current.value = PreviewData.index.copy(
            privateSpace = PrivateSpace(
                serial = PreviewData.PRIVATE_SERIAL,
                isLocked = false,
                isHiddenWhenLocked = null,
                entries = listOf(vault),
            ),
        )
    }

    @Test
    fun aLongPressOpensTheSheetWithTheEntrysHeaderAndNames() = runTest {
        val viewModel = started()

        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        val options = viewModel.options()!!
        assertEquals(maps, options.app)
        assertEquals("Maps", options.content.shownName)
        assertEquals(maps.systemLabel, options.content.systemLabel)
        assertFalse(options.content.isFavourite)
    }

    @Test
    fun sheetCardsFollowTheOpenEntryAndClearWhenClosedOrAccessIsOff() = runTest {
        val source = RecordingSheetNotifications()
        val card = RowNotification("private-key", "Title", "Body", 1L)
        source.cards.value = mapOf((maps.id.packageName to maps.id.profileSerial) to listOf(card))
        val viewModel = started(sheetNotifications = source)

        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
        runCurrent()
        assertEquals(listOf(card), viewModel.options()!!.content.activeNotifications)
        assertEquals(maps.id.packageName to maps.id.profileSerial, source.requested.last())

        val other = PreviewData.apps.first { it != maps }
        viewModel.onEvent(HomeEvent.AppOptionsRequested(other))
        runCurrent()
        assertTrue(viewModel.options()!!.content.activeNotifications.isEmpty())
        assertEquals(other.id.packageName to other.id.profileSerial, source.requested.last())

        viewModel.onEvent(HomeEvent.AppOptionsDismissed)
        runCurrent()
        assertTrue(viewModel.options() == null)

        notificationAccessGranted.value = false
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
        runCurrent()
        assertTrue(viewModel.options()!!.content.activeNotifications.isEmpty())
    }

    @Test
    fun appSheetNotificationEventsReachTheSharedNotificationSource() = runTest {
        val source = RecordingSheetNotifications()
        val viewModel = started(sheetNotifications = source)
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        val reply = AppPopupEvent.ReplyNotification("secret-key", "reply", "private reply")
        assertFalse(reply.toString().contains("private reply"))
        assertFalse(HomeEvent.AppSheetNotificationEvent(reply).toString().contains("secret-key"))
        viewModel.onEvent(AppPopupEvent.DismissNotification("key").toHomeEvent(maps)!!)
        viewModel.onEvent(AppPopupEvent.ClearNotifications(listOf("key", "other")).toHomeEvent(maps)!!)
        viewModel.onEvent(AppPopupEvent.NotificationAction("key", "open").toHomeEvent(maps)!!)
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
        viewModel.onEvent(reply.toHomeEvent(maps)!!)
        viewModel.onEvent(AppPopupEvent.OpenNotification("key").toHomeEvent(maps)!!)

        assertEquals(
            listOf("dismiss:key", "clear:key,other", "perform:key:open", "reply:secret-key:reply:13", "open:key"),
            source.calls,
        )
        assertNull(viewModel.options())
    }

    @Test
    fun theSheetOffersFoldersButNotPinningOrAnIconPickerYet() = runTest {
        val viewModel = started()

        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        val capabilities = viewModel.options()!!.content.capabilities
        assertTrue(capabilities.folders)
        assertFalse(capabilities.pinShortcuts)
        assertTrue(capabilities.changeIcon)
    }

    @Test
    fun iconChangesAreOffForTheOwnEntryAndPrivateSpaceAndOnForASystemApp() = runTest {
        val systemMaps = maps.copy(isSystemApp = true)
        index.current.value = PreviewData.index.copy(
            sections = PreviewData.sections.map { section ->
                section.copy(entries = section.entries.map { if (it == maps) systemMaps else it })
            } + AppSection("D", listOf(ownEntry)),
            privateSpace = PrivateSpace(
                serial = PreviewData.PRIVATE_SERIAL,
                isLocked = false,
                isHiddenWhenLocked = null,
                entries = listOf(vault),
            ),
        )
        val viewModel = started()

        viewModel.onEvent(HomeEvent.AppOptionsRequested(systemMaps))
        assertTrue(viewModel.options()!!.content.capabilities.changeIcon)

        viewModel.onEvent(HomeEvent.AppOptionsRequested(ownEntry))
        assertFalse(viewModel.options()!!.content.capabilities.changeIcon)

        viewModel.onEvent(HomeEvent.AppOptionsRequested(vault))
        assertFalse(viewModel.options()!!.content.capabilities.changeIcon)
    }

    @Test
    fun addingAndRemovingAFavouriteWritesToTheLibraryAndTheSheetFollows() = runTest {
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        viewModel.onEvent(HomeEvent.AddFavourite(maps))
        assertEquals(listOf(maps), library.added)
        assertTrue(viewModel.options()!!.content.isFavourite)

        viewModel.onEvent(HomeEvent.RemoveFavourite(maps))
        assertEquals(listOf(maps), library.removed)
        assertFalse(viewModel.options()!!.content.isFavourite)
    }

    @Test
    fun renamingWritesTheLabelAndAnEmptyLabelResetsTheName() = runTest {
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        viewModel.onEvent(HomeEvent.Rename(maps, "Karty"))
        viewModel.onEvent(HomeEvent.Rename(maps, ""))

        assertEquals(listOf(maps to "Karty", maps to ""), library.renamed)
        assertEquals(maps, viewModel.options()!!.app)
    }

    @Test
    fun hidingWritesTheLevelAndOffersUndoWhichReturnsThePreviousLevel() = runTest {
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        viewModel.onEvent(HomeEvent.Hide(maps, HiddenLevel.SearchOnly))

        assertEquals(listOf(maps to HiddenLevel.SearchOnly), library.hidden)
        assertEquals(
            OptionsNotice.VisibilityChanged(HiddenLevel.SearchOnly, previous = HiddenLevel.Shown),
            viewModel.options()!!.notice,
        )

        viewModel.onEvent(HomeEvent.OptionsUndone)

        assertEquals(maps to HiddenLevel.Shown, library.hidden.last())
        assertNull(viewModel.options()!!.notice)
    }

    @Test
    fun dismissingTheNoticeClearsItAndKeepsTheSheet() = runTest {
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
        viewModel.onEvent(HomeEvent.Hide(maps, HiddenLevel.Never))

        viewModel.onEvent(HomeEvent.OptionsNoticeDismissed)

        assertNull(viewModel.options()!!.notice)
        assertEquals(maps, viewModel.options()!!.app)
    }

    @Test
    fun appInfoOpensTheSystemPageAndClosesTheSheet() = runTest {
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        viewModel.onEvent(HomeEvent.AppInfoRequested(maps))

        assertEquals(listOf(maps.id), launcher.infoOpened)
        assertNull(viewModel.options())
    }

    @Test
    fun uninstallAsksTheSystemInTheEntrysProfileAndClosesTheSheet() = runTest {
        val teams = PreviewData.apps.first { it.label == "Teams" }
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(teams))

        viewModel.onEvent(HomeEvent.UninstallRequested(teams))

        assertEquals(listOf(teams.id), launcher.uninstalled)
        assertEquals(PreviewData.WORK_SERIAL, launcher.uninstalled.single().profileSerial)
        assertNull(viewModel.options())
    }

    @Test
    fun anUninstallTheSystemCannotShowKeepsTheSheetWithAFailedNotice() = runTest {
        launcher.canUninstall = false
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        viewModel.onEvent(HomeEvent.UninstallRequested(maps))

        assertEquals(OptionsNotice.ActionFailed, viewModel.options()!!.notice)
    }

    @Test
    fun anUpdatedSystemAppCanHaveItsUpdatesUninstalled() = runTest {
        val updated = maps.copy(isSystemApp = true, isUpdatedSystemApp = true)
        index.current.value = PreviewData.index.copy(
            sections = PreviewData.sections.map { section ->
                section.copy(entries = section.entries.map { if (it == maps) updated else it })
            },
        )
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(updated))

        viewModel.onEvent(HomeEvent.UninstallRequested(updated))

        assertEquals(listOf(updated.id), launcher.uninstalled)
    }

    @Test
    fun aSystemAppIsNeverUninstalled() = runTest {
        val systemMaps = maps.copy(isSystemApp = true)
        index.current.value = PreviewData.index.copy(
            sections = PreviewData.sections.map { section ->
                section.copy(entries = section.entries.map { if (it == maps) systemMaps else it })
            },
        )
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(systemMaps))

        viewModel.onEvent(HomeEvent.UninstallRequested(systemMaps))

        assertTrue(launcher.uninstalled.isEmpty())
    }

    @Test
    fun theShortcutsOfTheEntryAreReadWithTheHomeRoleAndStartedByTheirId() = runTest {
        shortcuts.shortcuts = listOf(shortcut("compose"), shortcut("search", manifest = false))
        val viewModel = started()

        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        assertEquals(listOf(maps.id), shortcuts.reads)
        val content = viewModel.options()!!.content
        assertTrue(content.isHome)
        assertEquals(listOf("compose", "search"), content.shortcuts.map { it.id })
        assertEquals(listOf(true, false), content.shortcuts.map { it.manifest })

        viewModel.onEvent(HomeEvent.ShortcutLaunchRequested(maps, "compose"))

        assertEquals(listOf(maps.id to "compose"), shortcuts.started)
        assertNull(viewModel.options())
    }

    @Test
    fun withoutTheHomeRoleNoShortcutIsReadAndTheSheetSaysSo() = runTest {
        homeRole.value = false
        shortcuts.shortcuts = listOf(shortcut("compose"))
        val viewModel = started()

        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        assertTrue(shortcuts.reads.isEmpty())
        val content = viewModel.options()!!.content
        assertFalse(content.isHome)
        assertTrue(content.shortcuts.isEmpty())
    }

    @Test
    fun aShortcutThatCannotStartKeepsTheSheetWithAFailedNotice() = runTest {
        shortcuts.canStart = false
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        viewModel.onEvent(HomeEvent.ShortcutLaunchRequested(maps, "gone"))

        assertEquals(OptionsNotice.ActionFailed, viewModel.options()!!.notice)
    }

    @Test
    fun aSlowShortcutReadOpensTheSheetWithoutThemAndAddsThemWhenTheyArrive() = runTest {
        shortcuts.shortcuts = listOf(shortcut("compose"))
        shortcuts.readDelayMillis = SLOW_READ_MILLIS
        val viewModel = started()

        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
        assertNull(viewModel.options())

        advanceTimeBy(SHORTCUT_WAIT_MILLIS + 1)
        runCurrent()
        assertTrue(viewModel.options()!!.content.shortcuts.isEmpty())

        advanceTimeBy(SLOW_READ_MILLIS)
        runCurrent()
        assertEquals(listOf("compose"), viewModel.options()!!.content.shortcuts.map { it.id })
    }

    @Test
    fun aFastShortcutReadOpensTheSheetWithAllContentAtOnce() = runTest {
        shortcuts.shortcuts = listOf(shortcut("compose"))
        shortcuts.readDelayMillis = SHORTCUT_WAIT_MILLIS - 1
        val viewModel = started()

        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
        advanceTimeBy(SHORTCUT_WAIT_MILLIS)
        runCurrent()

        assertEquals(listOf("compose"), viewModel.options()!!.content.shortcuts.map { it.id })
    }

    @Test
    fun closingTheSheetBeforeASlowReadEndsKeepsItClosed() = runTest {
        shortcuts.readDelayMillis = SLOW_READ_MILLIS
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        viewModel.onEvent(HomeEvent.AppOptionsDismissed)
        advanceTimeBy(SLOW_READ_MILLIS * 2)
        runCurrent()

        assertNull(viewModel.options())
    }

    @Test
    fun aPrivateAppsShortcutsAreListedAndItsNameStaysOutOfTheStateText() = runTest {
        withPrivateVault()
        shortcuts.shortcuts = listOf(shortcut("compose"))
        val viewModel = started()

        viewModel.onEvent(HomeEvent.AppOptionsRequested(vault))

        val content = viewModel.options()!!.content
        assertEquals(ProfileKind.Private, content.profile)
        assertEquals(listOf("compose"), content.shortcuts.map { it.id })
        assertFalse(viewModel.options()!!.toString().contains("Vault"))
    }

    @Test
    fun theOwnEntrysSheetCarriesItsPackageSoTheSheetLeavesOutRenameHideAndUninstall() = runTest {
        withOwnEntry()
        val viewModel = started()

        viewModel.onEvent(HomeEvent.AppOptionsRequested(ownEntry))

        assertEquals(OWN_PACKAGE, viewModel.options()!!.content.packageName)
    }

    @Test
    fun theOwnEntryIsNotHiddenRenamedOrUninstalledEvenWhenAnEventAsks() = runTest {
        withOwnEntry()
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(ownEntry))

        viewModel.onEvent(HomeEvent.Hide(ownEntry, HiddenLevel.Never))
        viewModel.onEvent(HomeEvent.Rename(ownEntry, "Other"))
        viewModel.onEvent(HomeEvent.UninstallRequested(ownEntry))

        assertTrue(library.hidden.isEmpty())
        assertTrue(library.renamed.isEmpty())
        assertTrue(launcher.uninstalled.isEmpty())
        assertNull(viewModel.options()!!.notice)
    }

    @Test
    fun thePickerListsPacksFromTheCatalogAndAChoiceIsStored() = runTest {
        val choices = RecordingIconChoices()
        val packs = FakeIconPacks()
        val viewModel = started(iconChoices = choices, iconPacks = packs)

        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        assertEquals(
            listOf(IconPickerModel.Pack("example.pack", "Sample icons", themed = false, drawableName = "inbox")),
            viewModel.options()!!.content.iconPicker.packs,
        )

        val symbol = AppPopupEvent.ChooseIcon(IconChoice.Symbol("home")).toHomeEvent(maps)
        viewModel.onEvent(symbol!!)
        runCurrent()
        assertEquals(listOf(maps.id to PerAppIconChoice.BundledSymbol("home")), choices.set)

        val pack = AppPopupEvent.ChooseIcon(IconChoice.Pack("example.pack", "inbox", themed = true)).toHomeEvent(maps)
        viewModel.onEvent(pack!!)
        runCurrent()
        assertEquals(
            PerAppIconChoice.PackDrawable("example.pack", "inbox", loads = true, themed = true),
            choices.set.last().second,
        )

        val monogram = AppPopupEvent.ChooseIcon(IconChoice.Monogram("ab")).toHomeEvent(maps)
        viewModel.onEvent(monogram!!)
        runCurrent()
        assertEquals(PerAppIconChoice.Monogram("AB"), choices.set.last().second)

        viewModel.onEvent(AppPopupEvent.ChooseIcon(IconChoice.System).toHomeEvent(maps)!!)
        runCurrent()
        assertEquals(listOf(maps.id), choices.cleared)
    }

    @Test
    fun launchingFromTheSheetClosesItAndOpensTheApp() = runTest {
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))

        assertNull(viewModel.options())
        assertEquals(listOf(maps.id), launcher.launched.map { it.first })
    }

    @Test
    fun anAppThatLeavesTheIndexClosesItsSheet() = runTest {
        val viewModel = started()
        viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))

        index.current.value = PreviewData.index.copy(
            sections = PreviewData.sections.map { section -> section.copy(entries = section.entries - maps) },
        )

        assertNull(viewModel.options())
    }

    private class RecordingIconChoices : PerAppIconChoiceRepository {
        val set = mutableListOf<Pair<AppEntryId, PerAppIconChoice>>()
        val cleared = mutableListOf<AppEntryId>()
        override val choices = MutableStateFlow<Map<AppEntryId, PerAppIconChoice>>(emptyMap())

        override suspend fun setChoice(id: AppEntryId, choice: PerAppIconChoice) {
            set += id to choice
            choices.value = choices.value + (id to choice)
        }

        override suspend fun clearChoice(id: AppEntryId) {
            cleared += id
            choices.value = choices.value - id
        }
    }

    private class FakeIconPacks : InstalledIconPackCatalog {
        override val installedIconPacks = MutableStateFlow(
            listOf(InstalledIconPackOption("example.pack", "Sample icons", themed = false)),
        )

        override suspend fun refreshCatalog() = Unit

        override suspend fun previewIcon(packageName: String): Drawable? = null

        override suspend fun previewDrawableName(packageName: String): String? =
            if (packageName == "example.pack") "inbox" else null
    }

    private companion object {
        const val OWN_PACKAGE = "dev.sebesta.dastlauncher"
        const val SHORTCUT_WAIT_MILLIS = 150L
        const val SLOW_READ_MILLIS = 400L
    }
}
