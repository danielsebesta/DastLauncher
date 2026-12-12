package dev.sebesta.dastlauncher.core.ui.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.R

/**
 * The explanation every notification access request starts with (settings spec rule 15, notifications spec rule 3):
 * what the access is for, what never leaves memory, "Continue" and "Not now".
 *
 * A build from outside an app store shows the three-step restricted settings guide straight away; a store build offers
 * it behind the "Blocked by 'Restricted setting'?" link (settings spec rule 21). The host draws it in a modal bottom
 * sheet and closes it once [accessGranted] turns true.
 *
 * @param outsideStore true when Android 13+ may block the access behind "Allow restricted settings".
 */
@Composable
fun NotificationAccessExplanation(
    onContinue: () -> Unit,
    onOpenAccess: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onNotNow: () -> Unit,
    modifier: Modifier = Modifier,
    outsideStore: Boolean = false,
    accessGranted: Boolean = false,
) {
    var guideShown by rememberSaveable(outsideStore) { mutableStateOf(outsideStore) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Text(
            text = stringResource(R.string.ui_notification_access_title),
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = stringResource(R.string.ui_notification_access_why),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(R.string.ui_notification_access_private),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.End),
        ) {
            TextButton(onClick = onNotNow) { Text(text = stringResource(R.string.ui_notification_access_not_now)) }
            Button(onClick = onContinue) { Text(text = stringResource(R.string.ui_notification_access_continue)) }
        }
        if (guideShown) {
            RestrictedSettingsGuide(
                onOpenAccess = onOpenAccess,
                onOpenAppInfo = onOpenAppInfo,
                accessGranted = accessGranted,
            )
        } else {
            TextButton(onClick = { guideShown = true }) {
                Text(text = stringResource(R.string.ui_notification_access_restricted_link))
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun NotificationAccessExplanationPreview() {
    DastLauncherTheme {
        NotificationAccessExplanation(onContinue = {}, onOpenAccess = {}, onOpenAppInfo = {}, onNotNow = {})
    }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun NotificationAccessExplanationSideloadedPreview() {
    DastLauncherTheme {
        NotificationAccessExplanation(
            onContinue = {},
            onOpenAccess = {},
            onOpenAppInfo = {},
            onNotNow = {},
            outsideStore = true,
        )
    }
}
