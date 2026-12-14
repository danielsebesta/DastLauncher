package dev.sebesta.dastlauncher.data.media

/**
 * One headphone connection event. [id] grows with every connection, so "once per connection" can be told apart from
 * "once ever". Holds no device name or address, so [toString] is safe to log.
 */
data class HeadphoneConnection(
    val id: Long,
    val kind: HeadphoneKind,
) {
    override fun toString(): String = "HeadphoneConnection(id=$id, kind=$kind)"
}
