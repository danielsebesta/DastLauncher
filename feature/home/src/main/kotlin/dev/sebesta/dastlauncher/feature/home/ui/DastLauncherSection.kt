package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.DASTLAUNCHER_SECTION_KEY
import dev.sebesta.dastlauncher.feature.home.data.DastLauncherSection
import dev.sebesta.dastlauncher.feature.home.data.PreviewData

internal fun LazyListScope.dastLauncherSectionItems(
    section: DastLauncherSection,
    environment: RowEnvironment,
    mask: ColumnMask,
    horizontalPadding: PaddingValues = PaddingValues(),
) {
    if (section.recentApps.isEmpty()) return
    val alpha = { mask.alphaOf(rowEntry = DASTLAUNCHER_MASK_ENTRY) }
    item(key = "section:$DASTLAUNCHER_SECTION_KEY", contentType = "section-header") {
        val label = stringResource(R.string.home_dastlauncher_section)
        Box(Modifier.padding(horizontalPadding)) {
            SectionHeader(
                text = label,
                modifier = Modifier.graphicsLayer { this.alpha = alpha() },
                contentDescription = label,
                contentPadding = PaddingValues(),
                minHeight = HomeTokens.SectionHeaderHeight,
            )
        }
    }
    item(key = "$DASTLAUNCHER_SECTION_KEY:recent-heading", contentType = "recent-heading") {
        Box(Modifier.padding(horizontalPadding)) {
            Text(
                text = stringResource(R.string.home_recently_installed_title),
                modifier = Modifier
                    .graphicsLayer { this.alpha = alpha() }
                    .padding(horizontal = Spacing.ExtraSmall, vertical = Spacing.ExtraSmall),
                style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.labelMedium),
                color = DastTheme.onWallpaperColors.onWallpaperVariant,
            )
        }
    }
    items(section.recentApps, key = {
        "$DASTLAUNCHER_SECTION_KEY:${rowId(it.id)}"
    }, contentType = { "app-row" }) { app ->
        Box(Modifier.padding(horizontalPadding)) {
            AppRow(
                app = app,
                layer = RowLayer.AppList,
                environment = environment,
                alpha = alpha,
                idPrefix = "$DASTLAUNCHER_SECTION_KEY:",
            )
        }
    }
}

private const val DASTLAUNCHER_MASK_ENTRY = Int.MAX_VALUE - 1

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun DastLauncherSectionItemsPreview() {
    DastLauncherTheme {
        val scope = rememberCoroutineScope()
        LazyColumn {
            dastLauncherSectionItems(
                section = PreviewData.dastLauncherSection,
                environment = previewEnvironment(scope, ThumbSide.Right),
                mask = ColumnMask.None,
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun DastLauncherSectionEmptyPreview() {
    DastLauncherTheme {
        val scope = rememberCoroutineScope()
        LazyColumn {
            dastLauncherSectionItems(
                section = DastLauncherSection(emptyList()),
                environment = previewEnvironment(scope, ThumbSide.Right),
                mask = ColumnMask.None,
            )
        }
    }
}
