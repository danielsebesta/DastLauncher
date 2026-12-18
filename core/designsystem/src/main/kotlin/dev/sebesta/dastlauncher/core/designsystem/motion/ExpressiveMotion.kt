package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

/**
 * Gives [content] the expressive motion scheme. Material components inside pick it up through
 * `MaterialTheme.motionScheme`; custom physics read it from there too.
 *
 * Use it for exactly five moments (plan, section 4): the alphabet rail's wave, launching an app from its row, the
 * glance slot changing, media controls, and the shared centred popup. Everything else keeps the standard scheme the
 * theme provides, so settings and sheets stay calm. With reduced motion the scheme stays snap-only.
 */
@Composable
fun ExpressiveMotion(content: @Composable () -> Unit) {
    val reducedMotion = DastTheme.reducedMotion
    // A fresh MotionScheme per recomposition invalidates every MaterialTheme reader below; keep one instance
    // per reduced-motion state so an unrelated recomposition never restarts or re-reads animations.
    val scheme = remember(reducedMotion) { motionSchemeFor(expressive = true, reducedMotion = reducedMotion) }
    MaterialTheme(
        motionScheme = scheme,
        content = content,
    )
}

internal fun motionSchemeFor(expressive: Boolean, reducedMotion: Boolean): MotionScheme = when {
    reducedMotion -> ReducedMotionScheme
    expressive -> MotionScheme.expressive()
    else -> MotionScheme.standard()
}
