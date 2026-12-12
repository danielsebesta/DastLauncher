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

    /** The header starts this far under the status bar (design brief section 1). */
    val HeaderTopMargin = 32.dp

    /** Free space between the header and the first favourite: 28 to 40 dp (design brief section 1). */
    val HeaderGap = 32.dp

    /** The action button: its size, its margins and its corners at rest and pressed (design brief section 3). */
    val ActionButtonSize = 56.dp
    val ActionButtonBottomMargin = 16.dp
    val ActionButtonSideMargin = 20.dp
    val ActionButtonCorner = 20.dp
    val ActionButtonPressedCorner = 12.dp

    /** What the action button keeps free above the navigation bar: 56 + 16 + 16 dp. Lists end above it. */
    val ActionButtonZone = 88.dp

    /** Material 3's opacity for disabled content: paused-work and archived apps stay tappable but dimmed. */
    const val DIMMED_ALPHA = 0.38f

    /**
     * The lowest the column's top line may be: favourites sit in the lower two thirds, in thumb reach, directly
     * under the header (design brief section 1).
     */
    const val TOP_LINE_SHARE = 1f / 3f

    /** The solid Material You scrim under the open list (design brief section 5, 92 to 100 %). */
    const val LIST_SCRIM_ALPHA = 0.96f

    /** The share of the button's width a swipe up must travel to run the button's second action. */
    const val ACTION_SWIPE_SHARE = 0.75f
    const val MAX_GLYPH_FONT_SCALE = 1.3f
    const val MAX_BUBBLE_FONT_SCALE = 2f
}
