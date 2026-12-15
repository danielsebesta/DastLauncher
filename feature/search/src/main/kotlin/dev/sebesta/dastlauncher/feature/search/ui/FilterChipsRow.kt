package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/** "All" and one chip per block that has results; choosing one shows only that block, uncapped (rule 10). */
@Composable
internal fun FilterChipsRow(
    sources: List<SearchSource>,
    selected: SearchSource?,
    onSelect: (SearchSource?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(R.string.search_filters_name)
    LazyRow(
        modifier = modifier.semantics { contentDescription = name },
        contentPadding = PaddingValues(horizontal = Spacing.Large),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        item(key = "all") {
            SearchFilterChip(
                label = stringResource(R.string.search_filter_all),
                selected = selected == null,
                onClick = { onSelect(null) },
            )
        }
        items(sources, key = { it.name }) { source ->
            SearchFilterChip(
                label = stringResource(source.labelRes()),
                selected = selected == source,
                onClick = { onSelect(source) },
            )
        }
    }
}

@Composable
private fun SearchFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label) },
        leadingIcon = if (selected) {
            {
                Icon(
                    painter = painterResource(R.drawable.search_ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            }
        } else {
            null
        },
        shape = SearchChipDefaults.shape,
        colors = SearchChipDefaults.filterColors(),
        border = null,
    )
}

@Preview(widthDp = 360)
@Composable
private fun FilterChipsRowPreview() {
    SearchPreviewTheme {
        FilterChipsRow(
            sources = listOf(SearchSource.Apps, SearchSource.Tools, SearchSource.Contacts),
            selected = SearchSource.Apps,
            onSelect = {},
        )
    }
}
