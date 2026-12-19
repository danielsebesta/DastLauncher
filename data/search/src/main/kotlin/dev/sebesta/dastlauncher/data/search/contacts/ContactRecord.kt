package dev.sebesta.dastlauncher.data.search.contacts

internal class ContactRecord(
    val lookupUri: String,
    val name: String,
    val familyFirst: String?,
    val number: String?,
    val lookupKey: String,
    val photoUri: String? = null,
    val photoId: String? = null,
) {
    override fun toString(): String = "ContactRecord(redacted)"
}
