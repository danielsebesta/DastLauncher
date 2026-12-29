package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.BlockOrder
import dev.sebesta.dastlauncher.data.search.CommandResult
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.HiddenLevel
import dev.sebesta.dastlauncher.data.search.ResultBlock
import dev.sebesta.dastlauncher.data.search.SearchResponse
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.ToolResult
import dev.sebesta.dastlauncher.data.search.TypedValueResult
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.apps.privateSpaceSearchEntryId
import dev.sebesta.dastlauncher.data.search.apps.searchableApps
import dev.sebesta.dastlauncher.data.search.apps.toSearchId
import dev.sebesta.dastlauncher.data.search.settings.LauncherSettingsEntry
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.core.model.HiddenLevel as ModelHiddenLevel

internal class SearchResponseMapper(private val index: AppIndex) {
    private val appsBySearchId: Map<String, AppEntry> = index.searchableApps().associateBy { it.id.toSearchId() }

    private val syntheticId: String? = index.privateSpaceSearchEntryId()

    fun map(response: SearchResponse?, banners: List<SearchBanner>, selectedFilter: SearchSource?): Mapped {
        val rowBlocks = response?.blocks.orEmpty().mapNotNull { rowsOf(it, selectedFilter) }
        val chips = response?.let(::chipsOf).orEmpty()
        val order = BlockOrder.of(response)
        val offered = banners.takeUnless { order.toolsLead }.orEmpty()
        val blocks = (rowBlocks + bannerBlocks(response?.text.orEmpty(), offered, rowBlocks))
            .filter { selectedFilter == null || it.source == selectedFilter }
            .sortedBy { order.positionOf(it.source) }
        val appsLoading = index.status == AppIndexStatus.Loading &&
            (selectedFilter == null || selectedFilter == SearchSource.Apps)
        val answered = response != null && (selectedFilter == null || response.isComplete)
        val body = if (blocks.isEmpty() && !appsLoading && answered) {
            SearchBody.NoResults
        } else {
            SearchBody.Results(blocks, appsLoading)
        }
        return Mapped(
            body = body,
            chips = chips,
            bestMatchKey = response?.let { bestMatchFor(it, selectedFilter) }?.let { keyOf(it, chips) },
            filters = (rowBlocks.map { it.source } + listOfNotNull(selectedFilter)).distinct(),
        )
    }

    fun bestMatchFor(response: SearchResponse, selectedFilter: SearchSource?): SearchResult? {
        if (!response.isBestMatchFinal) return null
        if (selectedFilter == null) return response.bestMatch
        return response.blocks.firstOrNull { it.source == selectedFilter }?.results?.firstOrNull { rowOf(it) != null }
    }

    class Mapped(
        val body: SearchBody,
        val chips: List<ActionChip>,
        val bestMatchKey: String?,
        val filters: List<SearchSource>,
    )

    private fun rowsOf(block: ResultBlock, selectedFilter: SearchSource?): SearchBlock.Rows? {
        val filtered = block.source == selectedFilter
        val rows = (if (filtered) block.results else block.shown).mapNotNull(::rowOf)
        if (rows.isEmpty()) return null
        return SearchBlock.Rows(block.source, rows, hiddenCount = if (filtered) 0 else block.hiddenCount)
    }

    private fun rowOf(result: SearchResult): SearchRow? = when (result) {
        is EntryResult -> rowOfEntry(result)
        is CommandResult -> SearchRow.Command(result.command)
        is ToolResult.Calculation -> SearchRow.Calculation(result.result)
        is ToolResult.Conversion -> SearchRow.Conversion(result.result)
        is ToolResult.TimeZone -> SearchRow.TimeZone(result.result)
        is ToolResult.DateOffset -> SearchRow.DateOffset(result.result)
        is ToolResult.TimeZoneDifference -> SearchRow.TimeZoneDifference(result.result)
        is TypedValueResult, is WebResult -> null
    }

