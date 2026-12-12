package dev.sebesta.dastlauncher.data.icons.resolve

/**
 * Reads `ComponentInfo{package/class}`.
 *
 * A leading dot on the class is completed with the package name. Markers such as `:CLOCK` are not
 * part of the component identity, so they are removed before matching.
 */
internal object ComponentInfoParser {
    private val clockToken = Regex(":[A-Za-z0-9_]+")
    private val componentInfo = Regex("""ComponentInfo\{([^/{}]+)/([^}]*)\}""")

    fun parse(raw: String): ParsedComponent? {
        val match = componentInfo.find(raw.replace(clockToken, ""))
        val packageName = match?.groupValues?.getOrNull(1)?.trim().orEmpty()
        val className = completedClass(packageName, match?.groupValues?.getOrNull(2)?.trim().orEmpty())
        return if (packageName.isEmpty() || className.isEmpty()) {
            null
        } else {
            ParsedComponent(packageName, className)
        }
    }

    private fun completedClass(packageName: String, rawClass: String): String =
        if (rawClass.startsWith('.')) packageName + rawClass else rawClass
}
