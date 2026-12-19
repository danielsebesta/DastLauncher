package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.R

@Composable
internal fun DastButtonAction.flashlightState(torchOn: Boolean): String? = when (this) {
    DastButtonAction.Flashlight -> stringResource(
        if (torchOn) R.string.home_quickpick_state_on else R.string.home_quickpick_state_off,
    )

    else -> null
}
