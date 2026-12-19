package dev.sebesta.dastlauncher.data.widgets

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

    fun withAdded(memberKey: String): WidgetStack? =
        if (isFull) {
            null
        } else {
            copy(memberKeys = memberKeys + memberKey)
        }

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
