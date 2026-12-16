package dev.sebesta.dastlauncher.data.search.contacts

/**
 * One contact as search keeps it: in memory only, never on disk (rule 68).
 *
 * @property lookupUri the contact's lookup URI, which becomes the row's search id so the screen can open it
 * @property name the display name in the given-first order; the first text a query is matched against
 * @property familyFirst the display name in the family-first order, when the device writes it differently
 * @property number the main phone number, shown under the name and never matched on
 * @property lookupKey what the usage record counts this contact's openings under
 * @property photoUri the contact's thumbnail or display photo URI, or null when the contact has no photo
 * @property photoId the contact provider's photo row id, used to invalidate cached photos when the photo changes
 */
internal class ContactRecord(
    val lookupUri: String,
    val name: String,
    val familyFirst: String?,
    val number: String?,
    val lookupKey: String,
    val photoUri: String? = null,
    val photoId: String? = null,
) {
    /** Contact names, numbers and URIs never appear in logs (search spec rule 72). */
    override fun toString(): String = "ContactRecord(redacted)"
}
