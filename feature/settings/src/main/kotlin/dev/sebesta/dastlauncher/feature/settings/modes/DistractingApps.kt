package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.ModeEntry

internal object DistractingApps {
    private val hiddenAtStart = setOf(
        "com.instagram.android",
        "com.instagram.lite",
        "com.instagram.barcelona",
        "com.zhiliaoapp.musically",
        "com.ss.android.ugc.trill",
        "com.tiktok.lite.go",
        "com.zhiliaoapp.musically.go",
        "com.ss.android.ugc.tiktok.lite",
        "com.twitter.android",
        "com.facebook.katana",
        "com.facebook.lite",
        "com.snapchat.android",
        "com.reddit.frontpage",
        "com.google.android.youtube",
        "com.pinterest",
        "tv.twitch.android.app",
        "com.netflix.mediaclient",
        "com.disney.disneyplus",
        "com.amazon.avod.thirdpartyclient",
        "com.wbd.stream",
        "xyz.blueskyweb.app",
        "org.joinmastodon.android",
        "com.tumblr",
        "com.bereal.ft",
        "com.ninegag.android.app",
        "org.schabi.newpipe",
        "InfinityLoop1309.NewPipeEnhanced",
        "com.github.libretube",
        "org.quantumbadger.redreader",
    )

    private val leftToTheUser = setOf(
        "com.whatsapp",
        "com.facebook.orca",
        "org.telegram.messenger",
        "org.telegram.messenger.web",
        "org.thunderdog.challegram",
        "com.discord",
    )

    fun suggestedFrom(apps: List<ModeAppOption>): List<ModeAppOption> =
        apps.filter { it.id.packageName in hiddenAtStart || it.id.packageName in leftToTheUser }

    fun hiddenAtStartFrom(apps: List<ModeAppOption>): List<ModeEntry> =
        apps.filter { it.id.packageName in hiddenAtStart }.map { it.entry }
}
