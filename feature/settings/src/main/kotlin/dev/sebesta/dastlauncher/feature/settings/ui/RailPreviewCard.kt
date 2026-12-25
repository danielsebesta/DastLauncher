package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailEntryKind
import dev.sebesta.dastlauncher.core.ui.rail.RailLayout
import dev.sebesta.dastlauncher.core.ui.rail.RailLetters
import dev.sebesta.dastlauncher.core.ui.rail.RailTokens
import dev.sebesta.dastlauncher.core.ui.rail.extraTouchWidth
import dev.sebesta.dastlauncher.core.ui.rail.railLayout
import dev.sebesta.dastlauncher.core.ui.rail.railWindow
import dev.sebesta.dastlauncher.core.ui.rail.rememberRailController
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun RailPreviewCard(
    letters: List<String>,
    thumbSide: ThumbSide,
    look: RailLook,
    shown: Boolean,
    modifier: Modifier = Modifier,
) {
    val container = MaterialTheme.colorScheme.surfaceContainer
    val railWidth = RailTokens.TouchWidth + look.extraTouchWidth
    val description = stringResource(R.string.settings_rail_preview_description)
    Surface(
        modifier = modifier.padding(
            horizontal = Spacing.Large,
        ).fillMaxWidth().height(PreviewHeight).clearAndSetSemantics {
            contentDescription = description
        },
        shape = MaterialTheme.shapes.large,
        color = container,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(Modifier.alpha(if (shown) 1f else RailTokens.DIMMED_ALPHA)) {
                PlaceholderRows(thumbSide, railWidth)
                ExpressiveMotion { RailSegment(letters, thumbSide, look) }
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(Spacing.ExtraExtraLarge)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, container))),
                )
            }
        }
    }
}

@Composable
private fun RailSegment(letters: List<String>, thumbSide: ThumbSide, look: RailLook) {
    val entries = remember(letters) { previewEntries(letters) }
    val target = deviceLayout(entries.size, thumbSide, look)
    val pitch by animateFloatAsState(
        targetValue = target.geometry.pitch,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "rail preview pitch",
    )
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val width = constraints.maxWidth.toFloat()
        val inside = target.inside(width, target.strip.top)
        val top = with(density) { Spacing.Medium.toPx() }
        val layout = inside.copy(geometry = inside.geometry.copy(top = top, pitch = pitch))
        RailLetters(
            entries = entries,
            layout = layout,
            controller = rememberRailController(entries, layout, ticks = false),
            committedEntry = 0,
            modifier = with(density) {
                Modifier.absoluteOffset(x = layout.strip.left.toDp()).width(layout.strip.width.toDp()).fillMaxHeight()
            },
            backdrop = Backdrop.Surface,
        )
    }
}

@Composable
private fun deviceLayout(entryCount: Int, thumbSide: ThumbSide, look: RailLook): RailLayout {
    val size = LocalWindowInfo.current.containerSize
    return LocalDensity.current.railLayout(
        window = railWindow(size.width.toFloat(), size.height.toFloat()),
        entryCount = entryCount,
        touchWidth = RailTokens.TouchWidth + look.extraTouchWidth,
        thumbSide = thumbSide,
        look = look,
    )
}

@Composable
private fun PlaceholderRows(thumbSide: ThumbSide, railWidth: Dp) {
    val color = MaterialTheme.colorScheme.surfaceContainerHighest
    Column(
        modifier = Modifier.fillMaxSize().absolutePadding(
            left = if (thumbSide == ThumbSide.Left) railWidth + Spacing.Small else Spacing.Large,
            top = Spacing.Large,
            right = if (thumbSide == ThumbSide.Right) railWidth + Spacing.Small else Spacing.Large,
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        PlaceholderShares.forEach { share ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(Sizes.AppIcon).background(color, CircleShape))
                Box(Modifier.fillMaxWidth(share).height(Spacing.Large).background(color, CircleShape))
            }
        }
    }
}

private fun previewEntries(letters: List<String>): List<RailEntry> =
    listOf(RailEntry("favourites", "", RailEntryKind.Favourites)) +
        letters.ifEmpty { LatinLetters }.map { letter ->
            val kind = if (letter == AppSection.OTHER) RailEntryKind.Symbols else RailEntryKind.Section
            RailEntry(letter, letter, kind)
        } +
        RailEntry("settings", "", RailEntryKind.Settings)

private val PreviewHeight = 232.dp
private val PlaceholderShares = listOf(0.6f, 0.45f, 0.7f, 0.5f)
private val LatinLetters = ('A'..'Z').map(Char::toString)

@Preview(widthDp = 360)
@Composable
private fun RailPreviewCardPreview() {
    DastLauncherTheme {
        RailPreviewCard(emptyList(), ThumbSide.Right, RailLook(letterSp = 22, spacingPercent = 60), shown = true)
    }
}
