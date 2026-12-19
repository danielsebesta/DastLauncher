package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.InlineBanner
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.R

@Composable
internal fun NotHomeCard(
    onSetAsHome: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    InlineBanner(
        message = stringResource(R.string.home_not_home_message),
        confirmLabel = stringResource(R.string.home_not_home_set),
        onConfirm = onSetAsHome,
        dismissLabel = stringResource(R.string.home_not_home_not_now),
        onDismiss = onDismiss,
        modifier = modifier,
        backdrop = Backdrop.Wallpaper,
    )
}

@Preview(widthDp = 360)
@Composable
private fun NotHomeCardPreview() {
    DastLauncherTheme { NotHomeCard(onSetAsHome = {}, onDismiss = {}) }
}
