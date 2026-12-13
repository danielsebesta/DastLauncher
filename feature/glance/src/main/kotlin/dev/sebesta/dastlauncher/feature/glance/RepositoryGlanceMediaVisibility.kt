package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.data.media.MediaPlaybackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [GlanceMediaVisibility] over the media playback repository: the card flow says whether a card shows, and
 * hiding goes through the repository's own hide, exactly like the media card's overflow menu.
 *
 * Showing again has no repository call yet: `MediaPlaybackRepository` can hide the card for the current track
 * but cannot unhide it, so [showCard] only matters once the repository grows a show operation (see the pull
 * request's merge notes). Until then a card hidden from the header returns on the next track, as one hidden
 * from its own overflow menu does.
 */
@Singleton
internal class RepositoryGlanceMediaVisibility @Inject constructor(
    private val repository: MediaPlaybackRepository,
) : GlanceMediaVisibility {
    override val isCardShown: Flow<Boolean> = repository.card.map { it != null }

    override fun hideCard() = repository.hideCard()

    override fun showCard() = Unit
}
