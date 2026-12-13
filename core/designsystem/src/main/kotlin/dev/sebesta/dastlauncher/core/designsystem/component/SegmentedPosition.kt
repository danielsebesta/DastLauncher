package dev.sebesta.dastlauncher.core.designsystem.component

/** Position of an item within a segmented card group or connected button group. */
enum class SegmentedPosition {
    /** The only item in a 1-item group; all four corners take the outer radius. */
    Single,

    /** The first item in a multi-item group. */
    First,

    /** Any interior item in a group of three or more items. */
    Middle,

    /** The last item in a multi-item group. */
    Last,
}

/** Resolves the [SegmentedPosition] for [index] inside a group of [count] items. */
fun segmentedPositionFor(index: Int, count: Int): SegmentedPosition {
    require(count > 0) { "Segmented group must contain at least one item, was $count" }
    require(index in 0 until count) { "Index $index out of bounds for count $count" }
    return when {
        count == 1 -> SegmentedPosition.Single
        index == 0 -> SegmentedPosition.First
        index == count - 1 -> SegmentedPosition.Last
        else -> SegmentedPosition.Middle
    }
}
