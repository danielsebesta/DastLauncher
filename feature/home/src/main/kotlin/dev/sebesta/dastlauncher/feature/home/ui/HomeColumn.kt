package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.withoutVisualEffect
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import dev.sebesta.dastlauncher.feature.home.HomeSection
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.WorkApps
import dev.sebesta.dastlauncher.feature.home.data.PreviewData

@Immutable
internal data class ColumnContent(
    val favourites: List<HomeFavourite>,
    val sections: List<HomeSection>,
    val onOpenSettings: () -> Unit,
    val profileRows: ProfileRows = ProfileRows(),
    val card: (@Composable () -> Unit)? = null,
    val showList: Boolean = true,
    val widget: (@Composable () -> Unit)? = null,
    val suggestions: List<AppEntry> = emptyList(),
)

@Immutable
internal class ColumnMask(
    val entry: () -> Int?,
    val othersAlpha: () -> Float,
    val listAlpha: () -> Float = { 1f },
) {
    private val alphaLambdas = mutableMapOf<Int, () -> Float>()

    fun alphaOf(rowEntry: Int): Float {
        val masked = if (rowEntry == entry()) 1f else othersAlpha()
        return if (rowEntry > 0) masked * listAlpha() else masked
    }

    fun alphaLambda(rowEntry: Int): () -> Float = alphaLambdas.getOrPut(rowEntry) { { alphaOf(rowEntry) } }

    companion object {
        val None = ColumnMask(entry = { null }, othersAlpha = { 1f })
    }
}

@Composable
internal fun HomeColumn(
    content: ColumnContent,
    mask: ColumnMask,
    listState: LazyGridState,
    environment: RowEnvironment,
    contentPadding: PaddingValues,
    userScrollEnabled: Boolean,
    overscroll: OverscrollEffect?,
    modifier: Modifier = Modifier,
    horizontalPadding: PaddingValues = PaddingValues(),
    testTag: String? = HomeTestTags.APP_LIST,
    columns: Int = 1,
) {
    val horizontalPaddingModifier = remember(horizontalPadding) { Modifier.padding(horizontalPadding) }
    val itemEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>().takeUnless { environment.reducedMotion }
    val itemPlacement = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>().takeUnless {
        environment.reducedMotion
    }
    val tagged = if (testTag != null) modifier.testTag(testTag) else modifier
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = tagged.fillMaxSize(),
        state = listState,
        contentPadding = contentPadding,
        userScrollEnabled = userScrollEnabled,
        overscrollEffect = overscroll?.withoutVisualEffect(),
    ) {
        content.widget?.let { widget ->
            item(key = "widget", span = FullHomeRow, contentType = "widget") {
                PinnedInList()
                Box(Modifier.zIndex(1f).graphicsLayer { alpha = mask.alphaOf(0) }) { widget() }
            }
        }
        content.card?.let { card ->
            item(key = "card", span = FullHomeRow, contentType = "card") {
                PinnedInList()
                Box(
                    horizontalPaddingModifier
                        .animateItem(fadeInSpec = itemEffects, placementSpec = itemPlacement, fadeOutSpec = itemEffects)
                        .graphicsLayer { alpha = mask.alphaOf(0) },
                ) { card() }
            }
        }
        favouriteItems(content.favourites, environment, mask, horizontalPaddingModifier, itemEffects, itemPlacement)
        suggestionItems(content.suggestions, environment, mask, horizontalPaddingModifier, itemEffects, itemPlacement)
        if (content.showList) {
            item(key = "list-gap", span = FullHomeRow, contentType = "list-gap") {
                Spacer(Modifier.height(HomeTokens.ListGap))
            }
            sectionItems(content.sections, environment, mask, horizontalPaddingModifier, itemEffects, itemPlacement)
            val profileAlpha = mask.alphaLambda(rowEntry = PROFILE_MASK_ENTRY)
            profileItems(
                rows = content.profileRows,
                environment = environment,
                alpha = profileAlpha,
                itemPadding = horizontalPaddingModifier,
                effectsSpec = itemEffects,
                placementSpec = itemPlacement,
            )
            settingsSection(
                content.sections.size,
                content.onOpenSettings,
                mask,
                horizontalPadding,
                environment.thumbSide,
            )
        }
    }
}

private const val PROFILE_MASK_ENTRY = Int.MAX_VALUE

internal val FullHomeRow: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }

