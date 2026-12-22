package dev.sebesta.dastlauncher.feature.settings.whatsnew

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale
import javax.inject.Inject

private const val ROOT = "changelogs"
private const val EXTENSION = ".txt"

internal class AssetChangelogSource @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ChangelogSource {
    override suspend fun versions(): List<Int> = withContext(io) {
        list("$ROOT/${ChangelogLocales.FALLBACK}")
            .mapNotNull { it.removeSuffix(EXTENSION).toIntOrNull() }
            .sortedDescending()
    }

    override suspend fun text(versionCode: Int): String? = withContext(io) {
        ChangelogLocales.order(list(ROOT), wanted()).firstNotNullOfOrNull { locale ->
            read("$ROOT/$locale/$versionCode$EXTENSION")?.takeIf { it.isNotBlank() }
        }
    }

    private fun wanted(): List<Locale> {
        val locales = context.resources.configuration.locales
        return List(locales.size()) { locales[it] }
    }

    private fun list(path: String): List<String> = try {
        context.assets.list(path).orEmpty().toList()
    } catch (_: IOException) {
        emptyList()
    }

    private fun read(path: String): String? = try {
        context.assets.open(path).bufferedReader().use { it.readText() }
    } catch (_: IOException) {
        null
    }
}
