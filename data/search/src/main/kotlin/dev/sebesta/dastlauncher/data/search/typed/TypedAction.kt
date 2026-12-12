package dev.sebesta.dastlauncher.data.search.typed

enum class TypedAction {
    /** Opens the dialler with the number filled in; never dials. */
    Call,
    Message,
    AddContact,
    Email,
    Open,
}
