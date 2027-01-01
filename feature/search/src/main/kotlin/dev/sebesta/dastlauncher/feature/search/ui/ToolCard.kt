package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.Durations
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import kotlinx.coroutines.delay

private const val LONGEST_LARGE_ANSWER = 20
private const val MARK_START_SCALE = 0.5f

@Composable
internal fun ToolCard(
    expression: String,
    lines: List<ToolLine>,
    highlighted: Boolean,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth().padding(vertical = Spacing.ExtraSmall),
        shape = MaterialTheme.shapes.extraLarge,
        color = if (highlighted) colors.secondaryContainer else colors.surfaceContainerHigh,
        contentColor = if (highlighted) colors.onSecondaryContainer else colors.onSurface,
    ) {
        val labelWidth = labelColumnWidth(lines)
        Column {
            lines.forEachIndexed { index, line ->
                ToolCardLine(
                    line = line,
                    expression = expression.takeIf { index == 0 },
                    isBestMatch = highlighted && index == 0,
                    labelWidth = labelWidth,
                    onCopy = onCopy,
                )
            }
        }
    }
}

@Composable
private fun ToolCardLine(
    line: ToolLine,
    expression: String?,
    isBestMatch: Boolean,
    labelWidth: Dp,
    onCopy: (String) -> Unit,
) {
    val haptics = rememberDastHaptics()
    var confirmed by remember(line) { mutableStateOf(false) }
    LaunchedEffect(confirmed) {
        if (confirmed) {
            delay(Durations.Confirmation)
            confirmed = false
        }
    }
    val copyLabel = line.copied?.let { stringResource(R.string.search_action_copy_number, it) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = line.description }
            .copies(line, copyLabel) { text, isTap ->
                if (isTap) haptics.perform(DastHaptic.Success)
                confirmed = true
                onCopy(text)
            }
            .heightIn(min = Sizes.MinTouchTarget)
            .padding(SearchLayout.ToolContentPadding),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (expression != null) {
                Text(text = expression, style = MaterialTheme.typography.titleMedium.leftToRight())
            }
            LabelledAnswer(line, isAnswer = expression != null, labelWidth = labelWidth)
        }
        LineMark(confirmed = confirmed, isBestMatch = isBestMatch)
    }
}

@Composable
private fun LabelledAnswer(line: ToolLine, isAnswer: Boolean, labelWidth: Dp) {
    val typography = MaterialTheme.typography
    val isLarge = isAnswer && line.copied != null && line.text.length <= LONGEST_LARGE_ANSWER
    val style = if (isLarge) typography.headlineMedium else typography.titleLarge
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
        if (line.label != null) {
            Text(
                text = line.label,
                modifier = Modifier.alignByBaseline().widthIn(min = labelWidth),
                style = typography.labelLarge,
            )
        }
        Text(text = line.text, modifier = Modifier.alignByBaseline(), style = style.leftToRight())
    }
}

@Composable
private fun labelColumnWidth(lines: List<ToolLine>): Dp {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge
    val density = LocalDensity.current
    val labels = lines.mapNotNull(ToolLine::label)
    return remember(labels, style, density) {
        with(density) { (labels.maxOfOrNull { measurer.measure(it, style).size.width } ?: 0).toDp() }
    }
}

@Composable
private fun LineMark(confirmed: Boolean, isBestMatch: Boolean) {
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    AnimatedContent(
        targetState = confirmed,
        transitionSpec = {
            (fadeIn(effects) + scaleIn(spatial, initialScale = MARK_START_SCALE)) togetherWith
                (fadeOut(effects) + scaleOut(spatial, targetScale = MARK_START_SCALE))
        },
        label = "copied mark",
    ) { showsCheck ->
        when {
            showsCheck -> Icon(
                painter = painterResource(R.drawable.search_ic_check),
                contentDescription = stringResource(R.string.search_message_copied),
                tint = LocalContentColor.current,
            )

            isBestMatch -> BestMatchMark()

            else -> Box(Modifier.size(Sizes.RowIcon))
        }
    }
}

private fun Modifier.copies(
    line: ToolLine,
    label: String?,
    onCopy: (text: String, isTap: Boolean) -> Unit,
): Modifier {
    val text = line.copied ?: return this
    val inFull = line.copiedInFull
    return combinedClickable(
        onClickLabel = label,
        onClick = { onCopy(text, true) },
        onLongClick = if (inFull == null) null else ({ onCopy(inFull, false) }),
    )
}

private fun TextStyle.leftToRight() = copy(textDirection = TextDirection.Ltr)

@Preview(widthDp = 360)
@Composable
private fun ToolCardPreview() {
    SearchPreviewTheme {
        ToolCard(
            expression = "255",
            lines = listOf(
                ToolLine(text = "FF", description = "255 equals FF", copied = "FF", label = "HEX"),
                ToolLine(text = "255", description = "255 equals 255", copied = "255", label = "DEC"),
            ),
            highlighted = true,
            onCopy = {},
        )
    }
}
