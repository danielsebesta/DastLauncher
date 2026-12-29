package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.ui.LocalWidgetColumnPadding

internal fun HomeScene.columnPadding(density: Density, direction: LayoutDirection): PaddingValues = railPadding(
    thumbSide = state.preferences.thumbSide,
    stripWidth = state.preferences.railWidthDp.dp,
    thumbSideClear = with(density) { metrics.thumbSideClearance.toDp() },
    direction = direction,
)

@Composable
internal fun ColumnWidget(margins: PaddingValues, picture: WidgetPicture, content: @Composable () -> Unit) {
    Box(Modifier.onGloballyPositioned { picture.item = it.boundsInRoot() }) {
        CompositionLocalProvider(LocalWidgetColumnPadding provides margins, content = content)
    }
}

@Composable
internal fun WidgetStandIn(height: Dp, picture: WidgetPicture) {
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(height)
            .drawBehind { picture.image?.let { drawImage(it, picture.offset) } },
    )
}
