package dev.sebesta.dastlauncher.core.testing

/** How a foldable is held while a scene is recorded; [Flat] covers every non-folding display. */
enum class DevicePosture {
    Flat,
    Book,
    Tabletop,
}

/**
 * One display configuration in the shared device test matrix.
 *
 * Sizes are in dp and describe the usable window, not a marketing resolution: screenshot tests size their
 * scene to [widthDp] x [heightDp] so layout, rail reach, hinge avoidance and 200 % font behaviour are
 * recorded per configuration instead of only on a default phone. [hingeWidthDp] is the dead band a fold
 * hinge occupies across the middle of the window (0 when there is none); content must never sit under it.
 */
enum class DeviceMatrix(
    val widthDp: Int,
    val heightDp: Int,
    val posture: DevicePosture = DevicePosture.Flat,
    val hingeWidthDp: Int = 0,
) {
    SmallPhone(widthDp = 320, heightDp = 640),
    Phone(widthDp = 411, heightDp = 891),
    SquarePhone(widthDp = 480, heightDp = 480),
    FlipCover(widthDp = 342, heightDp = 382),
    FlipOpen(widthDp = 360, heightDp = 880),
    FoldInner(widthDp = 673, heightDp = 841, hingeWidthDp = 24),
    FoldInnerBook(widthDp = 673, heightDp = 841, posture = DevicePosture.Book, hingeWidthDp = 24),
    FoldInnerTabletop(widthDp = 841, heightDp = 673, posture = DevicePosture.Tabletop, hingeWidthDp = 24),
    FoldUltra(widthDp = 720, heightDp = 864, hingeWidthDp = 24),
    Tablet(widthDp = 800, heightDp = 1280),
    Desktop(widthDp = 1280, heightDp = 800),
    ;

    /** The Material window size class the width falls into; large-screen layouts key off this, not the name. */
    val isLargeScreen: Boolean get() = widthDp >= LARGE_SCREEN_MIN_WIDTH_DP

    /** True when the window is wider than tall, so list/detail panes sit side by side instead of stacking. */
    val isLandscape: Boolean get() = widthDp > heightDp

    companion object {
        /** Android 17 large-screen threshold: at and above this width resizability opt-outs stop applying. */
        const val LARGE_SCREEN_MIN_WIDTH_DP: Int = 600

        /** The configurations every home scene records; narrower scenes may pick a subset. */
        val homeScenes: List<DeviceMatrix> =
            listOf(SmallPhone, Phone, SquarePhone, FlipCover, FlipOpen, FoldInner, FoldUltra, Tablet)

        /** Fold postures and hinge configurations, for continuity and hinge-avoidance scenes. */
        val foldScenes: List<DeviceMatrix> = listOf(FlipCover, FlipOpen, FoldInnerBook, FoldInnerTabletop, FoldUltra)
    }
}