@Suppress("LongMethod")
private fun LazyGridScope.favouriteItems(
    favourites: List<HomeFavourite>,
    environment: RowEnvironment,
    mask: ColumnMask,
    itemPadding: Modifier,
    effectsSpec: FiniteAnimationSpec<Float>?,
    placementSpec: FiniteAnimationSpec<IntOffset>?,
) {
    val alpha = mask.alphaLambda(rowEntry = 0)
    if (favourites.isEmpty()) {
        item(key = "no-favourites", span = FullHomeRow, contentType = "favourites-empty") {
            Box(itemPadding.animateItem(fadeInSpec = effectsSpec, placementSpec = null, fadeOutSpec = effectsSpec)) {
                NoFavouritesLine(alpha)
            }
        }
        return
    }
    val drag = environment.drag
    val keys = favourites.map(::favouriteRowKey)
    val order = drag.order(keys)
    val shown = if (order == keys) {
        favourites
    } else {
        favourites.sortedBy { favourite ->
            order.indexOf(favouriteRowKey(favourite)).takeIf { it >= 0 } ?: Int.MAX_VALUE
        }
    }
    itemsIndexed(
        shown,
        key = { _, favourite -> favouriteKey(favourite) },
        contentType = { _, favourite ->
            when (favourite) {
                is HomeFavourite.Folder -> "favourite-folder"
                is HomeFavourite.Shortcut -> "favourite-shortcut"
                is HomeFavourite.App -> "favourite-app"
            }
        },
    ) { index, favourite ->
        PinnedInList()
        val lifted = drag.isDragged(favouriteRowKey(favourite))
        val makesRoom = if (drag.rowsMove && !lifted) {
            Modifier.animateItem(fadeInSpec = null, placementSpec = placementSpec, fadeOutSpec = null)
        } else {
            Modifier
        }
        Box(itemPadding.then(makesRoom).zIndex(if (lifted) 1f else 0f)) {
            when (favourite) {
                is HomeFavourite.App -> AppRow(
                    favourite.entry,
                    RowLayer.Favourites,
                    environment,
                    alpha,
                    favouriteIndex = index,
                    favouriteCount = favourites.size,
                )

                is HomeFavourite.Shortcut -> ShortcutRow(
                    favourite.shortcut,
                    RowLayer.Favourites,
                    environment,
                    alpha,
                    favouriteIndex = index,
                    favouriteCount = favourites.size,
                )

                is HomeFavourite.Folder -> FolderRow(
                    favourite,
                    environment,
                    alpha,
                    favouriteIndex = index,
                    favouriteCount = favourites.size,
                )
            }
        }
    }
}

private fun LazyGridScope.suggestionItems(
    suggestions: List<AppEntry>,
    environment: RowEnvironment,
    mask: ColumnMask,
    itemPadding: Modifier,
    effectsSpec: FiniteAnimationSpec<Float>?,
    placementSpec: FiniteAnimationSpec<IntOffset>?,
) {
    val alpha = mask.alphaLambda(rowEntry = 0)
    if (suggestions.isNotEmpty()) {
        item(key = "suggestions-heading", span = FullHomeRow, contentType = "suggestions-heading") {
            Box(itemPadding) {
                Text(
                    text = stringResource(R.string.home_suggestions_heading),
                    modifier = Modifier
                        .fadesWith(alpha)
                        .padding(vertical = Spacing.ExtraSmall),
                    style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.labelMedium),
                    color = DastTheme.onWallpaperColors.onWallpaperVariant,
                )
            }
        }
    }
    items(suggestions, key = { "suggestion:${rowId(it.id)}" }, contentType = { "suggestion" }) { app ->
        Box(
            itemPadding.animateItem(
                fadeInSpec = effectsSpec,
                placementSpec = placementSpec,
                fadeOutSpec = effectsSpec,
            ),
        ) {
            AppRow(app, RowLayer.Favourites, environment, alpha, isSuggestion = true)
        }
    }
}

internal fun favouriteKey(favourite: HomeFavourite): String = "favourite:${favouriteRowKey(favourite)}"

internal fun favouriteRowKey(favourite: HomeFavourite): String = when (favourite) {
    is HomeFavourite.App -> rowId(favourite.entry.id)
    is HomeFavourite.Shortcut -> favourite.shortcut.stableKey
    is HomeFavourite.Folder -> folderRowId(favourite.id)
}

private fun LazyGridScope.sectionItems(
    sections: List<HomeSection>,
    environment: RowEnvironment,
    mask: ColumnMask,
    itemPadding: Modifier,
    effectsSpec: FiniteAnimationSpec<Float>?,
    placementSpec: FiniteAnimationSpec<IntOffset>?,
) {
    sections.forEachIndexed { index, section ->
        val alpha = mask.alphaLambda(rowEntry = index + 1)
        item(key = "section:${section.label}", span = FullHomeRow, contentType = "section-header") {
            val description = if (section.label == AppSection.OTHER) {
                stringResource(R.string.home_rail_symbols)
            } else {
                stringResource(R.string.home_section_heading, section.label)
            }
            Box(itemPadding) {
                SectionHeader(
                    text = section.label,
                    modifier = Modifier.fadesWith(alpha),
                    contentDescription = description,
                    contentPadding = PaddingValues(),
                    minHeight = HomeTokens.SectionHeaderHeight,
                )
            }
        }
        items(
            section.rows,
            key = { "row:${it.stableKey}" },
            contentType = { if (it is HomeListRow.Shortcut) "shortcut-row" else "app-row" },
        ) { row ->
            Box(
                itemPadding.animateItem(
                    fadeInSpec = effectsSpec,
                    placementSpec = placementSpec,
                    fadeOutSpec = effectsSpec,
                ),
            ) {
                when (row) {
                    is HomeListRow.App -> AppRow(row.entry, RowLayer.AppList, environment, alpha)
                    is HomeListRow.Shortcut -> ShortcutRow(row.shortcut, RowLayer.AppList, environment, alpha)
                }
            }
        }
    }
}

