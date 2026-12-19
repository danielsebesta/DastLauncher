package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Home's settings as the stored settings hold them, from both settings stores: the home-at-rest choices, dim
 * included, in `:core:datastore` and the rail choices in `:data:settings`. A change applies while home is on
 * screen.
 */
@Singleton
internal class StoredHomePreferencesSource @Inject constructor(
    store: HomeSettingsStore,
    settings: SettingsRepository,
) : HomePreferencesSource {
    override val preferences: Flow<HomePreferences> = combine(
        store.settings,
        settings.home,
        settings.appearance,
    ) { stored, home, appearance ->
        HomePreferences(
            thumbSide = home.thumbSide,
            tickPerLetter = home.tickPerLetter,
            showAlphabetOnHome = stored.showAlphabetOnHome,
            homeDimPercent = stored.homeDimPercent,
            dastButton = home.dastButton,
            showRail = home.showRail,
            showFavouriteLabels = home.showFavouriteLabels,
            showSuggestions = home.showSuggestions,
            sortWithinSectionByUsage = home.sortWithinSectionByUsage,
            blockOffsetDp = home.blockOffsetDp,
            statusBarVisible = !home.hideStatusBar,
            privateSpaceHideWhenLocked = home.privateSpaceHideWhenLocked,
            themedIcons = appearance.themedIcons,
            deriveGlyph = appearance.iconTweaks.deriveGlyph,
        )
    }
}
