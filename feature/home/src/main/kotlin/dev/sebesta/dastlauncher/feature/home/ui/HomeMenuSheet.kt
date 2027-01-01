package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.ModeSwitcherState
import dev.sebesta.dastlauncher.feature.home.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeMenuSheet(
    onEvent: (HomeEvent) -> Unit,
    onDismiss: () -> Unit,
    modeSwitcher: ModeSwitcherState = ModeSwitcherState(),
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    DastBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        HomeMenuContent(
            onEvent = onEvent,
            onDismiss = onDismiss,
            modeSwitcher = modeSwitcher,
        )
    }
}

@Composable
internal fun HomeMenuContent(
    onEvent: (HomeEvent) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    wallpaperAvailable: Boolean = wallpaperChooserAvailable(),
    modeSwitcher: ModeSwitcherState = ModeSwitcherState(),
) {
    fun choose(event: HomeEvent) {
        onDismiss()
        onEvent(event)
    }
    val title = stringResource(R.string.home_menu_title)
    Column(
        modifier
            .fillMaxWidth()
            .semantics { paneTitle = title }
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = Spacing.Large, end = Spacing.Large, bottom = Spacing.Medium),
    ) {
        SegmentedCardGroup {
            homeMenuRows(
                wallpaperAvailable = wallpaperAvailable,
                modeSwitcher = modeSwitcher,
                onChoose = ::choose,
            )
        }
    }
}

private fun SegmentedCardGroupScope.homeMenuRows(
    wallpaperAvailable: Boolean,
    modeSwitcher: ModeSwitcherState,
    onChoose: (HomeEvent) -> Unit,
) {
    if (modeSwitcher.modes.isNotEmpty()) {
        item {
            ModeSwitcherRow(
                state = modeSwitcher,
                onClick = { onChoose(HomeEvent.ModeSwitcherRequested) },
            )
        }
    }
    menuRow(R.string.home_menu_widgets, Icons.Outlined.Widgets) { onChoose(HomeEvent.AddWidgetRequested) }
    menuRow(R.string.home_menu_edit_favourites, Icons.Outlined.SwapVert) {
        onChoose(HomeEvent.EditFavouritesRequested)
    }
    if (wallpaperAvailable) {
        menuRow(R.string.home_menu_wallpaper, Icons.Outlined.Image) { onChoose(HomeEvent.WallpaperRequested) }
    }
    menuRow(R.string.home_settings_row, Icons.Outlined.Settings) { onChoose(HomeEvent.OpenSettingsRequested) }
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
            onEvent = {},
            onDismiss = {},
            wallpaperAvailable = false,
        )
    }
}
