package dev.sebesta.dastlauncher.core.designsystem.component

enum class SegmentedPosition {
    Single,

    First,

    Middle,

    Last,
}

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
