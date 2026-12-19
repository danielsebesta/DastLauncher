package dev.sebesta.dastlauncher.data.search.typed

sealed interface TypedValue {
    val actions: List<TypedAction>

    data class PhoneNumber(val number: String) : TypedValue {
        override val actions = listOf(TypedAction.Call, TypedAction.Message, TypedAction.AddContact)
    }

    data class EmailAddress(val address: String) : TypedValue {
        override val actions = listOf(TypedAction.Email, TypedAction.AddContact)
    }

    data class Url(val url: String) : TypedValue {
        override val actions = listOf(TypedAction.Open)
    }
}
