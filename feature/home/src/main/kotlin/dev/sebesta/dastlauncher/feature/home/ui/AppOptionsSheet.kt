package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.feature.home.AppOptions
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData

/**
 * A small stand-in for the app sheet, so every gesture that asks for it has somewhere to go. The app sheet spec
 * replaces it (home and rail spec rule 53).
 *
 * The modal sheet is still experimental in Material 3, so the opt-in lives here until the design system wraps it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppOptionsSheet(
    options: AppOptions,
    onOpen: () -> Unit,
    onFavouriteChange: (Boolean) -> Unit,
    onAppInfo: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.navigationBarsPadding()) {
            Text(
                text = options.app.label,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(
                    horizontal = HomeTokens.RowHorizontalPadding,
                    vertical = HomeTokens.RowVerticalPadding,
                ),
            )
            OptionItem(stringResource(R.string.home_app_action_open), onOpen)
            if (options.canFavourite) {
                if (options.isFavourite) {
                    OptionItem(stringResource(R.string.home_options_remove_favourite)) { onFavouriteChange(false) }
                } else {
                    OptionItem(stringResource(R.string.home_options_add_favourite)) { onFavouriteChange(true) }
                }
            }
            OptionItem(stringResource(R.string.home_options_app_info), onAppInfo)
        }
    }
}

@Composable
private fun OptionItem(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = HomeTokens.RowMinHeight)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = HomeTokens.RowHorizontalPadding),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview
@Composable
private fun AppOptionsSheetPreview() {
    DastLauncherTheme {
        AppOptionsSheet(
            options = AppOptions(PreviewData.entry("Messages", "M"), isFavourite = false, canFavourite = true),
            onOpen = {},
            onFavouriteChange = {},
            onAppInfo = {},
            onDismiss = {},
        )
    }
}
