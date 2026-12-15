package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.settings.ThemePreset
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import kotlinx.coroutines.launch

/**
 * The ready-made themes page (parity C13): one paging card per preset, each previewed in its own scheme, over the
 * list of every preset, which is the non-gesture way through the carousel.
 */
@Composable
internal fun ThemePresetsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsPageColumn(modifier = modifier) {
        ThemePresetCarousel(
            enabled = !state.isLoading,
            onApply = { onEvent(SettingsEvent.ThemePresetSelected(it)) },
        )
    }
}

@Composable
private fun ThemePresetCarousel(
    enabled: Boolean,
    onApply: (ThemePreset) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { ThemePreset.entries.size })
    val scope = rememberCoroutineScope()
    val reducedMotion = DastTheme.reducedMotion

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(carouselHeight()),
            contentPadding = PaddingValues(horizontal = Spacing.Large),
            pageSpacing = Spacing.Medium,
        ) { page ->
            ThemePresetCard(
                preset = ThemePreset.entries[page],
                enabled = enabled,
                onApply = onApply,
                modifier = Modifier.fillMaxSize(),
            )
        }
        ThemePresetList(
            selected = ThemePreset.entries[pagerState.currentPage],
            enabled = enabled,
            onShow = { preset ->
                scope.launch {
                    val page = preset.ordinal
                    if (reducedMotion) pagerState.scrollToPage(page) else pagerState.animateScrollToPage(page)
                }
            },
        )
    }
}

private val ThemeCarouselHeight = 352.dp

/**
 * The pager needs a bounded height for the card's weighted preview, so it cannot wrap its content; it grows with the
 * system font scale instead, which leaves the card's name and Apply button room to wrap at 200 %.
 */
@Composable
private fun carouselHeight(): Dp = ThemeCarouselHeight * LocalDensity.current.fontScale.coerceAtLeast(1f)

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun ThemePresetsPagePreview() {
    DastLauncherTheme {
        ThemePresetsPage(state = SettingsPreviewData.themes, onEvent = {})
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun ThemePresetsPageDarkPreview() {
    DastLauncherTheme(darkTheme = true) {
        ThemePresetsPage(state = SettingsPreviewData.themes, onEvent = {})
    }
}
