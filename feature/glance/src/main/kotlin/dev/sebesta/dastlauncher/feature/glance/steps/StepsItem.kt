package dev.sebesta.dastlauncher.feature.glance.steps

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.GlanceItem
import dev.sebesta.dastlauncher.feature.glance.R
import java.text.NumberFormat

@Composable
internal fun StepsItem(
    count: Long?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedContent(
        targetState = count,
        modifier = modifier,
        transitionSpec = { fadeIn(effects) togetherWith fadeOut(effects) },
        contentKey = { it != null },
        label = "glance steps",
    ) { shown ->
        if (shown != null) {
            GlanceItem(
                icon = rememberVectorPainter(Icons.AutoMirrored.Outlined.DirectionsWalk),
                text = stepsText(shown),
                onClickLabel = stringResource(R.string.glance_action_open_steps),
                onClick = onClick,
                onLongClick = onLongClick,
                verticalPadding = Spacing.ExtraSmall,
            )
        }
    }
}

@Composable
private fun stepsText(count: Long): String {
    val locale = LocalLocale.current.platformLocale
    val number = remember(count, locale) { NumberFormat.getIntegerInstance(locale).format(count) }
    return pluralStringResource(R.plurals.glance_steps, count.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(), number)
}

@Preview
@Composable
private fun StepsItemPreview() {
    DastLauncherTheme { StepsItem(count = 6_240, onClick = {}, onLongClick = {}) }
}
