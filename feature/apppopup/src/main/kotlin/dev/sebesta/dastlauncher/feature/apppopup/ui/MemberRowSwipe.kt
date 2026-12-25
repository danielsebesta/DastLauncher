package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Stable
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import dev.sebesta.dastlauncher.core.ui.rail.RailHaptics
import dev.sebesta.dastlauncher.core.ui.rail.TickStrength
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Stable
internal class MemberRowSwipe(private val scope: CoroutineScope) : MemberSwipeFeedback {
    private val offset = Animatable(0f)

    val shift: Float
        get() = offset.value

    var coordinates: LayoutCoordinates? = null
    var direction = 1f
    var memberId = ""
    var reducedMotion = false
    var spec: AnimationSpec<Float> = spring()
    var haptics = RailHaptics {}
    var onEvent: (AppPopupEvent) -> Unit = {}

    fun anchor(): RowAnchor? = coordinates?.takeIf { it.isAttached }?.boundsInWindow()?.let {
        RowAnchor(it.left.roundToInt(), it.top.roundToInt(), it.right.roundToInt(), it.bottom.roundToInt())
    }

    fun openPopup(held: Boolean) {
        anchor()?.let { onEvent(AppPopupEvent.OpenMemberPopup(memberId, it, held)) }
    }

    override fun follow(pull: Float) {
        scope.launch { offset.snapTo(pull * direction) }
    }

    override fun settle() {
        scope.launch { if (reducedMotion) offset.snapTo(0f) else offset.animateTo(0f, spec) }
    }

    override fun tick(strength: TickStrength) = haptics.tick(strength)

    override fun openPopup() = openPopup(held = true)

    override fun releasePopup() = onEvent(AppPopupEvent.ReleaseMemberPopup)

    override fun foldPopup() = onEvent(AppPopupEvent.FoldMemberPopup)

    override fun openSheet() = onEvent(AppPopupEvent.OpenMember(memberId))
}
