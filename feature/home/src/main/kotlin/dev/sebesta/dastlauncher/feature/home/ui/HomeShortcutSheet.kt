package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.ShortcutSheetActionName
import dev.sebesta.dastlauncher.feature.home.ShortcutSheetOriginState
import dev.sebesta.dastlauncher.feature.home.ShortcutSheetState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.ShortcutSheetAction
import dev.sebesta.dastlauncher.feature.home.data.ShortcutSheetOrigin
import dev.sebesta.dastlauncher.feature.home.data.shortcutSheetActions

/**
 * The Shortcut sheet: the same modal bottom sheet shell as the home menu (standard motion, drag handle,
 * scrolls at 200% font), a header that starts the shortcut when tapped, and exactly the actions
 * [shortcutSheetActions] decides — an action that does not apply is left out, never disabled.
 * "Remove from favorites" and "Remove from list" are different rows on purpose: the first takes a listed
 * PWA out of the favorites block only, the second (destructive, last) takes it out completely. Both are
 * undoable from the snackbar the view model shows after them.
 *
 * Rename and Folder are pages of this sheet, not dialogs over it: Back returns to the actions, and the
 * page change is the motion scheme's spatial spring with its effects fade (snap under reduced motion,
 * where the scheme itself is snap-only). Nothing here animates linearly.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeShortcutSheet(
    state: ShortcutSheetState,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
    onEvent: (HomeEvent) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        properties = sheetPropertiesOverScreen(),
        onDismissRequest = { onEvent(HomeEvent.ShortcutOptionsDismissed) },
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
    ) {
        HomeShortcutSheetContent(state, loadShortcutRowIcon, onEvent)
    }
}

private enum class ShortcutSheetPage { Actions, Rename, Folder }

/** Sheet body without the modal wrapper, for previews and goldens. */
@Composable
internal fun HomeShortcutSheetContent(
    state: ShortcutSheetState,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shortcut = state.shortcut
    var page by remember(shortcut.key) { mutableStateOf(ShortcutSheetPage.Actions) }
    BackHandler(enabled = page != ShortcutSheetPage.Actions) { page = ShortcutSheetPage.Actions }
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
    AnimatedContent(
        targetState = page,
        transitionSpec = {
            val forward = targetState.ordinal > initialState.ordinal
            val enter = fadeIn(effects) + slideInHorizontally(spatial) { width ->
                if (forward) width / PAGE_SLIDE_DIVISOR else -width / PAGE_SLIDE_DIVISOR
            }
            val exit = fadeOut(effects) + slideOutHorizontally(spatial) { width ->
                if (forward) -width / PAGE_SLIDE_DIVISOR else width / PAGE_SLIDE_DIVISOR
            }
            enter togetherWith exit
        },
        label = "shortcut sheet page",
    ) { shown ->
        when (shown) {
            ShortcutSheetPage.Actions -> ShortcutActionsPage(
                state = state,
                loadShortcutRowIcon = loadShortcutRowIcon,
                onEvent = onEvent,
                onPage = { page = it },
                modifier = modifier,
            )

            ShortcutSheetPage.Rename -> ShortcutRenamePage(
                state = state,
                onEvent = onEvent,
                onBack = { page = ShortcutSheetPage.Actions },
                modifier = modifier,
            )

            ShortcutSheetPage.Folder -> ShortcutFolderPage(
                state = state,
                onEvent = onEvent,
                onBack = { page = ShortcutSheetPage.Actions },
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun ShortcutActionsPage(
    state: ShortcutSheetState,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
    onEvent: (HomeEvent) -> Unit,
    onPage: (ShortcutSheetPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shortcut = state.shortcut
    val origin = when (val opened = state.origin) {
        ShortcutSheetOriginState.Home -> ShortcutSheetOrigin.Home
        is ShortcutSheetOriginState.Folder -> ShortcutSheetOrigin.Folder(opened.folderId)
    }
    val actions = shortcutSheetActions(shortcut, state.isFavourite, origin)
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.home_app_action_open)) {
                    onEvent(HomeEvent.ShortcutRowLaunchRequested(shortcut, null))
                }
                .semantics(mergeDescendants = true) { heading() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            ShortcutIcon(shortcut, loadShortcutRowIcon)
            Column {
                Text(text = shortcut.label, style = MaterialTheme.typography.titleMedium)
                shortcut.ownerLabel?.let { owner ->
                    Text(
                        text = owner,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        SegmentedCardGroup {
            actions.forEach { action ->
                item {
                    SettingsNavigationRow(
                        title = actionTitle(action, shortcut.ownerLabel),
                        onClick = {
                            when (action) {
                                ShortcutSheetAction.Rename -> onPage(ShortcutSheetPage.Rename)
                                ShortcutSheetAction.Folder -> onPage(ShortcutSheetPage.Folder)
                                else -> onEvent(HomeEvent.ShortcutSheetActionChosen(action.name()))
                            }
                        },
                        showChevron = action is ShortcutSheetAction.Folder ||
                            action is ShortcutSheetAction.Rename,
                        destructive = action is ShortcutSheetAction.RemoveFromList,
                    )
                }
            }
        }
    }
}

/**
 * Rename, with the app sheet's rules (app-popup rule 22): blank returns the shortcut to its own label,
 * and the reset row names that label so the user sees what blank means before choosing it.
 */
@Composable
private fun ShortcutRenamePage(
    state: ShortcutSheetState,
    onEvent: (HomeEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shortcut = state.shortcut
    var text by remember(shortcut.key, shortcut.label) { mutableStateOf(shortcut.label) }
    val save = {
        onEvent(HomeEvent.ShortcutRename(text.trim()))
        onBack()
    }
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(
            text = stringResource(R.string.home_shortcut_rename_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text(stringResource(R.string.home_shortcut_rename_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { save() }),
            modifier = Modifier.fillMaxWidth(),
        )
        if (shortcut.label != shortcut.systemLabel) {
            TextButton(onClick = {
                onEvent(HomeEvent.ShortcutRename(""))
                onBack()
            }) {
                Text(stringResource(R.string.home_shortcut_rename_reset, shortcut.systemLabel))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.home_shortcut_cancel)) }
            Button(onClick = save) { Text(stringResource(R.string.home_shortcut_save)) }
        }
    }
}

/**
 * The folder picker for a shortcut: every folder with its membership as a switch, read live from the
 * state, and a new-folder field at the end. Toggling writes at once, as the App sheet's picker does;
 * there is no separate confirm to forget.
 */
@Composable
@Suppress("LongMethod")
private fun ShortcutFolderPage(
    state: ShortcutSheetState,
    onEvent: (HomeEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var newFolder by remember(state.shortcut.key) { mutableStateOf("") }
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.home_shortcut_back)) }
            Text(
                text = stringResource(R.string.home_shortcut_folder_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
        }
        if (state.folders.isNotEmpty()) {
            SegmentedCardGroup {
                state.folders.forEach { folder ->
                    item {
                        SettingsSwitchRow(
                            title = folder.name,
                            checked = folder.isMember,
                            onCheckedChange = { member ->
                                onEvent(HomeEvent.ShortcutFolderMembershipChanged(folder.id, member))
                            },
                        )
                    }
                }
            }
        }
        OutlinedTextField(
            value = newFolder,
            onValueChange = { newFolder = it },
            label = { Text(stringResource(R.string.home_shortcut_new_folder_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (newFolder.isNotBlank()) {
                        onEvent(HomeEvent.ShortcutFolderCreated(newFolder.trim()))
                        newFolder = ""
                    }
                },
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Button(
                onClick = {
                    onEvent(HomeEvent.ShortcutFolderCreated(newFolder.trim()))
                    newFolder = ""
                },
                enabled = newFolder.isNotBlank(),
            ) {
                Text(stringResource(R.string.home_shortcut_create_folder))
            }
        }
    }
}

@Composable
private fun actionTitle(action: ShortcutSheetAction, ownerLabel: String?): String = when (action) {
    ShortcutSheetAction.Rename -> stringResource(R.string.home_shortcut_rename)

    ShortcutSheetAction.Folder -> stringResource(R.string.home_shortcut_folder)

    ShortcutSheetAction.OpenOwnerSheet ->
        stringResource(R.string.home_shortcut_open_owner_sheet, ownerLabel.orEmpty())

    ShortcutSheetAction.AddToFavourites -> stringResource(R.string.home_shortcut_add_to_favourites)

    is ShortcutSheetAction.RemoveFromFolder -> stringResource(R.string.home_shortcut_remove_from_folder)

    ShortcutSheetAction.RemoveFromFavourites -> stringResource(R.string.home_shortcut_remove_from_favourites)

    ShortcutSheetAction.RemoveFromList -> stringResource(R.string.home_shortcut_remove_from_list)
}

private fun ShortcutSheetAction.name(): ShortcutSheetActionName = when (this) {
    ShortcutSheetAction.Rename -> ShortcutSheetActionName.Rename
    ShortcutSheetAction.Folder -> ShortcutSheetActionName.Folder
    ShortcutSheetAction.OpenOwnerSheet -> ShortcutSheetActionName.OpenOwnerSheet
    ShortcutSheetAction.AddToFavourites -> ShortcutSheetActionName.AddToFavourites
    is ShortcutSheetAction.RemoveFromFolder -> ShortcutSheetActionName.RemoveFromFolder
    ShortcutSheetAction.RemoveFromFavourites -> ShortcutSheetActionName.RemoveFromFavourites
    ShortcutSheetAction.RemoveFromList -> ShortcutSheetActionName.RemoveFromList
}

private const val PAGE_SLIDE_DIVISOR = 8

@Preview(widthDp = 360)
@Composable
private fun HomeShortcutSheetContentPreview() {
    DastLauncherTheme {
        HomeShortcutSheetContent(
            state = ShortcutSheetState(PreviewData.previewShortcut, isFavourite = true),
            loadShortcutRowIcon = null,
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun HomeShortcutSheetContentLargeFontPreview() {
    DastLauncherTheme {
        HomeShortcutSheetContent(
            state = ShortcutSheetState(
                PreviewData.previewShortcut.copy(label = "A very long progressive web app name"),
                isFavourite = false,
            ),
            loadShortcutRowIcon = null,
            onEvent = {},
        )
    }
}
