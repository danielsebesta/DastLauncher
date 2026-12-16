package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import dev.sebesta.dastlauncher.core.designsystem.component.DastLogo
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * The frame of a first-run page (Welcome, Ready): the Dast logo, the heading and the text sit in the upper middle of
 * the window and scroll when they outgrow it, while the page's actions stay pinned at the bottom, in thumb reach above
 * the navigation bar. A tall window then has its air above the logo and between text and actions instead of an empty
 * lower half.
 *
 * When the actions alone need more than half the window (200 % font in a short or landscape window), pinning them
 * would leave the text a sliver cut mid-line, or nothing at all; the whole page then scrolls as one column with the
 * actions at its end, so nothing is clipped.
 */
@Composable
internal fun OnboardingPage(
    title: String,
    actions: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier = modifier.fillMaxSize()) {
        SubcomposeLayout(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = Spacing.ExtraLarge),
        ) { constraints ->
            // The probe is measured, never placed, and carries no semantics, so tests and TalkBack see one copy.
            val actionsHeight = subcompose(PageSlot.ActionsProbe) {
                Box(Modifier.clearAndSetSemantics {}) { OnboardingActions(actions) }
            }.maxOfOrNull { it.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)).height } ?: 0
            val pinned = !constraints.hasBoundedHeight || actionsHeight <= constraints.maxHeight * MAX_PINNED_SHARE
            val page = subcompose(PageSlot.Page) {
                if (pinned) {
                    PinnedActionsPage(title, actions, content)
                } else {
                    ScrollingPage(title, actions, content)
                }
            }.map { it.measure(constraints) }
            layout(constraints.maxWidth, constraints.maxHeight) { page.forEach { it.place(0, 0) } }
        }
    }
}

@Composable
private fun PinnedActionsPage(
    title: String,
    actions: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(vertical = Spacing.ExtraLarge),
                verticalArrangement = Arrangement.spacedBy(Spacing.Large, UpperMiddle),
            ) {
                OnboardingHeading(title)
                content()
            }
        }
        OnboardingActions(actions)
    }
}

@Composable
private fun ScrollingPage(
    title: String,
    actions: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = Spacing.ExtraLarge),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        OnboardingHeading(title)
        content()
        OnboardingActions(actions)
    }
}

@Composable
private fun OnboardingHeading(title: String) {
    DastLogo()
    Text(
        text = title,
        modifier = Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineLarge,
    )
}

@Composable
private fun OnboardingActions(actions: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = Spacing.Large, bottom = Spacing.ExtraLarge),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        content = actions,
    )
}

private enum class PageSlot { ActionsProbe, Page }

/** Above this share of the window, pinned actions would crowd the text out; the page scrolls as one instead. */
private const val MAX_PINNED_SHARE = 0.5f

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
