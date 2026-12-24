package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

@Composable
fun DastLogo(modifier: Modifier = Modifier, size: Dp = Sizes.BrandLogo) {
    val colours = MaterialTheme.colorScheme
    Image(
        imageVector = remember(colours) { dastLogo(colours) },
        contentDescription = null,
        modifier = modifier.size(size),
    )
}

private fun dastLogo(colours: ColorScheme): ImageVector {
    val plate = colours.primaryContainer
    return ImageVector.Builder(
        defaultWidth = Sizes.BrandLogo,
        defaultHeight = Sizes.BrandLogo,
        viewportWidth = VIEWPORT,
        viewportHeight = VIEWPORT,
    )
        .part(PLATE, plate)
        .part(HOOK, colours.onPrimaryContainer)
        .part(FIRST_ROW, colours.primary)
        .part(SECOND_ROW, lerp(colours.primary, plate, SECOND_ROW_FADE))
        .part(THIRD_ROW, lerp(colours.primary, plate, THIRD_ROW_FADE))
        .build()
}

private fun ImageVector.Builder.part(path: String, colour: Color): ImageVector.Builder =
    addPath(pathData = addPathNodes(path), fill = SolidColor(colour))

@Preview
@Composable
private fun DastLogoPreview() {
    DastLauncherTheme { DastLogo() }
}

private const val VIEWPORT = 1024f

private const val SECOND_ROW_FADE = 0.25f

private const val THIRD_ROW_FADE = 0.45f

private const val PLATE =
    "M240,0H784A240,240 0 0 1 1024,240V784A240,240 0 0 1 784,1024H240A240,240 0 0 1 0,784V240" +
        "A240,240 0 0 1 240,0Z"

private const val HOOK =
    "M599.66 187.62C599.66 140.68 637.71 102.62 684.66 102.62" +
        "C731.6 102.62 769.66 140.68 769.66 187.62V344.62C769.66 391.57 731.6 429.62 684.66 429.62H599.66" +
        "H499.66C406.87 429.62 331.66 504.84 331.66 597.62C331.66 688.08 401.03 765.62 507.66 765.62" +
        "C540.79 765.62 567.66 792.49 567.66 825.62C567.66 858.76 540.79 885.62 507.66 885.62" +
        "C475.25 885.62 378.57 883.84 296.01 801.27C242 747.26 211.66 674.01 211.66 597.62" +
        "C211.66 521.24 242 447.99 296.01 393.98C350.02 339.97 423.27 309.62 499.66 309.62H551.66" +
        "C578.17 309.62 599.66 288.13 599.66 261.62V187.62Z"

private const val FIRST_ROW =
    "M659.66 461.62H709.66C742.79 461.62 769.66 488.49 769.66 521.62" +
        "C769.66 554.76 742.79 581.62 709.66 581.62H659.66C626.52 581.62 599.66 554.76 599.66 521.62" +
        "C599.66 488.49 626.52 461.62 659.66 461.62Z"

private const val SECOND_ROW =
    "M659.66 613.62H709.66C742.79 613.62 769.66 640.49 769.66 673.62" +
        "C769.66 706.76 742.79 733.62 709.66 733.62H659.66C626.52 733.62 599.66 706.76 599.66 673.62" +
        "C599.66 640.49 626.52 613.62 659.66 613.62Z"

private const val THIRD_ROW =
    "M659.66 765.62H709.66C742.79 765.62 769.66 792.49 769.66 825.62" +
        "C769.66 858.76 742.79 885.62 709.66 885.62H659.66C626.52 885.62 599.66 858.76 599.66 825.62" +
        "C599.66 792.49 626.52 765.62 659.66 765.62Z"
