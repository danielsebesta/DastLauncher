package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

/**
 * One first-run hint shown above the favourites on home (spec rule 5's card slot): what to customise, which
 * features can be turned on, and what the accessibility service is for. Each card is dismissed on its own and
 * the dismissal is kept, so a card the user waved away does not come back on the next start.
 */
enum class SetupCard(val preferenceKey: String) {
    Customisation("setup_card_customisation_dismissed"),
    Features("setup_card_features_dismissed"),
    AccessibilityNote("setup_card_accessibility_dismissed"),
}
