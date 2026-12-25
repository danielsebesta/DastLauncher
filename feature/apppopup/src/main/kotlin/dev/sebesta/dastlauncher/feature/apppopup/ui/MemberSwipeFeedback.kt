package dev.sebesta.dastlauncher.feature.apppopup.ui

import dev.sebesta.dastlauncher.core.ui.rail.TickStrength

internal interface MemberSwipeFeedback {
    fun follow(pull: Float)

    fun settle()

    fun tick(strength: TickStrength)

    fun openPopup()

    fun releasePopup()

    fun foldPopup()

    fun openSheet()
}
