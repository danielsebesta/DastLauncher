package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.ModeSwitcherState
import dev.sebesta.dastlauncher.feature.home.R

/**
 * Empty-space long-press home menu (gestures r17–20). Structure follows the glance header menu sheet; rows reuse
 * existing [HomeEvent] paths. The widget picker stays reachable via "Widgets" (when shown) and "Add widget".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeMenuSheet(
    showWidgetsRow: Boolean,
    onEvent: (HomeEvent) -> Unit,
    onDismiss: () -> Unit,
    showLockScreenRow: Boolean = false,
    /** Modes for the switcher row (D9); the row is absent while no mode exists. */
    modeSwitcher: ModeSwitcherState = ModeSwitcherState(),
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        properties = sheetPropertiesOverScreen(),
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
    ) {
        HomeMenuContent(
            showWidgetsRow = showWidgetsRow,
            onEvent = onEvent,
            onDismiss = onDismiss,
            showLockScreenRow = showLockScreenRow,
            modeSwitcher = modeSwitcher,
        )
    }
}

/** Sheet body without the modal wrapper, for previews and goldens. */
@Composable
internal fun HomeMenuContent(
    showWidgetsRow: Boolean,
    onEvent: (HomeEvent) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    wallpaperAvailable: Boolean = wallpaperChooserAvailable(),
    showLockScreenRow: Boolean = false,
    modeSwitcher: ModeSwitcherState = ModeSwitcherState(),
) {
    fun choose(event: HomeEvent) {
        onDismiss()
        onEvent(event)
    }
    // Scrolls when the rows outgrow a short window or a 200 % font, so the last action stays reachable.
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(
            text = stringResource(R.string.home_menu_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
        SegmentedCardGroup {
            homeMenuRows(
                showWidgetsRow = showWidgetsRow,
                wallpaperAvailable = wallpaperAvailable,
                showLockScreenRow = showLockScreenRow,
                modeSwitcher = modeSwitcher,
                onChoose = ::choose,
            )
        }
    }
}

private fun SegmentedCardGroupScope.homeMenuRows(
    showWidgetsRow: Boolean,
    wallpaperAvailable: Boolean,
    showLockScreenRow: Boolean,
    modeSwitcher: ModeSwitcherState,
    onChoose: (HomeEvent) -> Unit,
) {
    homeMenuPrimaryRows(onChoose)
    // The mode switcher sits with the primary rows: it changes what home
    // shows, so it is not buried under wallpaper and settings. Absent
    // entirely while the user has made no mode.
    if (modeSwitcher.modes.isNotEmpty()) {
        item {
            ModeSwitcherRow(
                state = modeSwitcher,
                onClick = { onChoose(HomeEvent.ModeSwitcherRequested) },
            )
        }
    }
    // One widgets row: preference gate uses "Widgets", otherwise the always-available "Add widget".
    if (showWidgetsRow) {
        menuRow(R.string.home_menu_widgets, Icons.Outlined.Widgets) { onChoose(HomeEvent.AddWidgetRequested) }
    } else {
        menuRow(R.string.home_action_add_widget, Icons.Outlined.Widgets) { onChoose(HomeEvent.AddWidgetRequested) }
    }
    item {
        SettingsNavigationRow(
            title = stringResource(R.string.home_menu_edit_favourites),
            summary = stringResource(R.string.home_menu_edit_favourites_summary),
            onClick = { onChoose(HomeEvent.EditFavouritesRequested) },
            icon = menuIcon(Icons.Outlined.FavoriteBorder),
            showChevron = false,
        )
    }
    if (wallpaperAvailable) {
        menuRow(R.string.home_menu_wallpaper, Icons.Outlined.Image) { onChoose(HomeEvent.WallpaperRequested) }
    }
    menuRow(R.string.home_settings_row, Icons.Outlined.Settings) { onChoose(HomeEvent.OpenSettingsRequested) }
    if (showLockScreenRow) {
        menuRow(R.string.home_action_lock_screen, Icons.Outlined.Lock) { onChoose(HomeEvent.LockScreenRequested) }
    }
}

private fun SegmentedCardGroupScope.homeMenuPrimaryRows(onChoose: (HomeEvent) -> Unit) {
    menuRow(R.string.home_action_search, Icons.Outlined.Search) { onChoose(HomeEvent.OpenSearchRequested) }
    menuRow(R.string.home_action_open_app_list, Icons.Outlined.Apps) { onChoose(HomeEvent.OpenAppListRequested) }
}

private fun SegmentedCardGroupScope.menuRow(
    titleRes: Int,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    item {
        SettingsNavigationRow(
            title = stringResource(titleRes),
            onClick = onClick,
            icon = menuIcon(icon),
            showChevron = false,
        )
    }
}

@Composable
private fun wallpaperChooserAvailable(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Intent(Intent.ACTION_SET_WALLPAPER).resolveActivity(context.packageManager) != null
    }
}

@Composable
private fun menuIcon(image: ImageVector) = rememberVectorPainter(image)

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeMenuContentPreview() {
    DastLauncherTheme {
        HomeMenuContent(
            showWidgetsRow = true,
            onEvent = {},
            onDismiss = {},
            wallpaperAvailable = true,
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeMenuContentMinimalPreview() {
    DastLauncherTheme {
        HomeMenuContent(
            showWidgetsRow = false,
            onEvent = {},
            onDismiss = {},
            wallpaperAvailable = false,
        )
    }
}
