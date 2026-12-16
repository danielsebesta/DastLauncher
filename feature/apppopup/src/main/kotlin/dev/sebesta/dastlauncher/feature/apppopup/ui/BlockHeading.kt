package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.R

@Composable
internal fun BlockHeading(
    text: String,
    modifier: Modifier = Modifier,
    /** The sheets' `titleSmall` unless a container wants a quieter one, as the popups do. */
    style: TextStyle? = null,
    /** A control at the heading's end, such as the notifications block's "only notifications" arrow. */
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(start = Spacing.Large, end = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = Spacing.Small)
                .semantics { heading() },
            style = style ?: MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        trailing?.invoke()
    }
}

@Preview
@Composable
private fun BlockHeadingPreview() {
    DastLauncherTheme {
        BlockHeading(text = stringResource(R.string.apppopup_heading_shortcuts))
    }
}
