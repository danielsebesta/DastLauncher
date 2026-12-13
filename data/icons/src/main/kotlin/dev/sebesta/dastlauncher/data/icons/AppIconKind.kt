package dev.sebesta.dastlauncher.data.icons

/** What the loaded bitmap is, which tells the screen whether it needs a plate behind it. */
enum class AppIconKind {
    /** Background and foreground layers of an adaptive icon, drawn as one picture. Needs no plate. */
    Adaptive,

    /** A single-layer picture, such as a legacy launcher icon. It sits on a plate in the user's shape. */
    Legacy,

    /** The glyph of an adaptive icon's monochrome layer. The screen tints it and puts it on a plate. */
    Monochrome,

    /**
     * A pack's own picture, drawn as the pack drew it. Needs no plate: a pack brings its own background where it
     * wants one, and a plate would show through its transparent corners.
     */
    PackArt,

    /** A bundled Material Symbol glyph on a themed plate. */
    Symbol,

    /** A bundled monogram on a themed plate. */
    Monogram,
}
