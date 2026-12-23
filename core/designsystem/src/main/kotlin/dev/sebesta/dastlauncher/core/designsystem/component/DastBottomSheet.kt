package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.input.EscapeGoesBack
import dev.sebesta.dastlauncher.core.designsystem.input.EscapeWithoutFocusGoesBack
import dev.sebesta.dastlauncher.core.designsystem.input.escapeGoesBack
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DastBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    modifier: Modifier = Modifier,
    sheetMaxWidth: Dp = BottomSheetDefaults.SheetMaxWidth,
    shape: Shape = BottomSheetDefaults.ExpandedShape,
    containerColor: Color = BottomSheetDefaults.ContainerColor,
    content: @Composable ColumnScope.() -> Unit,
) {
    val escape = remember { EscapeGoesBack() }
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier.statusBarsPadding().escapeGoesBack(escape),
        sheetState = sheetState,
        sheetMaxWidth = sheetMaxWidth,
        shape = shape,
        containerColor = containerColor,
        properties = sheetPropertiesOverScreen(containerColor),
    ) {
        EscapeWithoutFocusGoesBack(escape)
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun DastBottomSheetPreview() {
    DastLauncherTheme {
        DastBottomSheet(onDismissRequest = {}, sheetState = rememberBottomSheetState(SheetValue.Expanded)) {
            Text("Sheet")
        }
    }
}
