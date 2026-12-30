package dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun DemoOutcome(hint: String, outcome: DemoOutcomeText?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
    ) {
        if (outcome == null) {
            SupportingLine(hint)
        } else {
            Text(
                text = outcome.title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleSmall,
            )
            SupportingLine(outcome.result)
            outcome.note?.let { SupportingLine(it) }
        }
    }
}

@Composable
private fun SupportingLine(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Preview(widthDp = 360)
@Composable
private fun DemoOutcomePreview() {
    DastLauncherTheme {
        DemoOutcome(hint = "", outcome = DemoOutcomeText("Swipe up", "Would run: Search"))
    }
}
