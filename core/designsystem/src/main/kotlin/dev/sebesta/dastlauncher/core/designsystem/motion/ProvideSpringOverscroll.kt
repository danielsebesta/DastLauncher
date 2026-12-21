package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.OverscrollFactory
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import kotlinx.coroutines.CoroutineScope

@Composable
fun ProvideSpringOverscroll(content: @Composable () -> Unit) {
    SpringOverscroll(MaterialTheme.motionScheme.fastSpatialSpec(), content)
}

@Composable
fun ExpressiveOverscroll(content: @Composable () -> Unit) {
    val scheme = motionSchemeFor(expressive = true, reducedMotion = DastTheme.reducedMotion)
    SpringOverscroll(scheme.fastSpatialSpec(), content)
}

@Composable
fun rememberExpressiveOverscrollEffect(limit: Dp = Sizes.OverscrollPullLimit): OverscrollEffect? {
    val scheme = motionSchemeFor(expressive = true, reducedMotion = DastTheme.reducedMotion)
    val spec = scheme.fastSpatialSpec<Float>()
    val scope = rememberCoroutineScope()
    val limitPx = with(LocalDensity.current) { limit.toPx() }
    val reducedMotion = DastTheme.reducedMotion
    return remember(scope, limitPx, spec, reducedMotion) {
        if (reducedMotion) null else SpringOverscrollEffect(scope, limitPx, spec)
    }
}

@Composable
private fun SpringOverscroll(spec: AnimationSpec<Float>, content: @Composable () -> Unit) {
    val scope = rememberCoroutineScope()
    val limitPx = with(LocalDensity.current) { Sizes.OverscrollPullLimit.toPx() }
    val reducedMotion = DastTheme.reducedMotion
    val factory = remember(scope, limitPx, spec, reducedMotion) {
        if (reducedMotion) null else SpringOverscrollFactory(scope, limitPx, spec)
    }
    CompositionLocalProvider(LocalOverscrollFactory provides factory, content = content)
}

private data class SpringOverscrollFactory(
    private val scope: CoroutineScope,
    private val limitPx: Float,
    private val spec: AnimationSpec<Float>,
) : OverscrollFactory {
    override fun createOverscrollEffect() = SpringOverscrollEffect(scope, limitPx, spec)
}
