package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import dev.sebesta.dastlauncher.feature.home.HomeSection
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.WorkApps
import dev.sebesta.dastlauncher.feature.home.data.DastLauncherSection
import dev.sebesta.dastlauncher.feature.home.data.PreviewData

/**
 * What the column shows besides the favourites and the sections.
 *
 * @property showList whether the A–Z list follows the favourites. Home at rest shows no list (design brief section
 *   1); it is there only while the list is open behind its scrim.
 * @property card drawn below the widget and above the favourites, such as the not-home card (onboarding spec rule 5).
 * @property widget the inline widget, the column's first item under the header (widgets spec rule 2); null when the
 *   host has no widgets.
 * @property onOpenSettings the "Settings" row at the end of the column was tapped.
 * @property suggestions the most-used apps filling the end of the favourites block (parity H5), most-used first.
 * @property dastLauncherSection the synthetic "DastLauncher" section after the last letter section: the recently
 *   installed apps as rows plus a "DastLauncher settings" row.
 */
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
    val dastLauncherSection: DastLauncherSection = DastLauncherSection(emptyList()),
)

/**
 * How much of the column is hidden while the rail scrubs: every row except those of [entry] has the opacity
 * [othersAlpha], which is dimmed while scrubbing and rises back to 1 after the finger lifts (spec rule 31). Dimmed
 * rows keep their height.
 *
 * [entry] is read through a provider, not a value: the mask is shared by every row and resolved inside the rows'
 * draw scopes, so a scrub step invalidates draw only — never the column's item provider.
 *
 * @property entry the rail entry that was scrubbed last: 0 is the favourites, 1 and up the sections.
 */
@Immutable
internal class ColumnMask(
    val entry: () -> Int?,
    val othersAlpha: () -> Float,
    /** The A–Z list's own opacity, under the favourites: it fades in with the scrim as the list opens. */
    val listAlpha: () -> Float = { 1f },
) {
    // One lambda per entry for the mask's whole life: a fresh lambda per item-provider pass would make
    // every row's alpha parameter unequal and recompose rows that nothing else changed.
    private val alphaLambdas = mutableMapOf<Int, () -> Float>()

    fun alphaOf(rowEntry: Int): Float {
        val masked = if (rowEntry == entry()) 1f else othersAlpha()
        return if (rowEntry > 0) masked * listAlpha() else masked
    }

    /** [alphaOf] as a stable provider for [rowEntry], to read inside a row's draw scope. */
    fun alphaLambda(rowEntry: Int): () -> Float = alphaLambdas.getOrPut(rowEntry) { { alphaOf(rowEntry) } }

    companion object {
        val None = ColumnMask(entry = { null }, othersAlpha = { 1f })
    }
}

/**
 * The one scrolling column: the favourites first, then, while the list is open, the app list, the synthetic
 * "DastLauncher" section at its end, the "Work apps" row and the private space, and the Settings section last
 * (home and rail spec rules 1, 4 and 18, design brief section 1).
 *
 * @param contentPadding vertical padding for the column's top line and bottom clearance.
 * @param horizontalPadding keeps non-widget items out from under the rail strip while allowing full-width widgets to
 *   span edge to edge (parity W4).
 */
