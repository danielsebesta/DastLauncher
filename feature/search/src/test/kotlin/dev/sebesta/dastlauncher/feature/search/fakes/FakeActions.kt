package dev.sebesta.dastlauncher.feature.search.fakes

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.search.ShortcutLauncher
import dev.sebesta.dastlauncher.feature.search.data.AppSettingsOpener
import dev.sebesta.dastlauncher.feature.search.data.ChipRunner
import dev.sebesta.dastlauncher.feature.search.data.ContactOpener
import dev.sebesta.dastlauncher.feature.search.data.LauncherSettingsOpener
import dev.sebesta.dastlauncher.feature.search.data.PrivateSpaceSettingsOpener
import dev.sebesta.dastlauncher.feature.search.data.ResultCopier
import dev.sebesta.dastlauncher.feature.search.data.SearchBannerSource
import dev.sebesta.dastlauncher.feature.search.data.StoreSearch
import dev.sebesta.dastlauncher.feature.search.data.SystemSettingsOpener
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.StoreApp
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeAppLauncher(var succeeds: Boolean = true) : AppLauncher {
    val started = mutableListOf<AppEntryId>()
    val sourceBounds = mutableListOf<SourceBounds?>()

    override fun launch(id: AppEntryId, sourceBounds: SourceBounds?): Boolean {
        started += id
        this.sourceBounds += sourceBounds
        return succeeds
    }

    override fun openAppInfo(id: AppEntryId, sourceBounds: SourceBounds?): Boolean =
        error("Search never opens app info")

    override fun uninstall(id: AppEntryId): Boolean = error("Search never uninstalls")
}

internal class FakeContactOpener(var succeeds: Boolean = true) : ContactOpener {
    val opened = mutableListOf<String>()

    override fun open(lookupUri: String): Boolean {
        opened += lookupUri
        return succeeds
    }
}

internal class FakeShortcutLauncher(var succeeds: Boolean = true) : ShortcutLauncher {
    val started = mutableListOf<String>()

    override fun start(id: String): Boolean {
        started += id
        return succeeds
    }
}

internal class FakeLauncherSettingsOpener(var succeeds: Boolean = true) : LauncherSettingsOpener {
    var opened = 0
        private set

    override fun open(): Boolean {
        opened++
        return succeeds
    }
}

internal class FakeAppSettingsOpener(var succeeds: Boolean = true) : AppSettingsOpener {
    var opened = 0
        private set

    override fun open(): Boolean {
        opened++
        return succeeds
    }
}

internal class FakeSystemSettingsOpener(var succeeds: Boolean = true) : SystemSettingsOpener {
    val opened = mutableListOf<String>()

    override fun open(id: String): Boolean {
        opened += id
        return succeeds
    }
}

internal class FakePrivateSpaceSettingsOpener(var succeeds: Boolean = true) : PrivateSpaceSettingsOpener {
    var opened = 0
        private set

    override fun open(): Boolean {
        opened++
        return succeeds
    }
}

internal class FakeResultCopier(var needsMessage: Boolean = false) : ResultCopier {
    val copied = mutableListOf<String>()

    override fun copy(text: String): Boolean {
        copied += text
        return needsMessage
    }
}

internal class FakeChipRunner(var succeeds: Boolean = true) : ChipRunner {
    val run = mutableListOf<ActionChip>()

    override fun run(chip: ActionChip): Boolean {
        run += chip
        return succeeds
    }
}

internal class FakeBannerSource : SearchBannerSource {
    override val banners = MutableStateFlow<List<SearchBanner>>(emptyList())
    val confirmed = mutableListOf<SearchBanner>()
    val dismissed = mutableListOf<SearchBanner>()
    var refreshed = 0
        private set

    override fun confirm(banner: SearchBanner) {
        confirmed += banner
    }

    override suspend fun dismiss(banner: SearchBanner) {
        dismissed += banner
    }

    override fun refresh() {
        refreshed++
    }
}

internal class FakeStoreSearch(
    var store: StoreApp? = StoreApp(
        "Play Store",
    ),
    var succeeds: Boolean = true,
) : StoreSearch {
    val opened = mutableListOf<String>()

    override fun find(): StoreApp? = store

    override fun open(query: String): Boolean {
        opened += query
        return succeeds
    }
}
