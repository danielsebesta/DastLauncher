package dev.sebesta.dastlauncher.benchmark

/**
 * What every benchmark and the profile generator measure. The two tags are the ones `feature/home`'s
 * `HomeTestTags` puts on the rail and the app list, which the home surface exposes to UiAutomator as resource IDs.
 * The literals are repeated because that type is internal to its module.
 */
internal object TargetApp {
    const val PACKAGE = "dev.sebesta.dastlauncher"

    const val APP_LIST = "home_app_list"
    const val RAIL = "home_rail"

    /** The setup's "Start empty" button in the English locale the profile is recorded in. */
    const val ONBOARDING_START_EMPTY = "Start empty"

    /** Enough runs to see a regression, few enough to keep one benchmark under a minute. */
    const val ITERATIONS = 10

    const val WAIT_TIMEOUT_MILLIS = 15_000L
}
