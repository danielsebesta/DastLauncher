@file:OptIn(ExperimentalMaterial3Api::class)

package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
fun DastTooltip(
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val maxWidth = if (LocalDensity.current.fontScale >= LARGE_FONT_SCALE) {
        LARGE_FONT_MAX_WIDTH
    } else {
        DEFAULT_MAX_WIDTH
    }
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            positioning = TooltipAnchorPosition.Above,
            spacingBetweenTooltipAndAnchor = Spacing.Small,
        ),
        tooltip = {
            PlainTooltip(maxWidth = maxWidth) {
                Text(text = text)
            }
        },
        state = rememberTooltipState(isPersistent = false),
        modifier = modifier,
        content = content,
    )
}

private const val LARGE_FONT_SCALE = 1.3f

private val DEFAULT_MAX_WIDTH = 200.dp
private val LARGE_FONT_MAX_WIDTH = 280.dp

@Preview(widthDp = 360)
@Composable
private fun DastTooltipPreview() {
    DastLauncherTheme {
        DastTooltip(text = "Work profile: apps and data stay separate") {
            IconButton(onClick = {}) {
                Icon(
                    painter = painterResource(R.drawable.designsystem_ic_work),
                    contentDescription = "Work profile",
                )
            }
        }
    }
}

@Preview(widthDp = 360, fontScale = 2f, locale = "ar")
@Composable
private fun DastTooltipLargeFontRtlPreview() {
    DastLauncherTheme {
        DastTooltip(text = "Work profile: apps and data stay separate") {
            IconButton(onClick = {}) {
                Icon(
                    painter = painterResource(R.drawable.designsystem_ic_work),
                    contentDescription = "Work profile",
                )
            }
        }
    }
}
