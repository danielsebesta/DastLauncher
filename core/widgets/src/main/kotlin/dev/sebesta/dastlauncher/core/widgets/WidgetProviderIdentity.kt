package dev.sebesta.dastlauncher.core.widgets

/** The provider component a placement remembers. Device widget ids are not part of this identity. */
data class WidgetProviderIdentity(
    val packageName: String,
    val className: String,
) {
    init {
        require(packageName.isNotBlank())
        require(className.isNotBlank())
    }
}
