package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.data.media.MediaPlaybackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [GlanceMediaVisibility] over the media playback repository: the card flow says whether a card shows, and
 * hiding goes through the repository's own hide, exactly like the media card's overflow menu, and showing
 * again clears that hidden state in the repository, so the card returns at once.
 */
@Singleton
internal class RepositoryGlanceMediaVisibility @Inject constructor(
    private val repository: MediaPlaybackRepository,
) : GlanceMediaVisibility {
    override val isCardShown: Flow<Boolean> = repository.card.map { it != null }

    override fun hideCard() = repository.hideCard()

    override fun showCard() = repository.showCard()
}
