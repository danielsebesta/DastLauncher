package dev.sebesta.dastlauncher.feature.settings.modes.intro

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.illustration.IllustrationImage
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import kotlinx.coroutines.launch

@Composable
internal fun ModesIntro(cards: List<IntroCard>, modifier: Modifier = Modifier) {
    val pager = rememberPagerState { cards.size }
    Column(modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pager,
            beyondViewportPageCount = cards.size,
            verticalAlignment = Alignment.Top,
        ) { page -> Card(cards[page]) }
        ExpressiveMotion { Controls(pager) }
    }
}

@Composable
private fun Card(card: IntroCard) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IllustrationImage(card.illustration, Modifier.widthIn(max = PictureSize).fillMaxWidth())
        Text(
            text = stringResource(card.title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(card.text),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Controls(pager: PagerState) {
    val scope = rememberCoroutineScope()
    val reducedMotion = DastTheme.reducedMotion
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val next = (pager.currentPage + 1) % pager.pageCount
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .padding(horizontal = Spacing.Large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f)) { Dots(pager) }
        TextButton(
            onClick = {
                scope.launch {
                    if (reducedMotion) {
                        pager.scrollToPage(next)
                    } else {
                        pager.animateScrollToPage(next, animationSpec = spec)
                    }
                }
            },
        ) { Text(stringResource(R.string.settings_modes_intro_next)) }
    }
}

@Composable
private fun Dots(pager: PagerState) {
    val position = stringResource(R.string.settings_modes_intro_position, pager.currentPage + 1, pager.pageCount)
    Row(
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = position
            liveRegion = LiveRegionMode.Polite
        },
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        repeat(pager.pageCount) { page ->
            val current = page == pager.currentPage
            val width by animateDpAsState(
                if (current) DotSize * CURRENT_DOT_STRETCH else DotSize,
                MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "intro dot width",
            )
            val color by animateColorAsState(
                if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "intro dot colour",
            )
            Box(Modifier.size(width.coerceAtLeast(DotSize), DotSize).background(color, CircleShape))
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun ModesIntroPreview() {
    DastLauncherTheme { ModesIntro(IntroCard.entries) }
}

private val PictureSize = 264.dp
private val DotSize = 8.dp
private const val CURRENT_DOT_STRETCH = 3
