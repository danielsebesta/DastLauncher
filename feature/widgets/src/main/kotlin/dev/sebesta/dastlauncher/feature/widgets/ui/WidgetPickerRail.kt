package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.picker.SUGGESTIONS_RAIL_LETTER
import kotlin.math.roundToInt

/**
 * Picker-side letter rail: glyphs stay visible at rest; tap or scrub jumps to a letter section. Built in
 * `feature/widgets` with design-system tokens because home's alphabet rail is internal to that module.
 */
@Composable
internal fun WidgetPickerRail(
    letters: List<String>,
    selectedIndex: Int,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (letters.isEmpty()) return
    val glyphs = rememberRailGlyphs(letters)
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val currentOnJump by rememberUpdatedState(onJump)
    var committed by remember(letters, selectedIndex) {
        mutableIntStateOf(selectedIndex.coerceIn(0, letters.lastIndex))
    }
    val jump: (Int) -> Unit = { index ->
        committed = index
        currentOnJump(index)
    }
    Box(
        modifier = modifier
            .width(Sizes.MinTouchTarget)
            .fillMaxHeight()
            .testTag(WidgetPickerTestTags.RAIL)
            .railSemantics(letters, committed, jump)
            .focusable()
            .railPointers(letters, jump)
            .drawBehind {
                drawRailGlyphs(glyphs, committed, onSurface, onVariant)
            },
    )
}

@Composable
private fun Modifier.railSemantics(
    letters: List<String>,
    committed: Int,
    onJump: (Int) -> Unit,
): Modifier {
    val railName = stringResource(R.string.widgets_picker_rail_name)
    val symbolsDescription = stringResource(R.string.widgets_picker_rail_symbols)
    val suggestionsDescription = stringResource(R.string.widgets_picker_suggestions)
    val stateDescription = stringResource(
        R.string.widgets_picker_rail_state,
        letterAnnouncement(letters[committed], symbolsDescription, suggestionsDescription),
        committed + 1,
        letters.size,
    )
    val jumpActions = railJumpActions(letters, committed, symbolsDescription, suggestionsDescription, onJump)
    return semantics {
        contentDescription = railName
        this.stateDescription = stateDescription
        progressBarRangeInfo = ProgressBarRangeInfo(
            current = committed.toFloat(),
            range = 0f..letters.lastIndex.toFloat().coerceAtLeast(0f),
            steps = (letters.size - 2).coerceAtLeast(0),
        )
        setProgress { target ->
            onJump(target.roundToInt().coerceIn(0, letters.lastIndex))
            true
        }
        customActions = jumpActions
    }
}

private fun Modifier.railPointers(letters: List<String>, onJump: (Int) -> Unit): Modifier =
    pointerInput(letters) {
        detectTapGestures { offset ->
            onJump(indexAt(offset.y, size.height.toFloat(), letters.size))
        }
    }.pointerInput(letters) {
        detectVerticalDragGestures(
            onDragStart = { offset ->
                onJump(indexAt(offset.y, size.height.toFloat(), letters.size))
            },
            onVerticalDrag = { change, _ ->
                change.consume()
                onJump(indexAt(change.position.y, size.height.toFloat(), letters.size))
            },
        )
    }

/** The letters laid out once, at rest and selected weight, so scrubbing never measures text while it draws. */
private class RailGlyphs(val rest: List<TextLayoutResult>, val selected: List<TextLayoutResult>)

/**
 * Measures every letter when the letters, the style or the density change. The font scale is capped so a glyph
 * stays inside the narrow strip at the system's largest setting.
 */
@Composable
private fun rememberRailGlyphs(letters: List<String>): RailGlyphs {
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelLarge
    val density = LocalDensity.current
    return remember(letters, labelStyle, density, measurer) {
        val capped = Density(density.density, fontScale = density.fontScale.coerceAtMost(RAIL_MAX_FONT_SCALE))
        val restStyle = labelStyle.copy(fontWeight = FontWeight.Medium)
        val selectedStyle = labelStyle.copy(fontWeight = FontWeight.Bold)
        RailGlyphs(
            rest = letters.map { measurer.measure(it, restStyle, density = capped) },
            selected = letters.map { measurer.measure(it, selectedStyle, density = capped) },
        )
    }
}

private fun DrawScope.drawRailGlyphs(glyphs: RailGlyphs, committed: Int, onSurface: Color, onVariant: Color) {
    val pitch = size.height / glyphs.rest.size.coerceAtLeast(1)
    glyphs.rest.indices.forEach { index ->
        val isSelected = index == committed
        val layout = if (isSelected) glyphs.selected[index] else glyphs.rest[index]
        val centerY = pitch * (index + 0.5f)
        drawText(
            textLayoutResult = layout,
            color = if (isSelected) onSurface else onVariant,
            topLeft = Offset(
                x = (size.width - layout.size.width) / 2f,
                y = centerY - layout.size.height / 2f,
            ),
        )
    }
}

private const val RAIL_MAX_FONT_SCALE = 1.3f

private fun indexAt(y: Float, height: Float, count: Int): Int {
    if (count <= 1) return 0
    return (y / (height / count)).toInt().coerceIn(0, count - 1)
}

private fun letterAnnouncement(
    letter: String,
    symbolsDescription: String,
    suggestionsDescription: String,
): String = when (letter) {
    AppSection.OTHER -> symbolsDescription
    SUGGESTIONS_RAIL_LETTER -> suggestionsDescription
    else -> letter
}

@Composable
private fun railJumpActions(
    letters: List<String>,
    selectedIndex: Int,
    symbolsDescription: String,
    suggestionsDescription: String,
    onJump: (Int) -> Unit,
): List<CustomAccessibilityAction> {
    val previous = stringResource(R.string.widgets_picker_rail_action_previous)
    val next = stringResource(R.string.widgets_picker_rail_action_next)
    val first = stringResource(R.string.widgets_picker_rail_action_first)
    val last = stringResource(R.string.widgets_picker_rail_action_last)
    return buildList {
        if (selectedIndex > 0) {
            add(
                CustomAccessibilityAction(previous) {
                    onJump(selectedIndex - 1)
                    true
                },
            )
        }
        if (selectedIndex < letters.lastIndex) {
            add(
                CustomAccessibilityAction(next) {
                    onJump(selectedIndex + 1)
                    true
                },
            )
        }
        add(
            CustomAccessibilityAction(first) {
                onJump(0)
                true
            },
        )
        add(
            CustomAccessibilityAction(last) {
                onJump(letters.lastIndex)
                true
            },
        )
        letters.forEachIndexed { index, letter ->
            add(
                CustomAccessibilityAction(
                    letterAnnouncement(letter, symbolsDescription, suggestionsDescription),
                ) {
                    onJump(index)
                    true
                },
            )
        }
    }
}

@Preview
@Composable
private fun WidgetPickerRailPreview() {
    DastLauncherTheme {
        WidgetPickerRail(
            letters = listOf(SUGGESTIONS_RAIL_LETTER, "A", "B", "C", AppSection.OTHER),
            selectedIndex = 1,
            onJump = {},
        )
    }
}
