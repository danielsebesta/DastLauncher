package dev.sebesta.dastlauncher.feature.search.data

import android.content.Intent
import android.net.Uri

/** `market://search?q=<query>`, the address that app stores answer with their own search. No network is involved. */
internal fun marketSearchIntent(query: String): Intent {
    val address = Uri.Builder().scheme("market").authority("search").appendQueryParameter("q", query).build()
    return Intent(Intent.ACTION_VIEW, address)
}
