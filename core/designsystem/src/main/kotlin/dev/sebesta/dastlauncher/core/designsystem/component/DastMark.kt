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
