package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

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
