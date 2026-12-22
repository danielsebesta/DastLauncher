package dev.sebesta.dastlauncher.feature.home.demo

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.ui.InDirection
import dev.sebesta.dastlauncher.feature.home.ui.RailController

private const val FINGER_ALPHA = 0.28f
private const val RESTING_ROWS = 3

@Composable
internal fun HomeDemoList(
    sections: List<HomeDemoSection>,
    entries: List<RailEntry>,
    controller: RailController,
    direction: LayoutDirection,
) {
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val finger = DastTheme.onWallpaperColors.onWallpaper
    val scrubbing = controller.hasBubble.value
    val selected = controller.selectedEntry.intValue.takeIf { scrubbing && it in 1..entries.lastIndex } ?: 0
    Box(
        Modifier.fillMaxSize().drawBehind {
            val strength = controller.strength.value.coerceIn(0f, 1f)
            if (strength > 0f) {
                drawCircle(finger, FingerRadius.toPx(), controller.finger, alpha = strength * FINGER_ALPHA)
            }
        },
    ) {
        AnimatedContent(
            targetState = selected,
            transitionSpec = { fadeIn(effects) togetherWith fadeOut(effects) },
            label = "home demo section",
        ) { entry ->
            val section = sections.getOrNull(entry - 1)
            InDirection(direction) { if (section == null) DemoRest(sections) else DemoSection(section) }
        }
    }
}

private val FingerRadius = 18.dp

@Composable
private fun DemoRest(sections: List<HomeDemoSection>) {
    Column(Modifier.demoPadding(), verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        sections.mapNotNull { it.apps.firstOrNull() }.take(RESTING_ROWS).forEach { DemoRow(it) }
    }
}

@Composable
private fun DemoSection(section: HomeDemoSection) {
    val ink = DastTheme.onWallpaperColors
    Column(Modifier.demoPadding(), verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        Text(
            text = section.label,
            style = ink.shadowed(MaterialTheme.typography.titleMedium),
            color = ink.onWallpaper,
        )
        section.apps.forEach { DemoRow(it) }
    }
}

private fun Modifier.demoPadding() = fillMaxWidth().padding(
    start = Spacing.ExtraLarge,
    top = Spacing.ExtraExtraLarge,
    end = Sizes.MinTouchTarget,
)

@Composable
private fun DemoRow(app: AppEntry) {
    val ink = DastTheme.onWallpaperColors
    Row(
        modifier = Modifier.fillMaxWidth().height(Sizes.MinTouchTarget),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(id = app.id, label = app.label, size = Sizes.AppIconSmall)
        Text(
            text = app.label,
            style = ink.shadowed(MaterialTheme.typography.bodyLarge),
            color = ink.onWallpaper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(widthDp = 340, heightDp = 300)
@Composable
private fun DemoSectionPreview() {
    DastLauncherTheme { DemoSection(HomeDemoSections.Letters.first()) }
}
