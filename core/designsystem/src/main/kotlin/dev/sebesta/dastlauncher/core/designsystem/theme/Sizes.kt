package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.ui.unit.dp

/** Fixed component sizes. */
object Sizes {
    /** The smallest touch target for anything interactive. */
    val MinTouchTarget = 48.dp
    val AppIcon = 40.dp
    val AppIconSmall = 32.dp

    /** A large app icon, such as the one the pin-request screen shows. */
    val AppIconLarge = 48.dp

    /** The icon on a home row: one shared size for favourites, the list, folders and the settings entry (brief §1). */
    val HomeRowIcon = 40.dp
    val AppRowMinHeight = 56.dp

    /** A group heading in settings: tall enough for one line of label text with a little air, no more. */
    val SectionHeaderCompact = 32.dp

    /** A page's top bar: the 64 dp of a small Material top app bar, so every page title sits on one line. */
    val TopBarHeight = 64.dp

    /** Minimum height of each tile in a connected button group (vertical icon + label stack). */
    val ConnectedButtonMinHeight = 64.dp

    /** The home row pitch: 56 dp from one row's top to the next, taller only when the label wraps (brief §1). */
    val HomeRowMinHeight = 56.dp

    /**
     * How far the plate a home row wears while in use reaches past the icon and the label on each side, so the
     * pressed row reads as one button around both rather than a strip behind the name.
     */
    val RowPlateInset = 12.dp

    /** The media card's cover thumbnail, at the card's trailing edge. */
    val MediaCoverSize = 56.dp

    /** The wavy progress line: a 4 dp stroke with a 3 dp wave fits exactly. */
    val MediaProgressHeight = 10.dp

    /** The thumb that marks the chosen point while the progress line is scrubbed. */
    val MediaThumbWidth = 4.dp
    val MediaThumbHeight = 20.dp

    /** The play or pause pill, wider than the buttons beside it. */
    val MediaPlayButtonWidth = 72.dp

    /** Horizontal travel that turns a media-card swipe into a skip. */
    val MediaSwipeThreshold = 72.dp
    val ProfileBadge = 16.dp
    val UnreadMarker = 8.dp
    val LetterBubble = 80.dp

    /** The compact round bubble beside a scrubbed rail glyph. */
    val LetterBubbleCompact = 48.dp
    val EmptyStateIcon = 48.dp

    /** The app icon tile where the app introduces itself: the welcome screen and the About page. */
    val BrandLogo = 96.dp
    val RowIcon = 24.dp

    /** An icon beside a label inside a button, as Material's small buttons draw it. */
    val SmallIcon = 18.dp
    val Stroke = 1.dp
    val StrokeThick = 1.5.dp
    val ProfileBadgePadding = 2.dp

    /** Native background blur for the full-screen search overlay. */
    val SearchBackgroundBlurRadius = 24.dp
}