private fun LazyGridScope.profileItems(
    rows: ProfileRows,
    environment: RowEnvironment,
    alpha: () -> Float,
    itemPadding: Modifier,
    effectsSpec: FiniteAnimationSpec<Float>?,
    placementSpec: FiniteAnimationSpec<IntOffset>?,
) {
    rows.workApps?.let { workApps ->
        item(key = "work-apps", span = FullHomeRow, contentType = "work-apps") {
            Box(
                itemPadding.animateItem(
                    fadeInSpec = effectsSpec,
                    placementSpec = placementSpec,
                    fadeOutSpec = effectsSpec,
                ),
            ) {
                WorkAppsRow(workApps, alpha, rows.onWorkPausedChange)
            }
        }
    }
    rows.privateSpace?.let { space ->
        item(key = "private-space", span = FullHomeRow, contentType = "private-space") {
            Box(
                itemPadding.animateItem(
                    fadeInSpec = effectsSpec,
                    placementSpec = placementSpec,
                    fadeOutSpec = effectsSpec,
                ),
            ) {
                PrivateSpaceHeader(
                    isLocked = space.isLocked,
                    alpha = alpha,
                    onLockChange = rows.onPrivateLockChange,
                    expanded = rows.privateExpanded,
                    offersSettings = rows.privateOffersSettings,
                    onExpandedChange = rows.onPrivateExpandedChange,
                    onInstallApps = rows.onPrivateInstallApps,
                    onOpenSettings = rows.onPrivateSettings,
                )
            }
        }
        if (!space.isLocked && rows.privateExpanded) {
            items(space.entries, key = { "row:${rowId(it.id)}" }, contentType = { "app-row" }) { app ->
                Box(
                    itemPadding.animateItem(
                        fadeInSpec = effectsSpec,
                        placementSpec = placementSpec,
                        fadeOutSpec = effectsSpec,
                    ),
                ) {
                    AppRow(app, RowLayer.AppList, environment, alpha)
                }
            }
        }
    }
}

@Composable
private fun NoFavouritesLine(alpha: () -> Float) {
    val wallpaperColors = DastTheme.onWallpaperColors
    Text(
        text = stringResource(R.string.home_empty_favourites),
        style = wallpaperColors.shadowed(MaterialTheme.typography.bodyLarge),
        color = wallpaperColors.onWallpaperVariant,
        textAlign = TextAlign.Start,
        modifier = Modifier
            .fadesWith(alpha)
            .padding(vertical = HomeTokens.RowVerticalPadding),
    )
}

@Preview(widthDp = 700, heightDp = 840)
@Composable
private fun HomeColumnPreview() {
    DastLauncherTheme {
        HomeColumn(
            content = ColumnContent(PreviewData.favouriteItems, PreviewData.homeSections, onOpenSettings = {}),
            mask = ColumnMask.None,
            listState = rememberLazyGridState(),
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Right),
            contentPadding = PaddingValues(),
            horizontalPadding = railPadding(ThumbSide.Right, stripWidth = Sizes.MinTouchTarget),
            userScrollEnabled = true,
            overscroll = null,
            columns = 2,
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeColumnNoFavouritesLeftPreview() {
    DastLauncherTheme {
        HomeColumn(
            content = ColumnContent(emptyList(), PreviewData.homeSections, onOpenSettings = {}),
            mask = ColumnMask.None,
            listState = rememberLazyGridState(),
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Left),
            contentPadding = PaddingValues(),
            horizontalPadding = railPadding(ThumbSide.Left, stripWidth = Sizes.MinTouchTarget),
            userScrollEnabled = true,
            overscroll = null,
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeColumnScrubbingPreview() {
    val vault = PreviewData.entry("Vault", "V", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
    DastLauncherTheme {
        HomeColumn(
            content = ColumnContent(
                favourites = PreviewData.favouriteItems,
                sections = PreviewData.homeSections.takeLast(2),
                onOpenSettings = {},
                profileRows = ProfileRows(
                    workApps = WorkApps(isPaused = true, canPause = true),
                    privateSpace = PrivateSpace(PreviewData.PRIVATE_SERIAL, false, null, listOf(vault)),
                ),
            ),
            mask = ColumnMask(entry = { 1 }, othersAlpha = { HomeTokens.SCRUB_DIMMED_ALPHA }),
            listState = rememberLazyGridState(),
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Right),
            contentPadding = PaddingValues(),
            horizontalPadding = railPadding(ThumbSide.Right, stripWidth = Sizes.MinTouchTarget),
            userScrollEnabled = false,
            overscroll = null,
        )
    }
}
