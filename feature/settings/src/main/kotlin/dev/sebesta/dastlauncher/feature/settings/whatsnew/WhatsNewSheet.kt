package dev.sebesta.dastlauncher.feature.settings.whatsnew

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WhatsNewSheet(state: WhatsNewState, onClose: () -> Unit) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    DastBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
    ) {
        WhatsNewContent(
            state = state,
            onClose = { scope.launch { sheetState.hide() }.invokeOnCompletion { onClose() } },
        )
    }
}
