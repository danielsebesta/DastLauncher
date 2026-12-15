package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.R

/** The state TalkBack reads after the button's name: the flashlight is on or off; every other action has none. */
@Composable
internal fun DastButtonAction.flashlightState(torchOn: Boolean): String? = when (this) {
    DastButtonAction.Flashlight -> stringResource(
        if (torchOn) R.string.home_quickpick_state_on else R.string.home_quickpick_state_off,
    )

    else -> null
}
