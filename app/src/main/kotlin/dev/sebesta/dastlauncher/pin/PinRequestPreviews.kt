package dev.sebesta.dastlauncher.pin

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.shortcuts.PinProfileKind
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestKind
import dev.sebesta.dastlauncher.data.shortcuts.PinSheet
import dev.sebesta.dastlauncher.data.shortcuts.PinSheetVariant

private val previewSheet = PinSheet(
    variant = PinSheetVariant.Confirm,
    kind = PinRequestKind.Shortcut,
    label = "Example site",
    requestingAppLabel = "Browser",
    profileKind = PinProfileKind.Personal,
)

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PinRequestContentPreview() {
    DastLauncherTheme {
        PinRequestContent(state = PinRequestUiState(sheet = previewSheet), onEvent = {})
    }
}

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PinRequestContentWorkPreview() {
    DastLauncherTheme {
        PinRequestContent(
            state = PinRequestUiState(sheet = previewSheet.copy(profileKind = PinProfileKind.Work)),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PinRequestContentAlreadyPinnedPreview() {
    DastLauncherTheme {
        PinRequestContent(
            state = PinRequestUiState(
                sheet = previewSheet.copy(variant = PinSheetVariant.AlreadyInFavourites),
            ),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PinRequestContentPrivateSpacePreview() {
    DastLauncherTheme {
        PinRequestContent(
            state = PinRequestUiState(
                sheet = previewSheet.copy(
                    profileKind = PinProfileKind.Private,
                    variant = PinSheetVariant.PrivateSpaceRefused,
                ),
            ),
            onEvent = {},
        )
    }
}

private val previewWidgetSheet = PinSheet(
    variant = PinSheetVariant.Confirm,
    kind = PinRequestKind.AppWidget,
    label = "Weather",
    requestingAppLabel = "Weather",
    profileKind = PinProfileKind.Personal,
)

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PinRequestContentWidgetPreview() {
    DastLauncherTheme {
        PinRequestContent(state = PinRequestUiState(sheet = previewWidgetSheet), onEvent = {})
    }
}

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PinRequestContentWidgetWorkPreview() {
    DastLauncherTheme {
        PinRequestContent(
            state = PinRequestUiState(sheet = previewWidgetSheet.copy(profileKind = PinProfileKind.Work)),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun PinRequestContentWidgetLapsedPreview() {
    DastLauncherTheme {
        PinRequestContent(
            state = PinRequestUiState(
                sheet = previewWidgetSheet.copy(variant = PinSheetVariant.CannotAddAnymore),
            ),
            onEvent = {},
        )
    }
}
