package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterConfig

/** The sizes of home and rail that are home's own, in one place (home and rail spec 2.1 to 2.3). */
internal object HomeTokens {
    val RowVerticalPadding = 4.dp

    /** From the left edge to the icon, for both thumb sides (spec rule 6). */
    val RowStartMargin = 24.dp

    /**
     * A folder row's icon place is a 40 dp tonal plate holding its first four apps' icons two by two: 13 + 2 + 13 dp
     * inside the plate's 28.8 dp inner area, like a legacy icon on its plate.
     */
    val FolderIconSize = 13.dp
    val FolderIconGap = 2.dp

    /** Between the icon and the label. */
    val IconLabelGap = 16.dp

    /** The end of the row, away from the strip. */
    val RowEndMargin = 16.dp

    /** With the rail on the left, rows start this far after the strip. */
    val StripGap = 8.dp
    val TagGap = 4.dp

    /** Between the last favourite and the app list (spec rule 4). */
    val ListGap = 24.dp

    /**
     * A letter heading in the list. Not a touch target, so it needs no 48 dp; at 40 dp the letter sits with the apps it
     * heads rather than floating between two groups (polish audit, 2026-12-15).
     */
    val SectionHeaderHeight = 40.dp

    /** Rows that scroll under the column's top line fade out over this height (spec rule 7). */
    val TopFade = 16.dp

    /** Rows that scroll toward the navigation bar or the gesture bar fade out over this height. */
    val BottomFade = 24.dp

    /**
     * The rail's span as a share of the usable height, anchored above the Dast Button: a shorter strip in thumb
     * reach, starting around the middle of the window, whose size never follows the header or clock height
     * (maintainer, 2026-12-17). The app list itself still fills the whole window behind the header.
     */
    const val RAIL_SPAN_FRACTION = 0.52f

    val MinPitch = 14.dp

    /**
     * The widest slot: tighter than the old 40 dp so a sparse alphabet reads as one strip (maintainer, 2026-12-13),
     * and airier than 24 dp so each glyph reads on its own (maintainer, 2026-12-19).
     */
    val MaxPitch = 30.dp
    val ThinningPitch = 18.dp
    val GlyphEdgeInset = 24.dp
    val GlyphFontSize = 18.sp
    val StarGlyphSize = 18.dp
    val SymbolsGlyphRadius = 4.dp
    val GearGlyphSize = 18.dp

    /** Soft drop shadow under rail glyphs over bright wallpaper (maintainer polish, 2026-12-13). */
    val GlyphShadowRadius = 2.dp
    val GlyphShadowDy = 1.dp

    const val GLYPH_SHADOW_ALPHA = 0.35f

    /** Where a jumped-to section lands in a short window, as a fraction of its height below the status bar. */
    const val LANDING_WINDOW_FRACTION = 0.15f

    /** Where home's arrival starts each time it comes back on screen: a little smaller and transparent. */
    const val ARRIVAL_SCALE_FROM = 0.94f
    const val ARRIVAL_ALPHA_FROM = 0f

    /** How visible the rest of the list stays while a letter is scrubbed: dimmed, not gone. */
    const val SCRUB_DIMMED_ALPHA = 0.3f
    val BubbleGlyphSize = 24.dp
    val DotRadius = 2.dp

    /** How far the wave's peak sits inward of the finger at the edge, so the thumb never covers the letter. */
    val WaveBase = 80.dp

    /** Half the widest rail glyph: the bubble's gap is measured from the glyph's edge, not its centre. */
    val GlyphHalfWidth = 8.dp

    /** Room kept between the bubble and the far safe edge when the wave is at its deepest. */
    val WaveEdgeMargin = 16.dp

    /** The part of the wave depth that is left while battery saver is on. */
    const val REDUCED_WAVE_SHARE = 0.5f

    /** The rail teach hint (parity O4): room kept inward of the strip for the hand and its text. */
    val TeachHintRoom = 180.dp
    val TeachHandPadRadius = 5.dp
    val TeachFingerWidth = 10.dp
    val TeachFingerLength = 30.dp

    /** The clear gap between the scrub bubble and the edge of the glyph it names. */
    val BubbleGap = 12.dp

    val ChooseEngage = 72.dp
    val ChooseDisengage = 48.dp
    val SwipeArm = ArbiterConfig.DEFAULT_ARM_DISTANCE_DP.dp

    /** The header starts this far under the status bar (design brief section 1). */
    val HeaderTopMargin = 32.dp

    /**
     * Space between the header's measured bottom and the column's first item. The free space the eye sees is this plus
     * the date's and the header's own 4 dp paddings and a row's 8 dp of air above its icon: 32 dp, inside the brief's
     * 28 to 40 dp (design brief section 1). At 32 dp here the visible gap was 52 dp (polish audit, 2026-12-15).
     */
    val HeaderGap = 16.dp

    /**
     * A window shorter than this, such as a phone in landscape, is compact: Material's compact height class. The
     * header's margins shrink and the bottom zone gives way to [ActionButtonSideZone] so the favourites keep room.
     */
    val CompactHeight = 480.dp
    val HeaderTopMarginCompact = 8.dp
    val HeaderGapCompact = 8.dp

    /** Moved clock and favourites: the header stays this far under the status bar at least. */
    val BlockMinTopGap = 4.dp

    /** One step of the move handle's "Move up" and "Move down". */
    val BlockMoveStep = 24.dp

    /** Room kept for favourites above the bottom zone however far down the block is moved. */
    val BlockMinRoom = 112.dp

    /** The lowest the moved header's top may be, as a share of the window height. */
    const val BLOCK_MAX_TOP_SHARE = 0.38f

    /** The Dast Button: its size, its margins and its corners at rest and pressed (design brief section 3). */
    val ActionButtonSize = 56.dp
    val ActionButtonBottomMargin = 16.dp
    val ActionButtonSideMargin = 20.dp
    val ActionButtonCorner = 20.dp
    val ActionButtonPressedCorner = 12.dp

    /** What the Dast Button keeps free above the navigation bar: 56 + 16 + 16 dp. Lists end above it. */
    val ActionButtonZone = 88.dp

    /** What the Dast Button keeps free beside it in a compact window: 20 + 56 + 20 dp. Rows end before it. */
    val ActionButtonSideZone = 96.dp

    /** The solid Material You scrim under the open list (design brief section 5, 92 to 100 %). */
    const val LIST_SCRIM_ALPHA = 0.96f

    /** The share of the button's width a swipe up must travel to run the button's second action. */
    const val ACTION_SWIPE_SHARE = 0.75f
    const val MAX_GLYPH_FONT_SCALE = 1.3f
}
