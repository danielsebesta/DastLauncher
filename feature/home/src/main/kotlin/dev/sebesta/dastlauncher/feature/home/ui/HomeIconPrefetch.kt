package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.ui.firstframe.FirstFrameReadyWhen
import dev.sebesta.dastlauncher.data.icons.rememberAppIconPreloader
import dev.sebesta.dastlauncher.data.icons.rememberIconsShown
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import kotlinx.coroutines.flow.distinctUntilChanged

private const val PREFETCH_PER_LETTER = 4
private const val SCROLL_PREFETCH_LOOKAHEAD = 6
private const val FIRST_SCREEN_ICONS = 12

@Composable
internal fun HomeIconPrefetchEffect(
    state: HomeUiState.Ready,
    column: HomeColumnState,
) {
    val firstScreenIds = remember(state.favouriteItems, state.suggestedApps) { firstScreenIconIds(state) }
    FirstFrameReadyWhen(rememberIconsShown(firstScreenIds, DastTheme.listDensity.iconSize))
    val preloader = rememberAppIconPreloader()
    val rowIconSizePx = with(LocalDensity.current) { DastTheme.listDensity.iconSize.roundToPx() }
    LaunchedEffect(
        preloader,
        state.favouriteItems,
        state.suggestedApps,
        state.sections,
        rowIconSizePx,
    ) {
        preloader.requestPrefetch(collectInitialPrefetchIds(state), rowIconSizePx)
    }
    val keyToIds = remember(state.favouriteItems, state.suggestedApps, state.sections, column.listOpen) {
        buildPrefetchKeyMap(state, includeSections = column.listOpen)
    }
    LaunchedEffect(preloader, column.listState, keyToIds, rowIconSizePx) {
        val orderedKeys = keyToIds.keys.toList()
        val indexByKey = orderedKeys.withIndex().associate { (index, key) -> key to index }
        snapshotFlow { visiblePrefetchKeys(column, orderedKeys, indexByKey) }
            .distinctUntilChanged()
            .collect { keys ->
                val ids = keys.flatMap { keyToIds[it].orEmpty() }
                preloader.requestPrefetch(ids, rowIconSizePx)
            }
    }
}

internal fun firstScreenIconIds(state: HomeUiState.Ready): List<AppEntryId> = buildList {
    state.favouriteItems.filterIsInstance<HomeFavourite.App>().forEach { add(it.entry.id) }
    state.suggestedApps.forEach { add(it.id) }
}.distinct().take(FIRST_SCREEN_ICONS)

private fun collectInitialPrefetchIds(state: HomeUiState.Ready): List<AppEntryId> = buildList {
    state.favouriteItems.forEach { fav -> addFavouritePrefetchIds(fav) }
    state.suggestedApps.forEach { add(it.id) }
    state.sections.forEach { section ->
        section.rows.filterIsInstance<HomeListRow.App>().take(PREFETCH_PER_LETTER).forEach { add(it.entry.id) }
    }
}

private fun MutableList<AppEntryId>.addFavouritePrefetchIds(favourite: HomeFavourite) {
    when (favourite) {
        is HomeFavourite.App -> add(favourite.entry.id)

        is HomeFavourite.Shortcut -> Unit

        is HomeFavourite.Folder -> favourite.members.filterIsInstance<HomeFolderMember.App>()
            .take(PREFETCH_PER_LETTER).forEach { add(it.entry.id) }
    }
}

private fun buildPrefetchKeyMap(
    state: HomeUiState.Ready,
    includeSections: Boolean,
): Map<String, List<AppEntryId>> = buildMap {
    state.favouriteItems.forEach { fav ->
        val ids = buildList { addFavouritePrefetchIds(fav) }
        put(favouriteKey(fav), ids)
    }
    state.suggestedApps.forEach { put("suggestion:${rowId(it.id)}", listOf(it.id)) }
    if (includeSections) {
        state.sections.forEach { section ->
            section.rows.filterIsInstance<HomeListRow.App>().forEach {
                put("row:${rowId(it.entry.id)}", listOf(it.entry.id))
            }
        }
    }
}

private fun visiblePrefetchKeys(
    column: HomeColumnState,
    orderedKeys: List<String>,
    indexByKey: Map<String, Int>,
): List<String> {
    val visible = column.listState.layoutInfo.visibleItemsInfo
    if (visible.isEmpty()) return emptyList()
    val keys = visible.mapNotNull { it.key as? String }
    val lastVisibleOrder = keys.mapNotNull { indexByKey[it] }.maxOrNull() ?: return keys
    val end = (lastVisibleOrder + SCROLL_PREFETCH_LOOKAHEAD).coerceAtMost(orderedKeys.lastIndex)
    return keys + orderedKeys.subList(lastVisibleOrder + 1, end + 1)
}
