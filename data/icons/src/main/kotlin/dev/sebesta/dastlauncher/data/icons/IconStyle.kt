package dev.sebesta.dastlauncher.data.icons

/** Which picture of the app to load. */
enum class IconStyle {
    /** The app's own colours. */
    Colour,

    /**
     * The glyph from the adaptive icon's monochrome layer (Android 13+). An app without one has no monochrome icon:
     * the platform's generated glyphs are not readable by a launcher, and none is made up here.
     */
    Monochrome,
}
