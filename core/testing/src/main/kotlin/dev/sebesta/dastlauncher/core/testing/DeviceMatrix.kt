package dev.sebesta.dastlauncher.core.testing

enum class DevicePosture {
    Flat,
    Book,
    Tabletop,
}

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

    val isLargeScreen: Boolean get() = widthDp >= LARGE_SCREEN_MIN_WIDTH_DP

    val isLandscape: Boolean get() = widthDp > heightDp

    companion object {
        const val LARGE_SCREEN_MIN_WIDTH_DP: Int = 600

        val homeScenes: List<DeviceMatrix> =
            listOf(SmallPhone, Phone, SquarePhone, FlipCover, FlipOpen, FoldInner, FoldUltra, Tablet)

        val foldScenes: List<DeviceMatrix> = listOf(FlipCover, FlipOpen, FoldInnerBook, FoldInnerTabletop, FoldUltra)
    }
}
