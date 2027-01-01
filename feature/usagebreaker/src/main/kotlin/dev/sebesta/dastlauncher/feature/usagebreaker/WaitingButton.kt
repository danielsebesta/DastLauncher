package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

@Composable
internal fun WaitingButton(
    text: String,
    remainingSeconds: Int,
    enabled: Boolean,
    progress: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val fill by animateColorAsState(
        if (enabled) colors.primary else colors.primary.copy(alpha = WAITING_ALPHA),
        fade,
        label = "fill",
    )
    val label by animateColorAsState(if (enabled) colors.onPrimary else colors.onSurface, fade, label = "label")
    val waiting = stringResource(R.string.usagebreaker_waiting, remainingSeconds)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = ButtonDefaults.shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = label,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = label,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = UsageBreakerTokens.ActionHeight)
            .clip(ButtonDefaults.shape)
            .drawBehind {
                drawRect(colors.surfaceContainerHighest)
                val width = size.width * if (enabled) 1f else progress()
                val start = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f
                drawRect(fill, topLeft = Offset(start, 0f), size = Size(width, size.height))
            }
            .semantics { if (!enabled) stateDescription = waiting },
    ) {
        Text(text = text, style = MaterialTheme.typography.titleMediumEmphasized)
    }
}

private const val WAITING_ALPHA = 0.38f

@Preview
@Composable
private fun WaitingButtonPreview() {
    DastLauncherTheme {
        WaitingButton(text = "Open app", remainingSeconds = 3, enabled = false, progress = { 0.4f }, onClick = {})
    }
}
