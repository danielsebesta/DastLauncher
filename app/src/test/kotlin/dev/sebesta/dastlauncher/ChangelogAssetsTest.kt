package dev.sebesta.dastlauncher

import android.app.Application
import androidx.core.content.pm.PackageInfoCompat
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val STORE_LIMIT = 500
private const val FIRST_WITH_HEADINGS = 6

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ChangelogAssetsTest {
    private val context: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun theInstalledVersionHasNotesInTheFallbackLanguage() {
        val current = PackageInfoCompat.getLongVersionCode(
            context.packageManager.getPackageInfo(context.packageName, 0),
        )

        assertTrue("$current.txt" in files("en-US"))
    }

    @Test
    fun everyLanguageHasTheSameVersions() {
        locales().forEach { assertEquals(it, files("en-US").toSet(), files(it).toSet()) }
    }

    @Test
    fun newNotesHaveHeadingsAndEntriesAndFitTheStores() {
        locales().forEach { locale ->
            files(locale).filter { it.removeSuffix(".txt").toInt() >= FIRST_WITH_HEADINGS }.forEach { file ->
                val text = context.assets.open("changelogs/$locale/$file").bufferedReader().use { it.readText() }

                assertTrue("$locale/$file has a heading", text.startsWith("## "))
                assertTrue("$locale/$file has an entry", "\n- " in text)
                assertTrue("$locale/$file is ${text.length} long", text.length <= STORE_LIMIT)
            }
        }
    }

    private fun locales(): Set<String> =
        context.assets.list("changelogs").orEmpty().map { it.substringBefore('/') }.toSet()

    private fun files(locale: String): List<String> = context.assets.list("changelogs/$locale").orEmpty().toList()
}
