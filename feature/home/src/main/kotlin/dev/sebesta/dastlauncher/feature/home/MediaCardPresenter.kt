package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.data.media.MediaCardContent
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardMotion

/**
 * Turns the repository's card stream into [HomeMediaCard]s with the expressive motion the change calls for
 * (spec 2.6 rule 27): appearing on first show, track-change on a new track or session, collapsing on hide.
 */
internal class MediaCardPresenter {
    private var lastContent: MediaCardContent? = null
    private var collapsed: HomeMediaCard? = null

    fun present(content: MediaCardContent?): HomeMediaCard? {
        if (content == null) return collapse()
        collapsed = null
        val previous = lastContent
        lastContent = content
        val motion = when {
            previous == null -> MediaCardMotion.Appearing

            previous.track != content.track || previous.packageName != content.packageName ->
                MediaCardMotion.ChangingTrack

            else -> MediaCardMotion.Stable
        }
        return HomeMediaCard(content, motion)
    }

    private fun collapse(): HomeMediaCard? {
        collapsed?.let { return it }
        val last = lastContent ?: return null
        lastContent = null
        return HomeMediaCard(last, MediaCardMotion.Collapsing).also { collapsed = it }
    }
}
