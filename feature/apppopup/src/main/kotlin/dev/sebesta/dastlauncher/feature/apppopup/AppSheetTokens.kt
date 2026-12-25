package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

object AppSheetTokens {
    val HeaderIcon = 44.dp

    val HeaderAction = Sizes.MinTouchTarget

    val HeaderIconInset = (HeaderAction - HeaderIcon) / 2

    val HeaderActionGap = Spacing.Small

    const val UNINSTALL_CONTAINER_ALPHA = 0.5f
}
