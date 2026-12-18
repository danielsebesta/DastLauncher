package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

// FilledTonalToggleButton is stable in Material 3 1.5.0, so this file needs no experimental opt-in. The wrapper
// exists for the house rules below, not to hide an annotation.

/**
 * One on/off choice that reads as a button rather than a switch: a filter chip with a pressed state, such as
 * "Work only" above a list. For a setting that takes effect at once use
 * [dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow]; for a single choice among several
 * use [ConnectedButtonGroup].
 *
 * The tonal fill matches the selected tile of a connected button group (`secondaryContainer` when checked), so
 * the two controls never disagree about what "chosen" looks like on the same page. TalkBack hears the label with
 * its checked state from Material's toggleable semantics; [icon] receives the checked state so the glyph can
 * change with it, and stays decorative (null content description) because the label already names the choice.
 * The button is at least [Sizes.MinTouchTarget] tall and grows when the label wraps at a 200 % font scale
 * instead of truncating it. The shape morph between checked and unchecked rides the theme's spatial spring,
 * which is a snap under reduced motion, and the row mirrors in RTL.
 */
@Composable
fun DastToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable (checked: Boolean) -> Unit)? = null,
) {
    FilledTonalToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier.heightIn(min = Sizes.MinTouchTarget),
        enabled = enabled,
        icon = icon?.let { slot ->
            {
                slot(checked)
                Spacer(Modifier.width(Spacing.Small))
            }
        },
    ) {
        Text(text = label, textAlign = TextAlign.Center)
    }
}

@Preview(widthDp = 360)
@Composable
private fun DastToggleButtonPreview() {
    DastLauncherTheme {
        DastToggleButton(
            checked = true,
            onCheckedChange = {},
            label = "Work only",
            icon = {
                Icon(
                    painter = painterResource(R.drawable.designsystem_ic_work),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.SmallIcon),
                )
            },
        )
    }
}

@Preview(widthDp = 360, fontScale = 2f, locale = "ar")
@Composable
private fun DastToggleButtonLargeFontRtlPreview() {
    DastLauncherTheme {
        DastToggleButton(checked = false, onCheckedChange = {}, label = "Work only")
    }
}
