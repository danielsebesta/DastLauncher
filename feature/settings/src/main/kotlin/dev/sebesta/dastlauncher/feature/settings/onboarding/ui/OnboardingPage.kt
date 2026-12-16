package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastLogo
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * The frame of a first-run page (Welcome, Ready): the Dast logo, the heading and the text sit in the upper middle of
 * the window and scroll when they outgrow it (200 % font, a landscape phone), while the page's actions stay pinned
 * at the bottom, in thumb reach above the navigation bar. A tall window then has its air above the logo and between
 * text and actions instead of an empty lower half.
 */
@Composable
internal fun OnboardingPage(
    title: String,
    actions: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Spacing.ExtraLarge)) {
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(vertical = Spacing.ExtraLarge),
                    verticalArrangement = Arrangement.spacedBy(Spacing.Large, UpperMiddle),
                ) {
                    DastLogo()
                    Text(
                        text = title,
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    content()
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.Large, bottom = Spacing.ExtraLarge),
                verticalArrangement = Arrangement.spacedBy(Spacing.Small),
                content = actions,
            )
        }
    }
}

/** A third of the way down rather than the centre, so the block reads as a page top with air above it. */
private val UpperMiddle = BiasAlignment.Vertical(bias = -0.35f)

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun OnboardingPagePreview() {
    DastLauncherTheme {
        OnboardingPage(
            title = "Ready",
            actions = { Button(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Continue") } },
        ) {
            Text(text = "DastLauncher is your home screen now.", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
