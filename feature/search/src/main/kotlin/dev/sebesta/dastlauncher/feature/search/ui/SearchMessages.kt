package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage

@Composable
internal fun SearchMessage.text(): String = when (this) {
    is SearchMessage.AppUnavailable -> stringResource(R.string.search_message_app_unavailable, label)
    SearchMessage.NothingCanOpen -> stringResource(R.string.search_message_nothing_can_open)
    SearchMessage.Copied -> stringResource(R.string.search_message_copied)
}
