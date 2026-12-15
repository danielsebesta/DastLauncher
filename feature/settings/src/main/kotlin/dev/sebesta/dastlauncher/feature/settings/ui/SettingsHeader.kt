package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR

/**
 * The title of a settings page, with the way back to the root on every page but the root. One calm 64 dp bar for
 * the root and every sub-page alike: the title in `titleLarge` on the content's 16 dp axis, or 56 dp in when the back
 * button leads, as a small Material top app bar places it.
 */
@Composable
internal fun SettingsHeader(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.TopBarHeight)
            .padding(horizontal = Spacing.ExtraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(DesignSystemR.drawable.designsystem_ic_arrow_back),
                    contentDescription = stringResource(DesignSystemR.string.designsystem_action_back),
                )
            }
        }
        Text(
            text = title,
            modifier = Modifier
                .padding(
                    start = if (onBack != null) Spacing.ExtraSmall else Spacing.Medium,
                    end = Spacing.Medium,
                    top = Spacing.Small,
                    bottom = Spacing.Small,
                )
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsHeaderPreview() {
    DastLauncherTheme { SettingsHeader(title = stringResource(R.string.settings_title)) }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsHeaderWithBackPreview() {
    DastLauncherTheme {
        SettingsHeader(title = stringResource(R.string.settings_section_appearance), onBack = {})
    }
}
