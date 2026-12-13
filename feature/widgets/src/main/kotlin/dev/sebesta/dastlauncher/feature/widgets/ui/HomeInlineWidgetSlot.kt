package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.core.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession

/**
 * The widget under the header, or nothing at all: with no widget the slot has no height, so the favourites start where
 * they would without it. A widget whose provider is gone and one that fails to build become cards, never a crash
 * (widgets spec rules 24 and 26).
 */
@Composable
internal fun HomeInlineWidgetSlot(
    placement: WidgetPlacement?,
    session: WidgetHostSession,
    slot: WidgetSlotState,
    onOptions: () -> Unit,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (placement == null) return
    val slotModifier = modifier.padding(vertical = Spacing.Small)
    val appWidgetId = placement.appWidgetId
    val info = remember(appWidgetId) { session.infoFor(placement) }
    var reloads by remember { mutableIntStateOf(0) }
    val view = remember(appWidgetId, reloads) {
        if (appWidgetId != null &&
            info != null
        ) {
            runCatching { session.createView(appWidgetId, info) }.getOrNull()
        } else {
            null
        }
    }
    when {
        info == null || appWidgetId == null -> WidgetStatusCard(
            message = stringResource(R.string.widgets_unavailable),
            actionLabel = stringResource(R.string.widgets_unavailable_replace),
            onAction = onReplace,
            onRemove = onRemove,
            modifier = slotModifier,
        )

        view == null -> WidgetStatusCard(
            message = stringResource(R.string.widgets_could_not_load),
            actionLabel = stringResource(R.string.widgets_reload),
            onAction = { reloads++ },
            onRemove = onRemove,
            modifier = slotModifier,
        )

        else -> HostedWidgetView(
            view = view,
            label = if (placement.profileKind == WidgetProfileKind.Work) {
                stringResource(R.string.widgets_label_work, placement.savedLabel)
            } else {
                placement.savedLabel
            },
            heightDp = placement.heightDp,
            optionsActionLabel = stringResource(R.string.widgets_options),
            slot = slot,
            onOptions = onOptions,
            modifier = slotModifier,
        )
    }
}
