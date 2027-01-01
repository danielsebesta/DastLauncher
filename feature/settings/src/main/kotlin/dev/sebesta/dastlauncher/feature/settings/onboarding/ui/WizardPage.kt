package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.WallpaperSample
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.core.designsystem.illustration.IllustrationImage
import dev.sebesta.dastlauncher.core.designsystem.illustration.hasRoomForIllustration
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun WizardPage(
    title: String,
    actions: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    demo: (@Composable () -> Unit)? = null,
    picture: Illustration? = null,
    textLines: Int = 1,
    centerContent: Boolean = false,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val roomForPicture = hasRoomForIllustration()
    val page: @Composable ColumnScope.() -> Unit = {
        if (demo != null) Box(Modifier.fillMaxWidth().height(demoHeight())) { demo() }
        if (picture != null && roomForPicture) {
            Crossfade(
                targetState = picture,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                label = "setup picture",
            ) { IllustrationImage(it, Modifier.width(Sizes.GuideIllustration)) }
        }
        WizardHeading(title, text, textLines, centerContent)
        content()
    }
    SubcomposeLayout(modifier.fillMaxSize().padding(horizontal = Spacing.ExtraLarge)) { constraints ->
        val actionsHeight = subcompose(PageSlot.ActionsProbe) {
            Box(Modifier.clearAndSetSemantics {}) { WizardActions(actions) }
        }.maxOfOrNull { it.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)).height } ?: 0
        val pinned = !constraints.hasBoundedHeight || actionsHeight <= constraints.maxHeight * MAX_PINNED_SHARE
        val placed = subcompose(PageSlot.Page) {
            if (pinned) {
                PinnedActionsPage(actions, centerContent, page)
            } else {
                ScrollingPage(actions, page)
            }
        }.map { it.measure(constraints) }
        layout(constraints.maxWidth, constraints.maxHeight) { placed.forEach { it.place(0, 0) } }
    }
}

@Composable
private fun PinnedActionsPage(
    actions: @Composable ColumnScope.() -> Unit,
    centerContent: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(top = Spacing.Large, bottom = Spacing.ExtraLarge),
                verticalArrangement = Arrangement.spacedBy(
                    Spacing.Large,
                    if (centerContent) Alignment.CenterVertically else Alignment.Top,
                ),
            ) {
                content()
            }
        }
        WizardActions(actions)
    }
}

@Composable
private fun ScrollingPage(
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
        content()
        WizardActions(actions)
    }
}

@Composable
private fun WizardHeading(title: String, text: String?, textLines: Int, centered: Boolean) {
    val alignment = if (centered) TextAlign.Center else TextAlign.Start
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Text(
            text = title,
            textAlign = alignment,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
        )
        if (text != null) {
            Text(
                text = text,
                minLines = textLines,
                textAlign = alignment,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
@ReadOnlyComposable
private fun demoHeight(): Dp {
    val window = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
    return (window * DEMO_SHARE).coerceIn(DemoMinHeight, DemoMaxHeight)
}

@Composable
private fun WizardActions(actions: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = Spacing.Large, bottom = Spacing.ExtraLarge),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        content = actions,
    )
}

private enum class PageSlot { ActionsProbe, Page }

private const val MAX_PINNED_SHARE = 0.5f

private const val DEMO_SHARE = 0.43f
private val DemoMinHeight = 200.dp
private val DemoMaxHeight = 380.dp

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun WizardPagePreview() {
    DastLauncherTheme {
        Surface {
            WizardPage(
                title = "Every app, one swipe away",
                text = "All your apps in one list.",
                actions = { Button(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Continue") } },
                demo = { WallpaperSample(Modifier.fillMaxSize()) {} },
            )
        }
    }
}
