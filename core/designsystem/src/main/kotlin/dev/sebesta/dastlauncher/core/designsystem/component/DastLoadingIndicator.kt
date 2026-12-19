@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
fun DastLoadingIndicator(
    contentDescription: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    size: Dp = DefaultSize,
) {
    val semantics = Modifier.semantics { this.contentDescription = contentDescription }
    if (DastTheme.reducedMotion) {
        Box(
            modifier
                .then(semantics)
                .size(size)
                .background(color, AppIconShape.Cookie7.toShape()),
        )
    } else {
        LoadingIndicator(
            modifier = modifier.then(semantics).size(size),
            color = color,
        )
    }
}

private val DefaultSize = 48.dp

@Preview
@Composable
private fun DastLoadingIndicatorPreview() {
    DastLauncherTheme {
        DastLoadingIndicator(contentDescription = "Loading")
    }
}
