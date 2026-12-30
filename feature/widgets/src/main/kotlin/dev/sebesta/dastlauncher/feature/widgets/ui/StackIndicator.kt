package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.widgets.R
import kotlin.math.abs

@Composable
internal fun StackIndicator(
    pageCount: Int,
    currentPage: Int,
    position: () -> Float,
    onPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = DastTheme.onWallpaperColors.onWallpaper
    Row(
        modifier
            .width(Sizes.MinTouchTarget * pageCount)
            .height(WidgetTokens.IndicatorHeight)
            .selectableGroup(),
    ) {
        repeat(pageCount) { page ->
            val label = stringResource(R.string.widgets_stack_page, page + 1, pageCount)
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .drawBehind { drawPage(position() - page, color) }
                    .selectable(
                        selected = page == currentPage,
                        interactionSource = null,
                        indication = null,
                        role = Role.Tab,
                        onClick = { onPage(page) },
                    )
                    .semantics { contentDescription = label },
            )
        }
    }
}

private fun DrawScope.drawPage(distance: Float, color: Color) {
    val dot = WidgetTokens.IndicatorDot.toPx()
    val share = (1f - abs(distance)).coerceIn(0f, 1f)
    val width = lerp(dot, WidgetTokens.IndicatorPill.toPx(), share).coerceAtMost(size.width)
    drawRoundRect(
        color = color,
        topLeft = Offset((size.width - width) / 2f, (size.height - dot) / 2f),
        size = Size(width, dot),
        cornerRadius = CornerRadius(dot / 2f),
        alpha = lerp(WidgetTokens.INDICATOR_REST_ALPHA, 1f, share),
    )
}

@Preview(widthDp = 360)
@Composable
private fun StackIndicatorPreview() {
    DastLauncherTheme { StackIndicator(pageCount = 4, currentPage = 1, position = { 1.3f }, onPage = {}) }
}
