package dev.sebesta.dastlauncher.data.media

data class HeadphoneConnection(
    val id: Long,
    val kind: HeadphoneKind,
) {
    override fun toString(): String = "HeadphoneConnection(id=$id, kind=$kind)"
}
