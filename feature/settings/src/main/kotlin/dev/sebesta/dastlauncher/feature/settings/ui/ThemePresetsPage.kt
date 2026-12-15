package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.settings.ThemePreset
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import kotlinx.coroutines.launch

/**
 * The ready-made themes page (parity C13): one paging card per preset, each previewed in its own scheme, with
 * previous/next buttons as the non-gesture way through the carousel.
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
    val lastPage = ThemePreset.entries.lastIndex

    fun goTo(page: Int) {
        scope.launch {
            if (reducedMotion) pagerState.scrollToPage(page) else pagerState.animateScrollToPage(page)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(ThemeCarouselHeight),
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Medium, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { goTo(pagerState.currentPage - 1) },
                enabled = enabled && pagerState.currentPage > 0,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.settings_themes_previous),
                )
            }
            IconButton(
                onClick = { goTo(pagerState.currentPage + 1) },
                enabled = enabled && pagerState.currentPage < lastPage,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.settings_themes_next),
                )
            }
        }
    }
}

private val ThemeCarouselHeight = 384.dp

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
