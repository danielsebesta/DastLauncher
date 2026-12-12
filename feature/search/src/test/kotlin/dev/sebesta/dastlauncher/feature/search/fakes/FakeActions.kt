package dev.sebesta.dastlauncher.feature.search.fakes

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.feature.search.data.ChipRunner
import dev.sebesta.dastlauncher.feature.search.data.ResultCopier
import dev.sebesta.dastlauncher.feature.search.data.SearchBannerSource
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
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

    override fun confirm(banner: SearchBanner) {
        confirmed += banner
    }

    override suspend fun dismiss(banner: SearchBanner) {
        dismissed += banner
    }
}
