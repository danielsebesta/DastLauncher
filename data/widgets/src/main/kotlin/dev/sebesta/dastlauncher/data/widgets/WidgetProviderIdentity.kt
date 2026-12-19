package dev.sebesta.dastlauncher.data.widgets

data class WidgetProviderIdentity(
    val packageName: String,
    val className: String,
) {
    init {
        require(packageName.isNotBlank())
        require(className.isNotBlank())
    }
}
