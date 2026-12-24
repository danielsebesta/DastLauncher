package dev.sebesta.dastlauncher.feature.widgets.ui

internal enum class ResizeGrip(val sign: Int, val tag: String) {
    Top(sign = -1, tag = "widget-resize-top"),
    Bottom(sign = 1, tag = "widget-resize-bottom"),
}