@Composable
internal fun HomeColumn(
    content: ColumnContent,
    mask: ColumnMask,
    listState: LazyListState,
    environment: RowEnvironment,
    contentPadding: PaddingValues,
    userScrollEnabled: Boolean,
    modifier: Modifier = Modifier,
    horizontalPadding: PaddingValues = PaddingValues(),
) {
    val horizontalPaddingModifier = remember(horizontalPadding) { Modifier.padding(horizontalPadding) }
    val itemEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>().takeUnless { environment.reducedMotion }
    val itemPlacement = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>().takeUnless {
        environment.reducedMotion
    }
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag(HomeTestTags.APP_LIST),
        state = listState,
        contentPadding = contentPadding,
        userScrollEnabled = userScrollEnabled,
    ) {
        // The widget is the column's first item, under the header and above the card and favourites (spec rule 2).
        content.widget?.let { widget ->
            item(key = "widget", contentType = "widget") {
                Box(Modifier.graphicsLayer { alpha = mask.alphaOf(0) }) { widget() }
            }
        }
        content.card?.let { card ->
            item(key = "card", contentType = "card") {
                Box(
                    horizontalPaddingModifier
                        .animateItem(fadeInSpec = itemEffects, placementSpec = itemPlacement, fadeOutSpec = itemEffects)
                        .graphicsLayer { alpha = mask.alphaOf(0) },
                ) { card() }
            }
        }
        favouriteItems(content.favourites, environment, mask, horizontalPaddingModifier, itemEffects, itemPlacement)
        suggestionItems(content.suggestions, environment, mask, horizontalPaddingModifier, itemEffects)
        if (content.showList) {
            item(key = "list-gap", contentType = "list-gap") { Spacer(Modifier.height(HomeTokens.ListGap)) }
            sectionItems(content.sections, environment, mask, horizontalPaddingModifier, itemEffects, itemPlacement)
            // The "DastLauncher" section ends the app list, after the last letter section and before the profile
            // rows; it has no rail entry, so it fades with any scrub.
            dastLauncherSectionItems(
                section = content.dastLauncherSection,
                environment = environment,
                mask = mask,
                horizontalPadding = horizontalPadding,
            )
            // Profile rows sit after the "DastLauncher" section and before Settings; not rail entries, so they fade
            // with any scrub.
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

/** Profile rows never match a scrubbed rail entry, so they stay masked while scrubbing. */
private const val PROFILE_MASK_ENTRY = Int.MAX_VALUE

@Suppress("LongMethod")
private fun LazyListScope.favouriteItems(
    favourites: List<HomeFavourite>,
    environment: RowEnvironment,
    mask: ColumnMask,
    itemPadding: Modifier,
    effectsSpec: FiniteAnimationSpec<Float>?,
    placementSpec: FiniteAnimationSpec<IntOffset>?,
) {
    val alpha = mask.alphaLambda(rowEntry = 0)
    if (favourites.isEmpty()) {
        item(key = "no-favourites", contentType = "favourites-empty") {
            Box(itemPadding.animateItem(fadeInSpec = effectsSpec, placementSpec = null, fadeOutSpec = effectsSpec)) {
                NoFavouritesLine(alpha)
            }
        }
        return
    }
    // While a favourite is dragged, or its drop is being written, the column shows the drag's order, and siblings
    // take their new slots with the placement animation unless motion is reduced. At rest the drag is idle, the
    // order is the block's own, and no row carries the animation modifier (rule 43a).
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
        // The theme's spatial spring, like every other item in the column, rather than a default spring of its own.
        val rowModifier = if (drag.dragging) Modifier.animateItem(placementSpec = placementSpec) else Modifier
        Box(itemPadding) {
            when (favourite) {
                is HomeFavourite.App -> AppRow(
                    favourite.entry,
                    RowLayer.Favourites,
                    environment,
                    alpha,
                    modifier = rowModifier,
                    favouriteIndex = index,
                    favouriteCount = favourites.size,
                )

                is HomeFavourite.Shortcut -> ShortcutRow(
                    favourite.shortcut,
                    RowLayer.Favourites,
                    environment,
                    alpha,
                    modifier = rowModifier,
                    favouriteIndex = index,
                    favouriteCount = favourites.size,
                )

                is HomeFavourite.Folder -> FolderRow(
                    favourite,
                    environment,
                    alpha,
                    rowModifier,
                    favouriteIndex = index,
                    favouriteCount = favourites.size,
                )
            }
        }
    }
}

/** The suggestions at the end of the favourites block: favourite rows with a dismiss action (parity H5). */
private fun LazyListScope.suggestionItems(
    suggestions: List<AppEntry>,
    environment: RowEnvironment,
    mask: ColumnMask,
    itemPadding: Modifier,
    fadeOut: androidx.compose.animation.core.FiniteAnimationSpec<Float>?,
) {
    val alpha = mask.alphaLambda(rowEntry = 0)
    if (suggestions.isNotEmpty()) {
        // A quiet caption sets the suggested rows apart from the favourites above them (maintainer polish).
        item(key = "suggestions-heading", contentType = "suggestions-heading") {
            Box(itemPadding) {
                Text(
                    text = stringResource(R.string.home_suggestions_heading),
                    modifier = Modifier
                        .graphicsLayer { this.alpha = alpha() }
                        .padding(vertical = Spacing.ExtraSmall),
                    style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.labelMedium),
                    color = DastTheme.onWallpaperColors.onWallpaperVariant,
                )
            }
        }
    }
    items(suggestions, key = { "suggestion:${rowId(it.id)}" }, contentType = { "suggestion" }) { app ->
        Box(itemPadding.animateItem(fadeOutSpec = fadeOut)) {
            AppRow(app, RowLayer.Favourites, environment, alpha, isSuggestion = true)
        }
    }
}

