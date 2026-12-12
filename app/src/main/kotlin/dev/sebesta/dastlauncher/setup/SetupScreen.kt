package dev.sebesta.dastlauncher.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

/** Stands in for the onboarding and settings described in docs/specs/settings-backup-onboarding.md. */
@Composable
fun SetupScreen(
    uiState: SetupUiState,
    onEvent: (SetupEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .safeDrawingPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
            )
            when (uiState) {
                SetupUiState.Loading -> Unit

                SetupUiState.HomeRoleMissing -> {
                    Text(stringResource(R.string.setup_home_role_missing))
                    Button(onClick = { onEvent(SetupEvent.RequestHomeRole) }) {
                        Text(stringResource(R.string.setup_set_as_home_screen))
                    }
                }

                SetupUiState.HomeRoleHeld -> Text(stringResource(R.string.setup_home_role_held))
            }
        }
    }
}

@Preview
@Composable
private fun SetupScreenHomeRoleMissingPreview() {
    DastLauncherTheme {
        SetupScreen(uiState = SetupUiState.HomeRoleMissing, onEvent = {})
    }
}

@Preview
@Composable
private fun SetupScreenHomeRoleHeldPreview() {
    DastLauncherTheme {
        SetupScreen(uiState = SetupUiState.HomeRoleHeld, onEvent = {})
    }
}
