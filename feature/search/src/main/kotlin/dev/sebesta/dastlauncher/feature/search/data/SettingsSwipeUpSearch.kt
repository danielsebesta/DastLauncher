package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Reads and writes the swipe-up row of the gesture bindings, the setting the gestures page already keeps. */
internal class SettingsSwipeUpSearch @Inject constructor(
    private val settings: SettingsRepository,
) : SwipeUpSearch {
    override val opensSearch: Flow<Boolean> = settings.gestures
        .map { it.swipeUp == GestureAction.OpenSearch }
        .distinctUntilChanged()

    override suspend fun setOpensSearch(on: Boolean) {
        val current = settings.gestures.first()
        val action = if (on) GestureAction.OpenSearch else GestureAction.Nothing
        if (current.swipeUp == action) return
        settings.setGestures(current.with(ConfigurableGesture.SwipeUp, action))
    }
}
