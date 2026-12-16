package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

/**
 * The properties for a modal bottom sheet over home, with each bar's icon tone chosen for what really is behind it:
 * the screen under the sheet's scrim at the status bar, the sheet's [containerColor] at the navigation bar. The sheet
 * draws in its own window, which decides the bars while it is shown, and Material picks both tones from the sheet's
 * colour alone: a light sheet put dark status icons on a dark wallpaper under the scrim (second emulator pass, bug 5).
 * The overlay is registered with the window's [SystemBarIconsHost] too, so the window under the sheet agrees.
 *
 * Material 3 still marks the sheet's properties experimental; the opt-in stays here.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun sheetPropertiesOverScreen(containerColor: Color = BottomSheetDefaults.ContainerColor): ModalBottomSheetProperties {
    val icons = registerSystemBarOverlay(
        SystemBarOverlay(statusBar = BottomSheetDefaults.ScrimColor, navigationBar = containerColor),
    )
    return remember(icons) {
        if (icons == null) {
            ModalBottomSheetProperties()
        } else {
            ModalBottomSheetProperties(
                isAppearanceLightStatusBars = icons.darkStatusBarIcons,
                isAppearanceLightNavigationBars = icons.darkNavigationBarIcons,
            )
        }
    }
}
