package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * Brings the keyboard back after it was closed. Hidden while the IME is open. The fade follows the theme's motion
 * scheme, which snaps while reduced motion is on.
 */
@Composable
internal fun SearchKeyboardButton(
    visible: Boolean,
    onShowKeyboard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(fade),
        exit = fadeOut(fade),
    ) {
        SmallFloatingActionButton(
            onClick = onShowKeyboard,
            modifier = Modifier.sizeIn(minWidth = Sizes.MinTouchTarget, minHeight = Sizes.MinTouchTarget),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Icon(
                painter = painterResource(R.drawable.search_ic_keyboard),
                contentDescription = stringResource(R.string.search_action_keyboard),
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun SearchKeyboardButtonPreview() {
    SearchPreviewTheme {
        SearchKeyboardButton(visible = true, onShowKeyboard = {})
    }
}
