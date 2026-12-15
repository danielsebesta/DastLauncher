package dev.sebesta.dastlauncher.core.model

/**
 * The lock badge drawn on a private entry. A type name and a count, never a label or a package
 * (app index spec rule 65). One value, because the badge carries nothing of the app it marks.
 */
object PrivateEntryBadge {
    override fun toString(): String = "PrivateEntryBadge(count=1)"
}
