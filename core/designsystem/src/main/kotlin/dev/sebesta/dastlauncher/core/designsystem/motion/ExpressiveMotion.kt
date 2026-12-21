package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
fun ExpressiveMotion(content: @Composable () -> Unit) {
    MaterialTheme(
        motionScheme = motionSchemeFor(expressive = true, reducedMotion = DastTheme.reducedMotion),
    ) {
        ProvideSpringOverscroll(content)
    }
}

internal fun motionSchemeFor(expressive: Boolean, reducedMotion: Boolean): MotionScheme = when {
    reducedMotion -> ReducedMotionScheme
    expressive -> MotionScheme.expressive()
    else -> MotionScheme.standard()
}
