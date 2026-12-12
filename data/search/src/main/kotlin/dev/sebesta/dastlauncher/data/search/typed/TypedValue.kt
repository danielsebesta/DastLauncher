package dev.sebesta.dastlauncher.data.search.typed

/** A phone number, email address or URL that the whole text is (rules 55 to 57). */
sealed interface TypedValue {
    /** The actions offered as chips, the primary one first. */
    val actions: List<TypedAction>

    data class PhoneNumber(val number: String) : TypedValue {
        override val actions = listOf(TypedAction.Call, TypedAction.Message, TypedAction.AddContact)
    }

    data class EmailAddress(val address: String) : TypedValue {
        override val actions = listOf(TypedAction.Email, TypedAction.AddContact)
    }

    /** [url] always has a scheme: `https://` is added when the text had none. */
    data class Url(val url: String) : TypedValue {
        override val actions = listOf(TypedAction.Open)
    }
}
