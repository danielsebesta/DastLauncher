package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR

@Composable
internal fun UncoveredAppRow(app: UncoveredApp, onChoose: () -> Unit, modifier: Modifier = Modifier) {
    SettingsNavigationRow(
        title = app.label,
        summary = if (app.isWork) stringResource(R.string.settings_icon_coverage_work_profile) else null,
        onClick = onChoose,
        modifier = modifier,
        leadingContent = { UncoveredAppIcon(app) },
    )
}

@Composable
internal fun UncoveredAppIcon(app: UncoveredApp, modifier: Modifier = Modifier) {
    AppIcon(
        id = app.id,
        label = app.label,
        modifier = modifier,
        size = Sizes.AppIcon,
        badge = if (app.isWork) {
            { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
        } else {
            null
        },
    )
}

@Preview(widthDp = 360)
@Composable
private fun UncoveredAppRowPreview() {
    DastLauncherTheme { UncoveredAppRow(app = IconCoveragePreviewData.apps[1], onChoose = {}) }
}
