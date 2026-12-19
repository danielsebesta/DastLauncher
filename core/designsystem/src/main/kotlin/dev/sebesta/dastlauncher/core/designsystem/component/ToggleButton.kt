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
