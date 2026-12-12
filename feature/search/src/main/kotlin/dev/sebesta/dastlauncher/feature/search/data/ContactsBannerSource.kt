package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.data.search.ContactsPermission
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * The contacts card, shown while `READ_CONTACTS` is missing and the user has not turned the source off. Turning it off
 * lasts until the process ends, because the settings store has not landed yet; once it has, this is where it is read.
 */
internal class ContactsBannerSource @Inject constructor(
    private val permission: ContactsPermission,
) : SearchBannerSource {
    private val turnedOff = MutableStateFlow(false)

    override val banners: Flow<List<SearchBanner>> = combine(permission.granted, turnedOff) { granted, off ->
        if (granted || off) emptyList() else listOf(SearchBanner.Contacts)
    }

    /** The screen asks for the permission itself, so Allow only reads the answer here. */
    override fun confirm(banner: SearchBanner) {
        if (banner == SearchBanner.Contacts) permission.refresh()
    }

    override suspend fun dismiss(banner: SearchBanner) {
        if (banner == SearchBanner.Contacts) turnedOff.value = true
    }

    override fun refresh() = permission.refresh()
}
