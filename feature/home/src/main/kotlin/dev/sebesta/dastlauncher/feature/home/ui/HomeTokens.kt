package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterConfig

/** The sizes of home and rail, in one place until the design system carries them (home and rail spec 2.1 to 2.3). */
internal object HomeTokens {
    /** The row pitch: 64 dp from one row's top to the next, taller only when the label wraps (spec rule 5). */
    val RowMinHeight = 64.dp
    val RowVerticalPadding = 4.dp
    val AppIconSize = 48.dp
    val RowLabelSize = 20.sp
    val RowLabelLineHeight = 28.sp

    /** From the left edge to the icon, for both thumb sides (spec rule 6). */
    val RowStartMargin = 24.dp

    /** A folder row's icon place holds its first four apps' icons, two by two. */
    val FolderIconSize = 20.dp
    val FolderIconGap = 4.dp

    /** Between the icon and the label. */
    val IconLabelGap = 16.dp

    /** The end of the row, away from the strip. */
    val RowEndMargin = 16.dp

    /** With the rail on the left, rows start this far after the strip. */
    val StripGap = 8.dp
    val TagGap = 4.dp

    /** Between the last favourite and the app list (spec rule 4). */
    val ListGap = 24.dp

    /** Rows that scroll under the column's top line fade out over this height (spec rule 7). */
    val TopFade = 16.dp

    /** Rows that scroll toward the navigation bar or the gesture bar fade out over this height. */
    val BottomFade = 24.dp

    val MinPitch = 14.dp
    val MaxPitch = 40.dp
    val ThinningPitch = 18.dp
    val RailBottomMargin = 16.dp

    /** Room the search button keeps in the top corner until it moves into the header's date line. */
    val GlanceHeaderTopGap = 56.dp
    val GlyphEdgeInset = 24.dp
    val GlyphFontSize = 18.sp
    val StarGlyphSize = 18.dp
    val SymbolsGlyphRadius = 4.dp
    val BubbleGlyphSize = 24.dp
    val DotRadius = 2.dp

    val WaveBase = 20.dp
    val WaveDeadZone = 24.dp
    val WaveCap = 56.dp

    /** The part of the wave reach that is left while battery saver is on. */
    const val REDUCED_WAVE_SHARE = 0.5f

    val BubbleSize = 56.dp
    val BubbleGap = 16.dp
    val BubbleLift = 48.dp

    val ChooseEngage = 72.dp
    val ChooseDisengage = 48.dp
    val SwipeArm = ArbiterConfig.DEFAULT_ARM_DISTANCE_DP.dp

    /** Under the status bar, the search button's row: the column never scrolls up into it. */
    val SearchClearance = 56.dp

    /** The header's bottom edge sits this far above the top line. */
    val HeaderGap = 8.dp

    /** Material 3's opacity for disabled content: paused-work and archived apps stay tappable but dimmed. */
    const val DIMMED_ALPHA = 0.38f

    /** The column's top line, the first favourite's place and the landing line, as a share of usable height. */
    const val TOP_LINE_SHARE = 0.45f
    const val MAX_GLYPH_FONT_SCALE = 1.3f
    const val MAX_BUBBLE_FONT_SCALE = 2f
}
