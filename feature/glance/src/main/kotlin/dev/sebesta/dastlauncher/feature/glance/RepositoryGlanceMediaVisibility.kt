package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.data.media.MediaPlaybackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class RepositoryGlanceMediaVisibility @Inject constructor(
    private val repository: MediaPlaybackRepository,
) : GlanceMediaVisibility {
    override val isCardShown: Flow<Boolean> = repository.card.map { it != null }

    override fun hideCard() = repository.hideCard()

    override fun showCard() = repository.showCard()
}
