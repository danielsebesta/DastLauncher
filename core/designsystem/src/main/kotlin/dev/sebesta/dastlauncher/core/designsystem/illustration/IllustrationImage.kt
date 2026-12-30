package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

@Composable
fun IllustrationImage(illustration: Illustration, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val colors = remember(scheme) { scheme.illustrationColors() }
    var onScreen by remember { mutableStateOf(false) }
    val turn = rememberSlowTurn(onScreen && !DastTheme.reducedMotion)
    Box(
        modifier.width(Sizes.Illustration).aspectRatio(WIDTH / HEIGHT)
            .onVisibilityChanged(minFractionVisible = HALF) { onScreen = it },
    ) {
        Scene(Modifier.graphicsLayer { scaleX = FLOWER_STRETCH }.graphicsLayer { rotationZ = turn.floatValue }) {
            IllustrationScope(this, colors).flower()
        }
        Scene { illustration.draw(IllustrationScope(this, colors)) }
    }
}

@Composable
private fun Scene(modifier: Modifier = Modifier, draw: DrawScope.() -> Unit) {
    Canvas(modifier.fillMaxSize()) { scale(size.width / WIDTH, pivot = Offset.Zero) { draw() } }
}

@Preview
@Composable
private fun IllustrationImagePreview() {
    DastLauncherTheme { IllustrationImage(Illustration.NoNotifications) }
}

private const val WIDTH = 128f
private const val HEIGHT = 88f
private const val FLOWER_STRETCH = 1.4f
private const val HALF = 0.5f
