package dev.sebesta.dastlauncher.data.backup

data class WidgetPlacement(
    val providerPackage: String,
    val providerClass: String,
    val profileKind: ProfileKind,
    val layout: WidgetLayout,
)
