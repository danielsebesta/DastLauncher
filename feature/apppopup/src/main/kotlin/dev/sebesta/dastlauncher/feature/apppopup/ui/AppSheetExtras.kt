package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.logic.showsWidget

@Composable
internal fun AppSheetExtras(
    content: AppSheetContent,
    widget: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    if (widget == null || !content.showsWidget()) return
    SegmentedCardGroup(modifier.padding(horizontal = Spacing.Large).padding(top = Spacing.Small)) {
        item { widget() }
    }
}