    private fun rowOfEntry(result: EntryResult): SearchRow? = when (result.source) {
        SearchSource.Apps -> when {
            result.id == syntheticId -> SearchRow.PrivateSpace(result.id, result.entry.title)
            else -> appsBySearchId[result.id]?.toRow()?.copy(hidden = result.entry.hidden)
        }

        SearchSource.Contacts -> SearchRow.Contact(
            lookupUri = result.id,
            name = result.entry.title,
            number = result.entry.subtitle,
            usageKey = result.entry.usageKey,
            photoUri = result.entry.photoUri,
            photoId = result.entry.photoId,
        )

        SearchSource.Shortcuts -> SearchRow.Shortcut(
            shortcutId = result.id,
            label = result.entry.title,
            appLabel = result.entry.subtitle.orEmpty(),
            usageKey = result.entry.usageKey,
        )

        SearchSource.Settings ->
            if (result.id == LauncherSettingsEntry.ID) {
                SearchRow.Settings(result.id, result.entry.title, result.entry.usageKey)
            } else {
                SearchRow.SystemSetting(
                    id = result.id,
                    label = result.entry.title,
                    subtitle = result.entry.subtitle,
                    usageKey = result.entry.usageKey,
                )
            }

        SearchSource.Commands, SearchSource.Calendar, SearchSource.Files,
        SearchSource.Tools, SearchSource.TypedValues, SearchSource.Web,
        -> null
    }

    private fun chipsOf(response: SearchResponse): List<ActionChip> = response.chips.flatMap { result ->
        when (result) {
            is TypedValueResult -> result.value.actions.map { ActionChip.Typed(it, result.value) }

            is WebResult -> listOf(
                ActionChip.Web(result.engine.id, result.engine.name, response.text.trim(), result.url),
            )

            is EntryResult, is ToolResult, is CommandResult -> emptyList()
        }
    }.distinctBy { it.key }

    private fun bannerBlocks(text: String, banners: List<SearchBanner>, rowBlocks: List<SearchBlock.Rows>) =
        banners
            .filter { banner -> rowBlocks.none { it.source == banner.source } }
            .filter { text.count(Char::isLetterOrDigit) >= it.source.minTextLength }
            .map { SearchBlock.Banner(it) }

    private fun keyOf(result: SearchResult, chips: List<ActionChip>): String? = when (result) {
        is EntryResult -> rowOfEntry(result)?.key

        is CommandResult -> SearchRow.Command(result.command).key

        is ToolResult.Calculation ->
            SearchRow.CALCULATOR_KEY.takeIf { result.result !is CalculatorResult.Failure }

        is ToolResult.Conversion -> SearchRow.CONVERTER_KEY

        is ToolResult.TimeZone -> SearchRow.TIME_ZONE_KEY

        is ToolResult.DateOffset -> SearchRow.DATE_OFFSET_KEY

        is ToolResult.TimeZoneDifference -> SearchRow.TIME_ZONE_DIFFERENCE_KEY

        is TypedValueResult -> chips.firstOrNull { it is ActionChip.Typed }?.key

        is WebResult -> chips.firstOrNull { it.key == "web:${result.engine.id}" }?.key
    }
}

internal fun AppEntry.toRow() = SearchRow.App(
    appId = id,
    label = label,
    profile = profileKind,
    availability = when {
        isSuspended -> Availability.Suspended
        isProfilePaused -> Availability.Paused
        else -> Availability.Available
    },
    hidden = when (hiddenLevel) {
        ModelHiddenLevel.Shown -> HiddenLevel.Everywhere
        ModelHiddenLevel.SearchOnly -> HiddenLevel.SearchOnly
        ModelHiddenLevel.Never -> HiddenLevel.Never
    },
)

internal fun AppIndex.appIdOf(result: EntryResult): AppEntryId? =
    searchableApps().firstOrNull { it.id.toSearchId() == result.id }?.id
