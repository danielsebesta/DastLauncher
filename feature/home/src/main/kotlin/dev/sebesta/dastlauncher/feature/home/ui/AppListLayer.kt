package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.WorkApps
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide

/**
 * The app list: section headers and rows in one lazy list, so scrubbing and browsing share one scroll position.
 * After the last section come the "Work apps" row and the private space, which no rail entry selects yet.
 *
 * @param profileRows the work row and the private space with their callbacks.
 * @param selectedSection the section the rail is on, or null.
 * @param hideOthers true while scrubbing with masking on: other sections keep their height but are invisible.
 * @param fadeOthers how far the other sections have faded back in after a scrub, 0 when fully back.
 */
@Composable
internal fun AppListLayer(
    sections: List<AppSection>,
    selectedSection: Int?,
    hideOthers: Boolean,
    fadeOthers: () -> Float,
    listState: LazyListState,
    environment: RowEnvironment,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    profileRows: ProfileRows = ProfileRows(),
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = contentPadding,
        userScrollEnabled = !hideOthers,
    ) {
        sections.forEachIndexed { index, section ->
            val alpha = {
                when {
                    index == selectedSection -> 1f
                    hideOthers -> 0f
                    else -> 1f - fadeOthers()
                }
            }
            item(key = "section:${section.label}") {
                SectionHeader(section.label, environment.thumbSide, alpha)
            }
            items(section.entries, key = { "row:${rowId(it.id)}" }) { app ->
                AppRow(app, RowLayer.AppList, environment, alpha)
            }
        }
        profileRows(environment, alpha = { if (hideOthers) 0f else 1f - fadeOthers() }, profileRows)
    }
}

private fun LazyListScope.profileRows(environment: RowEnvironment, alpha: () -> Float, rows: ProfileRows) {
    rows.workApps?.let { workApps ->
        item(key = "work-apps") {
            WorkAppsRow(workApps, environment.thumbSide, alpha, rows.onWorkPausedChange)
        }
    }
    rows.privateSpace?.let { space ->
        item(key = "private-space") {
            PrivateSpaceHeader(space.isLocked, environment.thumbSide, alpha, rows.onPrivateLockChange)
        }
        items(space.entries, key = { "row:${rowId(it.id)}" }) { app ->
            AppRow(app, RowLayer.AppList, environment, alpha)
        }
    }
}

/** The index of each section's header in the flat list, for scrolling to a section. */
internal fun sectionStartIndexes(sections: List<AppSection>): List<Int> {
    var next = 0
    return sections.map { section ->
        next.also { next += 1 + section.entries.size }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AppListLayerPreview() {
    DastLauncherTheme {
        AppListLayer(
            sections = PreviewData.sections,
            selectedSection = 2,
            hideOthers = false,
            fadeOthers = { 0f },
            listState = rememberLazyListState(),
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Right),
            contentPadding = PaddingValues.Absolute(left = 16.dp, right = 48.dp, top = 120.dp),
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AppListLayerScrubbingPreview() {
    DastLauncherTheme {
        AppListLayer(
            sections = PreviewData.sections,
            selectedSection = 2,
            hideOthers = true,
            fadeOthers = { 1f },
            listState = rememberLazyListState(),
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Left),
            contentPadding = PaddingValues.Absolute(left = 48.dp, right = 16.dp, top = 120.dp),
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AppListLayerProfilesPreview() {
    val vault = PreviewData.entry("Vault", "V", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
    DastLauncherTheme {
        AppListLayer(
            sections = PreviewData.sections.takeLast(2),
            selectedSection = 0,
            hideOthers = false,
            fadeOthers = { 0f },
            listState = rememberLazyListState(),
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Right),
            contentPadding = PaddingValues.Absolute(left = 16.dp, right = 48.dp, top = 120.dp),
            profileRows = ProfileRows(
                workApps = WorkApps(isPaused = true, canPause = true),
                privateSpace = PrivateSpace(PreviewData.PRIVATE_SERIAL, false, null, listOf(vault)),
            ),
        )
    }
}
