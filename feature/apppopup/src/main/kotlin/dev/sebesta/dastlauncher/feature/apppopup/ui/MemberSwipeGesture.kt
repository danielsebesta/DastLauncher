package dev.sebesta.dastlauncher.feature.apppopup.ui

import dev.sebesta.dastlauncher.core.ui.rail.TickStrength
import dev.sebesta.dastlauncher.core.ui.swipe.RowSwipeRule

internal class MemberSwipeGesture(
    private val opensPopup: Boolean,
    private val distances: MemberSwipeDistances,
    private val feedback: MemberSwipeFeedback,
) {
    private var armed = false

    fun moved(travel: Float) {
        val pull = RowSwipeRule.pull(travel, distances.slop)
        val nowArmed = if (opensPopup) {
            RowSwipeRule.popupArmed(pull, armed, distances.popup, distances.slop)
        } else {
            RowSwipeRule.armed(pull, distances.arm)
        }
        if (!(opensPopup && armed)) feedback.follow(pull)
        if (nowArmed != armed) {
            armed = nowArmed
            if (nowArmed) arm() else disarm()
        }
    }

    fun lifted() {
        when {
            armed && opensPopup -> feedback.releasePopup()

            armed -> {
                feedback.settle()
                feedback.openSheet()
            }

            else -> feedback.settle()
        }
        armed = false
    }

    fun cancelled() {
        if (armed && opensPopup) feedback.foldPopup()
        armed = false
        feedback.settle()
    }

    private fun arm() {
        if (opensPopup) {
            feedback.tick(TickStrength.Letter)
            feedback.settle()
            feedback.openPopup()
        } else {
            feedback.tick(TickStrength.Boundary)
        }
    }

    private fun disarm() {
        if (opensPopup) feedback.foldPopup() else feedback.tick(TickStrength.Letter)
    }
}
