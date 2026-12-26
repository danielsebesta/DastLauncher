package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.dp

object HomeMotionDefaults {
    val OverscrollMaxTravel = 96.dp
    val OverscrollResistance = 110.dp
    val OverscrollHeaderExtra = 8.dp
    const val OVERSCROLL_SPRING_DAMPING = 0.64f
    const val OVERSCROLL_SPRING_STIFFNESS = 420f

    val SearchDragTravel = 190.dp
    const val SEARCH_COMMIT_THRESHOLD = 0.42f
    val SearchFlickVelocity = 900.dp
    const val SEARCH_FLICK_MIN_PROGRESS = 0.30f
    val SearchHomeLift = 90.dp
    const val SEARCH_HOME_SCALE = 0.96f
    const val SEARCH_HOME_ALPHA = 0f
    val SearchEnterOffset = 64.dp
    const val SEARCH_ENTER_ALPHA_FROM = 0f
    const val SEARCH_SPRING_DAMPING = 0.68f
    const val SEARCH_SPRING_STIFFNESS = 460f

    const val AZ_EXIT_DURATION_MS = 180
    val AZ_EXIT_SHIFT = 28.dp
    val HOME_DROP_OFFSET = 60.dp
    const val HOME_DROP_SCALE_FROM = 0.97f
    const val HOME_DROP_ALPHA_FROM = 0f
    const val HOME_DROP_ALPHA_DURATION_MS = 180
    const val HOME_DROP_SPRING_DAMPING = 0.66f
    const val HOME_DROP_SPRING_STIFFNESS = 420f

    fun overscrollSpringSpec(): SpringSpec<Float> = spring(
        dampingRatio = OVERSCROLL_SPRING_DAMPING,
        stiffness = OVERSCROLL_SPRING_STIFFNESS,
    )

    fun searchSettleSpec(): SpringSpec<Float> = spring(
        dampingRatio = SEARCH_SPRING_DAMPING,
        stiffness = SEARCH_SPRING_STIFFNESS,
    )

    fun homeDropSpringSpec(): SpringSpec<Float> = spring(
        dampingRatio = HOME_DROP_SPRING_DAMPING,
        stiffness = HOME_DROP_SPRING_STIFFNESS,
    )

    fun azExitEffectsSpec() = tween<Float>(durationMillis = AZ_EXIT_DURATION_MS)

    fun homeDropEffectsSpec() = tween<Float>(durationMillis = HOME_DROP_ALPHA_DURATION_MS)
}
