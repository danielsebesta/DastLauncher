package dev.sebesta.dastlauncher.core.model

object AppDisplayName {
    private val genericParts = setOf(
        "com", "org", "net", "io", "dev", "co", "me", "de", "cz", "uk", "app", "apps", "android", "github", "gitlab",
        "debug", "release", "beta", "alpha", "nightly", "mobile", "client", "main", "www",
    )
    private val camelBoundary = Regex("([a-z])([A-Z])")

    fun of(label: CharSequence?, packageName: String, className: String? = null): String {
        val text = label?.toString()?.trim().orEmpty()
        return if (text.isEmpty() || isTechnical(text, packageName, className)) fromPackage(packageName) else text
    }

    fun fromPackage(packageName: String): String {
        val parts = packageName.split('.', '_', '-').filter { it.isNotBlank() }
        val chosen = parts.lastOrNull { it.lowercase() !in genericParts } ?: parts.lastOrNull() ?: return packageName
        return camelBoundary.replace(chosen, "$1 $2").replaceFirstChar { it.titlecase() }
    }

    private fun isTechnical(text: String, packageName: String, className: String?): Boolean =
        text == packageName || text == className || (' ' !in text && '.' in text && text.startsWith("$packageName."))
}
