package dev.sebesta.dastlauncher.data.search.command

/**
 * An internal command a query can run (parity S12): text that starts with "/" and names one of these after the
 * slash. The spec does not fix the command set; these map to places and switches the host already has. Nothing a
 * command does reaches the network, a shell or an arbitrary intent — the host runs it after the user confirms.
 *
 * @property id the canonical name; the result row shows it as "/id"
 * @property aliases other names for the same command; matching ignores case and anything that is not a letter
 *   or a digit, so "theme-style" also answers "/theme style" and "/themestyle"
 */
enum class SearchCommand(val id: String, val aliases: Set<String> = emptySet()) {
    /** Opens DastLauncher's own settings. */
    OpenSettings(id = "settings", aliases = setOf("setting", "preferences")),

    /** Switches the alphabet rail on home on or off. */
    ToggleRail(id = "rail"),

    /** Applies the next ready-made theme preset. */
    NextThemeStyle(id = "theme", aliases = setOf("theme-style", "style")),
}
