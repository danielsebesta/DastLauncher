/*
 * Copyright 2026 ARK-Launcher contributors
 * Modified by DastLauncher contributors, 2026:
 * took the pack discovery, the Resources cache and the drawable lookup from core/data/.../IconPack.kt, narrowed the
 * signature set to the icon pack spec's six strings (each queried as an action and as a category), added the version
 * stamp and the themed-pack detection, and the pack's appfilter is also read from raw resources.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package dev.sebesta.dastlauncher.data.icons

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.Xml
import dagger.hilt.android.qualifiers.ApplicationContext
import org.xmlpull.v1.XmlPullParser
import java.io.FileNotFoundException
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads packs from the system. A pack's resources exist only as named entries of another app, so looking them up by
 * name is the one route the platform offers; the pack's signature strings are its public interface (icon pack spec
 * section 6). Discovery sees only the apps the manifest's `queries` entries make visible.
 */
@Singleton
internal class AndroidIconPackPlatform @Inject constructor(
    @ApplicationContext private val context: Context,
    private val hostConfiguration: IconHostConfiguration,
) : IconPackPlatform {
    private val packageManager = context.packageManager
    private val resources = HashMap<PackResourceKey, Resources?>()

    override fun installedPacks(): List<InstalledIconPack> {
        val themedPacks = matches(THEMED_SIGNATURE).toSet()
        val packs = (PACK_SIGNATURES + THEMED_SIGNATURE).flatMap(::matches).toSet()
        return packs.mapNotNull { pack -> stampOf(pack, themed = pack in themedPacks) }
    }

    @SuppressLint("DiscouragedApi")
    override fun appFilter(packPackage: String): OpenedXml? {
        val packResources = resourcesOf(packPackage) ?: return null
        val xmlId = packResources.getIdentifier(APP_FILTER, "xml", packPackage)
        if (xmlId != 0) {
            val parser = packResources.getXml(xmlId)
            return OpenedXml(parser, parser::close)
        }
        val rawId = packResources.getIdentifier(APP_FILTER, "raw", packPackage)
        if (rawId != 0) return opened(packResources.openRawResource(rawId))
        val stream = try {
            packResources.assets.open("$APP_FILTER.xml")
        } catch (_: FileNotFoundException) {
            return null
        }
        return opened(stream)
    }

    @SuppressLint("DiscouragedApi")
    override fun drawableList(packPackage: String): OpenedXml? {
        val packResources = resourcesOf(packPackage) ?: return null
        val xmlId = packResources.getIdentifier(DRAWABLE_LIST, "xml", packPackage)
        if (xmlId != 0) {
            val parser = packResources.getXml(xmlId)
            return OpenedXml(parser, parser::close)
        }
        val stream = try {
            packResources.assets.open("$DRAWABLE_LIST.xml")
        } catch (_: FileNotFoundException) {
            return null
        }
        return opened(stream)
    }

    @SuppressLint("DiscouragedApi")
    override fun loadDrawable(packPackage: String, drawableName: String, densityDpi: Int): Drawable? {
        val packResources = resourcesOf(packPackage) ?: return null
        val id = packResources.getIdentifier(drawableName, "drawable", packPackage)
        if (id == 0) return null
        return packResources.getDrawableForDensity(id, densityDpi, null)
    }

    @Synchronized
    override fun forget(packPackage: String) {
        resources.keys.removeAll { key -> key.packPackage == packPackage }
    }

    @Synchronized
    override fun forgetAll() {
        resources.clear()
    }

    /** Every pack that answers [signature], as an action and as a category on a main activity. */
    private fun matches(signature: String): List<String> =
        listOf(Intent(signature), Intent(Intent.ACTION_MAIN).addCategory(signature))
            .flatMap(::query)
            .map { it.activityInfo.packageName }

    private fun query(intent: Intent): List<android.content.pm.ResolveInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            packageManager.queryIntentActivities(intent, 0)
        }

    private fun stampOf(packPackage: String, themed: Boolean): InstalledIconPack? = try {
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packPackage, PackageManager.PackageInfoFlags.of(0))
        } else {
            packageManager.getPackageInfo(packPackage, 0)
        }
        InstalledIconPack(
            packageName = packPackage,
            versionCode = info.longVersionCode,
            lastUpdateTime = info.lastUpdateTime,
            themed = themed,
            label = info.applicationInfo?.loadLabel(packageManager)?.toString() ?: packPackage,
        )
    } catch (_: PackageManager.NameNotFoundException) {
        // The pack can disappear between discovery and the stamp; the next refresh reports it again.
        null
    }

    @Synchronized
    private fun resourcesOf(packPackage: String): Resources? {
        val uiMode = hostConfiguration.configuration.value.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val key = PackResourceKey(packPackage, uiMode)
        val host = hostConfiguration.configuration.value
        return resources.getOrPut(key) { loadPackResources(packageManager, packPackage, host) }
    }

    private fun opened(stream: InputStream): OpenedXml {
        val parser = Xml.newPullParser().apply { setInput(stream, null) }
        return OpenedXml(parser, stream::close)
    }

    private companion object {
        // The file in which a pack lists its icons: <item component="ComponentInfo{package/activity}" drawable="…"/>
        // and <calendar component="…" prefix="…"/>, as xml resources, raw resources or assets.
        const val APP_FILTER = "appfilter"
        const val DRAWABLE_LIST = "drawable"

        // The icon pack spec's six signatures: three actions, two categories and the themed one, each also queried as
        // a category, because packs differ in which form they use.
        val PACK_SIGNATURES = setOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.gau.go.launcherex.theme",
            "com.anddoes.launcher.THEME",
            "com.teslacoilsw.launcher.THEME",
            "com.fede.launcher.THEME_ICONPACK",
        )
        const val THEMED_SIGNATURE = "app.lawnchair.icons.THEMED_ICON"
    }
}
