package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.actions
import dev.sebesta.dastlauncher.feature.apppopup.logic.showsWidget

/**
 * Widget and Add widget, when the entry has either. Omitted entirely otherwise, including for a private app
 * and while work apps are paused.
 */
@Composable
internal fun AppSheetExtras(
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
    widget: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val ownPackageName = LocalContext.current.packageName
    val widgetContent = widget
    val showWidget = content.showsWidget() && widgetContent != null
    val showAdd = content.actions(ownPackageName).contains(SheetAction.AddWidget)
    if (!showWidget && !showAdd) return
    SegmentedCardGroup(modifier.padding(horizontal = Spacing.Large)) {
        if (widgetContent != null && content.showsWidget()) {
            item { widgetContent() }
        }
        if (showAdd) {
            item {
                PopupRow(
                    label = stringResource(R.string.apppopup_add_widget),
                    click = RowClick(onClick = { onEvent(AppPopupEvent.AddWidget) }),
                    leading = {
                        Icon(
                            imageVector = Icons.Filled.Widgets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                )
            }
        }
    }
}
