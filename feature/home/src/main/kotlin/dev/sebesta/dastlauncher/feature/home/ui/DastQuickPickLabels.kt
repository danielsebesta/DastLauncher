package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.R

/**
 * The action's name in the quick pick. The flashlight is plain "Flashlight" there, because a choice is not a state;
 * on the button the same name carries the on and off state through [flashlightState] instead.
 */
@Composable
internal fun DastButtonAction.quickPickLabel(app: AppEntry? = null): String = when (this) {
    DastButtonAction.Flashlight -> stringResource(R.string.home_quickpick_flashlight)
    else -> label(app = app)
}

/** The state TalkBack reads after the button's name: the flashlight is on or off; every other action has none. */
@Composable
internal fun DastButtonAction.flashlightState(torchOn: Boolean): String? = when (this) {
    DastButtonAction.Flashlight -> stringResource(
        if (torchOn) R.string.home_quickpick_state_on else R.string.home_quickpick_state_off,
    )

    else -> null
}
