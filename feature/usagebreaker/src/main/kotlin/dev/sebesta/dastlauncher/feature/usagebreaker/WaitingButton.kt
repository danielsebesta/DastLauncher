package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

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
    val waiting = stringResource(R.string.usagebreaker_waiting, remainingSeconds)
    Button(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
        ),
        modifier = modifier.fillMaxWidth().semantics { if (!enabled) stateDescription = waiting },
    ) {
        Box {
            ButtonFace(text, container = colors.surfaceContainerHighest, label = colors.onSurface)
            ButtonFace(
                text = text,
                container = colors.primary,
                label = colors.onPrimary,
                modifier = Modifier
                    .clearAndSetSemantics {}
                    .filledTo { if (enabled) 1f else progress() },
            )
        }
    }
}

@Composable
private fun ButtonFace(text: String, container: Color, label: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = UsageBreakerTokens.ActionHeight)
            .background(container)
            .padding(horizontal = Spacing.ExtraLarge, vertical = Spacing.Small),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = label,
            textAlign = TextAlign.Center,
        )
    }
}

private fun Modifier.filledTo(fraction: () -> Float): Modifier = drawWithContent {
    val filled = size.width * fraction()
    val isRtl = layoutDirection == LayoutDirection.Rtl
    clipRect(left = if (isRtl) size.width - filled else 0f, right = if (isRtl) size.width else filled) {
        this@drawWithContent.drawContent()
    }
}

@Preview
@Composable
private fun WaitingButtonPreview() {
    DastLauncherTheme {
        WaitingButton(text = "Open app", remainingSeconds = 3, enabled = false, progress = { 0.5f }, onClick = {})
    }
}
