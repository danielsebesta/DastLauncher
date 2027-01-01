package dev.sebesta.dastlauncher.core.ui.modes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

@Composable
fun ModeRowIcon(icon: ImageVector, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(Sizes.MinTouchTarget), contentAlignment = Alignment.Center) {
        Icon(imageVector = icon, contentDescription = null)
    }
}

@Preview
@Composable
private fun ModeRowIconPreview() {
    DastLauncherTheme { ModeRowIcon(Icons.Outlined.Home) }
}
