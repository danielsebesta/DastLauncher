package dev.sebesta.dastlauncher.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        if (uiState == HomeUiState.HomeRoleMissing) {
            Button(onClick = { onEvent(HomeEvent.RequestHomeRole) }) {
                Text(stringResource(R.string.home_set_as_home_app))
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenHomeRoleMissingPreview() {
    DastLauncherTheme {
        HomeScreen(uiState = HomeUiState.HomeRoleMissing, onEvent = {})
    }
}