internal fun favouriteKey(favourite: HomeFavourite): String = "favourite:${favouriteRowKey(favourite)}"

/** The key a favourite row goes by in the bounds registry and the touch arbiter, without the list prefix. */
internal fun favouriteRowKey(favourite: HomeFavourite): String = when (favourite) {
    is HomeFavourite.App -> rowId(favourite.entry.id)
    is HomeFavourite.Shortcut -> favourite.shortcut.stableKey
    is HomeFavourite.Folder -> folderRowId(favourite.id)
}

private fun LazyListScope.sectionItems(
    sections: List<HomeSection>,
    environment: RowEnvironment,
    mask: ColumnMask,
    itemPadding: Modifier,
    effectsSpec: FiniteAnimationSpec<Float>?,
    placementSpec: FiniteAnimationSpec<IntOffset>?,
) {
    sections.forEachIndexed { index, section ->
        val alpha = mask.alphaLambda(rowEntry = index + 1)
        item(key = "section:${section.label}", contentType = "section-header") {
            val description = if (section.label == dev.sebesta.dastlauncher.core.model.AppSection.OTHER) {
                stringResource(R.string.home_rail_symbols)
            } else {
                stringResource(R.string.home_section_heading, section.label)
            }
            // The item wrapper already pads the headers to the rows' start margin, so the header takes no inset.
            Box(itemPadding) {
                SectionHeader(
                    text = section.label,
                    modifier = Modifier.graphicsLayer { this.alpha = alpha() },
                    contentDescription = description,
                    contentPadding = PaddingValues(),
                    minHeight = HomeTokens.SectionHeaderHeight,
                )
            }
        }
        // Apps and listed shortcuts share the section. The placement spec is the theme's spatial spring
        // (snap under reduced motion, where the caller passes null), so a rename that moves a row to
        // another letter springs there instead of jumping; nothing here is linear.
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

private fun LazyListScope.profileItems(
    rows: ProfileRows,
    environment: RowEnvironment,
    alpha: () -> Float,
    itemPadding: Modifier,
    effectsSpec: FiniteAnimationSpec<Float>?,
    placementSpec: FiniteAnimationSpec<IntOffset>?,
) {
    rows.workApps?.let { workApps ->
        item(key = "work-apps", contentType = "work-apps") {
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
        item(key = "private-space", contentType = "private-space") {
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
        // No card behind the hint: the on-wallpaper shadow keeps it readable at rest, and an empty home is
        // wallpaper rather than a dark box (maintainer, 2026-12-15).
        style = wallpaperColors.shadowed(MaterialTheme.typography.bodyLarge),
        color = wallpaperColors.onWallpaperVariant,
        textAlign = TextAlign.Start,
        modifier = Modifier
            .graphicsLayer { this.alpha = alpha() }
            .padding(vertical = HomeTokens.RowVerticalPadding),
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeColumnPreview() {
    DastLauncherTheme {
        HomeColumn(
            content = ColumnContent(PreviewData.favouriteItems, PreviewData.homeSections, onOpenSettings = {}),
            mask = ColumnMask.None,
            listState = rememberLazyListState(),
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Right),
            contentPadding = PaddingValues(),
            horizontalPadding = railPadding(ThumbSide.Right, stripWidth = Sizes.MinTouchTarget),
            userScrollEnabled = true,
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
            listState = rememberLazyListState(),
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Left),
            contentPadding = PaddingValues(),
            horizontalPadding = railPadding(ThumbSide.Left, stripWidth = Sizes.MinTouchTarget),
            userScrollEnabled = true,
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
            mask = ColumnMask(entry = { 1 }, othersAlpha = { 0f }),
            listState = rememberLazyListState(),
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Right),
            contentPadding = PaddingValues(),
            horizontalPadding = railPadding(ThumbSide.Right, stripWidth = Sizes.MinTouchTarget),
            userScrollEnabled = false,
        )
    }
}
