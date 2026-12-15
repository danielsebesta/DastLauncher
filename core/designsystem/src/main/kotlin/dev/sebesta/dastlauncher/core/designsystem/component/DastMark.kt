package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

/**
 * The Dast mark in one colour: a thumb that closes into the letter d, with three pills for the list rows. It takes
 * [tint] like any icon, so it follows the colour role of whatever it sits on.
 */
@Composable
fun DastMark(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    size: Dp = Sizes.RowIcon,
    tint: Color = LocalContentColor.current,
) {
    Icon(
        painter = painterResource(R.drawable.designsystem_ic_dast_mark),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint,
    )
}

/**
 * The app icon as a tile in the brand palette. It brings its own dark plate, so it looks the same on light, dark
 * and wallpaper surfaces; use it where the app introduces itself, not as a tinted glyph.
 */
@Composable
fun DastLogo(modifier: Modifier = Modifier, size: Dp = Sizes.BrandLogo) {
    Image(
        painter = painterResource(R.drawable.designsystem_img_dast_logo),
        contentDescription = null,
        modifier = modifier.size(size),
    )
}

@Preview
@Composable
private fun DastMarkPreview() {
    DastLauncherTheme { DastMark(size = Sizes.EmptyStateIcon) }
}

@Preview
@Composable
private fun DastLogoPreview() {
    DastLauncherTheme { DastLogo() }
}
