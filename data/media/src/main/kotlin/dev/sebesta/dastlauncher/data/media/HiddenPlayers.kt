package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.ProfileKind

internal class HiddenPlayers {
    private val profileOf = mutableMapOf<String, ProfileKind>()

    fun sessionEnded(state: SessionState) {
        val player = state.controller.packageName
        if (state.locallyHidden) profileOf[player] = state.profileKind else profileOf.remove(player)
    }

    fun takeHiding(player: String): CardHiding? = profileOf.remove(player)?.let { CardHiding.UntilPlayedAgain }

    fun forgetProfiles(unavailable: (ProfileKind) -> Boolean) {
        profileOf.values.removeAll(unavailable)
    }

    fun clear() = profileOf.clear()
}
