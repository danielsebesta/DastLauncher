package dev.sebesta.dastlauncher.core.widgetlayout

/**
 * Ordered pages in a widget stack.
 * Spec §2.2: a stack holds 2 to 4 widgets. A single remaining page is valid only until the caller unstacks it.
 * [explicitHeightDp] is the user's stack height when set; otherwise height follows the tallest member.
 */
data class WidgetStack(
    val memberKeys: List<String>,
    val explicitHeightDp: Int? = null,
) {
    init {
        require(memberKeys.isNotEmpty())
        require(memberKeys.size <= WidgetStackLimits.MAX_WIDGETS)
        require(memberKeys.all { it.isNotBlank() })
        require(memberKeys.distinct().size == memberKeys.size)
        if (explicitHeightDp != null) {
            require(explicitHeightDp > 0)
        }
    }

    val size: Int get() = memberKeys.size

    val isFull: Boolean get() = memberKeys.size >= WidgetStackLimits.MAX_WIDGETS

    /**
     * Appends [memberKey] when the stack has room.
     * A fifth widget is refused: returns null and leaves this stack unchanged.
     */
    fun withAdded(memberKey: String): WidgetStack? =
        if (isFull) {
            null
        } else {
            copy(memberKeys = memberKeys + memberKey)
        }

    /** Drops [memberKey]. Returns null when that was the last page. */
    fun without(memberKey: String): WidgetStack? {
        val remaining = memberKeys.filterNot { it == memberKey }
        return if (remaining.isEmpty()) {
            null
        } else {
            copy(memberKeys = remaining)
        }
    }

    fun withExplicitHeight(heightDp: Int?): WidgetStack = copy(explicitHeightDp = heightDp)
}
