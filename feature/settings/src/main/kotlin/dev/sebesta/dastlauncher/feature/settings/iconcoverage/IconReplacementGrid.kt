package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import android.util.LruCache
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.icons.coverage.IconReplacementImage
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.preview.PreviewSettingsConditions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme

@Composable
internal fun IconReplacementGrid(
    sections: List<IconReplacementSection>,
    onChoose: (IconPickerItem.PackDrawable) -> Unit,
    loadImage: IconReplacementLoader,
    modifier: Modifier = Modifier,
) {
    val decoded = remember { LruCache<String, IconReplacementImage>(DECODED_IMAGES) }
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = Sizes.AppIconLarge + Spacing.Large),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Spacing.Small,
            end = Spacing.Small,
            bottom = navigationBar + Spacing.Large,
        ),
    ) {
        for (section in sections) {
            item(
                key = section.key,
                span = { GridItemSpan(maxLineSpan) },
                contentType = HEADER_TYPE,
            ) {
                SectionHeader(
                    text = section.heading(),
                    backdrop = Backdrop.Surface,
                    contentPadding = PaddingValues(horizontal = Spacing.Small),
                )
            }
            items(
                items = section.icons,
                key = { icon -> "${section.key}/${icon.key}" },
                contentType = { CELL_TYPE },
            ) { icon ->
                IconReplacementCell(
                    icon = icon,
                    decoded = decoded,
                    onChoose = { onChoose(icon) },
                    loadImage = loadImage,
                )
            }
        }
    }
}

@Composable
private fun IconReplacementSection.heading(): String = if (packLabel == null) {
    stringResource(R.string.settings_icon_coverage_suggested)
} else {
    stringResource(R.string.settings_icon_coverage_pack_heading, packLabel, icons.size)
}

private const val DECODED_IMAGES = 96
private const val HEADER_TYPE = "header"
private const val CELL_TYPE = "icon"

@PreviewSettingsConditions
@Composable
private fun IconReplacementGridPreview() {
    SettingsPreviewTheme {
        IconReplacementGrid(
            sections = IconCoveragePreviewData.picker.sections,
            onChoose = {},
            loadImage = { _, _, _ -> null },
        )
    }
}
