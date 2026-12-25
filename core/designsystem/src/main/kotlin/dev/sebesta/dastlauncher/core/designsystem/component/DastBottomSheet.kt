package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.input.EscapeGoesBack
import dev.sebesta.dastlauncher.core.designsystem.input.EscapeWithoutFocusGoesBack
import dev.sebesta.dastlauncher.core.designsystem.input.escapeGoesBack
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DastBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    modifier: Modifier = Modifier,
    sheetMaxWidth: Dp = BottomSheetDefaults.SheetMaxWidth,
    shape: Shape = BottomSheetDefaults.ExpandedShape,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable ColumnScope.() -> Unit,
) {
    val escape = remember { EscapeGoesBack() }
    val leaving = leavesWithItsOwner(sheetState)
    ModalBottomSheet(
        onDismissRequest = { if (!leaving) onDismissRequest() },
        modifier = modifier.statusBarsPadding().escapeGoesBack(escape),
        sheetState = sheetState,
        sheetMaxWidth = sheetMaxWidth,
        shape = shape,
        containerColor = containerColor,
        contentWindowInsets = { WindowInsets.ime.only(WindowInsetsSides.Bottom) },
        properties = sheetPropertiesOverScreen(containerColor),
    ) {
        EscapeWithoutFocusGoesBack(escape)
        Column(if (leaving) Modifier.takesNoTouches() else Modifier) { content() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun leavesWithItsOwner(sheetState: SheetState): Boolean {
    val exit = LocalSheetExit.current ?: return false
    var gone by remember { mutableStateOf(false) }
    if (!gone) {
        DisposableEffect(exit) {
            exit.openSheets++
            onDispose { exit.openSheets-- }
        }
    }
    LaunchedEffect(exit.leaving) {
        if (exit.leaving) {
            sheetState.hideWhateverTouchesIt()
            gone = true
        } else if (sheetState.targetValue == SheetValue.Hidden && sheetState.hasExpandedState) {
            gone = false
            sheetState.show()
        }
    }
    return exit.leaving
}

@OptIn(ExperimentalMaterial3Api::class)
private suspend fun SheetState.hideWhateverTouchesIt() {
    while (isVisible) {
        try {
            hide()
        } catch (_: CancellationException) {
            currentCoroutineContext().ensureActive()
            withFrameNanos {}
        }
    }
}

private fun Modifier.takesNoTouches(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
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
