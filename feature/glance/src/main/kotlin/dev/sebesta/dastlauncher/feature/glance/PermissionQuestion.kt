package dev.sebesta.dastlauncher.feature.glance

internal class PermissionQuestion {
    private var explainableBefore = false
    private var askedAtMillis = 0L

    fun asked(explainableBefore: Boolean, nowMillis: Long) {
        this.explainableBefore = explainableBefore
        askedAtMillis = nowMillis
    }

    fun dialogShown(explainableNow: Boolean, nowMillis: Long): Boolean =
        explainableNow || explainableBefore || nowMillis - askedAtMillis >= DIALOG_MIN_MILLIS

    fun canAskAgain(explainableNow: Boolean): Boolean = explainableNow || !explainableBefore

    private companion object {
        const val DIALOG_MIN_MILLIS = 400L
    }
}
