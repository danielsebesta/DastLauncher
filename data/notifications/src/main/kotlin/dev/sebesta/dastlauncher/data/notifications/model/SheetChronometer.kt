package dev.sebesta.dastlauncher.data.notifications.model

data class SheetChronometer(
    val baseMillis: Long,
    val countsDown: Boolean,
) {
    override fun toString(): String = "SheetChronometer(countsDown=$countsDown)"
}
