package dev.sebesta.dastlauncher.data.search.match

/** What a searchable text of an item is. Only a [Package] field can reach the package-name tier. */
enum class FieldRole {
    /** The shown name, or another way of writing it, such as a contact's family-first order. */
    Shown,

    /** The original name of a renamed app, a synonym or a location. */
    Other,

    /** The package name; only its last dot-separated part is matched. */
    Package,

    /** A name the user wrote for this one item; matched like a synonym, shown as the user's own word. */
    Alias,

    /** A label the user put on this and possibly other items; one query finds everything carrying it. */
    Tag,
}
