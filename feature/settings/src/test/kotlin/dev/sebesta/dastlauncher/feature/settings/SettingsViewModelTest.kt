package dev.sebesta.dastlauncher.feature.settings

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.settings.CustomFont
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeLauncherSettingsStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeCustomFontStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeGlancePreferences
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeGlobalIconPackSettings
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeHomeRoleRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeInstallSource
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeLockServiceStatus
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeNotificationAccess
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeNotificationRules
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSearchOptionPreferences
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsStrings
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeWebEngineRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeLibraryStore
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.entry
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.readyIndex
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfile

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings = FakeSettingsRepository()
    private val webEngines = FakeWebEngineRepository()
    private val searchOptions = FakeSearchOptionPreferences()
    private val homeRole = FakeHomeRoleRepository(isHomeAppOnDevice = true)
    private val lockStatus = FakeLockServiceStatus()
    private val notificationAccess = FakeNotificationAccess()
    private val launcherSettings = FakeLauncherSettingsStore()
    private val iconPackSettings = FakeGlobalIconPackSettings()
    private val glancePreferences = FakeGlancePreferences()

    private fun viewModel(
        sdk: Int = 0,
        savedState: SavedStateHandle = SavedStateHandle(),
        appIndex: AppIndexRepository = FakeAppIndexRepository(),
    ) = SettingsViewModel(
        settings = settings,
        webEngines = webEngines,
        searchOptions = searchOptions,
        homeRole = homeRole,
        appIndex = appIndex,
        lockStatus = lockStatus,
        notificationAccess = notificationAccess,
        installSource = FakeInstallSource(),
        launcherSettings = launcherSettings,
        appVersion = FakeAppVersionSource(VERSION),
        iconPackSettings = iconPackSettings,
        strings = FakeSettingsStrings(),
        glancePreferences = glancePreferences,
        customFonts = FakeCustomFontStore(),
        deviceSdk = DeviceSdk { sdk },
        savedState = savedState,
        notificationRules = FakeNotificationRules(),
        library = FakeLibraryStore(),
    )

    @Test
    fun opensOnTheRootWithTheStoredValues() = runTest {
        settings.setTheme(ThemeMode.Dark)
        settings.setThumbSide(ThumbSide.Left)
        webEngines.select("seznam")

        viewModel().uiState.test {
            val state = awaitItem()
            assertEquals(SettingsPage.Root, state.page)
            assertEquals(ThemeMode.Dark, state.appearance.theme)
            assertEquals(ThumbSide.Left, state.home.thumbSide)
            assertEquals("seznam", state.webEngineId)
            assertEquals(VERSION, state.appVersion)
            assertTrue(state.isHomeApp)
            assertEquals(false, state.isLoading)
        }
    }

    @Test
    fun installedPacksAreListedAndTheGlobalChoiceIsStored() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            val initial = awaitItem()
            assertEquals(emptyList<String>(), initial.selectedIconPacks)
            assertEquals(2, initial.installedIconPacks.size)

            viewModel.onEvent(SettingsEvent.IconPackSelected("org.example.themed"))

            assertEquals(listOf("org.example.themed"), awaitItem().selectedIconPacks)
            assertEquals(listOf("org.example.themed"), iconPackSettings.selectedValue)
        }
    }

    @Test
    fun beforeTheFirstReadTheRowsAreStillLoading() {
        assertEquals(true, viewModel().uiState.value.isLoading)
    }

    @Test
    fun theOpenPageAndQueryAreRestoredFromTheSavedState() = runTest {
        val savedState = SavedStateHandle(
            mapOf("settings.page" to "Gestures", "settings.query" to "wall"),
        )
        val viewModel = viewModel(savedState = savedState)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(SettingsPage.Gestures, state.page)
            assertEquals("wall", state.searchQuery)
        }
    }

    @Test
    fun openingASectionShowsItAndBackReturnsToTheRoot() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(SettingsEvent.PageOpened(SettingsPage.Theme))
            assertEquals(SettingsPage.Theme, awaitItem().page)

            viewModel.onEvent(SettingsEvent.PageClosed)
            assertEquals(SettingsPage.Root, awaitItem().page)
        }
    }

    @Test
    fun theHiddenAppsPageCountsItsEntriesAndBackReturnsToTheHomeScreenPage() = runTest {
        val index = readyIndex(
            entry("com.example.banking", "Banking").copy(hiddenLevel = HiddenLevel.Never),
            entry("com.example.diary", "Diary", kind = ProfileKind.Private).copy(hiddenLevel = HiddenLevel.Never),
            entry("com.example.maps", "Maps"),
        )
        val viewModel = viewModel(appIndex = FakeAppIndexRepository(index))
        viewModel.uiState.test {
            assertEquals(1, awaitItem().hiddenAppCount)

            viewModel.onEvent(SettingsEvent.PageOpened(SettingsPage.HiddenApps))
            assertEquals(SettingsPage.HiddenApps, awaitItem().page)

            viewModel.onEvent(SettingsEvent.PageClosed)
            assertEquals(SettingsPage.Home, awaitItem().page)
        }
    }

    @Test
    fun undoRestoresOnlyTheLatestAppearanceChangeAndIgnoresRepeatSelections() = runTest {
        val model = viewModel()
        model.uiState.test {
            awaitItem()
            model.onEvent(SettingsEvent.PageOpened(SettingsPage.Theme))
            model.onEvent(SettingsEvent.ThemeSelected(ThemeMode.Dark))
            model.onEvent(SettingsEvent.ListDensitySelected(ListDensity.Large))
            model.onEvent(SettingsEvent.ListDensitySelected(ListDensity.Large))
            advanceUntilIdle()
            assertTrue(model.uiState.value.canUndoAppearance)

            model.onEvent(SettingsEvent.UndoAppearance)
            advanceUntilIdle()
            assertEquals(ListDensity.Normal, model.uiState.value.appearance.listDensity)
            assertEquals(ThemeMode.Dark, model.uiState.value.appearance.theme)
            assertEquals(false, model.uiState.value.canUndoAppearance)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun undoCannotOverwriteAnExternalChange() = runTest {
        val model = viewModel()
        model.onEvent(SettingsEvent.WallpaperDimChanged(40))
        advanceUntilIdle()
        settings.setWallpaperDim(65)
        model.onEvent(SettingsEvent.UndoAppearance)
        advanceUntilIdle()
        assertEquals(65, settings.appearance.value.homeDimPercent)
    }

    @Test
    fun undoRestoresFallbackPacksAndFontSelection() = runTest {
        val model = viewModel()
        val original = listOf("pack.one", "pack.two")
        iconPackSettings.selectAll(original)
        model.onEvent(SettingsEvent.IconPackSelected("pack.three"))
        model.onEvent(SettingsEvent.UndoAppearance)
        advanceUntilIdle()
        assertEquals(original, iconPackSettings.selectedValue)

        val custom = CustomFont("font-1", "Example")
        settings.setCustomFont(custom)
        model.onEvent(SettingsEvent.FontSelected(LauncherFont.System))
        model.onEvent(SettingsEvent.UndoAppearance)
        advanceUntilIdle()
        assertEquals(custom, settings.appearance.value.customFont)
        assertEquals(LauncherFont.Allo, settings.appearance.value.font)
    }

    @Test
    fun densitySampleStartsWithPinnedAppsAndFillsFromTheVisibleList() {
        val camera = entry("camera", "Camera")
        val chat = entry("chat", "Chat")
        val maps = entry("maps", "Maps")
        val music = entry("music", "Music")
        val favourites = listOf(
            FavouriteItem.App(AppKey("music", "music.Main", LibraryProfile.Personal)),
            FavouriteItem.App(AppKey("chat", "chat.Main", LibraryProfile.Personal)),
        )

        val sample = readyIndex(camera, chat, maps, music).appearanceSample(favourites)

        assertEquals(listOf(music, chat, camera), sample)
    }

    @Test
    fun densitySampleDoesNotExposePrivateOrHiddenApps() = runTest {
        val visible = entry("com.example.visible", "Visible")
        val index = readyIndex(
            entry("com.example.hidden", "Hidden").copy(hiddenLevel = HiddenLevel.SearchOnly),
            entry("com.example.private", "Private", kind = ProfileKind.Private),
            entry("com.example.work", "Work", kind = ProfileKind.Work),
            visible,
        )
        viewModel(appIndex = FakeAppIndexRepository(index)).uiState.test {
            assertEquals(listOf(visible), awaitItem().sampleApps)
        }
    }

    @Test
    fun everyAppearanceChoiceIsStored() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(SettingsEvent.ThemeSelected(ThemeMode.Light))
            assertEquals(ThemeMode.Light, awaitItem().appearance.theme)

            viewModel.onEvent(SettingsEvent.PitchBlackChanged(on = true))
            assertEquals(true, awaitItem().appearance.pitchBlack)

            viewModel.onEvent(SettingsEvent.WallpaperDimChanged(percent = 40))
            assertEquals(40, awaitItem().appearance.homeDimPercent)

            viewModel.onEvent(SettingsEvent.IconShapeSelected(AppIconShape.Squircle))
            assertEquals(AppIconShape.Squircle, awaitItem().appearance.iconShape)

            viewModel.onEvent(SettingsEvent.FontSelected(LauncherFont.PlusJakartaSans))
            assertEquals(LauncherFont.PlusJakartaSans, awaitItem().appearance.font)
        }
    }

    @Test
    fun choosingAnotherFontKeepsTheImportedFileOffered() = runTest {
        val inter = CustomFont("font-1", "Inter")
        settings.setCustomFont(inter)
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(SettingsEvent.FontSelected(LauncherFont.PlusJakartaSans))
            val compared = expectMostRecentItem().appearance
            assertEquals(null, compared.customFont)
            assertEquals(inter, compared.importedFont)

            viewModel.onEvent(SettingsEvent.CustomFontSelected)
            assertEquals(inter, awaitItem().appearance.customFont)

            viewModel.onEvent(SettingsEvent.CustomFontRemoved)
            assertEquals(null, awaitItem().appearance.importedFont)
        }
    }

    @Test
    fun everyHomeChoiceIsStored() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(SettingsEvent.ThumbSideSelected(ThumbSide.Left))
            assertEquals(ThumbSide.Left, awaitItem().home.thumbSide)

            viewModel.onEvent(SettingsEvent.ShowFavouriteLabelsChanged(on = false))
            assertEquals(false, awaitItem().home.showFavouriteLabels)

            viewModel.onEvent(SettingsEvent.ShowRailChanged(on = false))
            assertEquals(false, awaitItem().home.showRail)

            val look = RailLook(letterSp = 21, spacingPercent = 40)
            viewModel.onEvent(SettingsEvent.RailLookChanged(look))
            assertEquals(look, awaitItem().home.railLook)

            viewModel.onEvent(SettingsEvent.ShowRailLettersOnHomeChanged(on = false))
            assertEquals(false, awaitItem().home.showRailLettersOnHome)

            viewModel.onEvent(SettingsEvent.TickPerLetterChanged(on = false))
            assertEquals(false, awaitItem().home.tickPerLetter)

            viewModel.onEvent(SettingsEvent.ShowSuggestionsChanged(on = false))
            assertEquals(false, awaitItem().home.showSuggestions)

            viewModel.onEvent(SettingsEvent.SortWithinSectionByUsageChanged(on = true))
            assertEquals(true, awaitItem().home.sortWithinSectionByUsage)
        }
    }

    @Test
    fun theTapActionRowsWriteToTheGlancePreferences() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(SettingsEvent.ClockTapActionSelected(GlanceTapAction.OpenSearch))
            viewModel.onEvent(SettingsEvent.DateTapActionSelected(GlanceTapAction.Nothing))
            runCurrent()

            assertEquals(GlanceTapAction.OpenSearch, glancePreferences.clockTapAction)
            assertEquals(GlanceTapAction.Nothing, glancePreferences.dateTapAction)
        }
    }

    @Test
    fun theWebEngineIsChosenThroughTheSearchStore() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(SettingsEvent.WebEngineSelected("brave"))

            assertEquals("brave", awaitItem().webEngineId)
        }
    }

    @Test
    fun resumingReadsTheHomeRoleAgain() = runTest {
        homeRole.isHomeAppOnDevice = false
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertTrue(awaitItem().isHomeApp)

            viewModel.onEvent(SettingsEvent.Resumed)
            advanceUntilIdle()

            assertEquals(false, awaitItem().isHomeApp)
        }
    }

    @Test
    fun theRowsThatLeaveSettingsChangeNothingInStorage() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(SettingsEvent.OpenHomeSettingsRequested)
            viewModel.onEvent(SettingsEvent.OpenAppInfoRequested)
            viewModel.onEvent(SettingsEvent.OpenLinkRequested(SettingsLink.Licence))
            advanceUntilIdle()

            expectNoEvents()
        }
    }

    private companion object {
        const val VERSION = "0.1.0"
    }

    @Test
    fun aGestureChoiceIsStoredAndShown() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(
                SettingsEvent.GestureActionSelected(ConfigurableGesture.SwipeDown, GestureAction.LockScreen),
            )

            assertEquals(GestureAction.LockScreen, awaitItem().gestures.swipeDown)
            assertEquals(GestureBindings.Defaults.swipeUp, settings.gestures.value.swipeUp)
        }
    }

    @Test
    fun resettingGesturesRestoresEveryDefault() = runTest {
        settings.setGestures(GestureBindings.Defaults.with(ConfigurableGesture.SwipeUp, GestureAction.Nothing))
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(SettingsEvent.GesturesResetRequested)

            assertEquals(GestureBindings.Defaults, awaitItem().gestures)
        }
    }

    @Test
    fun theLockServiceStateIsReadAgainOnResume() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(false, awaitItem().lockServiceEnabled)

            lockStatus.enabled = true
            viewModel.onEvent(SettingsEvent.Resumed)

            assertEquals(true, awaitItem().lockServiceEnabled)
        }
    }

    @Test
    fun theNotificationAccessStateIsReadAgainOnResume() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(false, awaitItem().notificationAccessGranted)

            notificationAccess.grantedState.value = true
            viewModel.onEvent(SettingsEvent.Resumed)

            assertEquals(true, awaitItem().notificationAccessGranted)
            assertEquals(1, notificationAccess.refreshes)
        }
    }

    @Test
    fun thePrivateSpaceRowsAppearOnlyOnAndroid15AndUp() = runTest {
        viewModel(sdk = 34).uiState.test {
            val state = awaitItem()
            assertEquals(false, state.privateSpaceSupported)
            assertEquals(false, state.privateSpaceHideSwitchShown)
        }
        viewModel(sdk = 35).uiState.test {
            val state = awaitItem()
            assertEquals(true, state.privateSpaceSupported)
            assertEquals(true, state.privateSpaceHideSwitchShown)
        }
        viewModel(sdk = 36).uiState.test {
            val state = awaitItem()
            assertEquals(true, state.privateSpaceSupported)
            assertEquals(false, state.privateSpaceHideSwitchShown)
        }
    }

    @Test
    fun thePrivateSpaceHideSwitchIsStored() = runTest {
        val viewModel = viewModel(sdk = 35)
        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(SettingsEvent.PrivateSpaceHideWhenLockedChanged(true))

            assertEquals(true, awaitItem().home.privateSpaceHideWhenLocked)
        }
    }

    @Test
    fun theDoNotDisturbSwitchIsStoredAndShown() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(true, awaitItem().respectDoNotDisturb)

            viewModel.onEvent(SettingsEvent.RespectDoNotDisturbChanged(false))
            advanceUntilIdle()

            assertEquals(false, awaitItem().respectDoNotDisturb)
            assertEquals(false, launcherSettings.respectState.value)
        }
    }

    @Test
    fun theSearchSwitchesWriteToTheStoreTheSearchMenuReads() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(SettingsEvent.SearchContactsChanged(false))
        viewModel.onEvent(SettingsEvent.SearchSuggestionsChanged(false))
        viewModel.onEvent(SettingsEvent.SearchCalculatorChanged(false))
        advanceUntilIdle()

        assertEquals(false, searchOptions.contacts.value)
        assertEquals(false, searchOptions.emptyFieldSuggestions.value)
        assertEquals(false, searchOptions.calculator.value)
    }
}
